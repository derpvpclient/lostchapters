package de.derpvpclient.lostchapters.silkwood.entity;

import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Leere Hülle: eine Käferrüstung ohne jemanden darin. Der Schild hält von vorn alles ab, nur zum Lanzenstoß nimmt sie ihn beiseite. */
public class EmptyHusk extends Monster {
	private static final EntityDataAccessor<Byte> STANCE = SynchedEntityData.defineId(EmptyHusk.class, EntityDataSerializers.BYTE);
	public static final byte CLOSED = 0, OPEN = 1, STAB = 2;
	/** Ausholen, danach steht der Schild noch kurz offen. */
	public static final int WINDUP = 24, RECOVER = 16;
	private static final double REACH = 3.6;
	private float turned;
	/** Für die weiche Bewegung (nur Client): Schild offen, Lanze vorgestoßen. */
	public float open, oOpen, thrust, oThrust;

	public EmptyHusk(EntityType<? extends EmptyHusk> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26.0).add(Attributes.ARMOR, 4.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.ATTACK_DAMAGE, 8.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.FOLLOW_RANGE, 20.0).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(2, new LanceGoal());
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(STANCE, CLOSED);
	}

	public boolean isOpen() {
		return this.entityData.get(STANCE) != CLOSED;
	}

	private boolean before(Vec3 from) {
		Vec3 way = new Vec3(from.x - this.getX(), 0, from.z - this.getZ());
		return way.lengthSqr() > 0.0001 && way.normalize().dot(Vec3.directionFromRotation(0, this.yBodyRot)) > 0.15;
	}

	/** Hält der Schild diesen Schaden ab? */
	private boolean shields(DamageSource source) {
		return !this.isOpen() && !this.isNoAi() && !source.is(DamageTypeTags.BYPASSES_SHIELD) && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && source.getSourcePosition() != null && this.before(source.getSourcePosition());
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (!this.shields(source)) return super.hurtServer(level, source, amount);
		this.playSound(SilkMobSounds.HUSK_BLOCK, 1.0F, this.getVoicePitch());
		Vec3 at = this.position().add(Vec3.directionFromRotation(0, this.yBodyRot).scale(0.7));
		level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 1.2, at.z, 6, 0.2, 0.3, 0.2, 0.1);
		if (source.getEntity() instanceof LivingEntity e) {
			if (this.getTarget() == null && this.canAttack(e)) this.setTarget(e);
			if (source.isDirect()) {
				Vec3 back = e.position().subtract(this.position()).multiply(1, 0, 1).normalize().scale(0.35);
				e.push(back.x, 0.1, back.z);
				e.syncVelocity = true;
			}
		}
		return false;
	}

	@Override
	public ProjectileDeflection deflection(Projectile projectile) {
		return !this.isOpen() && !this.isNoAi() && this.before(projectile.position()) ? ProjectileDeflection.REVERSE : super.deflection(projectile);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			this.oOpen = this.open;
			this.oThrust = this.thrust;
			this.open = Math.clamp(this.open + (this.isOpen() ? 0.16F : -0.12F), 0.0F, 1.0F);
			this.thrust = Math.clamp(this.thrust + (this.entityData.get(STANCE) == STAB ? 0.5F : -0.1F), 0.0F, 1.0F);
			return;
		}
		// Schwerfällig: Sie dreht sich langsam, also lohnt es sich, um sie herumzulaufen.
		if (this.tickCount > 1 && !this.isNoAi()) {
			this.setYRot(Mth.approachDegrees(this.turned, this.getYRot(), this.isOpen() ? 1.5F : this.getTarget() != null && this.distanceTo(this.getTarget()) < 4 ? 7.0F : 25.0F));
			this.yBodyRot = this.getYRot();
		}
		this.turned = this.getYRot();
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SilkMobSounds.HUSK_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SilkMobSounds.HUSK_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SilkMobSounds.HUSK_DEATH;
	}

	/** Heranmarschieren, Schild beiseite und Lanze zurück, zustoßen, wieder schließen. */
	private class LanceGoal extends Goal {
		private int ticks, wait;

		LanceGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity t = EmptyHusk.this.getTarget();
			return t != null && t.isAlive();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.ticks = 0;
			this.wait = 10;
		}

		@Override
		public void stop() {
			EmptyHusk.this.entityData.set(STANCE, CLOSED);
			EmptyHusk.this.getNavigation().stop();
		}

		@Override
		public void tick() {
			EmptyHusk h = EmptyHusk.this;
			LivingEntity t = h.getTarget();
			if (t == null || !(h.level() instanceof ServerLevel level)) return;
			h.getLookControl().setLookAt(t, 30, 30);
			if (this.ticks > 0) {
				h.getNavigation().stop();
				this.ticks++;
				if (this.ticks == WINDUP) this.stab(level);
				else if (this.ticks > WINDUP + RECOVER) {
					h.entityData.set(STANCE, CLOSED);
					this.ticks = 0;
					this.wait = 30;
				}
				return;
			}
			if (this.wait > 0) this.wait--;
			double d = h.distanceTo(t);
			if (d > 2.6) {
				if (h.getNavigation().isDone() || h.tickCount % 20 == 0) h.getNavigation().moveTo(t, 1.0);
			} else {
				h.getNavigation().stop();
				Flight.face(h, t.getX(), t.getZ(), 7);
			}
			if (this.wait > 0 || d > REACH || !h.before(t.position()) || !h.hasLineOfSight(t)) return;
			this.ticks = 1;
			h.entityData.set(STANCE, OPEN);
			h.playSound(SilkMobSounds.HUSK_OPEN, 1.0F, h.getVoicePitch());
		}

		/** Der Stoß trifft nur, was in einer schmalen Bahn vor ihr steht. */
		private void stab(ServerLevel level) {
			EmptyHusk h = EmptyHusk.this;
			h.entityData.set(STANCE, STAB);
			h.playSound(SilkMobSounds.HUSK_STAB, 1.0F, h.getVoicePitch());
			Vec3 way = Vec3.directionFromRotation(0, h.yBodyRot);
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, h.getBoundingBox().expandTowards(way.scale(REACH)).inflate(0.4), e -> e != h && (e instanceof Player || e == h.getTarget()))) {
				Vec3 to = e.position().subtract(h.position()).multiply(1, 0, 1);
				double along = to.dot(way), aside = to.subtract(way.scale(along)).length();
				if (along > 0 && along < REACH + 0.4 && aside < 0.75) h.doHurtTarget(level, e);
			}
		}
	}

}
