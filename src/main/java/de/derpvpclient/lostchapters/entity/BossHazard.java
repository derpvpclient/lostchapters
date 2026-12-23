package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModEntities;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Die sichtbaren Teile der Boss-Angriffe: Wurzeln, Glutsäulen, Lavabrocken, Welle, Anker und Druckring. Verändert nie Blöcke. */
public class BossHazard extends Entity {
	public enum Kind { ROOT, LAVA, BOMB, WAVE, ANCHOR, MUD_RING, EMBER_RING }

	public static final float RING_SPEED = 0.4F;
	private static final int RING_LIFE = 21;
	private static final int WAVE_LIFE = 34;
	private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(BossHazard.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DELAY = SynchedEntityData.defineId(BossHazard.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(BossHazard.class, EntityDataSerializers.INT);

	/** Wen es schon getroffen hat: jeder wird nur einmal getroffen. */
	private final Set<Integer> hit = new HashSet<>();
	private @Nullable LivingEntity hooked;
	private boolean returning;

	public BossHazard(EntityType<? extends BossHazard> type, Level level) {
		super(type, level);
		this.noPhysics = true;
		this.setNoGravity(true);
	}

	public static BossHazard spawn(ServerLevel level, Kind kind, LivingEntity owner, Vec3 pos, float yaw, int delay) {
		BossHazard h = new BossHazard(ModEntities.BOSS_HAZARD, level);
		h.entityData.set(KIND, kind.ordinal());
		h.entityData.set(DELAY, delay);
		h.entityData.set(OWNER, owner.getId());
		h.snapTo(pos.x, pos.y, pos.z, yaw, 0.0F);
		level.addFreshEntity(h);
		return h;
	}

	/** Oberkante des Bodens nahe pos (höchstens drei Blöcke darüber oder darunter), sonst null. */
	public static @Nullable Vec3 ground(Level level, Vec3 pos) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int dy : new int[] {0, 1, -1, 2, -2, 3, -3}) {
			p.set(net.minecraft.util.Mth.floor(pos.x), net.minecraft.util.Mth.floor(pos.y + 0.01) + dy, net.minecraft.util.Mth.floor(pos.z));
			if (!level.getBlockState(p).getCollisionShape(level, p).isEmpty()) continue;
			p.move(0, -1, 0);
			var below = level.getBlockState(p).getCollisionShape(level, p);
			if (!below.isEmpty()) return new Vec3(pos.x, p.getY() + below.max(net.minecraft.core.Direction.Axis.Y), pos.z);
		}
		return null;
	}

	public Kind kind() {
		return Kind.values()[this.entityData.get(KIND)];
	}

	public int delay() {
		return this.entityData.get(DELAY);
	}

	public @Nullable LivingEntity owner() {
		return this.level().getEntity(this.entityData.get(OWNER)) instanceof LivingEntity e ? e : null;
	}

	/** Wie weit eine Wurzel oder Säule aus dem Boden ragt (0 bis 1). */
	public float rise(float partial) {
		float t = this.tickCount + partial - this.delay();
		int life = this.life();
		if (t < 0) return 0;
		return Math.min(1.0F, Math.min(t / 3.0F, (life - t) / 6.0F));
	}

	private int life() {
		return this.kind() == Kind.ROOT ? 34 : 20;
	}

	private Vec3 direction() {
		return Vec3.directionFromRotation(0.0F, this.getYRot());
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level() instanceof ServerLevel level) {
			LivingEntity owner = this.owner();
			if (owner == null || !owner.isAlive()) {
				this.discard();
				return;
			}
			this.serverTick(level, owner);
		} else this.clientTick();
	}

	private void serverTick(ServerLevel level, LivingEntity owner) {
		int t = this.tickCount - this.delay();
		switch (this.kind()) {
			case ROOT -> {
				if (t == 0) this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 1.0F, 0.6F);
				if (t >= 0 && t <= 4) for (LivingEntity e : this.targets(level, owner, 0.7, 2.0)) {
					if (!this.damage(level, owner, e, 7.0F)) continue;
					// Die Wurzel hält kurz fest.
					e.setDeltaMovement(0, 0.1, 0);
					e.needsSync = true;
					e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 35, 5), owner);
				}
				if (t >= this.life()) this.discard();
			}
			case LAVA -> {
				if (t == 0) this.sound(SoundEvents.FIRECHARGE_USE, 1.2F, 0.6F);
				if (t >= 0 && t <= 6) for (LivingEntity e : this.targets(level, owner, 0.7, 2.4)) {
					if (!this.damage(level, owner, e, 8.0F)) continue;
					e.igniteForSeconds(4.0F);
					e.setDeltaMovement(e.getDeltaMovement().x, 0.8, e.getDeltaMovement().z);
					e.needsSync = true;
				}
				if (t >= this.life()) this.discard();
			}
			case BOMB -> {
				if (t < 0) return;
				this.sound(SoundEvents.GENERIC_EXPLODE.value(), 1.5F, 0.8F);
				for (LivingEntity e : this.targets(level, owner, 2.0, 2.0)) {
					if (e.distanceToSqr(this) > 6.0 || !this.damage(level, owner, e, 9.0F)) continue;
					e.igniteForSeconds(3.0F);
				}
				level.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.5, this.getZ(), 3, 0.6, 0.2, 0.6, 0.0);
				level.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + 0.3, this.getZ(), 14, 0.6, 0.2, 0.6, 0.0);
				this.discard();
			}
			case WAVE -> this.tickWave(level, owner);
			case ANCHOR -> this.tickAnchor(level, owner);
			default -> this.tickRing(level, owner);
		}
	}

	/** Die Welle rollt über den Boden, höchstens eine Stufe hoch. Man kann zur Seite gehen oder springen. */
	private void tickWave(ServerLevel level, LivingEntity owner) {
		Vec3 dir = this.direction();
		Vec3 next = ground(level, this.position().add(dir.scale(0.5)));
		if (next == null || Math.abs(next.y - this.getY()) > 1.1 || this.tickCount > WAVE_LIFE) {
			level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.8, this.getZ(), 60, 1.0, 0.5, 1.0, 0.2);
			this.sound(SoundEvents.GENERIC_SPLASH, 1.0F, 0.8F);
			this.discard();
			return;
		}
		this.setPos(next);
		for (LivingEntity e : this.targets(level, owner, 2.4, 0.9)) {
			Vec3 rel = e.position().subtract(next);
			if (Math.abs(rel.dot(dir)) > 0.9 || Math.abs(rel.x * dir.z - rel.z * dir.x) > 1.5 + e.getBbWidth() / 2 || rel.y > 0.9) continue;
			if (!this.damage(level, owner, e, 9.0F)) continue;
			e.setDeltaMovement(dir.x * 1.3, 0.5, dir.z * 1.3);
			e.needsSync = true;
			e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), owner);
		}
	}

	/** Der Anker fliegt an der Kette geradeaus und reißt beim Zurückholen mit, wen er erwischt hat. Ein Schild wehrt ihn ab. */
	private void tickAnchor(ServerLevel level, LivingEntity owner) {
		if (this.tickCount > 80) {
			this.discard();
			return;
		}
		if (!this.returning) {
			Vec3 from = this.position(), to = from.add(Vec3.directionFromRotation(this.getXRot(), this.getYRot()).scale(1.2));
			var wall = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
			this.setPos(wall.getLocation());
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, wall.getLocation()).inflate(0.7), e -> this.canHit(owner, e))) {
				this.returning = true;
				if (this.damage(level, owner, e, 6.0F)) this.hooked = e;
				break;
			}
			if (wall.getType() != HitResult.Type.MISS || this.tickCount > 16) this.returning = true;
			if (this.returning) this.sound(this.hooked != null ? SoundEvents.TRIDENT_HIT : SoundEvents.ANVIL_LAND, 1.5F, 0.6F);
			return;
		}
		Vec3 back = owner.position().add(0, owner.getBbHeight() * 0.5, 0).subtract(this.position());
		if (back.length() < 3.0) {
			this.discard();
			return;
		}
		Vec3 step = back.normalize().scale(0.9);
		this.setPos(this.position().add(step));
		if (this.hooked != null && this.hooked.isAlive()) {
			Vec3 pull = this.position().subtract(this.hooked.position().add(0, 0.8, 0));
			// Weiter als vier Blöcke weg: er hat sich losgerissen, zum Beispiel mit einer Enderperle.
			if (pull.length() > 4.0) this.hooked = null;
			else {
				this.hooked.setDeltaMovement(step.x, Math.max(-0.1, Math.min(0.3, pull.y * 0.3)), step.z);
				this.hooked.needsSync = true;
			}
		}
	}

	/** Der Ring läuft am Boden nach außen; wer springt, dem passiert nichts. */
	private void tickRing(ServerLevel level, LivingEntity owner) {
		if (this.tickCount > RING_LIFE) {
			this.discard();
			return;
		}
		float r = 1.0F + this.tickCount * RING_SPEED;
		for (LivingEntity e : this.targets(level, owner, r + 1.0, 0.6)) {
			Vec3 rel = e.position().subtract(this.position());
			double d = rel.horizontalDistance();
			if (Math.abs(d - r) > 0.6 || rel.y > 0.5 || !this.damage(level, owner, e, 8.0F)) continue;
			Vec3 out = d < 0.01 ? Vec3.ZERO : new Vec3(rel.x / d * 0.6, 0, rel.z / d * 0.6);
			e.setDeltaMovement(out.x, 0.7, out.z);
			e.needsSync = true;
			if (this.kind() == Kind.EMBER_RING) e.igniteForSeconds(3.0F);
		}
	}

	private java.util.List<LivingEntity> targets(ServerLevel level, LivingEntity owner, double reach, double height) {
		return level.getEntitiesOfClass(LivingEntity.class, new AABB(this.getX() - reach, this.getY() - 0.5, this.getZ() - reach,
			this.getX() + reach, this.getY() + height, this.getZ() + reach), e -> this.canHit(owner, e));
	}

	private boolean canHit(LivingEntity owner, LivingEntity e) {
		if (e == owner || !e.isAlive() || this.hit.contains(e.getId()) || e instanceof Player p && (p.isSpectator() || p.isCreative())) return false;
		// Seine Helfer trifft er nicht, außer er kämpft gerade gegen einen.
		return !(e instanceof Enemy) || owner instanceof Mob boss && boss.getTarget() == e;
	}

	private boolean damage(ServerLevel level, LivingEntity owner, LivingEntity e, float amount) {
		this.hit.add(e.getId());
		return e.hurtServer(level, new DamageSource(this.damageSources().mobAttack(owner).typeHolder(), this, owner), amount);
	}

	private void sound(SoundEvent sound, float volume, float pitch) {
		this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.HOSTILE, volume, pitch);
	}

	private void clientTick() {
		int t = this.tickCount - this.delay();
		BlockParticleOption mud = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState());
		switch (this.kind()) {
			case ROOT -> {
				if (t < 0) this.puff(mud, 2, 0.4, 0.05);
				else if (t == 0) this.puff(mud, 24, 0.5, 0.3);
			}
			case LAVA -> {
				if (t < 0) this.puff(this.random.nextBoolean() ? ParticleTypes.SMALL_FLAME : ParticleTypes.SMOKE, 2, 0.4, 0.02);
				else if (t < 8) this.puff(ParticleTypes.LAVA, 2, 0.4, 0.0);
			}
			case BOMB -> {
				// Der Flammenkreis zeigt genau, wo es einschlägt.
				for (int i = 0; i < 5; i++) {
					double a = this.random.nextDouble() * Math.PI * 2;
					this.level().addParticle(ParticleTypes.FLAME, this.getX() + Math.cos(a) * 2.0, this.getY() + 0.1, this.getZ() + Math.sin(a) * 2.0, 0, 0.01, 0);
				}
			}
			case WAVE -> {
				Vec3 dir = this.direction();
				for (int i = 0; i < 8; i++) {
					double side = (this.random.nextDouble() - 0.5) * 3.2;
					this.level().addParticle(i % 4 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH, this.getX() + dir.z * side, this.getY() + 0.2 + this.random.nextDouble() * 1.3,
						this.getZ() - dir.x * side, dir.x * 0.1, 0.1, dir.z * 0.1);
				}
			}
			case ANCHOR -> {
				this.puff(ParticleTypes.SPLASH, 3, 0.3, 0.1);
				if (this.owner() instanceof de.derpvpclient.lostchapters.coast.entity.StormWarden w) w.anchorOut = 3;
			}
			default -> {
				float r = 1.0F + this.tickCount * RING_SPEED;
				ParticleOptions p = this.kind() == Kind.MUD_RING ? mud : ParticleTypes.FLAME;
				for (int i = 0; i < r * 3; i++) {
					double a = this.random.nextDouble() * Math.PI * 2;
					this.level().addParticle(p, this.getX() + Math.cos(a) * r, this.getY() + 0.2, this.getZ() + Math.sin(a) * r, 0, 0.08, 0);
				}
			}
		}
	}

	private void puff(ParticleOptions particle, int count, double spread, double up) {
		for (int i = 0; i < count; i++) {
			this.level().addParticle(particle, this.getX() + (this.random.nextDouble() - 0.5) * 2 * spread, this.getY() + 0.1, this.getZ() + (this.random.nextDouble() - 0.5) * 2 * spread,
				0, up * this.random.nextDouble(), 0);
		}
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		data.define(KIND, 0).define(DELAY, 0).define(OWNER, 0);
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
