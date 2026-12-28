package de.derpvpclient.lostchapters.silkwood.queen;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/** Seidenfaden zwischen zwei Laternen: erst glitzert er nur, dann ist er gespannt. Geduckt passt man darunter durch, ein Schlag in der Nähe trennt ihn. */
public class SilkThread extends Entity {
	public static final int GLINT = 32, LIFE = 150;
	/** Über dem geduckten, unter dem stehenden Scheitel. */
	public static final double HEIGHT = 1.62;
	private static final EntityDataAccessor<Vector3fc> SPAN = SynchedEntityData.defineId(SilkThread.class, EntityDataSerializers.VECTOR3);
	private @Nullable NightQueen queen;

	public SilkThread(EntityType<? extends SilkThread> type, Level level) {
		super(type, level);
		this.noPhysics = true;
	}

	public static void span(ServerLevel level, NightQueen queen, Vec3 from, Vec3 to) {
		SilkThread t = new SilkThread(QueenEntities.SILK_THREAD, level);
		t.queen = queen;
		t.setPos(from);
		t.entityData.set(SPAN, to.subtract(from).toVector3f());
		level.addFreshEntity(t);
	}

	public Vec3 span() {
		return new Vec3(this.entityData.get(SPAN));
	}

	public boolean isTaut() {
		return this.tickCount >= GLINT;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		data.define(SPAN, new Vector3f());
	}

	@Override
	public void tick() {
		super.tick();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.tickCount > LIFE || this.queen == null || this.queen.isRemoved()) {
			this.discard();
			return;
		}
		Vec3 way = this.span();
		if (!this.isTaut()) {
			for (int i = 0; i < 3; i++) {
				Vec3 p = this.position().add(way.scale(this.random.nextDouble()));
				level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0);
			}
			return;
		}
		for (ServerPlayer p : level.getPlayers(NightQueen::valid)) {
			if (p.isSwinging() && this.distanceTo(p.getEyePosition().add(p.getLookAngle())) < 1.9) {
				this.snap(level, p.position());
				return;
			}
			if (p.getBoundingBox().inflate(0.05).clip(this.position(), this.position().add(way)).isEmpty()) continue;
			p.hurtServer(level, this.damageSources().indirectMagic(this, this.queen), 5);
			p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 3), this.queen);
			this.snap(level, p.position());
			return;
		}
	}

	/** Abstand eines Punktes zum Faden. */
	private double distanceTo(Vec3 at) {
		Vec3 way = this.span();
		double f = Math.clamp(at.subtract(this.position()).dot(way) / Math.max(0.01, way.lengthSqr()), 0, 1);
		return this.position().add(way.scale(f)).distanceTo(at);
	}

	private void snap(ServerLevel level, Vec3 at) {
		level.playSound(null, at.x, at.y + 1, at.z, QueenSounds.THREAD_SNAP, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 1.0F);
		Vec3 way = this.span();
		for (int i = 0; i <= 20; i++) level.sendParticles(ParticleTypes.ITEM_COBWEB, this.getX() + way.x * i / 20, this.getY(), this.getZ() + way.z * i / 20, 1, 0.05, 0.05, 0.05, 0);
		this.discard();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		return false;
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
	}
}
