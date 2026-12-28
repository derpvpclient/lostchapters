package de.derpvpclient.lostchapters.silkwood.entity;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Fadenspinner: lauert unter dem Blätterdach und lässt sich an einem glitzernden Faden auf Spieler herab. Reißt der Faden, stürzt er ab und liegt hilflos da. */
public class SilkSpinner extends Monster {
	/** Länge des Fadens über dem Körper, 0 = kein Faden. */
	private static final EntityDataAccessor<Float> THREAD = SynchedEntityData.defineId(SilkSpinner.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Byte> MODE = SynchedEntityData.defineId(SilkSpinner.class, EntityDataSerializers.BYTE);
	public static final byte GROUND = 0, CLIMB = 1, LURK = 2, WARN = 3, DROP = 4, FALL = 5, STUNNED = 6;
	private static final int REACH = 20;
	private double anchor;
	private int ticks, rest;
	/** Für die weiche Bewegung (nur Client): 1 = liegt auf dem Rücken. */
	public float flip, oFlip;

	public SilkSpinner(EntityType<? extends SilkSpinner> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 18.0).add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 20.0).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true) {
			@Override
			public boolean canUse() {
				return mode() == GROUND && super.canUse();
			}

			@Override
			public boolean canContinueToUse() {
				return mode() == GROUND && super.canContinueToUse();
			}
		});
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(THREAD, 0.0F);
		data.define(MODE, GROUND);
	}

	public float thread() {
		return this.entityData.get(THREAD);
	}

	public byte mode() {
		return this.entityData.get(MODE);
	}

	private boolean hanging() {
		byte m = this.mode();
		return m >= CLIMB && m <= DROP;
	}

	private void mode(byte mode) {
		this.entityData.set(MODE, mode);
		this.ticks = 0;
		this.setNoGravity(this.hanging());
		if (!this.hanging()) this.entityData.set(THREAD, 0.0F);
		else this.getNavigation().stop();
	}

	/** Unterkante des nächsten festen Blocks oder Laubs über einem Punkt, sonst NaN. */
	private double ceiling(double x, double y, double z) {
		BlockPos.MutableBlockPos at = BlockPos.containing(x, y, z).mutable();
		for (int i = 0; i < REACH; i++, at.move(0, 1, 0)) if (!this.level().getBlockState(at).getCollisionShape(this.level(), at).isEmpty()) return at.getY();
		return Double.NaN;
	}

	/** Hängt sich an die Decke über sich, falls dort eine ist. */
	public boolean climb() {
		double top = this.ceiling(this.getX(), this.getY() + this.getBbHeight(), this.getZ());
		if (Double.isNaN(top) || top - this.getY() < 4) return false;
		this.anchor = top;
		this.mode(CLIMB);
		return true;
	}

	/** Der Faden reißt: Der Spinner stürzt ab. */
	public void cut() {
		if (!this.hanging()) return;
		this.playSound(SilkMobSounds.SPINNER_CUT, 1.2F, 1.0F);
		this.mode(FALL);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level)) {
			this.oFlip = this.flip;
			this.flip = Math.clamp(this.flip + (this.mode() >= FALL ? 0.2F : -0.12F), 0.0F, 1.0F);
			return;
		}
		if (!this.isAlive() || this.isNoAi()) return;
		this.ticks++;
		LivingEntity target = this.getTarget();
		switch (this.mode()) {
			case GROUND -> {
				if (this.rest > 0) this.rest--;
				else if (this.ticks % 20 == 0 && this.onGround() && (target == null || target.distanceTo(this) > 2.5)) if (!this.climb()) this.rest = 60;
			}
			case CLIMB -> {
				double up = this.anchor - this.getBbHeight() - 0.8 - this.getY();
				this.setDeltaMovement(0, Math.clamp(up, -0.2, 0.2), 0);
				if (Math.abs(up) < 0.15 || this.ticks > 20 && this.verticalCollision) this.mode(LURK);
				else if (this.ticks > 200) this.leave();
			}
			case LURK -> this.lurk(target);
			case WARN -> {
				this.setDeltaMovement(Vec3.ZERO);
				if (this.ticks > 16) this.mode(DROP);
			}
			case DROP -> this.drop(level, target);
			case FALL -> {
				if (this.ticks < 3 || !this.onGround() && !this.isInWater()) break;
				this.mode(STUNNED);
				this.hurtServer(level, this.damageSources().fall(), 6.0F);
			}
			default -> {
				if (this.ticks > 70) {
					this.mode(GROUND);
					this.rest = 200;
				}
			}
		}
		if (!this.hanging()) return;
		this.entityData.set(THREAD, (float) Math.max(0.01, this.anchor - this.getY() - this.getBbHeight()));
		BlockPos hook = BlockPos.containing(this.getX(), this.anchor + 0.01, this.getZ());
		if (level.getBlockState(hook).getCollisionShape(level, hook).isEmpty() || this.threadHit(level)) this.cut();
	}

	/** Am Boden weiter, ohne Sturz. */
	private void leave() {
		this.mode(GROUND);
		this.rest = 200;
	}

	private void lurk(@Nullable LivingEntity target) {
		this.setDeltaMovement(Vec3.ZERO);
		if (target == null || !target.isAlive()) return;
		double dx = target.getX() - this.getX(), dz = target.getZ() - this.getZ(), d = Math.sqrt(dx * dx + dz * dz);
		if (d < 1.3 && target.getY() < this.getY() - 1) {
			if (this.ticks < 30) return;
			// Erst sirrt der Faden, dann kommt er herunter.
			this.playSound(SilkMobSounds.SPINNER_DROP, 1.4F, 1.0F);
			this.mode(WARN);
			return;
		}
		// Kriecht unter der Decke entlang, bis er über dem Spieler ist.
		double x = this.getX() + dx / d * 0.09, z = this.getZ() + dz / d * 0.09, top = this.ceiling(x, this.getY() + 0.2, z);
		if (!Double.isNaN(top) && Math.abs(top - this.anchor) < 2.5) {
			this.anchor = top;
			this.setDeltaMovement(dx / d * 0.09, Math.clamp(top - this.getBbHeight() - 0.8 - this.getY(), -0.12, 0.12), dz / d * 0.09);
			Flight.face(this, target.getX(), target.getZ(), 10);
		} else if (this.ticks > 160) this.leave();
	}

	private void drop(ServerLevel level, @Nullable LivingEntity target) {
		double low = target == null ? this.getY() : target.getY() + target.getBbHeight() * 0.35;
		Vec3 side = target == null ? Vec3.ZERO : target.position().subtract(this.position()).multiply(1, 0, 1);
		if (side.lengthSqr() > 0.0025) side = side.normalize().scale(0.03);
		this.setDeltaMovement(side.x, this.getY() > low ? -0.42 : 0, side.z);
		if (target != null) {
			Flight.face(this, target.getX(), target.getZ(), 15);
			if (this.getBoundingBox().inflate(0.25).intersects(target.getBoundingBox())) {
				this.doHurtTarget(level, target);
				this.mode(CLIMB);
				return;
			}
		}
		if (this.ticks > 50 || this.anchor - this.getY() > REACH) this.mode(CLIMB);
	}

	/** Trifft ein Geschoss oder der Schlag eines Spielers den Faden? */
	private boolean threadHit(ServerLevel level) {
		double low = this.getY() + this.getBbHeight(), x = this.getX(), z = this.getZ();
		if (this.anchor - low < 0.7) return false;
		AABB line = new AABB(x, low, z, x, this.anchor, z);
		for (Projectile p : level.getEntitiesOfClass(Projectile.class, line.inflate(3)))
			if (p.getDeltaMovement().lengthSqr() > 0.05 && crosses(new Vec3(p.xo, p.yo, p.zo), p.position().add(p.getDeltaMovement().scale(0.5)), x, z, low, this.anchor, 0.35)) return true;
		for (Player p : level.getEntitiesOfClass(Player.class, line.inflate(5)))
			if (p.isSwinging() && !p.isSpectator() && crosses(p.getEyePosition(), p.getEyePosition().add(p.getLookAngle().scale(p.entityInteractionRange() + 0.5)), x, z, low, this.anchor, 0.3)) return true;
		return false;
	}

	/** Kommt die Strecke von a nach b der senkrechten Linie nahe? */
	private static boolean crosses(Vec3 a, Vec3 b, double x, double z, double low, double high, double near) {
		double dx = b.x - a.x, dz = b.z - a.z, len = dx * dx + dz * dz;
		double t = len < 1.0E-6 ? 0 : Math.clamp(((x - a.x) * dx + (z - a.z) * dz) / len, 0.0, 1.0);
		double ox = a.x + dx * t - x, oz = a.z + dz * t - z, y = a.y + (b.y - a.y) * t;
		return ox * ox + oz * oz < near * near && y > low - 0.05 && y < high;
	}

	@Override
	public boolean isImmobile() {
		return super.isImmobile() || this.mode() >= FALL;
	}

	/** Den Sturz am gerissenen Faden rechnet aiStep selbst ab, sonst landet er sanft. */
	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	/** Am Faden wird er nicht weggeschleudert. */
	@Override
	public void knockback(double power, double x, double z, DamageSource source, float amount, boolean blocked) {
		if (!this.hanging()) super.knockback(power, x, z, source, amount, blocked);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SilkMobSounds.SPINNER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SilkMobSounds.SPINNER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SilkMobSounds.SPINNER_DEATH;
	}
}
