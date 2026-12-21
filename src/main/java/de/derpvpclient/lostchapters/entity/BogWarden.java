package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Der Moorwächter: der Boss von Kapitel 1. Ein riesiger Moorschrat, den der Altar im Moorkloster weckt.
 * <ul>
 * <li>Moorgriff: Wurzeln reißen ein Ziel aus bis zu 16 Blöcken zu ihm heran und halten es fest.</li>
 * <li>Stampfen: Wer zu nah steht, wird hochgeschleudert.</li>
 * <li>Bei zwei Dritteln und einem Drittel Leben steigen Moorleichen aus dem Boden.</li>
 * <li>Unter der Hälfte wird er wütend und schneller.</li>
 * </ul>
 */
public class BogWarden extends Monster {
	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),
		BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
	private int gripCooldown = 100;
	private int stompCooldown = 160;
	private int mossCooldown = 60;
	private int sporeCooldown = 200;
	/** Wie viele Wellen Moorleichen schon gerufen wurden (0 bis 2). */
	private int waves;
	private boolean enraged;

	public BogWarden(EntityType<? extends BogWarden> type, Level level) {
		super(type, level);
		this.xpReward = 150;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 240.0)
			.add(Attributes.ARMOR, 8.0)
			.add(Attributes.ATTACK_DAMAGE, 12.0)
			.add(Attributes.ATTACK_KNOCKBACK, 1.5)
			.add(Attributes.MOVEMENT_SPEED, 0.24)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.FOLLOW_RANGE, 40.0)
			.add(Attributes.STEP_HEIGHT, 1.5);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, BogBody.class));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		LivingEntity target = this.getTarget();
		if (target != null && target.isAlive()) {
			if (--this.gripCooldown <= 0 && this.distanceTo(target) > 4.0F && this.distanceTo(target) < 16.0F && this.hasLineOfSight(target)) {
				this.gripCooldown = this.enraged ? 90 : 140;
				this.grip(level, target);
			}
			if (--this.mossCooldown <= 0 && this.distanceTo(target) > 3.0F && this.distanceTo(target) < 24.0F && this.hasLineOfSight(target)) {
				this.mossCooldown = this.enraged ? 30 : 55;
				this.throwMoss(level, target);
			}
			if (--this.sporeCooldown <= 0 && this.distanceTo(target) < 10.0F) {
				this.sporeCooldown = this.enraged ? 160 : 260;
				this.sporeCloud(level);
			}
			if (--this.stompCooldown <= 0 && this.distanceTo(target) < 5.0F) {
				this.stompCooldown = this.enraged ? 120 : 180;
				this.stomp(level);
			}
		}
		float health = this.getHealth() / this.getMaxHealth();
		if (this.waves == 0 && health < 0.67F || this.waves == 1 && health < 0.34F) {
			this.waves++;
			this.raiseDead(level, 2 + this.waves);
		}
		if (!this.enraged && health < 0.5F) {
			this.enraged = true;
			this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.32);
			this.playSound(SoundEvents.WARDEN_ROAR, 3.0F, 0.7F);
			this.bossEvent.setColor(BossEvent.BossBarColor.RED);
		}
	}

	/** Moorgriff: zieht das Ziel heran und hält es fest. */
	private void grip(ServerLevel level, LivingEntity target) {
		Vec3 pull = this.position().subtract(target.position()).normalize().scale(1.6).add(0.0, 0.45, 0.0);
		target.setDeltaMovement(pull);
		target.needsSync = true;
		target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 2), this);
		BlockParticleOption peat = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState());
		for (int i = 0; i <= 10; i++) {
			Vec3 p = target.position().lerp(this.position(), i / 10.0);
			level.sendParticles(peat, p.x, p.y + 0.5, p.z, 6, 0.15, 0.15, 0.15, 0.0);
		}
		this.playSound(SoundEvents.CREAKING_ATTACK, 2.0F, 0.5F);
	}

	/** Moos werfen: ein Brocken, wütend drei im Fächer. */
	private void throwMoss(ServerLevel level, LivingEntity target) {
		int count = this.enraged ? 3 : 1;
		for (int i = 0; i < count; i++) {
			MossClump clump = new MossClump(level, this);
			clump.setPos(this.getX(), this.getEyeY() - 0.4, this.getZ());
			double dx = target.getX() - this.getX(), dz = target.getZ() - this.getZ();
			double dy = target.getY(0.5) - clump.getY();
			double spread = (i - (count - 1) / 2.0) * 0.25;
			clump.shoot(dx - dz * spread, dy + Math.sqrt(dx * dx + dz * dz) * 0.18, dz + dx * spread, 1.3F, 2.0F);
			level.addFreshEntity(clump);
		}
		this.playSound(SoundEvents.SLIME_SQUISH, 2.0F, 0.5F);
	}

	/** Sporenwolke: eine giftige Moorgas-Wolke um den Wächter, die sich langsam ausbreitet. */
	private void sporeCloud(ServerLevel level) {
		net.minecraft.world.entity.AreaEffectCloud cloud = new net.minecraft.world.entity.AreaEffectCloud(level, this.getX(), this.getY(), this.getZ());
		cloud.setOwner(this);
		cloud.setRadius(2.5F);
		cloud.setRadiusPerTick(0.03F);
		cloud.setDuration(120);
		cloud.setWaitTime(10);
		cloud.setCustomParticle(ParticleTypes.SPORE_BLOSSOM_AIR);
		cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
		cloud.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0));
		level.addFreshEntity(cloud);
		this.playSound(SoundEvents.PUFFER_FISH_BLOW_OUT, 2.0F, 0.5F);
	}

	/** Stampfen: schleudert alles in der Nähe hoch. */
	private void stomp(ServerLevel level) {
		this.playSound(SoundEvents.WARDEN_EMERGE, 2.0F, 1.2F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 80, 2.5, 0.1, 2.5, 0.2);
		for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(5.0), e -> e != this && !(e instanceof BogBody))) {
			near.hurtServer(level, this.damageSources().mobAttack(this), 8.0F);
			Vec3 away = near.position().subtract(this.position()).normalize().scale(0.8);
			near.setDeltaMovement(away.x, 0.9, away.z);
			near.needsSync = true;
		}
	}

	/** Lässt Moorleichen um den Wächter herum aus dem Boden steigen. */
	private void raiseDead(ServerLevel level, int count) {
		this.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 3.0F, 0.6F);
		for (int i = 0; i < count; i++) {
			double angle = (Math.PI * 2 * i) / count;
			BlockPos pos = BlockPos.containing(this.getX() + Math.cos(angle) * 4, this.getY(), this.getZ() + Math.sin(angle) * 4);
			BogBody body = ModEntities.BOG_BODY.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (body == null) continue;
			body.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, this.random.nextFloat() * 360.0F, 0.0F);
			body.setTarget(this.getTarget());
			body.setPersistenceRequired();
			level.addFreshEntity(body);
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), body.getX(), body.getY() + 0.3, body.getZ(), 30, 0.4, 0.3, 0.4, 0.1);
		}
	}

	@Override
	public void makeStuckInBlock(BlockState state, Vec3 speedMultiplier) {
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}

	@Override
	public void setCustomName(@Nullable Component name) {
		super.setCustomName(name);
		this.bossEvent.setName(this.getDisplayName());
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.CREAKING_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.CREAKING_SWAY;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.CREAKING_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.4F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Waves", this.waves);
		output.putBoolean("Enraged", this.enraged);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.waves = input.getIntOr("Waves", 0);
		this.enraged = input.getBooleanOr("Enraged", false);
		if (this.hasCustomName()) this.bossEvent.setName(this.getDisplayName());
	}
}
