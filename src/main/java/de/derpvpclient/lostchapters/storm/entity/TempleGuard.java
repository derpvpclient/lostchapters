package de.derpvpclient.lostchapters.storm.entity;

import de.derpvpclient.lostchapters.storm.StormSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Tempelwache: eine Steinfigur mit Kupferhelm und Keule. Sie steht völlig still und bewegt sich nur bei Donner,
 * je Donnerschlag einen Schritt oder einen Hieb. Ohne Gewitter ist sie nur eine Statue.
 */
public class TempleGuard extends Monster {
	private static final int STEP = 12;
	/** Restliche Ticks der laufenden Bewegung, für Client und Server. */
	private static final EntityDataAccessor<Integer> MOVING = SynchedEntityData.defineId(TempleGuard.class, EntityDataSerializers.INT);
	private boolean striking;
	private Vec3 stepDir = Vec3.ZERO;
	private int moving;
	/** Animation auf dem Client: 0 bis STEP, danach still. */
	public int animTicks = STEP;
	public boolean animStrike;

	public TempleGuard(EntityType<? extends TempleGuard> type, Level level) {
		super(type, level);
		this.xpReward = 10;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.ARMOR, 8.0).add(Attributes.ATTACK_DAMAGE, 9.0)
			.add(Attributes.ATTACK_KNOCKBACK, 1.2).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 20.0).add(Attributes.STEP_HEIGHT, 1.1);
	}

	@Override
	protected void registerGoals() {
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(MOVING, 0);
	}

	/** Donner (Blitz oder Trommel) in der Nähe: alle Wachen in Hörweite machen einen Zug. */
	public static void onThunder(ServerLevel level, Vec3 at) {
		for (TempleGuard g : level.getEntitiesOfClass(TempleGuard.class, AABB.ofSize(at, 96, 96, 96))) g.act(level);
	}

	private void act(ServerLevel level) {
		LivingEntity target = this.getTarget();
		if (this.moving > 0 || this.isNoAi() || target == null || !target.isAlive()) return;
		Vec3 way = target.position().subtract(this.position());
		this.striking = way.length() < 3.2;
		this.stepDir = new Vec3(way.x, 0, way.z).normalize();
		this.moving = STEP;
		float yaw = (float) Math.toDegrees(Math.atan2(-way.x, way.z));
		this.setYRot(yaw);
		this.setYBodyRot(yaw);
		this.setYHeadRot(yaw);
		level.broadcastEntityEvent(this, (byte) (this.striking ? 71 : 70));
		this.playSound(StormSounds.GUARD_STEP, 1.2F, this.striking ? 0.8F : 1.0F);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.moving > 0) {
			this.moving--;
			if (this.striking) {
				if (this.moving == STEP - 7) {
					for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(2.4, 0.5, 2.4), e -> e == this.getTarget() || e instanceof Player)) {
						Vec3 rel = e.position().subtract(this.position());
						if (new Vec3(rel.x, 0, rel.z).normalize().dot(this.stepDir) > 0.4) super.doHurtTarget(level, e);
					}
					Vec3 at = this.position().add(this.stepDir.scale(1.8));
					level.sendParticles(ParticleTypes.CRIT, at.x, at.y + 0.3, at.z, 12, 0.4, 0.2, 0.4, 0.1);
					this.playSound(SoundEvents.MACE_SMASH_GROUND, 0.8F, 0.8F);
				}
			} else this.setDeltaMovement(this.stepDir.x * 0.28, this.getDeltaMovement().y, this.stepDir.z * 0.28);
		} else this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity target) {
		return false;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 70 || id == 71) {
			this.animTicks = 0;
			this.animStrike = id == 71;
		} else super.handleEntityEvent(id);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide() && this.animTicks < STEP) this.animTicks++;
	}

	@Override
	public void thunderHit(ServerLevel level, LightningBolt bolt) {
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return StormSounds.GUARD_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return StormSounds.GUARD_DEATH;
	}
}
