package de.derpvpclient.lostchapters.silkwood.queen;

import de.derpvpclient.lostchapters.silkwood.SilkAdvancements;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Flügelfächer: ein Hieb trifft alle vor dir. Rechtsklick weht Gegner fort, nach unten gezielt trägt er dich hoch, im Gleitflug gibt er Schub. */
public class WingFanItem extends Item {
	private static final double REACH = 4.2, WIND = 8;
	/** Verhindert, dass die Mitgetroffenen weitere treffen. */
	private static boolean sweeping;

	public WingFanItem(Properties properties) {
		super(properties);
	}

	static void init() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) -> {
			if (sweeping || blocked || !source.isDirect() || !(source.getEntity() instanceof Player player) || !player.getMainHandItem().is(QueenItems.WING_FAN) || !(entity.level() instanceof ServerLevel level)) return;
			sweeping = true;
			try {
				for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(REACH, 1.5, REACH), e -> e != entity && canHit(player, e) && inFront(player, e, REACH, 0.35))) {
					if (e.hurtServer(level, source, base * 0.8F)) push(player, e, 0.5, 0.15);
				}
			} finally {
				sweeping = false;
			}
			Vec3 at = player.getEyePosition().add(Vec3.directionFromRotation(0, player.getYRot()).scale(1.8)).add(0, -0.5, 0);
			level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y, at.z, 1, 0, 0, 0, 0);
			level.sendParticles(NightQueen.PALE_DUST, at.x, at.y, at.z, 10, 0.9, 0.2, 0.9, 0);
			level.playSound(null, player.blockPosition(), QueenSounds.FAN_SWEEP, SoundSource.PLAYERS, 0.9F, 1.0F);
		});
	}

	private static boolean canHit(Player player, LivingEntity e) {
		return e != player && e.isAlive() && !player.isAlliedTo(e) && !(e instanceof net.minecraft.world.entity.decoration.ArmorStand a && a.isMarker()) && !(e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwner() == player)
			&& (!(e instanceof Player p) || player.canHarmPlayer(p));
	}

	private static boolean inFront(Player player, LivingEntity e, double reach, double cone) {
		Vec3 to = e.getBoundingBox().getCenter().subtract(player.getEyePosition());
		return to.length() - e.getBbWidth() / 2 < reach && to.normalize().dot(player.getLookAngle()) > cone && player.hasLineOfSight(e);
	}

	private static void push(Player player, LivingEntity e, double force, double up) {
		force *= 1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
		if (force <= 0) return;
		Vec3 out = e.position().subtract(player.position()).multiply(1, 0, 1);
		out = out.lengthSqr() < 0.01 ? Vec3.directionFromRotation(0, player.getYRot()) : out.normalize();
		e.setDeltaMovement(e.getDeltaMovement().scale(0.3).add(out.scale(force)).with(net.minecraft.core.Direction.Axis.Y, up));
		e.needsSync = true;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(level instanceof ServerLevel server) || !(player instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
		Vec3 look = player.getLookAngle();
		if (player.isFallFlying()) {
			// Schub in Blickrichtung, etwas schwächer als eine Rakete
			move(p, player.getDeltaMovement().scale(0.5).add(look.scale(1.25)));
			SilkAdvancements.award(p, "fresh_air");
			player.getCooldowns().addCooldown(stack, 70);
			breeze(server, player.position(), look.scale(-1));
		} else if (player.getXRot() > 50) {
			move(p, new Vec3(player.getDeltaMovement().x + look.x * -0.3, 1.15, player.getDeltaMovement().z + look.z * -0.3));
			player.resetFallDistance();
			// Weich landen wie nach einer Windkugel: Schaden nur für alles unterhalb des Absprungs.
			player.setIgnoreFallDamageFromCurrentImpulse(true, player.position());
			player.getCooldowns().addCooldown(stack, 60);
			this.blow(server, player, 3.5, -1, 0.9);
			server.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, player.getX(), player.getY() + 0.2, player.getZ(), 1, 0, 0, 0, 0);
		} else {
			this.blow(server, player, WIND, 0.45, 1.35);
			player.getCooldowns().addCooldown(stack, 50);
			breeze(server, player.getEyePosition().add(look.scale(1.5)), look);
		}
		stack.hurtAndBreak(1, player, hand);
		server.playSound(null, player.blockPosition(), QueenSounds.FAN_GUST, SoundSource.PLAYERS, 1.2F, 1.0F);
		return InteractionResult.SUCCESS;
	}

	private static void move(ServerPlayer p, Vec3 speed) {
		p.setDeltaMovement(speed);
		p.connection.send(new ClientboundSetEntityMotionPacket(p));
	}

	/** Weht alle Gegner im Kegel fort, nahe stärker als ferne. */
	private void blow(ServerLevel level, Player player, double reach, double cone, double force) {
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(reach), e -> (e instanceof Enemy || e instanceof net.minecraft.world.entity.Mob m && m.getTarget() == player || e instanceof Player) && canHit(player, e)
			&& inFront(player, e, reach, cone))) push(player, e, force * (1 - 0.5 * e.distanceTo(player) / reach), 0.42);
	}

	/** Windstreifen in eine Richtung. */
	private static void breeze(ServerLevel level, Vec3 from, Vec3 way) {
		var random = level.getRandom();
		for (int i = 0; i < 22; i++) {
			Vec3 d = way.add((random.nextDouble() - 0.5) * 0.7, (random.nextDouble() - 0.5) * 0.4, (random.nextDouble() - 0.5) * 0.7);
			level.sendParticles(i % 3 == 0 ? NightQueen.PALE_DUST : ParticleTypes.CLOUD, from.x + d.x, from.y - 0.3 + d.y, from.z + d.z, 0, d.x, d.y, d.z, 0.6);
		}
	}
}
