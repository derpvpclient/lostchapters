package de.derpvpclient.lostchapters.caravan.entity;

import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import java.util.EnumSet;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Sandskorpion: lauert unter dem Sand, nur die rote Schwanzspitze schaut heraus. Vor dem Stich hebt er den Schwanz und klappert
 * mit den Scheren; der Stich trifft nur nach vorn, wer zur Seite geht, ist sicher.
 */
public class SandScorpion extends Monster {
	public static final int IDLE = 0, WARN = 1, STRIKE = 2, REST = 3;
	private static final int WARN_TICKS = 22, STRIKE_TICKS = 6, REST_TICKS = 26;
	private static final double REACH = 3.1;
	private static final EntityDataAccessor<Boolean> BURIED = SynchedEntityData.defineId(SandScorpion.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> STING = SynchedEntityData.defineId(SandScorpion.class, EntityDataSerializers.INT);
	private int calm;
	/** Nur Client. */
	public float buried, oBuried, warn, oWarn, strike, oStrike;

	public SandScorpion(EntityType<? extends SandScorpion> type, Level level) {
		super(type, level);
		this.xpReward = 7;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.ARMOR, 6.0)
			.add(Attributes.FOLLOW_RANGE, 18.0).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new LurkGoal());
		this.goalSelector.addGoal(2, new StingGoal());
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (e, level) -> !this.isBuried() || this.distanceToSqr(e) < 4.5 * 4.5));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(BURIED, false).define(STING, IDLE);
	}

	public boolean isBuried() {
		return this.entityData.get(BURIED);
	}

	public int sting() {
		return this.entityData.get(STING);
	}

	private void bury(boolean buried) {
		if (buried == this.isBuried()) return;
		this.entityData.set(BURIED, buried);
		if (this.level() instanceof ServerLevel level) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockStateOn()), this.getX(), this.getY() + 0.2, this.getZ(), 30, 0.6, 0.1, 0.6, 0.08);
			this.playSound(net.minecraft.sounds.SoundEvents.BRUSH_SAND_COMPLETED, 1.0F, 0.8F);
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			this.oBuried = this.buried;
			this.oWarn = this.warn;
			this.oStrike = this.strike;
			this.buried = Math.clamp(this.buried + (this.isBuried() ? 0.08F : -0.2F), 0.0F, 1.0F);
			this.warn = Math.clamp(this.warn + (this.sting() == WARN ? 0.12F : -0.2F), 0.0F, 1.0F);
			this.strike = Math.clamp(this.strike + (this.sting() == STRIKE ? 0.5F : -0.12F), 0.0F, 1.0F);
			return;
		}
		if (this.getTarget() != null || this.hurtTime > 0) {
			this.calm = 0;
			this.bury(false);
		} else if (++this.calm > 120 && this.onGround() && this.getBlockStateOn().is(BlockTags.SAND)) {
			this.getNavigation().stop();
			this.bury(true);
		}
	}

	@Override
	public boolean isPushable() {
		return !this.isBuried() && super.isPushable();
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.isBuried() ? null : CaravanSounds.SCORPION_CLACK;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CaravanSounds.SCORPION_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CaravanSounds.SCORPION_HURT;
	}

	private class LurkGoal extends Goal {
		LurkGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return SandScorpion.this.isBuried();
		}
	}

	/** Heranlaufen, Schwanz heben, zustechen, kurz erschöpft sein. */
	private class StingGoal extends Goal {
		private int ticks;
		private float aim;

		StingGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity t = SandScorpion.this.getTarget();
			return t != null && t.isAlive();
		}

		@Override
		public boolean canContinueToUse() {
			return SandScorpion.this.sting() != IDLE || this.canUse();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		private void phase(int phase) {
			SandScorpion.this.entityData.set(STING, phase);
			this.ticks = 0;
		}

		@Override
		public void stop() {
			this.phase(IDLE);
			SandScorpion.this.getNavigation().stop();
		}

		@Override
		public void tick() {
			SandScorpion s = SandScorpion.this;
			LivingEntity t = s.getTarget();
			this.ticks++;
			if (s.sting() != IDLE) {
				// Ab der Ankündigung steht die Richtung fest.
				s.getNavigation().stop();
				s.setYRot(this.aim);
				s.yBodyRot = s.yHeadRot = this.aim;
			}
			switch (s.sting()) {
				case WARN -> {
					if (this.ticks % 7 == 1) s.playSound(CaravanSounds.SCORPION_CLACK, 1.0F, 1.2F);
					if (this.ticks >= WARN_TICKS) {
						this.phase(STRIKE);
						this.hit();
					}
				}
				case STRIKE -> {
					if (this.ticks >= STRIKE_TICKS) this.phase(REST);
				}
				case REST -> {
					if (this.ticks >= REST_TICKS) this.phase(IDLE);
				}
				default -> {
					if (t == null) return;
					s.getLookControl().setLookAt(t, 20, 20);
					if (s.distanceToSqr(t) < REACH * REACH * 0.8 && s.getSensing().hasLineOfSight(t)) {
						this.aim = (float) Math.toDegrees(Math.atan2(-(t.getX() - s.getX()), t.getZ() - s.getZ()));
						this.phase(WARN);
					} else if (this.ticks % 10 == 1) s.getNavigation().moveTo(t, 1.15);
				}
			}
		}

		private void hit() {
			SandScorpion s = SandScorpion.this;
			if (!(s.level() instanceof ServerLevel level)) return;
			s.playSound(CaravanSounds.SCORPION_STING, 1.0F, 1.0F);
			Vec3 front = Vec3.directionFromRotation(0, this.aim);
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, s.getBoundingBox().inflate(REACH, 1, REACH), e -> e != s && !(e instanceof SandScorpion))) {
				Vec3 to = e.position().subtract(s.position()).multiply(1, 0, 1);
				double d = to.length();
				if (d > REACH + e.getBbWidth() / 2 || d > 0.6 && to.normalize().dot(front) < Mth.cos(35 * Mth.DEG_TO_RAD)) continue;
				if (s.doHurtTarget(level, e)) e.addEffect(new MobEffectInstance(MobEffects.POISON, 100), s);
			}
		}
	}
}
