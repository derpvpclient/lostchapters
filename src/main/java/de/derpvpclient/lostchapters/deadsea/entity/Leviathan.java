package de.derpvpclient.lostchapters.deadsea.entity;

import de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks;
import de.derpvpclient.lostchapters.deadsea.DeadSeaEntities;
import de.derpvpclient.lostchapters.deadsea.DeadSeaItems;
import de.derpvpclient.lostchapters.deadsea.DeadSeaSounds;
import de.derpvpclient.lostchapters.deadsea.DeadSeaTags;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Der Leviathan: das Gerippe eines Meeresriesen, das durch den Salzboden schwimmt wie durch Wasser.
 * <ul>
 * <li>Sprung: unter einem Spieler zieht sich ein Kreis aus Rissen zusammen, dort schlägt er auf.</li>
 * <li>Schnapper: er taucht vor einem Spieler auf, reißt das Maul auf und stößt gerade nach vorn.</li>
 * <li>Salzregen: er brüllt, Kristalle fallen von der Decke. Ihr Schatten zeigt, wohin.</li>
 * <li>Flossenschlag: eine Salzwelle läuft im Fächer nach vorn. Hinter festen Blöcken ist man sicher.</li>
 * <li>Seine Salzkruste hält fast jeden Treffer ab. Landet er in Lauge, löst sie sich, und er liegt eine Weile hilflos da.</li>
 * <li>Unter zwei Dritteln springt er mehrmals nacheinander. Unter einem Drittel bricht der Boden in der Mitte zu einem Laugenbecken auf, die Kruste kommt nicht wieder.</li>
 * </ul>
 */
public class Leviathan extends Monster {
	public static final int CRUISE = 0, WARN = 1, LEAP = 2, SNAP = 3, RAIN = 4, WAVE = 5, REST = 6, BEACHED = 7, STALK = 8;
	public static final int LEAP_TIME = 26, SNAP_LUNGE = 22, WAVE_HIT = 26;
	/** So tief liegt er unter dem Boden, wenn nur der Rückenkamm herausschaut. */
	public static final double DEPTH = 2.7;
	private static final float HEALTH = 440;
	private static final double HOME = 25, IMPACT = 4.0, POOL = 7;
	private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Leviathan.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(Leviathan.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> CRUST = SynchedEntityData.defineId(Leviathan.class, EntityDataSerializers.BOOLEAN);

	private record Drop(Vec3 at, int due) {}

	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
	private final Set<Integer> hit = new HashSet<>();
	private final List<Drop> drops = new ArrayList<>();
	private @Nullable BlockPos home;
	private @Nullable Player prey;
	private int time, wait = 80, combo, last = -1, bare, immune, lonely;
	private double orbit;
	private boolean scaled;
	private Vec3 from = Vec3.ZERO, mark = Vec3.ZERO;

	/** Für die Animation auf dem Client. */
	public int clientTime;
	public final float[] yaws = new float[32], pitches = new float[32];
	public float crustAmount = 1, oCrustAmount = 1;

	public Leviathan(EntityType<? extends Leviathan> type, Level level) {
		super(type, level);
		this.xpReward = 400;
		this.noPhysics = true;
		this.setNoGravity(true);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.ARMOR, 6.0).add(Attributes.ATTACK_DAMAGE, 12.0)
			.add(Attributes.MOVEMENT_SPEED, 0.4).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64.0);
	}

	/** Das versteinerte Herz schlägt wieder. Er kommt am Rand der Arena aus der Tiefe. */
	public static @Nullable Leviathan summon(ServerLevel level, BlockPos heart) {
		Leviathan whale = DeadSeaEntities.LEVIATHAN.create(level, EntitySpawnReason.TRIGGERED);
		if (whale == null) return null;
		whale.home = heart;
		whale.refill(level);
		double a = whale.random.nextDouble() * Mth.TWO_PI;
		whale.snapTo(heart.getX() + 0.5 + Math.cos(a) * 18, heart.getY() - DEPTH, heart.getZ() + 0.5 + Math.sin(a) * 18, (float) Math.toDegrees(a), 0);
		level.addFreshEntity(whale);
		whale.voice(DeadSeaSounds.LEVIATHAN_RUMBLE, 5.0F, 0.8F);
		return whale;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(STATE, CRUISE).define(PHASE, 1).define(CRUST, true);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);
		if (STATE.equals(key)) this.clientTime = 0;
	}

	public int state() {
		return this.entityData.get(STATE);
	}

	public int phase() {
		return this.entityData.get(PHASE);
	}

	public boolean hasCrust() {
		return this.entityData.get(CRUST);
	}

	public boolean isSubmerged() {
		int s = this.state();
		return s == CRUISE || s == WARN || s == STALK;
	}

	public @Nullable BlockPos home() {
		return this.home;
	}

	private void set(int state) {
		this.entityData.set(STATE, state);
		this.time = 0;
		this.hit.clear();
	}

	// ---------- Ablauf ----------
	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (this.home == null) this.home = this.blockPosition();
		if (!this.scaled) this.scaleToPlayers(level);
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		this.tickDrops(level);
		this.tickCrust(level);
		this.checkPhase(level);
		if (this.prey == null || !valid(this.prey) || this.prey.level() != level || this.prey.distanceToSqr(Vec3.atCenterOf(this.home)) > 44 * 44)
			this.prey = level.getNearestPlayer(this.home.getX(), this.home.getY(), this.home.getZ(), 40, e -> e instanceof Player p && valid(p));
		this.time++;
		if (this.prey == null && this.state() != LEAP) {
			this.idle(level);
			return;
		}
		this.lonely = 0;
		switch (this.state()) {
			case CRUISE -> this.cruise(level);
			case STALK -> this.stalk(level);
			case WARN -> this.warn(level);
			case LEAP -> this.leap(level);
			case SNAP -> this.snap(level);
			case RAIN -> this.rain(level);
			case WAVE -> this.wave(level);
			default -> this.rest(level);
		}
	}

	private static boolean valid(Player p) {
		return p.isAlive() && !p.isCreative() && !p.isSpectator();
	}

	/** Niemand mehr da: er kreist noch eine halbe Minute, dann gibt er das Salzherz zurück und versinkt. */
	private void idle(ServerLevel level) {
		if (this.state() != CRUISE) this.set(CRUISE);
		this.circle(level, Vec3.atBottomCenterOf(this.home), 14, 0.3);
		if (++this.lonely < 600) return;
		if (level.getBlockState(this.home).is(DeadSeaBlocks.PETRIFIED_HEART))
			level.addFreshEntity(new ItemEntity(level, this.home.getX() + 0.5, this.home.getY() + 1.2, this.home.getZ() + 0.5, new ItemStack(DeadSeaItems.SALT_HEART)));
		this.discard();
	}

	private void cruise(ServerLevel level) {
		this.circle(level, this.prey.position(), 10, this.phase() == 3 ? 0.62 : 0.48);
		if (this.time < this.wait) return;
		List<Integer> options = new ArrayList<>(List.of(WARN, WARN, SNAP, RAIN, WAVE));
		if (this.last != WARN) options.remove((Integer) this.last);
		this.begin(options.get(this.random.nextInt(options.size())), this.prey);
	}

	/** Beginnt einen bestimmten Angriff; der Spieltest ruft das direkt auf. */
	public void begin(int attack, Player target) {
		this.last = attack;
		this.prey = target;
		if (attack == WARN) {
			this.combo = this.phase();
			this.startLeap();
		} else {
			// Zum Schnappen und für den Flossenschlag schwimmt er erst heran.
			this.combo = attack;
			this.set(STALK);
		}
	}

	private void startLeap() {
		this.combo--;
		this.mark = this.prey.position();
		this.voice(DeadSeaSounds.LEVIATHAN_RUMBLE, 4.0F, 1.0F);
		this.set(WARN);
	}

	private void stalk(ServerLevel level) {
		double want = this.combo == RAIN ? 14 : 9, d = this.position().subtract(this.prey.position()).horizontalDistance();
		this.swim(level, this.prey.position(), 0.6, 14, -DEPTH);
		if (this.time < 60 && (d > want || d < 5)) return;
		this.voice(DeadSeaSounds.LEVIATHAN_BREACH, 3.0F, 1.1F);
		this.burst(level, this.position(), 60, 2.5);
		this.set(this.combo);
	}

	private int warnTime() {
		return this.phase() == 1 ? 34 : this.phase() == 2 ? 28 : 23;
	}

	/** Der Kreis aus Rissen zieht sich zusammen. In der ersten Hälfte folgt er dem Spieler, dann steht die Stelle fest. */
	private void warn(ServerLevel level) {
		int length = this.warnTime();
		if (this.time < length * 0.45) this.mark = this.prey.position();
		double y = this.ground(level, this.mark.x, this.mark.z);
		this.mark = new Vec3(this.mark.x, y, this.mark.z);
		Vec3 back = this.position().subtract(this.mark).multiply(1, 0, 1);
		back = back.lengthSqr() < 1 ? new Vec3(1, 0, 0) : back.normalize();
		// Er holt hinter der Stelle Anlauf.
		this.swim(level, this.mark.add(back.scale(9)), 0.7, 25, -DEPTH - 1.2);
		this.face(this.mark, 20);
		double r = IMPACT + 5 * (1 - (double) this.time / length);
		for (int i = 0; i < 16; i++) {
			double a = i * Math.PI / 8 + this.time * 0.05;
			Vec3 p = this.mark.add(Math.cos(a) * r, 0, Math.sin(a) * r);
			this.dust(level, p.x, this.ground(level, p.x, p.z) + 0.1, p.z, 2, 0.15);
		}
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4;
			level.sendParticles(ParticleTypes.WHITE_ASH, this.mark.x + Math.cos(a) * IMPACT, y + 0.2, this.mark.z + Math.sin(a) * IMPACT, 2, 0.1, 0.1, 0.1, 0);
		}
		if (this.time < length) return;
		this.from = this.position();
		this.set(LEAP);
		this.voice(DeadSeaSounds.LEVIATHAN_BREACH, 5.0F, 0.9F);
		this.burst(level, this.from, 120, 2.5);
	}

	private void leap(ServerLevel level) {
		double f = Math.min(1, (double) this.time / LEAP_TIME), height = Math.sin(f * Math.PI) * 7.5;
		Vec3 now = this.from.lerp(this.mark, f).add(0, height, 0), next = this.from.lerp(this.mark, f + 0.04).add(0, Math.sin((f + 0.04) * Math.PI) * 7.5, 0), way = next.subtract(now);
		this.setPos(now);
		this.setXRot((float) Math.toDegrees(-Math.atan2(way.y, way.horizontalDistance())) * 0.8F);
		if (this.time < LEAP_TIME) return;
		this.setXRot(0);
		this.setPos(this.mark);
		this.burst(level, this.mark, 200, IMPACT * 0.6);
		this.voice(DeadSeaSounds.LEVIATHAN_BREACH, 5.0F, 0.7F);
		for (LivingEntity e : this.victims(level, new AABB(this.mark, this.mark).inflate(IMPACT, 2.5, IMPACT)))
			if (e.position().subtract(this.mark).horizontalDistance() < IMPACT + 0.3) this.strike(level, e, 12, 0.9, 0.5);
		if (this.touchesBrine(level) && this.hasCrust() && this.immune == 0) {
			this.combo = 0;
			this.breakCrust(level);
			this.set(BEACHED);
		} else if (this.combo > 0 && this.prey != null) this.startLeap();
		else this.set(REST);
	}

	private void snap(ServerLevel level) {
		this.rise(level);
		Vec3 look = Vec3.directionFromRotation(0, this.getYRot());
		if (this.time < SNAP_LUNGE - 6) this.face(this.prey.position(), 12);
		else if (this.time >= SNAP_LUNGE && this.time < SNAP_LUNGE + 7) {
			if (this.time == SNAP_LUNGE) this.voice(DeadSeaSounds.LEVIATHAN_SNAP, 4.0F, 1.0F);
			Vec3 to = this.position().add(look.scale(0.95));
			if (this.inHome(to)) this.setPos(to);
			Vec3 mouth = this.position().add(look.scale(3.4));
			for (LivingEntity e : this.victims(level, new AABB(mouth, mouth).inflate(2.0, 2.5, 2.0))) if (this.hit.add(e.getId())) this.strike(level, e, 11, 0.7, 0.35);
			this.dust(level, mouth.x, this.getY() + 0.1, mouth.z, 12, 1.2);
		}
		if (this.time > SNAP_LUNGE + 14) this.set(REST);
	}

	private void rain(ServerLevel level) {
		this.rise(level);
		this.face(this.prey.position(), 3);
		if (this.time == 14) this.voice(DeadSeaSounds.LEVIATHAN_ROAR, 6.0F, 1.0F);
		int every = this.phase() == 1 ? 4 : this.phase() == 2 ? 3 : 2;
		if (this.time >= 18 && this.time < 66 && this.time % every == 0) {
			Vec3 at = this.prey.position();
			// Jeder vierte zielt auf den Spieler, der Rest fällt ringsum.
			if (this.time / every % 4 != 0) at = at.add((this.random.nextDouble() - 0.5) * 18, 0, (this.random.nextDouble() - 0.5) * 18);
			at = new Vec3(Mth.floor(at.x) + 0.5, this.ground(level, at.x, at.z), Mth.floor(at.z) + 0.5);
			this.drops.add(new Drop(at, this.tickCount + 34));
		}
		if (this.time > 74) this.set(REST);
	}

	private void tickDrops(ServerLevel level) {
		this.drops.removeIf(d -> {
			int left = d.due - this.tickCount;
			if (left > 3 && left % 3 == 0) for (int i = 0; i < 6; i++) {
				double a = i * Math.PI / 3 + left;
				level.sendParticles(ParticleTypes.SMOKE, d.at.x + Math.cos(a) * 1.1, d.at.y + 0.05, d.at.z + Math.sin(a) * 1.1, 1, 0, 0, 0, 0);
			}
			if (left == 25) {
				BlockPos top = BlockPos.containing(d.at.x, d.at.y + 11, d.at.z);
				if (level.getBlockState(top).isAir()) {
					var block = FallingBlockEntity.fall(level, top, DeadSeaBlocks.SALT_CRYSTAL.defaultBlockState().trySetValue(BlockStateProperties.FACING, Direction.DOWN));
					block.dropItem = false;
					block.disableDrop();
				}
			}
			if (left > 0) return false;
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, DeadSeaBlocks.SALT_CRYSTAL.defaultBlockState()), d.at.x, d.at.y + 0.3, d.at.z, 24, 0.5, 0.2, 0.5, 0.1);
			level.playSound(null, d.at.x, d.at.y, d.at.z, SoundEvents.AMETHYST_BLOCK_CHIME, this.getSoundSource(), 1.8F, 0.6F);
			for (LivingEntity e : this.victims(level, new AABB(d.at, d.at).inflate(1.3, 2.2, 1.3))) this.strike(level, e, 7, 0.2, 0.2);
			return true;
		});
	}

	private void wave(ServerLevel level) {
		this.rise(level);
		if (this.time < WAVE_HIT - 8) this.face(this.prey.position(), 10);
		if (this.time == WAVE_HIT) this.voice(DeadSeaSounds.LEVIATHAN_BREACH, 4.0F, 1.2F);
		int t = this.time - WAVE_HIT;
		if (t >= 0 && t <= 24) {
			double r = 2 + t * 0.6;
			Vec3 at = this.position().add(0, 0.2, 0);
			for (int i = -9; i <= 9; i++) {
				Vec3 p = at.add(Vec3.directionFromRotation(0, this.getYRot() + i * 5).scale(r));
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, DeadSeaBlocks.SALT_CRUST.defaultBlockState()), p.x, this.ground(level, p.x, p.z) + 0.6, p.z, 5, 0.25, 0.5, 0.25, 0.1);
			}
			Vec3 look = Vec3.directionFromRotation(0, this.getYRot());
			for (LivingEntity e : this.victims(level, this.getBoundingBox().inflate(16, 2, 16))) {
				Vec3 rel = e.position().subtract(this.position()).multiply(1, 0, 1);
				if (this.hit.contains(e.getId()) || Math.abs(rel.length() - r) > 1.0 || rel.normalize().dot(look) < 0.68) continue;
				// Hinter einem festen Block ist man sicher.
				Vec3 feet = e.position().add(0, 0.7, 0);
				if (level.clip(new ClipContext(at.add(0, 0.6, 0), feet, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) continue;
				this.hit.add(e.getId());
				this.strike(level, e, 8, 1.1, 0.45);
			}
		}
		if (t > 28) this.set(REST);
	}

	private void rest(ServerLevel level) {
		this.rise(level);
		int length = this.state() == BEACHED ? 120 : this.phase() == 3 ? 30 : 45;
		if (this.time < length) return;
		this.wait = this.phase() == 1 ? 60 : this.phase() == 2 ? 45 : 30;
		this.burst(level, this.position(), 60, 2.5);
		this.set(CRUISE);
	}

	// ---------- Bewegung ----------
	/** Höhe der Oberfläche an einer Stelle, Lauge zählt mit. Sucht nur in der Nähe der Arenahöhe. */
	private double ground(ServerLevel level, double x, double z) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int y = this.home.getY() + 5; y > this.home.getY() - 8; y--) {
			BlockState s = level.getBlockState(p.set(Mth.floor(x), y, Mth.floor(z)));
			if (s.is(DeadSeaBlocks.BRINE) || s.is(DeadSeaTags.SEABED) || s.isCollisionShapeFullBlock(level, p)) return y + 1;
		}
		return this.home.getY();
	}

	private boolean inHome(Vec3 at) {
		return at.subtract(Vec3.atBottomCenterOf(this.home)).horizontalDistance() < HOME;
	}

	private void circle(ServerLevel level, Vec3 around, double radius, double speed) {
		this.orbit = Math.atan2(this.getZ() - around.z, this.getX() - around.x) + 0.7;
		this.swim(level, around.add(Math.cos(this.orbit) * radius, 0, Math.sin(this.orbit) * radius), speed, 9, -DEPTH);
	}

	/** Schwimmt im Bogen auf ein Ziel zu und bleibt dabei in seinem Revier. */
	private void swim(ServerLevel level, Vec3 to, double speed, float turn, double depth) {
		Vec3 middle = Vec3.atBottomCenterOf(this.home), out = to.subtract(middle).multiply(1, 0, 1);
		if (out.length() > HOME - 3) to = middle.add(out.normalize().scale(HOME - 3));
		this.face(to, turn);
		double left = to.subtract(this.position()).horizontalDistance();
		Vec3 step = Vec3.directionFromRotation(0, this.getYRot()).scale(Math.min(speed, left));
		double x = this.getX() + step.x, z = this.getZ() + step.z, y = this.ground(level, x, z) + depth;
		this.setPos(x, Mth.approach((float) this.getY(), (float) y, 0.35F), z);
		if (this.tickCount % 2 == 0) this.dust(level, x, this.ground(level, x, z) + 0.1, z, 10, 0.9);
		if (this.tickCount % 22 == 0) this.voice(DeadSeaSounds.LEVIATHAN_RUMBLE, 1.8F, 1.3F);
	}

	private void rise(ServerLevel level) {
		this.setXRot(0);
		this.setPos(this.getX(), Mth.approach((float) this.getY(), (float) this.ground(level, this.getX(), this.getZ()), 0.4F), this.getZ());
	}

	private void face(Vec3 at, float turn) {
		float yaw = (float) Math.toDegrees(Math.atan2(this.getX() - at.x, at.z - this.getZ()));
		this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, turn));
		this.setYBodyRot(this.getYRot());
		this.setYHeadRot(this.getYRot());
	}

	/** Bewegt wird er nur von seinen Angriffen, nie von Schwerkraft, Strömung oder Rückstoß. */
	@Override
	public void travel(Vec3 input) {
		this.setDeltaMovement(Vec3.ZERO);
	}

	@Override
	protected BodyRotationControl createBodyControl() {
		return new BodyRotationControl(this) {
			@Override
			public void clientTick() {
				Leviathan.this.yBodyRot = Leviathan.this.yHeadRot = Leviathan.this.getYRot();
			}
		};
	}

	// ---------- Kruste ----------
	private boolean touchesBrine(ServerLevel level) {
		for (BlockPos p : BlockPos.betweenClosed(this.blockPosition().offset(-2, -2, -2), this.blockPosition().offset(2, 1, 2))) if (level.getBlockState(p).is(DeadSeaBlocks.BRINE)) return true;
		return false;
	}

	private void tickCrust(ServerLevel level) {
		if (this.immune > 0) this.immune--;
		if (this.phase() == 3) return;
		if (this.hasCrust()) {
			if (this.immune == 0 && !this.isSubmerged() && this.state() != LEAP && this.tickCount % 4 == 0 && this.touchesBrine(level)) this.breakCrust(level);
		} else if (--this.bare <= 0) {
			this.entityData.set(CRUST, true);
			this.immune = 100;
			this.playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 3.0F, 0.6F);
			this.updateBar();
		}
	}

	private void breakCrust(ServerLevel level) {
		if (!this.hasCrust()) return;
		this.entityData.set(CRUST, false);
		this.bare = 240;
		this.voice(DeadSeaSounds.LEVIATHAN_CRUST, 4.0F, 1.0F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, DeadSeaBlocks.SALT_BLOCK.defaultBlockState()), this.getX(), this.getY() + 2, this.getZ(), 160, 2.2, 1.0, 2.2, 0.2);
		this.updateBar();
	}

	private void checkPhase(ServerLevel level) {
		float left = this.getHealth() / this.getMaxHealth();
		int now = left < 1 / 3.0F ? 3 : left < 2 / 3.0F ? 2 : 1;
		if (now <= this.phase()) return;
		this.entityData.set(PHASE, now);
		this.voice(DeadSeaSounds.LEVIATHAN_ROAR, 6.0F, 0.85F);
		if (now == 3) {
			this.breakCrust(level);
			this.openPool(level);
		}
		this.updateBar();
	}

	/** Der Boden in der Mitte bricht zu einem Becken auf. Nur gewachsener Meeresboden, nichts Gebautes, und nur wo ringsum alles dicht ist. */
	private void openPool(ServerLevel level) {
		if (!level.getGameRules().get(GameRules.MOB_GRIEFING)) return;
		List<BlockPos> open = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(this.home.offset(-7, 0, -7), this.home.offset(7, 0, 7))) {
			if (p.distSqr(this.home) > POOL * POOL || p.distSqr(this.home) < 3) continue;
			BlockPos top = BlockPos.containing(p.getX(), this.ground(level, p.getX(), p.getZ()) - 1, p.getZ());
			for (BlockPos q : new BlockPos[] {top, top.below()}) if (level.getBlockState(q).is(DeadSeaTags.SEABED) && dense(level, q)) open.add(q);
		}
		for (BlockPos p : open) level.setBlock(p, DeadSeaBlocks.BRINE.defaultBlockState(), Block.UPDATE_ALL);
		Vec3 at = Vec3.atBottomCenterOf(this.home);
		for (int i = 0; i < 5; i++) this.burst(level, at.add(this.random.nextInt(9) - 4, 0, this.random.nextInt(9) - 4), 60, 2);
		this.voice(DeadSeaSounds.LEVIATHAN_CRUST, 6.0F, 0.6F);
	}

	private static boolean dense(ServerLevel level, BlockPos p) {
		for (Direction d : Direction.values()) if (d != Direction.UP) {
			BlockState s = level.getBlockState(p.relative(d));
			if (!s.is(DeadSeaBlocks.BRINE) && !s.isCollisionShapeFullBlock(level, p.relative(d))) return false;
		}
		return true;
	}

	/** Beim nächsten Ruf ist das Becken wieder zugesalzen. */
	private void refill(ServerLevel level) {
		for (BlockPos p : BlockPos.betweenClosed(this.home.offset(-7, -5, -7), this.home.offset(7, 0, 7)))
			if (level.getBlockState(p).is(DeadSeaBlocks.BRINE) && p.distToCenterSqr(this.home.getX() + 0.5, p.getY() + 0.5, this.home.getZ() + 0.5) <= POOL * POOL + 1)
				level.setBlock(p.immutable(), DeadSeaBlocks.SALT_CRUST.defaultBlockState(), Block.UPDATE_ALL);
	}

	// ---------- Helfer ----------
	private void scaleToPlayers(ServerLevel level) {
		this.scaled = true;
		int extra = Math.min(5, level.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(this) < 48 * 48).size() - 1);
		if (extra <= 0) return;
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(HEALTH * (1 + 0.4 * extra));
		this.setHealth(this.getMaxHealth());
	}

	private List<LivingEntity> victims(ServerLevel level, AABB box) {
		return level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this && e.isAlive() && !(e instanceof Enemy) && !(e instanceof Player p && !valid(p)));
	}

	private void strike(ServerLevel level, LivingEntity e, float damage, double push, double up) {
		if (!e.hurtServer(level, this.damageSources().mobAttack(this), damage)) return;
		Vec3 out = e.position().subtract(this.position()).multiply(1, 0, 1);
		out = out.lengthSqr() < 0.01 ? Vec3.ZERO : out.normalize().scale(push);
		e.setDeltaMovement(out.x, up, out.z);
		e.needsSync = true;
	}

	private void dust(ServerLevel level, double x, double y, double z, int count, double spread) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, DeadSeaBlocks.SALT_CRUST.defaultBlockState()), x, y, z, count, spread, 0.05, spread, 0.05);
	}

	private void burst(ServerLevel level, Vec3 at, int count, double spread) {
		double y = this.ground(level, at.x, at.z);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, DeadSeaBlocks.SALT_CRUST.defaultBlockState()), at.x, y + 0.4, at.z, count, spread, 0.4, spread, 0.3);
		level.sendParticles(ParticleTypes.CLOUD, at.x, y + 0.3, at.z, count / 8, spread, 0.2, spread, 0.05);
	}

	private void voice(SoundEvent sound, float volume, float pitch) {
		this.level().playSound(null, this.getX(), this.getY() + 3, this.getZ(), sound, this.getSoundSource(), volume, pitch);
	}

	private void updateBar() {
		this.bossEvent.setName(this.hasCustomName() ? this.getDisplayName() : Component.translatable("entity.lostchapters.leviathan", this.hasCrust() ? 1 : 0));
		this.bossEvent.setColor(this.phase() == 3 ? BossEvent.BossBarColor.BLUE : BossEvent.BossBarColor.WHITE);
	}

	// ---------- Rest ----------
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
		if (source.getEntity() == null || this.isSubmerged()) return false;
		if (this.hasCrust()) {
			this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.5F, 0.7F);
			amount *= 0.15F;
		}
		return super.hurtServer(level, source, amount);
	}

	@Override
	public void die(DamageSource source) {
		if (this.level() instanceof ServerLevel level && this.home != null) {
			this.setPos(this.getX(), this.ground(level, this.getX(), this.getZ()), this.getZ());
			this.setXRot(0);
		}
		super.die(source);
	}

	/** Er bricht langsam in sich zusammen. */
	@Override
	protected void tickDeath() {
		this.deathTime++;
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.deathTime % 4 == 0) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.BONE_BLOCK.defaultBlockState()),
			this.getX(), this.getY() + 1.5, this.getZ(), 30, 2.5, 0.8, 2.5, 0.1);
		if (this.deathTime < 70 || this.isRemoved()) return;
		level.broadcastEntityEvent(this, (byte) 60);
		this.remove(Entity.RemovalReason.KILLED);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide()) return;
		this.clientTime++;
		System.arraycopy(this.yaws, 0, this.yaws, 1, this.yaws.length - 1);
		System.arraycopy(this.pitches, 0, this.pitches, 1, this.pitches.length - 1);
		this.yaws[0] = this.getYRot();
		this.pitches[0] = this.getXRot();
		if (this.tickCount < 2) {
			java.util.Arrays.fill(this.yaws, this.getYRot());
			java.util.Arrays.fill(this.pitches, 0);
		}
		this.oCrustAmount = this.crustAmount;
		this.crustAmount = Math.clamp(this.crustAmount + (this.hasCrust() ? 0.04F : -0.25F), 0.0F, 1.0F);
	}

	/** Im Boden wäre es stockfinster: das Licht kommt von knapp darüber. */
	@Override
	public Vec3 getLightProbePosition(float partial) {
		return this.getPosition(partial).add(0, DEPTH + 1.5, 0);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void doPush(Entity entity) {
	}

	@Override
	public boolean isPushedByFluid() {
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.updateBar();
		this.bossEvent.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossEvent.removePlayer(player);
	}

	@Override
	public void setCustomName(@Nullable Component name) {
		super.setCustomName(name);
		this.updateBar();
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return DeadSeaSounds.LEVIATHAN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return DeadSeaSounds.LEVIATHAN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return DeadSeaSounds.LEVIATHAN_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 3.0F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Phase", this.phase());
		output.putBoolean("Scaled", this.scaled);
		if (this.home != null) output.store("Home", BlockPos.CODEC, this.home);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(PHASE, Math.clamp(input.getIntOr("Phase", 1), 1, 3));
		if (this.phase() == 3) this.entityData.set(CRUST, false);
		this.scaled = input.getBooleanOr("Scaled", false);
		this.home = input.read("Home", BlockPos.CODEC).orElse(null);
		this.updateBar();
	}
}
