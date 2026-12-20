package de.derpvpclient.lostchapters.coast;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Sturmanker: die Waffe des Sturmwächters. Ein riesiger, verrosteter Schiffsanker, schwer und langsam, aber hart.
 * Im Wasser oder Regen schlägt er noch härter zu. Rechtsklick rammt ihn in den Boden: ein Strudel zieht alle Gegner
 * im Umkreis heran, eine Sekunde später schleudert eine Fontäne sie in die Luft.
 */
public class StormAnchorItem extends Item {
	private static final float WET_BONUS = 4.0F;
	private static final double RADIUS = 7.0;
	/** Strudel, die gerade laufen: wer, wo, wie lange noch. */
	private static final List<Whirlpool> ACTIVE = new ArrayList<>();

	private record Whirlpool(ServerLevel level, LivingEntity owner, Vec3 center, int[] ticks) {}

	/** Startet einen Strudel; auch der Sturmwächter benutzt ihn. */
	public static void whirlpool(ServerLevel level, LivingEntity owner, Vec3 center) {
		ACTIVE.add(new Whirlpool(level, owner, center, new int[] {24}));
	}

	public StormAnchorItem(Properties properties) {
		super(properties);
	}

	public static void init() {
		ServerTickEvents.END_SERVER_TICK.register(server -> ACTIVE.removeIf(StormAnchorItem::tickWhirlpool));
	}

	@Override
	public float getAttackDamageBonus(Entity victim, float damage, DamageSource source) {
		return source.getEntity() instanceof LivingEntity attacker && attacker.isInWaterOrRain() ? WET_BONUS : 0.0F;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		level.playSound(player, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.5F);
		if (level instanceof ServerLevel server) {
			whirlpool(server, player, player.position());
			server.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS_ULTRA_RARE, SoundSource.PLAYERS, 2.0F, 0.8F);
			stack.hurtAndBreak(3, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
		}
		player.getCooldowns().addCooldown(stack, 120);
		return InteractionResult.SUCCESS;
	}

	/** Ein Tick Strudel. Gibt true zurück, wenn er vorbei ist. */
	private static boolean tickWhirlpool(Whirlpool w) {
		int t = --w.ticks()[0];
		ServerLevel level = w.level();
		Vec3 c = w.center();
		// Wasserspirale, die sich zusammenzieht.
		double r = 1.0 + RADIUS * t / 24.0;
		for (int i = 0; i < 6; i++) {
			double a = t * 0.6 + i * Math.PI / 3;
			level.sendParticles(ParticleTypes.SPLASH, c.x + Math.cos(a) * r, c.y + 0.3, c.z + Math.sin(a) * r, 3, 0.1, 0.1, 0.1, 0.0);
			level.sendParticles(ParticleTypes.BUBBLE_POP, c.x + Math.cos(a) * r * 0.6, c.y + 0.2, c.z + Math.sin(a) * r * 0.6, 1, 0, 0, 0, 0.05);
		}
		List<LivingEntity> caught = level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(c, c).inflate(RADIUS, 3, RADIUS),
			e -> e != w.owner() && e.isAlive() && !(e instanceof Player p && p.isSpectator()));
		if (t > 0) {
			for (LivingEntity e : caught) {
				Vec3 in = c.subtract(e.position());
				Vec3 swirl = new Vec3(-in.z, 0, in.x).normalize().scale(0.15);
				e.setDeltaMovement(in.normalize().scale(0.35).add(swirl).add(0, e.getDeltaMovement().y, 0));
				e.needsSync = true;
			}
			return false;
		}
		// Fontäne!
		level.sendParticles(ParticleTypes.SPLASH, c.x, c.y + 1, c.z, 300, 1.5, 2.5, 1.5, 0.4);
		level.sendParticles(ParticleTypes.CLOUD, c.x, c.y + 0.5, c.z, 40, 1.5, 0.3, 1.5, 0.05);
		level.playSound(null, net.minecraft.core.BlockPos.containing(c), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, 3.0F, 0.5F);
		for (LivingEntity e : caught) {
			if (e.distanceToSqr(c) > 9) continue;
			e.hurtServer(level, w.owner() instanceof Player p ? w.owner().damageSources().playerAttack(p) : w.owner().damageSources().mobAttack(w.owner()), 8.0F);
			e.setDeltaMovement(e.getDeltaMovement().x * 0.2, 1.3, e.getDeltaMovement().z * 0.2);
			e.needsSync = true;
		}
		return true;
	}
}
