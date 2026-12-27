package de.derpvpclient.lostchapters.storm.entity;

import de.derpvpclient.lostchapters.storm.StormEntities;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/** Sichtbare Blitze: ein gezackter Bodenring, der nach außen läuft, und eine Blitzlinie zwischen zwei Punkten. Verändert nie Blöcke, wird nicht gespeichert. */
public class StormEffect extends Entity {
	public enum Kind { RING, LINE }

	public static final float RING_SPEED = 0.55F;
	private static final int LINE_LIFE = 12;
	private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(StormEffect.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(StormEffect.class, EntityDataSerializers.FLOAT);
	private static final EntityDataAccessor<Vector3fc> END = SynchedEntityData.defineId(StormEffect.class, EntityDataSerializers.VECTOR3);

	private final Set<Integer> hit = new HashSet<>();
	private @Nullable LivingEntity owner;
	private float damage;

	public StormEffect(EntityType<? extends StormEffect> type, Level level) {
		super(type, level);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	/** Ring am Boden bis zum Radius size. Wer springt, dem passiert nichts. damage 0 ist nur zum Ansehen. */
	public static void ring(ServerLevel level, Vec3 at, float size, float damage, @Nullable LivingEntity owner) {
		StormEffect e = create(level, Kind.RING, at, size);
		e.damage = damage;
		e.owner = owner;
		level.addFreshEntity(e);
	}

	/** Blitz von a nach b, size ist die Dicke (1 = normal). Schaden macht der Aufrufer. */
	public static void line(ServerLevel level, Vec3 a, Vec3 b, float size) {
		StormEffect e = create(level, Kind.LINE, a, size);
		e.entityData.set(END, b.subtract(a).toVector3f());
		level.addFreshEntity(e);
	}

	private static StormEffect create(ServerLevel level, Kind kind, Vec3 at, float size) {
		StormEffect e = new StormEffect(StormEntities.EFFECT, level);
		e.entityData.set(KIND, kind.ordinal());
		e.entityData.set(SIZE, size);
		e.setPos(at);
		return e;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		data.define(KIND, 0).define(SIZE, 1.0F).define(END, new Vector3f());
	}

	public Kind kind() {
		return Kind.values()[this.entityData.get(KIND)];
	}

	public float size() {
		return this.entityData.get(SIZE);
	}

	public Vec3 end() {
		return new Vec3(this.entityData.get(END));
	}

	/** Wen der Gewittergott und seine Blitze treffen: alle außer ihm, den Zuschauern und anderen Monstern. */
	static boolean canHit(@Nullable LivingEntity owner, LivingEntity e) {
		if (e == owner || !e.isAlive() || e instanceof Player p && (p.isSpectator() || p.isCreative())) return false;
		return !(e instanceof Enemy) || owner instanceof Mob boss && boss.getTarget() == e;
	}

	@Override
	public void tick() {
		super.tick();
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.kind() == Kind.LINE) {
			if (this.tickCount > LINE_LIFE) this.discard();
			return;
		}
		float r = 1.0F + this.tickCount * RING_SPEED;
		if (r > this.size() || this.owner != null && !this.owner.isAlive()) {
			this.discard();
			return;
		}
		if (this.damage <= 0) return;
		AABB box = new AABB(this.getX() - r - 1, this.getY() - 0.6, this.getZ() - r - 1, this.getX() + r + 1, this.getY() + 1.6, this.getZ() + r + 1);
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> canHit(this.owner, e) && !this.hit.contains(e.getId()))) {
			Vec3 rel = e.position().subtract(this.position());
			double d = rel.horizontalDistance();
			if (Math.abs(d - r) > 0.65 || rel.y > 0.5) continue;
			this.hit.add(e.getId());
			DamageSource source = this.owner == null ? this.damageSources().lightningBolt() : new DamageSource(this.damageSources().mobAttack(this.owner).typeHolder(), this, this.owner);
			if (!e.hurtServer(level, source, this.damage)) continue;
			e.setDeltaMovement(d < 0.01 ? 0 : rel.x / d * 0.5, 0.45, d < 0.01 ? 0 : rel.z / d * 0.5);
			e.needsSync = true;
		}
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
