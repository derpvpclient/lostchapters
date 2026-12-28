package de.derpvpclient.lostchapters.deadsea.entity;

import de.derpvpclient.lostchapters.deadsea.DeadSeaAdvancements;
import de.derpvpclient.lostchapters.deadsea.DeadSeaSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Gepökelter Piglin: ein Arbeiter, den das Salz haltbar gemacht hat. Er steht starr, bis jemand ohne Gold auf fünf Blöcke herankommt.
 * Kein echter Piglin mehr: er tauscht nicht und wird in der Oberwelt nicht zum Zombie.
 */
public class PickledPiglin extends Monster {
	private static final EntityDataAccessor<Boolean> AWAKE = SynchedEntityData.defineId(PickledPiglin.class, EntityDataSerializers.BOOLEAN);
	private int calm;
	/** Für die Bewegung (nur Client): 0 = starr, 1 = aufgetaut. */
	public float thaw, oThaw;

	public PickledPiglin(EntityType<? extends PickledPiglin> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.ARMOR, 2.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.6));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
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
		if (!this.isAwake() && this.level() instanceof ServerLevel level) {
			this.entityData.set(AWAKE, true);
			this.playSound(DeadSeaSounds.PIGLIN_WAKE, 1.0F, this.getVoicePitch());
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks.SALT_BLOCK.defaultBlockState()),
				this.getX(), this.getY(0.6), this.getZ(), 30, 0.3, 0.6, 0.3, 0.05);
			if (target instanceof ServerPlayer player) DeadSeaAdvancements.award(player, "well_cured");
		}
		this.calm = 0;
		if (target != null) this.setTarget(target);
	}

	private static boolean provokes(Player p) {
		return !p.isCreative() && !p.isSpectator() && p.isAlive() && !PiglinAi.isWearingSafeArmor(p);
	}

	/** Läuft in aiStep, denn starre Wesen führen customServerAiStep nicht aus. */
	private void watch(ServerLevel level) {
		if (this.tickCount % 5 == 0 && this.getTarget() == null && level.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) {
			Player near = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), this.isAwake() ? 14 : 5, e -> e instanceof Player p && provokes(p) && this.hasLineOfSight(p));
			if (near != null) this.wake(near);
		}
		if (!this.isAwake()) return;
		if (this.getTarget() != null) this.calm = 0;
		else if (++this.calm > 400) {
			this.entityData.set(AWAKE, false);
			this.getNavigation().stop();
		}
	}

	@Override
	public boolean isImmobile() {
		return super.isImmobile() || !this.isAwake();
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level() instanceof ServerLevel level && this.isAlive() && !this.isNoAi()) this.watch(level);
		if (this.level().isClientSide()) {
			this.oThaw = this.thaw;
			this.thaw = Math.clamp(this.thaw + (this.isAwake() ? 0.1F : -0.05F), 0.0F, 1.0F);
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		boolean hurt = super.hurtServer(level, source, amount);
		if (hurt && this.isAlive()) this.wake(source.getEntity() instanceof LivingEntity e && !(e instanceof Player p && p.isCreative()) ? e : null);
		return hurt;
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isAwake() ? DeadSeaSounds.PIGLIN_AMBIENT : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return DeadSeaSounds.PIGLIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return DeadSeaSounds.PIGLIN_DEATH;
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
