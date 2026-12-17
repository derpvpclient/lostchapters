package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModItems;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Irrlicht: ein schwebendes, flackerndes Licht über dem Moor, nur nachts. Kommt man zu nahe, weicht es aus und
 * lockt einen tiefer ins Moor. Mit einer leeren Flasche kann man es fangen. Ein freigelassenes Irrlicht
 * (aus der Flasche) fliegt seinem Finder voraus zum nächsten Schatz und verglüht dort.
 */
public class Wisp extends PathfinderMob {
	private @Nullable Vec3 home;
	/** Nur bei freigelassenen Irrlichtern: wohin es führt und wem. */
	private @Nullable BlockPos guideTarget;
	private @Nullable UUID guidePlayer;
	private int guideTicks;

	public Wisp(EntityType<? extends Wisp> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 4.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FLYING_SPEED, 0.3);
	}

	public static boolean checkWispSpawnRules(EntityType<Wisp> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, net.minecraft.util.RandomSource random) {
		return reason != EntitySpawnReason.NATURAL || (level instanceof ServerLevel server && server.isDarkOutside() && level.canSeeSky(pos));
	}

	/** Macht aus diesem Irrlicht einen Führer zum Schatz. */
	public void guide(Player player, BlockPos target) {
		this.guidePlayer = player.getUUID();
		this.guideTarget = target;
		this.guideTicks = 2400;
		this.setPersistenceRequired();
	}

	@Override
	public void tick() {
		super.tick();
		Level level = this.level();
		if (level.isClientSide()) {
			if (this.random.nextInt(3) == 0) {
				level.addParticle(ParticleTypes.GLOW, this.getRandomX(0.6), this.getY() + 0.2 + this.random.nextDouble() * 0.3, this.getRandomZ(0.6), 0.0, 0.01, 0.0);
			}
			return;
		}
		if (this.isNoAi()) return;
		if (this.home == null) this.home = this.position();
		Vec3 goal = this.guideTarget != null ? this.guideGoal((ServerLevel) level) : this.wildGoal();
		if (goal == null) return;
		Vec3 to = goal.subtract(this.position());
		double distance = to.length();
		Vec3 wanted = distance < 0.2 ? Vec3.ZERO : to.scale(Math.min(0.18, distance * 0.08) / distance);
		// Leichtes Schweben auf und ab.
		wanted = wanted.add(0.0, Math.sin(this.tickCount * 0.15) * 0.02, 0.0);
		this.setDeltaMovement(this.getDeltaMovement().scale(0.8).add(wanted.scale(0.35)));
		if (to.horizontalDistanceSqr() > 0.01) {
			this.setYRot((float) (Math.atan2(to.z, to.x) * (180.0 / Math.PI)) - 90.0F);
			this.yBodyRot = this.getYRot();
		}
		if (this.guideTarget == null && level instanceof ServerLevel server && server.isBrightOutside() && this.random.nextInt(600) == 0) {
			this.vanish(server);
		}
	}

	/** Frei: schwebt um seinen Ort, weicht Spielern aus und zieht sie dabei ein Stück mit. */
	private Vec3 wildGoal() {
		Player near = this.level().getNearestPlayer(this, 5.0);
		if (near != null) {
			Vec3 away = this.position().subtract(near.position()).multiply(1.0, 0.0, 1.0).normalize();
			this.home = this.position().add(away.scale(4.0));
		}
		if (this.tickCount % 80 == 0 || this.home == null) {
			BlockPos base = BlockPos.containing(this.home == null ? this.position() : this.home);
			int ground = this.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, base.getX(), base.getZ());
			this.home = new Vec3(base.getX() + 0.5 + this.random.nextGaussian(), ground + 1.2 + this.random.nextDouble(), base.getZ() + 0.5 + this.random.nextGaussian());
		}
		return this.home;
	}

	/** Freigelassen: bleibt ein paar Blöcke vor dem Spieler, Richtung Schatz. Wartet, wenn er zurückbleibt. */
	private @Nullable Vec3 guideGoal(ServerLevel level) {
		Player player = this.guidePlayer == null ? null : level.getPlayerByUUID(this.guidePlayer);
		if (player == null || --this.guideTicks <= 0) {
			this.vanish(level);
			return null;
		}
		Vec3 target = Vec3.atCenterOf(this.guideTarget);
		Vec3 flat = target.subtract(player.position()).multiply(1.0, 0.0, 1.0);
		if (flat.length() < 6.0) {
			level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 40, 0.4, 0.4, 0.4, 0.08);
			this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 1.4F);
			this.discard();
			return null;
		}
		if (player.distanceTo(this) > 14.0F) {
			return this.position(); // wartet
		}
		Vec3 ahead = player.position().add(flat.normalize().scale(6.0));
		int ground = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, (int) ahead.x, (int) ahead.z);
		return new Vec3(ahead.x, Math.max(ground + 1.5, player.getEyeY()), ahead.z);
	}

	private void vanish(ServerLevel level) {
		level.sendParticles(ParticleTypes.GLOW, this.getX(), this.getY(), this.getZ(), 12, 0.2, 0.2, 0.2, 0.02);
		this.discard();
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(Items.GLASS_BOTTLE) && this.guideTarget == null && this.isAlive()) {
			this.playSound(SoundEvents.BOTTLE_FILL_DRAGONBREATH, 1.0F, 1.6F);
			player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.WISP_IN_A_BOTTLE)));
			this.discard();
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return this.guideTarget == null;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.AMETHYST_BLOCK_CHIME;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.ALLAY_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ALLAY_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 1.6F + this.random.nextFloat() * 0.3F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (this.guideTarget != null && this.guidePlayer != null) {
			output.store("GuideTarget", BlockPos.CODEC, this.guideTarget);
			output.store("GuidePlayer", net.minecraft.core.UUIDUtil.CODEC, this.guidePlayer);
			output.putInt("GuideTicks", this.guideTicks);
		}
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.guideTarget = input.read("GuideTarget", BlockPos.CODEC).orElse(null);
		this.guidePlayer = input.read("GuidePlayer", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
		this.guideTicks = input.getIntOr("GuideTicks", 0);
	}
}
