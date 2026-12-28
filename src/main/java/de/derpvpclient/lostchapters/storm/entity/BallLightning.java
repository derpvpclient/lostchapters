package de.derpvpclient.lostchapters.storm.entity;

import de.derpvpclient.lostchapters.storm.StormAdvancements;
import de.derpvpclient.lostchapters.storm.StormItems;
import de.derpvpclient.lostchapters.storm.StormSounds;
import de.derpvpclient.lostchapters.storm.StormTags;
import de.derpvpclient.lostchapters.storm.StormWeather;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Kugelblitz: treibt nur im Gewitter über die Matten und folgt Spielern, die Metall am Körper tragen. Berührt er sie,
 * entlädt er sich. An einem Blitzableiter entlädt er sich harmlos und lässt seinen Funkenkern zurück.
 */
public class BallLightning extends Monster {
	private static final int ROD_RANGE = 6;
	private @Nullable BlockPos rod;
	private Vec3 drift = Vec3.ZERO;

	public BallLightning(EntityType<? extends BallLightning> type, Level level) {
		super(type, level);
		this.setNoGravity(true);
		this.xpReward = 5;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void registerGoals() {
		// Es denkt nicht, es treibt: alles steht in customServerAiStep.
	}

	public static boolean checkSpawnRules(EntityType<BallLightning> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getDifficulty() != Difficulty.PEACEFUL && (EntitySpawnReason.isSpawner(reason) || StormWeather.isStormAt(level.getLevel(), pos) && level.canSeeSky(pos));
	}

	/** Trägt dieser Spieler Metall? */
	public static boolean wearsMetal(Player player) {
		for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
			if (player.getItemBySlot(slot).is(StormTags.METAL_ARMOR)) return true;
		return false;
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.tickCount % 40 == 0 && !StormWeather.isStormAt(level, this.blockPosition()) && !this.isPersistenceRequired() && !this.hasCustomName()) {
			// Ohne Gewitter verpufft es.
			this.fizzle(level);
			return;
		}
		if (this.tickCount % 10 == 0) this.rod = this.findRod(level);
		Vec3 goal;
		double speed = 0.12;
		if (this.rod != null) {
			goal = Vec3.atCenterOf(this.rod);
			speed = 0.25;
			if (this.position().distanceToSqr(goal) < 1.4) {
				this.dischargeAtRod(level, this.rod);
				return;
			}
		} else {
			Player prey = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 24.0, e -> e instanceof Player p && !p.isCreative() && !p.isSpectator() && wearsMetal(p));
			this.setTarget(prey);
			if (prey != null) {
				goal = prey.position().add(0, 0.7, 0);
				speed = 0.17;
			} else {
				if (this.tickCount % 60 == 0 || this.drift == Vec3.ZERO) {
					double a = this.random.nextDouble() * Math.PI * 2;
					this.drift = new Vec3(Math.cos(a) * 8, 0, Math.sin(a) * 8);
				}
				int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, this.getBlockX(), this.getBlockZ());
				goal = new Vec3(this.getX() + this.drift.x, ground + 1.6 + Math.sin(this.tickCount * 0.05) * 0.8, this.getZ() + this.drift.z);
				speed = 0.06;
			}
		}
		Vec3 way = goal.subtract(this.position());
		Vec3 want = way.lengthSqr() < 0.01 ? Vec3.ZERO : way.normalize().scale(speed);
		this.setDeltaMovement(this.getDeltaMovement().scale(0.85).add(want.scale(0.15 / 0.91)));
		for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(0.35), p -> !p.isCreative() && !p.isSpectator())) {
			float damage = wearsMetal(p) ? 7.0F : 4.0F;
			DamageSource shock = this.damageSources().mobAttack(this);
			if (p.hurtServer(level, shock, damage)) {
				p.knockback(0.8, this.getX() - p.getX(), this.getZ() - p.getZ(), shock, damage);
				p.needsSync = true;
			}
			this.fizzle(level);
			return;
		}
	}

	private @Nullable BlockPos findRod(ServerLevel level) {
		for (BlockPos p : BlockPos.withinManhattan(this.blockPosition(), ROD_RANGE))
			if (level.getBlockState(p).getBlock() instanceof LightningRodBlock) return p.immutable();
		return null;
	}

	/** Harmlos abgeleitet: der Blitzableiter gibt ein Signal, der Funkenkern bleibt übrig. */
	private void dischargeAtRod(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!(state.getBlock() instanceof LightningRodBlock block)) return;
		block.onLightningStrike(state, level, pos);
		this.spawnAtLocation(level, new ItemStack(StormItems.SPARK_CORE));
		for (ServerPlayer p : level.players()) if (p.distanceToSqr(this) < 32 * 32) StormAdvancements.award(p, "well_grounded");
		this.fizzle(level);
	}

	private void fizzle(ServerLevel level) {
		level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY(0.5), this.getZ(), 40, 0.2, 0.2, 0.2, 0.4);
		level.playSound(null, this.blockPosition(), StormSounds.BALL_POP, this.getSoundSource(), 1.2F, 0.9F + this.random.nextFloat() * 0.2F);
		this.discard();
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide() && this.random.nextInt(2) == 0)
			this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getRandomX(1.0), this.getRandomY(), this.getRandomZ(1.0), 0, 0, 0);
	}

	@Override
	public void travel(Vec3 input) {
		this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
	}

	@Override
	public void thunderHit(ServerLevel level, LightningBolt bolt) {
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		return false;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return StormSounds.BALL_HUM;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 50;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return StormSounds.CRACKLE;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return StormSounds.BALL_POP;
	}
}
