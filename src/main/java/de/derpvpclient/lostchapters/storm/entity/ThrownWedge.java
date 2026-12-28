package de.derpvpclient.lostchapters.storm.entity;

import de.derpvpclient.lostchapters.storm.StormEntities;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Der geworfene Donnerkeil. Er fliegt durch Gegner hindurch, bis er in einem Block steckt. Der Gegenstand selbst bleibt beim Werfer
 * (siehe ThunderWedgeItem), darum kann er nicht verloren gehen: dieses Wesen ist nur sein Bild und wird nie gespeichert.
 */
public class ThrownWedge extends Entity {
	public static final float SPEED = 1.9F;
	private static final int FLIGHT = 40;
	private @Nullable Player thrower;
	private final Set<Integer> hit = new HashSet<>();
	private boolean stuck, prop;
	private int life;

	public ThrownWedge(EntityType<? extends ThrownWedge> type, Level level) {
		super(type, level);
		this.noPhysics = true;
	}

	public static ThrownWedge launch(ServerLevel level, Player thrower) {
		ThrownWedge w = new ThrownWedge(StormEntities.THROWN_WEDGE, level);
		w.thrower = thrower;
		Vec3 dir = thrower.getLookAngle();
		Vec3 eye = thrower.getEyePosition().add(dir.scale(0.4)).subtract(0, 0.15, 0);
		w.snapTo(eye.x, eye.y, eye.z, thrower.getYRot(), thrower.getXRot());
		w.setDeltaMovement(dir.scale(SPEED));
		level.addFreshEntity(w);
		return w;
	}

	/** Der Keil des Donnergottes: steckt kurz im Boden und verschwindet dann. */
	static void prop(ServerLevel level, Vec3 at, Vec3 dir) {
		ThrownWedge w = new ThrownWedge(StormEntities.THROWN_WEDGE, level);
		w.prop = w.stuck = true;
		w.snapTo(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-dir.x, dir.z)), 40.0F);
		level.addFreshEntity(w);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
	}

	@Override
	public void tick() {
		super.tick();
		if (!(this.level() instanceof ServerLevel level)) {
			if (this.random.nextInt(3) == 0) this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0, 0, 0);
			if (this.getDeltaMovement().lengthSqr() > 0.01) this.setPos(this.position().add(this.getDeltaMovement()));
			return;
		}
		this.life++;
		if (this.prop ? this.life > 24 : this.thrower == null || !this.thrower.isAlive() || this.thrower.isRemoved() || this.thrower.level() != level) {
			this.discard();
			return;
		}
		if (this.stuck) return;
		Vec3 from = this.position(), to = from.add(this.getDeltaMovement());
		HitResult wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		to = wall.getLocation();
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(0.5), e -> canHit(this.thrower, e) && !this.hit.contains(e.getId()))) {
			this.hit.add(e.getId());
			e.hurtServer(level, new DamageSource(this.damageSources().playerAttack(this.thrower).typeHolder(), this, this.thrower), 8.0F);
			level.playSound(null, e.blockPosition(), SoundEvents.TRIDENT_HIT, this.getSoundSource(), 1.0F, 1.0F);
		}
		this.setPos(to);
		if (wall.getType() != HitResult.Type.MISS || this.life > FLIGHT) {
			this.stuck = true;
			this.setDeltaMovement(Vec3.ZERO);
			if (wall.getType() != HitResult.Type.MISS) level.playSound(null, this.blockPosition(), SoundEvents.TRIDENT_HIT_GROUND, this.getSoundSource(), 1.0F, 0.8F);
		} else this.setDeltaMovement(this.getDeltaMovement().subtract(0, 0.02, 0));
		this.needsSync = true;
	}

	/** Wen der Donnerkeil trifft: keine eigenen Tiere, keine anderen Spieler ohne PvP. */
	public static boolean canHit(@Nullable Player thrower, LivingEntity e) {
		if (e == thrower || !e.isAlive() || e.isSpectator() || thrower != null && e.isAlliedTo(thrower)) return false;
		if (e instanceof Player p) return thrower != null && !p.isCreative() && thrower.canHarmPlayer(p);
		return !(e instanceof net.minecraft.world.entity.TamableAnimal pet && pet.isTame());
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
