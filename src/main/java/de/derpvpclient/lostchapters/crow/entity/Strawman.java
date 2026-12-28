package de.derpvpclient.lostchapters.crow.entity;

import de.derpvpclient.lostchapters.crow.CrowAdvancements;
import de.derpvpclient.lostchapters.crow.CrowSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Strohmann: eine Vogelscheuche, die lebt. Tagsüber steht er still zwischen den anderen. Nachts schleicht er sich an,
 * aber nur, solange niemand hinsieht. Krähen setzen sich nie auf ihn, daran erkennt man ihn vorher.
 */
public class Strawman extends Monster {
	private static final EntityDataAccessor<Boolean> AWAKE = SynchedEntityData.defineId(Strawman.class, EntityDataSerializers.BOOLEAN);
	/** So lange bewegt er sich nach einem Treffer, auch wenn man ihn ansieht. */
	private static final int ANGRY = 40;
	private boolean frozen = true;
	private int angry;
	/** Nur Client: Arme heben und Augen glühen. */
	public float awake, oAwake;

	public Strawman(EntityType<? extends Strawman> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24.0).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.ATTACK_DAMAGE, 4.0)
			.add(Attributes.FOLLOW_RANGE, 24.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.STEP_HEIGHT, 1.0);
	}

	public static boolean checkSpawn(EntityType<Strawman> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return checkMonsterSpawnRules(type, level, reason, pos, random) && (EntitySpawnReason.isSpawner(reason) || level.canSeeSky(pos));
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true, 40));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (target, level) -> level.isDarkOutside()));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(AWAKE, false);
	}

	/** Wach heißt: er hat jemanden im Blick. Dann glühen seine Augen. */
	public boolean isAwake() {
		return this.entityData.get(AWAKE);
	}

	/** Schleicht gerade. Darauf achten Windspiele und Krähen. */
	public boolean sneaks() {
		return this.isAlive() && this.isAwake() && !this.frozen;
	}

	private boolean watched(ServerLevel level) {
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator() || player.distanceToSqr(this) > 64 * 64) continue;
			if (this.isLookingAtMe(player, 0.45, false, true, this.getEyeY(), this.getY() + 0.4, this.getY(0.55))) return true;
		}
		return false;
	}

	@Override
	public void aiStep() {
		if (this.level() instanceof ServerLevel level) {
			if (this.angry > 0) this.angry--;
			boolean stop = this.angry == 0 && (level.isBrightOutside() || this.watched(level));
			if (stop && !this.frozen) {
				this.getNavigation().stop();
				this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
				if (this.isAwake()) this.playSound(CrowSounds.STRAWMAN_FREEZE, 0.7F, this.getVoicePitch());
			}
			this.frozen = stop;
			if (this.angry == 0 && level.isBrightOutside() && this.getTarget() != null) this.setTarget(null);
			// Eingefroren ruhen die Ziele. Wer ihn zuerst ansieht, soll trotzdem sehen, dass seine Augen glühen.
			if (stop && level.isDarkOutside() && this.tickCount % 10 == 0) this.setTarget(this.findNear(level));
			boolean awake = this.getTarget() != null;
			if (awake != this.isAwake()) {
				this.entityData.set(AWAKE, awake);
				if (awake) this.playSound(CrowSounds.STRAWMAN_WAKE, 1.0F, this.getVoicePitch());
			}
		} else {
			this.oAwake = this.awake;
			this.awake = Math.clamp(this.awake + (this.isAwake() ? 0.1F : -0.1F), 0.0F, 1.0F);
		}
		super.aiStep();
	}

	private @Nullable Player findNear(ServerLevel level) {
		TargetingConditions near = TargetingConditions.forCombat().range(this.getAttributeValue(Attributes.FOLLOW_RANGE));
		return level.getNearestPlayer(near, this);
	}

	/** Eingefroren: kein Schritt, keine Kopfbewegung. */
	@Override
	protected boolean isImmobile() {
		return super.isImmobile() || this.frozen && !this.level().isClientSide();
	}

	/** Steht er, dreht sich auch der Körper nicht nach. */
	@Override
	protected void tickHeadTurn(float yBodyRotT) {
		if (this.isAwake()) super.tickHeadTurn(yBodyRotT);
		else this.yBodyRot = this.yHeadRot = this.getYRot();
	}

	@Override
	public boolean isPushable() {
		return !this.frozen && super.isPushable();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean hurt = super.hurtServer(level, source, source.is(DamageTypeTags.IS_FIRE) ? damage * 2 : damage);
		if (hurt && source.getEntity() != null) this.angry = ANGRY;
		return hurt;
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit) this.playSound(CrowSounds.STRAWMAN_ATTACK, 1.0F, this.getVoicePitch());
		return hit;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (source.getEntity() instanceof ServerPlayer player) CrowAdvancements.award(player, "strawman");
	}

	/** Schweigt, bis er sich bewegt. */
	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(CrowSounds.STRAWMAN_RUSTLE, 0.6F, 0.9F + this.random.nextFloat() * 0.2F);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CrowSounds.STRAWMAN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CrowSounds.STRAWMAN_DEATH;
	}
}
