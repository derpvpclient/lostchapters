package de.derpvpclient.lostchapters.shroom.entity;

import de.derpvpclient.lostchapters.shroom.ShroomMobs;
import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Rollbovist: zittert kurz auf der Stelle und rollt dann schnurgerade los. Wer zur Seite geht, dem passiert nichts.
 * Prallt er gegen eine Wand oder einen Schild, liegt er eine Weile benommen da.
 */
public class Puffroller extends ShroomMonster {
	public static final int WINDUP = 1;
	public static final int ROLLING = 2;
	public static final int DIZZY = 3;
	private static final double ROLL_SPEED = 0.6;

	public Puffroller(EntityType<? extends Puffroller> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 18.0).add(Attributes.MOVEMENT_SPEED, 0.2)
			.add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.ATTACK_KNOCKBACK, 1.2).add(Attributes.FOLLOW_RANGE, 20.0).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new RollGoal());
		// Herantappen, ohne zu beißen: Schaden macht nur das Rollen.
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false) {
			@Override
			protected void checkAndPerformAttack(LivingEntity target) {
			}
		});
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected boolean posed(int phase) {
		return phase == WINDUP;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide() && this.phase() == ROLLING)
			this.level().addParticle(ParticleTypes.MYCELIUM, this.getRandomX(0.6), this.getY() + 0.1, this.getRandomZ(0.6), 0, 0.05, 0);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return ShroomMobs.PUFFROLLER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ShroomMobs.PUFFROLLER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ShroomMobs.PUFFROLLER_DEATH;
	}

	private class RollGoal extends Goal {
		private Vec3 direction = Vec3.ZERO;
		private int time;
		private int dizzyTime;
		private int readyAt;

		RollGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = Puffroller.this.getTarget();
			return target != null && Puffroller.this.tickCount >= this.readyAt && Puffroller.this.onGround() && !Puffroller.this.isInWater()
				&& Puffroller.this.distanceToSqr(target) < 100.0 && Math.abs(target.getY() - Puffroller.this.getY()) < 2.5 && Puffroller.this.hasLineOfSight(target);
		}

		@Override
		public boolean canContinueToUse() {
			return Puffroller.this.phase() != 0;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			Puffroller.this.getNavigation().stop();
			this.enter(WINDUP);
			Puffroller.this.playSound(ShroomMobs.PUFFROLLER_WINDUP, 1.0F, 1.0F);
		}

		@Override
		public void stop() {
			this.enter(0);
			this.readyAt = Puffroller.this.tickCount + 30;
		}

		private void enter(int phase) {
			Puffroller.this.setPhase(phase);
			this.time = 0;
		}

		private void dizzy(int ticks) {
			this.dizzyTime = ticks;
			this.enter(DIZZY);
		}

		@Override
		public void tick() {
			Puffroller self = Puffroller.this;
			this.time++;
			switch (self.phase()) {
				case WINDUP -> {
					LivingEntity target = self.getTarget();
					if (target == null) {
						this.enter(0);
						return;
					}
					// Die Richtung steht schon kurz vor dem Losrollen fest, danach kann man ausweichen.
					if (this.time <= 18) {
						self.getLookControl().setLookAt(target, 30.0F, 30.0F);
						this.direction = new Vec3(target.getX() - self.getX(), 0, target.getZ() - self.getZ()).normalize();
					}
					if (this.time >= 26) {
						this.enter(ROLLING);
						self.playSound(ShroomMobs.PUFFROLLER_ROLL, 1.0F, 1.0F);
					}
				}
				case ROLLING -> this.roll(self);
				default -> {
					if (this.time >= this.dizzyTime) this.enter(0);
				}
			}
		}

		private void roll(Puffroller self) {
			if (this.time > 1 && self.horizontalCollision) {
				this.crash(self);
				return;
			}
			self.setYRot((float) Math.toDegrees(Math.atan2(-this.direction.x, this.direction.z)));
			self.yBodyRot = self.getYRot();
			self.setDeltaMovement(this.direction.x * ROLL_SPEED, self.getDeltaMovement().y, this.direction.z * ROLL_SPEED);
			ServerLevel level = (ServerLevel) self.level();
			for (LivingEntity hit : level.getEntitiesOfClass(LivingEntity.class, self.getBoundingBox().inflate(0.2),
				e -> (e == self.getTarget() || e instanceof Player) && self.canAttack(e))) {
				if (self.doHurtTarget(level, hit)) this.dizzy(20);
				else this.crash(self);
				return;
			}
			if (this.time > 30) this.dizzy(20);
		}

		private void crash(Puffroller self) {
			self.setDeltaMovement(this.direction.scale(-0.25).add(0, 0.25, 0));
			self.playSound(ShroomMobs.PUFFROLLER_CRASH, 1.0F, 1.0F);
			((ServerLevel) self.level()).sendParticles(ParticleTypes.POOF, self.getX(), self.getY() + 0.5, self.getZ(), 12, 0.4, 0.3, 0.4, 0.02);
			this.dizzy(70);
		}
	}
}
