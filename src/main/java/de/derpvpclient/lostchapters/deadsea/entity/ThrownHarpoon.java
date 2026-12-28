package de.derpvpclient.lostchapters.deadsea.entity;

import de.derpvpclient.lostchapters.deadsea.BoneHarpoonItem;
import de.derpvpclient.lostchapters.deadsea.DeadSeaEntities;
import de.derpvpclient.lostchapters.deadsea.DeadSeaSounds;
import de.derpvpclient.lostchapters.storm.entity.ThrownWedge;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Die Harpune an ihrer Kette. Der Gegenstand bleibt beim Werfer (siehe BoneHarpoonItem), dieses Wesen wird nie gespeichert. */
public class ThrownHarpoon extends Entity {
	private static final int FLY = 0, PULL_FOE = 1, PULL_SELF = 2, RETURN = 3;
	private static final double REACH = 26, SPEED = 1.7;
	/** Bis zu dieser Größe (Breite mal Höhe) wird das Ziel gezogen, darüber der Werfer. */
	private static final float SMALL = 2.2F;
	private static final EntityDataAccessor<Integer> THROWER = SynchedEntityData.defineId(ThrownHarpoon.class, EntityDataSerializers.INT);
	private @Nullable Player thrower;
	private @Nullable LivingEntity foe;
	private int state = FLY, time;

	public ThrownHarpoon(EntityType<? extends ThrownHarpoon> type, Level level) {
		super(type, level);
		this.noPhysics = true;
	}

	public static ThrownHarpoon launch(ServerLevel level, Player thrower) {
		ThrownHarpoon h = new ThrownHarpoon(DeadSeaEntities.THROWN_HARPOON, level);
		h.thrower = thrower;
		h.entityData.set(THROWER, thrower.getId());
		Vec3 dir = thrower.getLookAngle(), eye = thrower.getEyePosition().add(dir.scale(0.5)).subtract(0, 0.2, 0);
		h.snapTo(eye.x, eye.y, eye.z, thrower.getYRot(), thrower.getXRot());
		h.setDeltaMovement(dir.scale(SPEED));
		level.addFreshEntity(h);
		return h;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		data.define(THROWER, -1);
	}

	public @Nullable Entity thrower() {
		return this.level().getEntity(this.entityData.get(THROWER));
	}

	/** Loslassen: die Kette holt die Harpune ein. */
	public void reel() {
		if (this.state == RETURN) return;
		this.state = RETURN;
		this.foe = null;
		if (this.thrower != null) this.level().playSound(null, this.thrower.blockPosition(), DeadSeaSounds.HARPOON_REEL, this.getSoundSource(), 0.8F, 1.1F);
	}

	private boolean held() {
		return this.uuid.equals(this.thrower.getMainHandItem().get(BoneHarpoonItem.THROWN)) || this.uuid.equals(this.thrower.getOffhandItem().get(BoneHarpoonItem.THROWN));
	}

	@Override
	public void tick() {
		super.tick();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.thrower == null || !this.thrower.isAlive() || this.thrower.isRemoved() || this.thrower.level() != level) {
			this.discard();
			return;
		}
		this.time++;
		Vec3 hand = this.thrower.position().add(0, this.thrower.getBbHeight() * 0.6, 0);
		if (this.state != RETURN && (!this.held() || this.position().distanceTo(hand) > REACH + 6)) this.reel();
		switch (this.state) {
			case FLY -> this.fly(level, hand);
			case PULL_FOE -> this.pullFoe(hand);
			case PULL_SELF -> this.pullSelf(hand);
			default -> {
				Vec3 way = hand.subtract(this.position());
				if (way.length() < 2.2) this.discard();
				else this.setPos(this.position().add(way.normalize().scale(2.1)));
			}
		}
		this.needsSync = true;
	}

	private void fly(ServerLevel level, Vec3 hand) {
		Vec3 from = this.position(), to = from.add(this.getDeltaMovement());
		HitResult wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		to = wall.getLocation();
		LivingEntity near = null;
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(0.4), e -> ThrownWedge.canHit(this.thrower, e)))
			if (near == null || e.distanceToSqr(from) < near.distanceToSqr(from)) near = e;
		if (near != null) {
			this.foe = near;
			this.setPos(near.position().add(0, near.getBbHeight() * 0.5, 0));
			near.hurtServer(level, new DamageSource(this.damageSources().playerAttack(this.thrower).typeHolder(), this, this.thrower), 7.0F);
			boolean small = near.getBbWidth() * near.getBbHeight() <= SMALL && near.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) < 0.8;
			this.hook(level, small ? PULL_FOE : PULL_SELF);
			return;
		}
		this.setPos(to);
		if (wall.getType() != HitResult.Type.MISS) this.hook(level, PULL_SELF);
		else if (to.distanceTo(hand) > REACH) this.reel();
		else this.setDeltaMovement(this.getDeltaMovement().subtract(0, 0.012, 0));
	}

	private void hook(ServerLevel level, int state) {
		this.state = state;
		this.time = 0;
		this.setDeltaMovement(Vec3.ZERO);
		level.playSound(null, this.blockPosition(), DeadSeaSounds.HARPOON_HIT, this.getSoundSource(), 1.0F, 1.0F);
		level.playSound(null, this.thrower.blockPosition(), DeadSeaSounds.HARPOON_REEL, this.getSoundSource(), 0.8F, 0.9F);
	}

	private void pullFoe(Vec3 hand) {
		if (this.foe == null || !this.foe.isAlive() || this.time > 40) {
			this.reel();
			return;
		}
		Vec3 way = hand.subtract(this.foe.position().add(0, this.foe.getBbHeight() * 0.5, 0));
		if (way.length() < 2.4) {
			this.foe.setDeltaMovement(Vec3.ZERO);
			this.reel();
			return;
		}
		pull(this.foe, way, 0.95);
		this.setPos(this.foe.position().add(0, this.foe.getBbHeight() * 0.5, 0));
	}

	private void pullSelf(Vec3 hand) {
		if (this.foe != null) {
			if (!this.foe.isAlive()) {
				this.reel();
				return;
			}
			this.setPos(this.foe.position().add(0, this.foe.getBbHeight() * 0.5, 0));
		}
		Vec3 way = this.position().subtract(hand);
		double near = this.foe == null ? 1.6 : 1.8 + this.foe.getBbWidth() / 2;
		if (way.length() < near || this.time > 45 || this.thrower.isShiftKeyDown()) {
			// Oben angekommen gibt es einen kleinen Schwung, damit man auf die Kante kommt.
			if (this.foe == null && way.length() < 2.5) pull(this.thrower, new Vec3(way.x, 1.6, way.z), 0.5);
			this.reel();
			return;
		}
		pull(this.thrower, way, 1.05);
	}

	private static void pull(LivingEntity e, Vec3 way, double speed) {
		e.setDeltaMovement(way.normalize().scale(speed).add(0, 0.06, 0));
		e.fallDistance = 0;
		e.needsSync = true;
		if (e instanceof net.minecraft.server.level.ServerPlayer player) player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(player));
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
