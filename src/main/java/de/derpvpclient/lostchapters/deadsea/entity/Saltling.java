package de.derpvpclient.lostchapters.deadsea.entity;

import de.derpvpclient.lostchapters.deadsea.DeadSeaSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Salzling: sieht aus wie ein Kristall. Wer neben ihm Blöcke abbaut, weckt ihn. Lauge löst ihn auf. */
public class Saltling extends Monster {
	private static final EntityDataAccessor<Boolean> AWAKE = SynchedEntityData.defineId(Saltling.class, EntityDataSerializers.BOOLEAN);
	private int calm;
	/** Für die weiche Bewegung (nur Client): 1 = ganz aufgestanden. */
	public float rise, oRise;

	public Saltling(EntityType<? extends Saltling> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.ARMOR, 4.0).add(Attributes.STEP_HEIGHT, 1.0);
	}

	/** Weckt alle Salzlinge ringsum. Wird aufgerufen, wenn ein Spieler einen Block abbaut. */
	public static void disturb(ServerLevel level, BlockPos pos, Player player) {
		if (player.isCreative() || player.isSpectator()) return;
		for (Saltling s : level.getEntitiesOfClass(Saltling.class, new net.minecraft.world.phys.AABB(pos).inflate(6, 4, 6))) s.wake(player);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(AWAKE, false);
	}

	public boolean isAwake() {
		return this.entityData.get(AWAKE);
	}

	private void wake(@Nullable LivingEntity target) {
		if (!this.isAwake()) {
			this.playSound(DeadSeaSounds.SALTLING_WAKE, 1.0F, this.getVoicePitch());
			this.entityData.set(AWAKE, true);
		}
		this.calm = 0;
		if (target != null) this.setTarget(target);
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (!this.isAwake()) return;
		// Nach zehn Sekunden Ruhe wird er wieder zum Kristall.
		if (this.getTarget() != null) this.calm = 0;
		else if (++this.calm > 200) {
			this.entityData.set(AWAKE, false);
			this.getNavigation().stop();
		}
	}

	@Override
	public boolean isImmobile() {
		return super.isImmobile() || !this.isAwake();
	}

	@Override
	public boolean isPushable() {
		return this.isAwake() && super.isPushable();
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			this.oRise = this.rise;
			this.rise = Math.clamp(this.rise + (this.isAwake() ? 0.12F : -0.06F), 0.0F, 1.0F);
			if (this.isInWater()) for (int i = 0; i < 2; i++) this.level().addParticle(ParticleTypes.BUBBLE_POP, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0, 0.05, 0);
		}
	}

	@Override
	public boolean isSensitiveToWater() {
		return true;
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt && this.isAlive()) this.wake(source.getEntity() instanceof LivingEntity e && !(e instanceof Player p && p.isCreative()) ? e : null);
		return hurt;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isAwake() ? DeadSeaSounds.SALTLING_AMBIENT : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return DeadSeaSounds.SALTLING_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return DeadSeaSounds.SALTLING_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Awake", this.isAwake());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(AWAKE, input.getBooleanOr("Awake", false));
	}
}
