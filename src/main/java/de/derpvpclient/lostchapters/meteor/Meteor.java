package de.derpvpclient.lostchapters.meteor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Sternschnuppe: zieht hoch oben vorbei und verglüht, oder stürzt als Meteorit auf eine vorher ausgesuchte Stelle. */
public class Meteor extends Entity {
	private static final EntityDataAccessor<Boolean> FALLING = SynchedEntityData.defineId(Meteor.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(Meteor.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> PURPLE = SynchedEntityData.defineId(Meteor.class, EntityDataSerializers.BOOLEAN);
	/** Ab hier (Ticks vor dem Einschlag) hört man ihn am Boden pfeifen. */
	private static final int WARNING = 40;

	private @Nullable BlockPos target;

	public Meteor(EntityType<? extends Meteor> type, Level level) {
		super(type, level);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	/** Verglüht nach life Ticks am Himmel. */
	static void shootingStar(ServerLevel level, Vec3 from, Vec3 velocity, int life, boolean purple) {
		launch(level, from, velocity, life, null, purple);
	}

	/** Kommt nach life Ticks auf dem Block target an. */
	static void falling(ServerLevel level, BlockPos target, Vec3 velocity, int life, boolean purple) {
		launch(level, Vec3.atBottomCenterOf(target).subtract(velocity.scale(life)), velocity, life, target, purple);
	}

	private static void launch(ServerLevel level, Vec3 from, Vec3 velocity, int life, @Nullable BlockPos target, boolean purple) {
		Meteor m = new Meteor(Meteors.METEOR, level);
		m.target = target;
		m.entityData.set(FALLING, target != null);
		m.entityData.set(LIFE, life);
		m.entityData.set(PURPLE, purple);
		m.snapTo(from.x, from.y, from.z, 0.0F, 0.0F);
		m.setDeltaMovement(velocity);
		level.addFreshEntity(m);
	}

	public boolean isFalling() {
		return this.entityData.get(FALLING);
	}

	public boolean isPurple() {
		return this.entityData.get(PURPLE);
	}

	/** Länge des Schweifs, 0 bis 1: wächst beim Aufleuchten, schrumpft beim Verglühen. */
	public float glow(float partial) {
		float t = this.tickCount + partial;
		float in = Math.min(1.0F, t / 6.0F);
		return this.isFalling() ? in : Math.clamp((this.entityData.get(LIFE) - t) / 8.0F, 0.0F, in);
	}

	@Override
	public void tick() {
		super.tick();
		Vec3 next = this.position().add(this.getDeltaMovement());
		if (!(this.level() instanceof ServerLevel level)) {
			this.setPos(next);
			if (this.isFalling()) for (int i = 0; i < 3; i++) {
				Vec3 p = this.position().subtract(this.getDeltaMovement().scale(this.random.nextDouble()));
				this.level().addAlwaysVisibleParticle(i == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : this.isPurple() ? ParticleTypes.WITCH : ParticleTypes.FLAME, true, p.x, p.y, p.z, 0, 0.01, 0);
			}
			return;
		}
		int left = this.entityData.get(LIFE) - this.tickCount;
		if (this.target != null && left == WARNING) level.playSound(null, this.target, Meteors.FALL, SoundSource.AMBIENT, 4.0F, 1.0F);
		if (left <= 0) {
			if (this.target != null) this.impact(level, this.target);
			this.discard();
		} else if (!level.isPositionEntityTicking(BlockPos.containing(next))) this.discard(); // sonst bliebe er am Himmel stehen
		else this.setPos(next);
	}

	private void impact(ServerLevel level, BlockPos pos) {
		double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
		level.playSound(null, pos, Meteors.IMPACT, SoundSource.AMBIENT, 4.0F, 1.0F);
		level.sendParticles(ParticleTypes.EXPLOSION, true, true, x, y, z, 6, 1.2, 0.5, 1.2, 0.0);
		level.sendParticles(this.isPurple() ? ParticleTypes.WITCH : ParticleTypes.LAVA, x, y, z, 30, 0.8, 0.4, 0.8, 0.0);
		level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, true, x, y, z, 25, 1.2, 0.4, 1.2, 0.03);
		// Trifft nur, wer wirklich danebensteht. Der Krater entsteht nur in freier Natur, siehe placeMeteorite.
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(3.0))) {
			if (e.isSpectator() || !e.hurtServer(level, this.damageSources().fallingBlock(this), 6.0F)) continue;
			Vec3 away = e.position().subtract(x, e.getY(), z).normalize().scale(0.8);
			e.push(away.x, 0.4, away.z);
			e.needsSync = true;
		}
		MeteorShowers.placeMeteorite(level, pos, this.isPurple());
	}

	@Override
	public boolean shouldRenderAtSqrDistance(double distance) {
		return distance < 400.0 * 400.0;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		data.define(FALLING, false).define(LIFE, 40).define(PURPLE, false);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		return false;
	}

	// Wird nie gespeichert (noSave), darum gibt es hier nichts zu lesen oder zu schreiben.
	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}
}
