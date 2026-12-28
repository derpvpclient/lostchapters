package de.derpvpclient.lostchapters.roots.entity;

import de.derpvpclient.lostchapters.roots.RootAdvancements;
import de.derpvpclient.lostchapters.roots.RootSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Wurzelspinne: hängt reglos an der Decke und sieht aus wie ein Wurzelknoten. Geht jemand darunter vorbei, knarrt es, und ein Schatten
 * folgt ihm am Boden. Bleibt der Schatten stehen, fällt sie. Wer dann ausweicht, sieht sie im Boden feststecken.
 */
public class RootSpider extends Monster {
	private static final EntityDataAccessor<Byte> MODE = SynchedEntityData.defineId(RootSpider.class, EntityDataSerializers.BYTE);
	/** Höhe der Decke, an der sie hängt, und des Bodens darunter. */
	private static final EntityDataAccessor<Float> CEILING = SynchedEntityData.defineId(RootSpider.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Float> FLOOR = SynchedEntityData.defineId(RootSpider.class, EntityDataSerializers.FLOAT);
	public static final byte GROUND = 0, LURK = 1, WARN = 2, DROP = 3, STUCK = 4, CLIMB = 5;
	private static final int REACH = 18, FOLLOW = 26, LOCKED = 10, STUCK_TIME = 60;
	private int ticks, rest;
	/** Nur Client, je 0 bis 1: Schatten voll da, steckt fest, Beine eingeklappt. */
	public float shade, oShade, stuck, oStuck, fold, oFold;

	public RootSpider(EntityType<? extends RootSpider> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 22.0).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 18.0).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(MODE, GROUND);
		data.define(CEILING, 0.0F);
		data.define(FLOOR, 0.0F);
	}

	public byte mode() {
		return this.entityData.get(MODE);
	}

	public float ceiling() {
		return this.entityData.get(CEILING);
	}

	public float floor() {
		return this.entityData.get(FLOOR);
	}

	/** Am Faden oder an der Decke. */
	public boolean hangs() {
		byte m = this.mode();
		return m == LURK || m == WARN || m == DROP || m == CLIMB;
	}

	private void mode(byte mode) {
		this.entityData.set(MODE, mode);
		this.ticks = 0;
		this.setNoGravity(this.hangs());
		if (mode != GROUND) this.getNavigation().stop();
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		if (this.mode() == LURK || this.mode() == WARN) output.putFloat("ceiling", this.ceiling());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		float top = input.getFloatOr("ceiling", Float.NaN);
		if (Float.isNaN(top)) this.mode(GROUND);
		else this.hangUp(top);
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
		if (reason != EntitySpawnReason.SPAWN_ITEM_USE) {
			double top = this.above(level, this.getX(), this.getY() + this.getBbHeight(), this.getZ());
			if (!Double.isNaN(top) && top - this.getY() > 3.5) this.hangUp(top);
		}
		return super.finalizeSpawn(level, difficulty, reason, group);
	}

	/** Sofort an die Decke. */
	public void hangUp(double top) {
		this.entityData.set(CEILING, (float) top);
		this.setPos(this.getX(), top - this.getBbHeight(), this.getZ());
		this.mode(LURK);
	}

	private double above(net.minecraft.world.level.BlockGetter level, double x, double y, double z) {
		BlockPos.MutableBlockPos at = BlockPos.containing(x, y, z).mutable();
		for (int i = 0; i < REACH; i++, at.move(0, 1, 0)) {
			BlockState s = level.getBlockState(at);
			if (!s.getFluidState().isEmpty()) return Double.NaN;
			if (!s.getCollisionShape(level, at).isEmpty()) return s.isFaceSturdy(level, at, net.minecraft.core.Direction.DOWN) ? at.getY() : Double.NaN;
		}
		return Double.NaN;
	}

	private double below(double x, double y, double z) {
		BlockPos.MutableBlockPos at = BlockPos.containing(x, y, z).mutable();
		for (int i = 0; i < REACH + 4; i++, at.move(0, -1, 0)) {
			var shape = this.level().getBlockState(at).getCollisionShape(this.level(), at);
			if (!shape.isEmpty()) return at.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
		}
		return Double.NaN;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) {
			this.oShade = this.shade;
			this.shade = this.mode() == WARN || this.mode() == DROP ? Math.min(1, this.shade + 1.0F / FOLLOW) : 0;
			this.oStuck = this.stuck;
			this.stuck = Math.clamp(this.stuck + (this.mode() == STUCK ? 0.25F : -0.1F), 0.0F, 1.0F);
			this.oFold = this.fold;
			float rest = this.mode() == LURK ? 1 : this.mode() == WARN ? 0.75F : this.mode() == CLIMB ? 0.5F : 0;
			this.fold = this.tickCount < 3 ? rest : Math.clamp(rest, this.fold - 0.15F, this.fold + 0.08F);
			return;
		}
		if (!this.isAlive() || this.isNoAi()) return;
		this.ticks++;
		if (this.hangs()) {
			this.resetFallDistance();
			BlockPos hook = BlockPos.containing(this.getX(), this.ceiling() + 0.01, this.getZ());
			// Decke weg: sie fällt einfach herunter.
			if (level.getBlockState(hook).getCollisionShape(level, hook).isEmpty()) {
				this.mode(GROUND);
				this.rest = 100;
				return;
			}
		}
		switch (this.mode()) {
			case GROUND -> {
				if (this.rest > 0) this.rest--;
				else if (this.ticks % 20 == 0 && this.onGround()) this.climb();
			}
			case LURK -> this.lurk(level);
			case WARN -> this.follow(level);
			case DROP -> this.drop(level);
			case STUCK -> {
				this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
				if (this.ticks > STUCK_TIME) {
					this.mode(GROUND);
					this.rest = 160;
				}
			}
			default -> {
				double up = this.ceiling() - this.getBbHeight() - this.getY();
				this.setDeltaMovement(0, Math.min(up, 0.2), 0);
				if (up < 0.1) this.hangUp(this.ceiling());
				else if (this.ticks > 160 || this.ticks > 5 && this.verticalCollision) {
					this.mode(GROUND);
					this.rest = 200;
				}
			}
		}
	}

	private void climb() {
		double top = this.above(this.level(), this.getX(), this.getY() + this.getBbHeight(), this.getZ());
		if (Double.isNaN(top) || top - this.getY() < 3.5 || this.getTarget() != null && this.getTarget().distanceToSqr(this) < 9) {
			this.rest = 40;
			return;
		}
		this.entityData.set(CEILING, (float) top);
		this.mode(CLIMB);
	}

	private @Nullable Player prey(ServerLevel level, double range) {
		Player best = null;
		for (Player p : level.getEntitiesOfClass(Player.class, new AABB(this.getX() - range, this.getY() - REACH, this.getZ() - range, this.getX() + range, this.getY() - 1, this.getZ() + range), p -> p.isAlive() && !p.isSpectator() && !p.isCreative()))
			if (this.hasLineOfSight(p) && (best == null || p.distanceToSqr(this) < best.distanceToSqr(this))) best = p;
		return best;
	}

	private void lurk(ServerLevel level) {
		this.setDeltaMovement(Vec3.ZERO);
		// Versetzt, etwa durch einen Befehl: Sitz an der Decke neu suchen.
		if (Math.abs(this.ceiling() - this.getBbHeight() - this.getY()) > 0.05) {
			double top = this.above(level, this.getX(), this.getY() + this.getBbHeight(), this.getZ());
			if (Double.isNaN(top)) this.mode(GROUND);
			else this.hangUp(top);
			return;
		}
		if (this.ticks < 20 || this.ticks % 4 != 0 || this.prey(level, 2.5) == null) return;
		this.measure();
		this.mode(WARN);
		this.playSound(RootSounds.SPIDER_WARN, 1.4F, 1.0F);
		this.crumbs(level);
	}

	private boolean measure() {
		double floor = this.below(this.getX(), this.getY() - 0.1, this.getZ());
		if (!Double.isNaN(floor)) this.entityData.set(FLOOR, (float) floor);
		return !Double.isNaN(floor);
	}

	/** Erde rieselt von der Decke. */
	private void crumbs(ServerLevel level) {
		BlockPos hook = BlockPos.containing(this.getX(), this.ceiling() + 0.01, this.getZ());
		level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, level.getBlockState(hook)), this.getX(), this.ceiling() - 0.1, this.getZ(), 6, 0.4, 0, 0.4, 0);
	}

	/** Der Schatten läuft mit, etwas langsamer als ein gehender Spieler. Am Ende bleibt er stehen: Zeit zum Ausweichen. */
	private void follow(ServerLevel level) {
		this.setDeltaMovement(Vec3.ZERO);
		if (this.ticks % 6 == 0) this.crumbs(level);
		if (this.ticks < FOLLOW) {
			Player prey = this.prey(level, 7);
			if (prey == null) {
				if (this.ticks > 10) this.mode(LURK);
				return;
			}
			Vec3 way = prey.position().subtract(this.position()).multiply(1, 0, 1);
			if (way.length() < 0.1) return;
			Vec3 step = way.normalize().scale(Math.min(0.17, way.length()));
			double x = this.getX() + step.x, z = this.getZ() + step.z, top = this.above(level, x, this.getY() + 0.1, z);
			// Nur an ebener Decke entlang.
			if (Double.isNaN(top) || Math.abs(top - this.ceiling()) > 1.01) return;
			AABB there = this.getBoundingBox().move(step.x, top - this.ceiling(), step.z).deflate(0.05);
			if (!level.noCollision(this, there)) return;
			this.entityData.set(CEILING, (float) top);
			this.setPos(x, top - this.getBbHeight(), z);
			this.measure();
		} else if (this.ticks >= FOLLOW + LOCKED) {
			this.mode(DROP);
			this.playSound(RootSounds.SPIDER_DROP, 1.3F, 1.0F);
		}
	}

	private void drop(ServerLevel level) {
		this.setDeltaMovement(0, -0.85, 0);
		for (Player p : level.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(0.15, 0.3, 0.15).expandTowards(0, -0.85, 0), p -> p.isAlive() && !p.isSpectator() && !p.isCreative())) {
			if (p.hurtServer(level, this.damageSources().mobAttack(this), 6.0F)) p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
			this.mode(GROUND);
			this.rest = 200;
			this.setTarget(p);
			return;
		}
		if (this.onGround() || this.isInWater() || this.ticks > 40) {
			this.mode(STUCK);
			this.playSound(RootSounds.SPIDER_STUCK, 1.2F, 1.0F);
			BlockState ground = this.getBlockStateOn();
			if (!ground.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.1, this.getZ(), 30, 0.5, 0.1, 0.5, 0.15);
		}
	}

	@Override
	protected boolean isImmobile() {
		return super.isImmobile() || this.mode() != GROUND && !this.level().isClientSide();
	}

	/** Feststeckend zeigt sie den weichen Bauch: jeder Treffer zählt doppelt. An der Decke getroffen, fällt sie herunter. */
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean caught = this.mode() == STUCK;
		boolean hurt = super.hurtServer(level, source, caught ? damage * 2 : damage);
		if (!hurt) return false;
		if (this.isDeadOrDying()) {
			if (caught && source.getEntity() instanceof ServerPlayer p) RootAdvancements.award(p, "spider_stuck");
		} else if (this.mode() == LURK || this.mode() == WARN || this.mode() == CLIMB) {
			this.mode(GROUND);
			this.rest = 160;
		}
		return true;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		this.setNoGravity(false);
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	public void knockback(double power, double x, double z, DamageSource source, float amount, boolean blocked) {
		if (this.mode() == GROUND) super.knockback(power, x, z, source, amount, blocked);
	}

	@Override
	public boolean isPushable() {
		return this.mode() == GROUND && super.isPushable();
	}

	/** An der Decke schweigt sie. */
	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.hangs() ? null : RootSounds.SPIDER_AMBIENT;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.SPIDER_STEP, 0.15F, 0.8F);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return RootSounds.SPIDER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return RootSounds.SPIDER_DEATH;
	}
}
