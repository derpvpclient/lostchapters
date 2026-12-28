package de.derpvpclient.lostchapters.silkwood.queen;

import de.derpvpclient.lostchapters.silkwood.SilkLights;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Die Königin der Nacht: ein riesiger Nachtfalter, der dem Licht nicht widerstehen kann.
 * <ul>
 * <li>Sturzflug: brennt eine Laterne des Kreises, faltet sie die Flügel und stürzt hinein. Danach liegt sie benommen am Boden, die Laterne ist aus.</li>
 * <li>Flügelstaub: goldener Staub rieselt, dann steht dort eine Wolke, die lähmt und die Sicht nimmt.</li>
 * <li>Blick der Flügel: die vier Flügelaugen reißen auf. Wer hinsieht, wird verwirrt.</li>
 * <li>Seidenfäden: zwischen den Laternen glitzert es, dann spannt sich ein Faden. Ducken oder durchschlagen.</li>
 * <li>Tiefflug: sie zielt mit einem Schrei und streicht dicht über dem Boden durch. So ist sie auch ohne Laterne zu treffen.</li>
 * <li>Unter zwei Dritteln weht sie Laternen aus, kleine Falter helfen. Unter einem Drittel ist alles dunkel, und sie jagt, wer ein Licht trägt.</li>
 * </ul>
 */
public class NightQueen extends Monster {
	public static final int HOVER = 0, AIM = 1, DIVE = 2, STUNNED = 3, RISE = 4, DUST = 5, GAZE = 6, WEAVE = 7, GUST = 8, SWOOP_AIM = 9, SWOOP = 10;
	public static final int STUN_TIME = 112, GAZE_OPEN = 30, GAZE_END = 90;
	/** Umkreis, den sie nie verlässt. */
	public static final double ARENA = 16;
	private static final float HEALTH = 500;
	private static final double ALTITUDE = 7, CRASH = 3.6;
	private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(NightQueen.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(NightQueen.class, EntityDataSerializers.INT);
	private static final EntityDimensions UPRIGHT = EntityDimensions.scalable(2.6F, 5.0F).withEyeHeight(4.3F), FLAT = EntityDimensions.scalable(3.8F, 1.9F).withEyeHeight(1.0F);
	static final ParticleOptions GOLD_DUST = new DustParticleOptions(0xF0CD62, 1.4F), PALE_DUST = new DustParticleOptions(0xFFF0A8, 0.9F);

	private record Cloud(Vec3 at, int from) {}

	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
	private final Set<Integer> hit = new HashSet<>();
	private final List<Cloud> clouds = new ArrayList<>();
	private List<BlockPos> ring = List.of();
	private @Nullable BlockPos home, latest, target;
	private @Nullable Player prey;
	private int time, wait = 60, wary = 60, last = -1, combo, lonely;
	private double orbit;
	private boolean scaled;
	private Vec3 speed = Vec3.ZERO, from = Vec3.ZERO, mark = Vec3.ZERO;

	/** Für die Animation auf dem Client: wie flach, gefaltet, starrend und finster sie gerade ist, und die Schräglage in Kurven. */
	public int clientTime;
	public float flat, oFlat, fold, oFold, gaze, oGaze, dark, oDark, bank, oBank, beat, oBeat;

	public NightQueen(EntityType<? extends NightQueen> type, Level level) {
		super(type, level);
		this.xpReward = 400;
		this.noPhysics = true;
		this.setNoGravity(true);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, HEALTH).add(Attributes.ARMOR, 4.0).add(Attributes.ATTACK_DAMAGE, 11.0)
			.add(Attributes.MOVEMENT_SPEED, 0.4).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 64.0);
	}

	/** Die Kokonlaterne auf dem Mondsockel lockt sie herbei. Sie sinkt aus der Nacht herab, alle Laternen des Kreises sind aus. */
	public static @Nullable NightQueen summon(ServerLevel level, BlockPos dais) {
		NightQueen queen = QueenEntities.NIGHT_QUEEN.create(level, EntitySpawnReason.TRIGGERED);
		if (queen == null) return null;
		queen.home = dais;
		queen.findRing(level);
		for (BlockPos p : queen.ring) RingLanternBlock.set(level, p, false);
		double a = queen.random.nextDouble() * Mth.TWO_PI;
		queen.snapTo(dais.getX() + 0.5 + Math.cos(a) * 12, dais.getY() + 18, dais.getZ() + 0.5 + Math.sin(a) * 12, (float) Math.toDegrees(a) + 90, 0);
		level.addFreshEntity(queen);
		queen.voice(QueenSounds.SCREECH, 5.0F, 0.8F);
		return queen;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(STATE, HOVER).define(PHASE, 1);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
		super.onSyncedDataUpdated(key);
		if (!STATE.equals(key)) return;
		this.clientTime = 0;
		this.refreshDimensions();
	}

	@Override
	protected EntityDimensions getDefaultDimensions(Pose pose) {
		return this.isLow() ? FLAT : UPRIGHT;
	}

	public int state() {
		return this.entityData.get(STATE);
	}

	public int phase() {
		return this.entityData.get(PHASE);
	}

	/** Liegt sie am Boden oder streicht flach darüber? */
	public boolean isLow() {
		int s = this.state();
		return s == STUNNED || s == SWOOP || s == DIVE;
	}

	public @Nullable BlockPos home() {
		return this.home;
	}

	public List<BlockPos> ring() {
		return this.ring;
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
		if (this.home == null) this.home = BlockPos.containing(this.getX(), this.ground(level, this.getX(), this.getZ(), this.blockPosition().getY()), this.getZ());
		if (this.ring.isEmpty() || this.tickCount % 100 == 0) this.findRing(level);
		if (!this.scaled) this.scaleToPlayers(level);
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		this.tickClouds(level);
		this.checkPhase(level);
		if (this.wary > 0) this.wary--;
		if (this.prey == null || !valid(this.prey) || this.prey.level() != level || this.flatDistance(this.prey) > 40 || this.tickCount % 60 == 0) this.prey = this.choosePrey(level);
		this.time++;
		if (this.prey == null && this.state() != STUNNED && this.state() != DIVE) {
			this.idle(level);
			return;
		}
		if (this.prey != null) this.lonely = 0;
		if (this.tickCount % 18 == 0 && this.state() != STUNNED && this.state() != DIVE && this.state() != AIM) this.voice(QueenSounds.FLAP, 1.6F, 0.9F + this.random.nextFloat() * 0.2F);
		switch (this.state()) {
			case HOVER -> this.hover(level);
			case AIM -> this.aim(level);
			case DIVE -> this.dive(level);
			case STUNNED -> this.stunned(level);
			case RISE -> this.rise();
			case DUST -> this.dust(level);
			case GAZE -> this.gaze(level);
			case WEAVE -> this.weave(level);
			case GUST -> this.gust(level);
			case SWOOP_AIM -> this.swoopAim(level);
			default -> this.swoop(level);
		}
	}

	static boolean valid(Player p) {
		return p.isAlive() && !p.isCreative() && !p.isSpectator();
	}

	private double flatDistance(Entity e) {
		return e.position().subtract(Vec3.atBottomCenterOf(this.home)).horizontalDistance();
	}

	/** In der Dunkelheit zuerst, wer ein Licht trägt, sonst der Nächste. */
	private @Nullable Player choosePrey(ServerLevel level) {
		return level.getPlayers(p -> valid(p) && this.flatDistance(p) < 40 && Math.abs(p.getY() - this.home.getY()) < 40).stream()
			.min(Comparator.comparingDouble((ServerPlayer p) -> (this.phase() == 3 && SilkLights.carriesLight(p) ? 0 : 1000) + p.distanceTo(this))).orElse(null);
	}

	/** Niemand mehr da: sie kreist noch eine halbe Minute, dann gibt sie die Kokonlaterne zurück und verschwindet. */
	private void idle(ServerLevel level) {
		if (this.state() != HOVER) this.set(HOVER);
		this.circle(8, 0.3);
		if (++this.lonely < 600) return;
		if (level.getBlockState(this.home).is(QueenBlocks.MOON_DAIS)) {
			MoonDaisBlock.sleep(level, this.home);
			level.addFreshEntity(new ItemEntity(level, this.home.getX() + 0.5, this.home.getY() + 1.2, this.home.getZ() + 0.5, new ItemStack(QueenBlocks.COCOON_LANTERN)));
		}
		level.sendParticles(GOLD_DUST, this.getX(), this.getY() + 2.5, this.getZ(), 120, 3, 1.5, 3, 0.02);
		this.discard();
	}

	private void hover(ServerLevel level) {
		this.circle(8.5, this.phase() == 3 ? 0.5 : 0.4);
		// Licht geht vor: brennt eine Laterne, kann sie nicht widerstehen.
		if (this.wary == 0 && this.time > 12) {
			BlockPos lamp = this.lure(level);
			if (lamp != null) {
				this.startDive(lamp);
				return;
			}
		}
		if (this.time < this.wait) return;
		// Spätestens nach drei anderen Angriffen kommt ein Tiefflug.
		if (this.combo-- <= 0 || this.phase() == 3 && SilkLights.carriesLight(this.prey) && this.last != SWOOP_AIM) {
			this.begin(SWOOP_AIM, this.prey);
			return;
		}
		List<Integer> options = new ArrayList<>(List.of(DUST, GAZE, WEAVE));
		if (this.phase() == 2) options.add(GUST);
		options.remove((Integer) this.last);
		this.begin(options.get(this.random.nextInt(options.size())), this.prey);
	}

	/** Beginnt einen bestimmten Angriff; der Spieltest ruft das direkt auf. */
	public void begin(int attack, Player prey) {
		this.last = attack;
		this.prey = prey;
		if (attack == SWOOP_AIM) {
			this.combo = 2 + this.random.nextInt(2);
			this.voice(QueenSounds.SCREECH, 4.0F, 1.0F);
		}
		if (attack == DUST) this.voice(QueenSounds.DUST, 3.0F, 1.0F);
		if (attack == GAZE) this.voice(QueenSounds.GAZE, 4.0F, 1.0F);
		if (attack == WEAVE) this.voice(QueenSounds.WEAVE, 3.0F, 1.0F);
		if (attack == GUST) this.voice(QueenSounds.GUST, 4.0F, 1.0F);
		this.set(attack);
	}

	private void done() {
		this.wait = (this.phase() == 1 ? 60 : this.phase() == 2 ? 45 : 35) + this.random.nextInt(20);
		this.set(HOVER);
	}

	// ---------- Licht ----------
	private void findRing(ServerLevel level) {
		List<BlockPos> found = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(this.home.offset(-16, -2, -16), this.home.offset(16, 8, 16)))
			if (level.getBlockState(p).is(QueenBlocks.RING_LANTERN)) found.add(p.immutable());
		found.sort(Comparator.comparingDouble(p -> Math.atan2(p.getZ() - this.home.getZ(), p.getX() - this.home.getX())));
		this.ring = found;
	}

	private static boolean burns(ServerLevel level, BlockPos p) {
		BlockState s = level.getBlockState(p);
		return s.is(QueenBlocks.RING_LANTERN) && s.getValue(RingLanternBlock.LIT);
	}

	/** Die zuletzt angezündete Laterne, sonst irgendeine, die brennt. */
	private @Nullable BlockPos lure(ServerLevel level) {
		if (this.latest != null && this.ring.contains(this.latest) && burns(level, this.latest)) return this.latest;
		return this.ring.stream().filter(p -> burns(level, p)).min(Comparator.comparingDouble(p -> p.distToCenterSqr(this.position()))).orElse(null);
	}

	/** Eine Laterne wurde angezündet. */
	static void lit(ServerLevel level, BlockPos pos) {
		for (NightQueen q : level.getEntitiesOfClass(NightQueen.class, new AABB(pos).inflate(40), e -> e.isAlive())) q.latest = pos;
	}

	private void startDive(BlockPos lamp) {
		this.target = lamp;
		this.voice(QueenSounds.SCREECH, 5.0F, 1.2F);
		this.set(AIM);
	}

	/** Sie steht in der Luft, faltet die Flügel und zielt. Unter der Laterne zeigt ein Kreis, wo es gefährlich wird. */
	private void aim(ServerLevel level) {
		if (this.target == null || !burns(level, this.target)) {
			this.done();
			return;
		}
		Vec3 lamp = Vec3.atCenterOf(this.target), middle = Vec3.atBottomCenterOf(this.home), out = lamp.subtract(middle).multiply(1, 0, 1).normalize();
		// Anlauf auf der anderen Seite der Arena
		this.fly(middle.add(out.scale(-5)).add(0, ALTITUDE + 2, 0), 0.7, 0.16);
		this.face(lamp, 14);
		double y = this.ground(level, lamp.x, lamp.z, this.home.getY()) + 0.1;
		for (int i = 0; i < 12; i++) {
			double a = i * Math.PI / 6 + this.time * 0.06;
			level.sendParticles(PALE_DUST, lamp.x + Math.cos(a) * CRASH, y, lamp.z + Math.sin(a) * CRASH, 1, 0.05, 0.02, 0.05, 0);
		}
		if (this.time < (this.phase() == 1 ? 40 : 32)) return;
		this.from = this.position();
		this.mark = lamp.subtract(out.scale(1.3)).subtract(0, 0.9, 0);
		this.voice(QueenSounds.DIVE, 5.0F, 1.0F);
		this.set(DIVE);
	}

	private void dive(ServerLevel level) {
		int length = Math.max(8, (int) (this.from.distanceTo(this.mark) / 1.35));
		double f = Math.min(1, (double) this.time / length);
		f = f * f * (2 - f);
		// Vom Scheitelpunkt fällt sie in einem Bogen hinein.
		this.setPos(this.from.lerp(this.mark, f).add(0, Math.sin(f * Math.PI) * 1.2, 0));
		this.face(this.mark, 30);
		level.sendParticles(GOLD_DUST, this.getX(), this.getY() + 1, this.getZ(), 4, 0.6, 0.4, 0.6, 0);
		if (this.time < length) return;
		this.crash(level);
	}

	private void crash(ServerLevel level) {
		Vec3 lamp = this.target == null ? this.mark : Vec3.atCenterOf(this.target);
		if (this.target != null && burns(level, this.target)) RingLanternBlock.set(level, this.target, false);
		this.target = this.latest = null;
		level.playSound(null, lamp.x, lamp.y, lamp.z, QueenSounds.CRASH, this.getSoundSource(), 4.0F, 1.0F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, QueenBlocks.RING_LANTERN.defaultBlockState()), lamp.x, lamp.y, lamp.z, 40, 0.5, 0.5, 0.5, 0.1);
		level.sendParticles(GOLD_DUST, lamp.x, lamp.y - 1, lamp.z, 90, 1.6, 1.2, 1.6, 0.05);
		double floor = this.ground(level, lamp.x, lamp.z, this.home.getY());
		for (LivingEntity e : this.victims(level, new AABB(lamp.x, floor, lamp.z, lamp.x, lamp.y, lamp.z).inflate(CRASH, 1, CRASH)))
			if (e.position().subtract(lamp).horizontalDistance() < CRASH + 0.3) this.strike(level, e, 11, 0.5, 0.35);
		this.speed = Vec3.ZERO;
		this.set(STUNNED);
	}

	/** Benommen: sie rutscht von der Laterne nach innen und liegt fünfeinhalb Sekunden am Boden. */
	private void stunned(ServerLevel level) {
		Vec3 in = Vec3.atBottomCenterOf(this.home).subtract(this.position()).multiply(1, 0, 1);
		if (this.time < 9 && in.length() > 5) this.setPos(this.position().add(in.normalize().scale(0.3)));
		double floor = this.ground(level, this.getX(), this.getZ(), this.home.getY());
		this.setPos(this.getX(), Math.max(floor, this.getY() - 0.12 * this.time), this.getZ());
		if (this.tickCount % 6 == 0) level.sendParticles(PALE_DUST, this.getX(), this.getY() + 2.2, this.getZ(), 3, 0.8, 0.2, 0.8, 0);
		if (this.time < STUN_TIME) return;
		// Danach ist sie eine Weile auf der Hut, sonst käme man nie wieder in Gefahr.
		this.wary = this.phase() == 1 ? 180 : this.phase() == 2 ? 150 : 120;
		this.voice(QueenSounds.GUST, 3.0F, 1.2F);
		this.set(RISE);
	}

	private void rise() {
		this.fly(new Vec3(this.getX(), this.home.getY() + ALTITUDE, this.getZ()).lerp(Vec3.atBottomCenterOf(this.home).add(0, ALTITUDE, 0), 0.3), 0.5, 0.12);
		if (this.time >= 26) this.done();
	}

	// ---------- Angriffe ----------
	/** Sie schlägt über dem Spieler mit den Flügeln; erst rieselt der Staub, dann steht die Wolke. */
	private void dust(ServerLevel level) {
		Vec3 at = this.prey.position();
		this.fly(new Vec3(at.x, this.home.getY() + ALTITUDE, at.z).add(Vec3.directionFromRotation(0, this.getYRot()).scale(-3)), 0.5, 0.14);
		this.face(at, 9);
		int every = 26, count = this.phase();
		if (this.time >= 12 && (this.time - 12) % every == 0 && (this.time - 12) / every < count) this.clouds.add(new Cloud(new Vec3(at.x, this.ground(level, at.x, at.z, this.home.getY()), at.z), this.tickCount));
		if (this.time > 24 + every * count) this.done();
	}

	private void tickClouds(ServerLevel level) {
		this.clouds.removeIf(c -> {
			int age = this.tickCount - c.from;
			double r = 3.2;
			if (age < 28) {
				// Ankündigung: feine Fäden Goldstaub fallen herab.
				for (int i = 0; i < 5; i++) {
					double a = this.random.nextDouble() * Mth.TWO_PI, d = Math.sqrt(this.random.nextDouble()) * r;
					level.sendParticles(PALE_DUST, c.at.x + Math.cos(a) * d, c.at.y + 6 - age * 0.18, c.at.z + Math.sin(a) * d, 1, 0.05, 0.5, 0.05, 0);
				}
				return false;
			}
			if (age % 2 == 0) {
				level.sendParticles(GOLD_DUST, c.at.x, c.at.y + 1.2, c.at.z, 14, r * 0.45, 0.8, r * 0.45, 0);
				for (int i = 0; i < 6; i++) {
					double a = i * Math.PI / 3 + age * 0.03;
					level.sendParticles(GOLD_DUST, c.at.x + Math.cos(a) * r, c.at.y + 0.2, c.at.z + Math.sin(a) * r, 1, 0.1, 0.1, 0.1, 0);
				}
			}
			if (age % 10 == 0) for (LivingEntity e : this.victims(level, new AABB(c.at, c.at.add(0, 3, 0)).inflate(r, 0, r))) {
				if (e.position().subtract(c.at).horizontalDistance() > r) continue;
				e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1), this);
				// Kurze Stöße: die Sicht pulsiert dunkler, wird aber nie ganz schwarz.
				if (!e.hasEffect(MobEffects.DARKNESS)) e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 34, 0), this);
				if (age % 20 == 0) e.hurtServer(level, this.damageSources().indirectMagic(this, this), 1.5F);
			}
			return age > 170;
		});
	}

	/** Die Flügelaugen reißen auf. Nur wer hinsieht, wird verwirrt; wegsehen genügt. */
	private void gaze(ServerLevel level) {
		Vec3 middle = Vec3.atBottomCenterOf(this.home), away = middle.subtract(this.prey.position()).multiply(1, 0, 1);
		away = away.lengthSqr() < 1 ? new Vec3(1, 0, 0) : away.normalize();
		this.fly(middle.add(away.scale(4)).add(0, 2.6, 0), 0.5, 0.14);
		this.face(this.prey.position(), 12);
		if (this.time >= GAZE_OPEN && this.time % 8 == 0) for (ServerPlayer p : level.getPlayers(p -> valid(p) && this.flatDistance(p) < 40)) {
			if (!this.isSeenBy(p)) continue;
			// Der erste Blick warnt mit einem Flimmern, wer weiter hinsieht, verliert die Orientierung.
			if (this.hit.add(p.getId())) p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 60, 0), this);
			else {
				p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 160, 0), this);
				p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 0), this);
				p.hurtServer(level, this.damageSources().indirectMagic(this, this), 2);
			}
		}
		if (this.time > GAZE_END) this.done();
	}

	/** Schaut dieser Spieler sie an? */
	public boolean isSeenBy(Player p) {
		Vec3 to = this.position().add(0, 3, 0).subtract(p.getEyePosition());
		return p.getLookAngle().dot(to.normalize()) > Math.max(0.8, 1 - 9 / Math.max(1, to.lengthSqr())) && p.hasLineOfSight(this);
	}

	/** Fäden von Laterne zu Laterne, immer in der Nähe eines Spielers vorbei. Das Glitzern übernimmt der Faden selbst. */
	private void weave(ServerLevel level) {
		this.circle(7, 0.3);
		if (this.time % 14 == 6 && this.time / 14 <= this.phase()) this.spin(level);
		if (this.time > 70) this.done();
	}

	private void spin(ServerLevel level) {
		List<Vec3> posts = new ArrayList<>();
		for (BlockPos p : this.ring) posts.add(Vec3.atBottomCenterOf(p));
		if (posts.size() < 4) for (int i = 0; i < 8; i++) posts.add(Vec3.atBottomCenterOf(this.home).add(Math.cos(i * Math.PI / 4) * 12, 0, Math.sin(i * Math.PI / 4) * 12));
		Vec3 near = this.prey.position();
		double best = 1e9;
		Vec3 a = null, b = null;
		for (int i = 0; i < 14; i++) {
			int k = this.random.nextInt(posts.size()), n = posts.size(), step = 2 + this.random.nextInt(Math.max(1, n - 3));
			Vec3 p = posts.get(k), q = posts.get((k + step) % n), way = q.subtract(p).multiply(1, 0, 1);
			if (way.lengthSqr() < 9) continue;
			double t = Math.clamp(near.subtract(p).multiply(1, 0, 1).dot(way) / way.lengthSqr(), 0, 1), d = p.add(way.scale(t)).subtract(near).horizontalDistance();
			if (d >= best) continue;
			best = d;
			a = p;
			b = q;
		}
		if (a == null) return;
		double y = this.home.getY() + SilkThread.HEIGHT;
		SilkThread.span(level, this, new Vec3(a.x, y, a.z), new Vec3(b.x, y, b.z));
	}

	/** Ab der zweiten Phase: ein Windstoß weht die Laternen aus, dann kommen die Falter. */
	private void gust(ServerLevel level) {
		this.fly(Vec3.atBottomCenterOf(this.home).add(0, 4.5, 0), 0.5, 0.14);
		this.setYRot(this.getYRot() + 3);
		this.face(this.position().add(Vec3.directionFromRotation(0, this.getYRot())), 5);
		if (this.time == 32) {
			for (BlockPos p : this.ring) if (burns(level, p)) RingLanternBlock.set(level, p, false);
			for (int i = 0; i < 48; i++) {
				double a = i * Math.PI / 24;
				level.sendParticles(ParticleTypes.CLOUD, this.home.getX() + 0.5 + Math.cos(a) * 2, this.home.getY() + 1.5, this.home.getZ() + 0.5 + Math.sin(a) * 2, 0, Math.cos(a), 0.05, Math.sin(a), 0.7);
			}
			// Nur ein kleiner Schubs: ringsum ist die Leere.
			for (LivingEntity e : this.victims(level, new AABB(this.home).inflate(ARENA, 6, ARENA))) if (e instanceof Player p && this.flatDistance(p) < 8) {
				Vec3 out = p.position().subtract(Vec3.atBottomCenterOf(this.home)).multiply(1, 0, 1);
				p.setDeltaMovement(out.lengthSqr() < 0.01 ? Vec3.ZERO : out.normalize().scale(0.45).add(0, 0.2, 0));
				p.needsSync = true;
			}
			this.callMoths(level);
		}
		if (this.time > 50) this.done();
	}

	private void callMoths(ServerLevel level) {
		int here = level.getEntitiesOfClass(NightMoth.class, new AABB(this.home).inflate(32), e -> e.isAlive()).size();
		for (int i = here; i < 4; i++) {
			NightMoth moth = QueenEntities.NIGHT_MOTH.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (moth == null) return;
			double a = this.random.nextDouble() * Mth.TWO_PI;
			moth.snapTo(this.home.getX() + 0.5 + Math.cos(a) * 9, this.home.getY() + 6, this.home.getZ() + 0.5 + Math.sin(a) * 9, 0, 0);
			moth.serve(this);
			level.addFreshEntity(moth);
		}
	}

	/** Tiefflug: Schrei, eine Staubspur zeigt die Bahn, dann streicht sie dicht über dem Boden durch. */
	private void swoopAim(ServerLevel level) {
		Vec3 middle = Vec3.atBottomCenterOf(this.home);
		int length = this.phase() == 3 ? 26 : 34;
		Vec3 back = this.position().subtract(this.prey.position()).multiply(1, 0, 1);
		back = back.lengthSqr() < 1 ? new Vec3(1, 0, 0) : back.normalize();
		if (this.time < length * 0.6) {
			Vec3 start = this.prey.position().add(back.scale(11));
			this.fly(this.inside(new Vec3(start.x, this.home.getY() + 3.5, start.z)), 0.75, 0.18);
			Vec3 way = this.prey.position().subtract(this.position()).multiply(1, 0, 1), d = way.lengthSqr() < 1 ? Vec3.directionFromRotation(0, this.getYRot()) : way.normalize();
			Vec3 end = this.inside(this.prey.position().add(d.scale(9)));
			this.mark = new Vec3(end.x, middle.y, end.z);
		} else this.fly(this.position(), 0.2, 0.3);
		this.face(this.mark, 16);
		if (this.time > length * 0.4 && this.time % 2 == 0) for (int i = 1; i < 16; i++) {
			Vec3 p = this.position().lerp(this.mark, i / 16.0);
			level.sendParticles(PALE_DUST, p.x, this.ground(level, p.x, p.z, this.home.getY()) + 0.3, p.z, 1, 0.5, 0.05, 0.5, 0);
		}
		if (this.time < length) return;
		this.from = this.position();
		this.voice(QueenSounds.DIVE, 4.0F, 1.2F);
		this.set(SWOOP);
	}

	private void swoop(ServerLevel level) {
		double way = this.mark.subtract(this.from).horizontalDistance();
		int length = Math.max(10, (int) (way / (this.phase() == 3 ? 0.95 : 0.8)));
		double f = Math.min(1, (double) this.time / length), low = this.ground(level, this.getX(), this.getZ(), this.home.getY()) + 0.25;
		double y = f < 0.3 ? Mth.lerp(f / 0.3, this.from.y, low) : low;
		Vec3 at = this.from.lerp(this.mark, f);
		this.setPos(at.x, y, at.z);
		this.face(this.mark.add(this.mark.subtract(this.from)), 20);
		if (this.time % 2 == 0) level.sendParticles(GOLD_DUST, at.x, y + 0.5, at.z, 5, 1.6, 0.2, 1.6, 0);
		for (LivingEntity e : this.victims(level, this.getBoundingBox().inflate(0.4, 0.2, 0.4))) if (this.hit.add(e.getId())) this.strike(level, e, this.phase() == 3 ? 11 : 9, 0.6, 0.35);
		if (this.time < length) return;
		this.speed = this.mark.subtract(this.from).multiply(1, 0, 1).normalize().scale(0.35).add(0, 0.25, 0);
		// Im Dunkeln wendet sie noch einmal, wenn jemand ein Licht trägt.
		if (this.phase() == 3 && this.prey != null && this.last == SWOOP_AIM && SilkLights.carriesLight(this.prey)) {
			this.begin(SWOOP_AIM, this.prey);
			this.last = SWOOP;
		} else this.done();
	}

	// ---------- Bewegung ----------
	/** Höhe des Bodens; über der Leere zählt die Höhe der Arena. */
	private double ground(ServerLevel level, double x, double z, int around) {
		BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
		for (int y = around + 1; y > around - 5; y--) if (level.getBlockState(p.set(Mth.floor(x), y, Mth.floor(z))).isCollisionShapeFullBlock(level, p)) return y + 1;
		return around;
	}

	private Vec3 inside(Vec3 at) {
		Vec3 middle = Vec3.atBottomCenterOf(this.home), out = at.subtract(middle).multiply(1, 0, 1);
		return out.length() < ARENA - 2 ? at : middle.add(out.normalize().scale(ARENA - 2)).with(net.minecraft.core.Direction.Axis.Y, at.y);
	}

	private void circle(double radius, double pace) {
		Vec3 middle = Vec3.atBottomCenterOf(this.home);
		this.orbit = Math.atan2(this.getZ() - middle.z, this.getX() - middle.x) + 0.55;
		Vec3 to = middle.add(Math.cos(this.orbit) * radius, ALTITUDE + Math.sin(this.tickCount * 0.05) * 1.2, Math.sin(this.orbit) * radius);
		this.fly(to, pace, 0.1);
		// Meist fliegt sie vorwärts, ab und zu blickt sie auf ihre Beute.
		this.face(this.prey != null && this.tickCount % 160 > 90 ? this.prey.position() : this.position().add(this.speed), 7);
	}

	/** Fliegt weich auf ein Ziel zu: die Geschwindigkeit ändert sich nur allmählich. */
	private void fly(Vec3 to, double pace, double turn) {
		Vec3 way = to.subtract(this.position());
		double far = way.length();
		Vec3 want = far < 0.05 ? Vec3.ZERO : way.scale(Math.min(pace, far * 0.2) / far);
		this.speed = this.speed.lerp(want, turn);
		this.setPos(this.position().add(this.speed));
	}

	private void face(Vec3 at, float turn) {
		if (at.subtract(this.position()).horizontalDistanceSqr() < 0.0001) return;
		float yaw = (float) Math.toDegrees(Math.atan2(this.getX() - at.x, at.z - this.getZ()));
		this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, turn));
		this.setYBodyRot(this.getYRot());
		this.setYHeadRot(this.getYRot());
	}

	/** Bewegt wird sie nur von sich selbst, nie von Schwerkraft oder Rückstoß. */
	@Override
	public void travel(Vec3 input) {
		this.setDeltaMovement(Vec3.ZERO);
	}

	@Override
	protected BodyRotationControl createBodyControl() {
		return new BodyRotationControl(this) {
			@Override
			public void clientTick() {
				NightQueen.this.yBodyRot = NightQueen.this.yHeadRot = NightQueen.this.getYRot();
			}
		};
	}

	private void checkPhase(ServerLevel level) {
		float left = this.getHealth() / this.getMaxHealth();
		int now = left < 1 / 3.0F ? 3 : left < 2 / 3.0F ? 2 : 1;
		if (now <= this.phase()) return;
		this.entityData.set(PHASE, now);
		this.voice(QueenSounds.SCREECH, 6.0F, 0.7F);
		if (now == 2) this.callMoths(level);
		// Benommen bleibt sie benommen, sonst antwortet sie gleich mit dem Windstoß.
		if (now == 3) {
			for (BlockPos p : this.ring) if (burns(level, p)) RingLanternBlock.set(level, p, false);
			this.wary = Math.max(this.wary, 80);
		} else if (this.state() == HOVER && this.prey != null) this.begin(GUST, this.prey);
		this.updateBar();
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
		// Am Rand stößt sie nach innen, damit niemand in die Leere fällt.
		Vec3 middle = Vec3.atBottomCenterOf(this.home), out = this.flatDistance(e) > 8 ? middle.subtract(e.position()).multiply(1, 0, 1) : e.position().subtract(this.position()).multiply(1, 0, 1);
		out = out.lengthSqr() < 0.01 ? Vec3.ZERO : out.normalize().scale(push);
		e.setDeltaMovement(out.x, up, out.z);
		e.needsSync = true;
	}

	private void voice(SoundEvent sound, float volume, float pitch) {
		this.level().playSound(null, this.getX(), this.getY() + 3, this.getZ(), sound, this.getSoundSource(), volume, pitch);
	}

	private void updateBar() {
		this.bossEvent.setName(this.hasCustomName() ? this.getDisplayName() : Component.translatable("entity.lostchapters.night_queen"));
		this.bossEvent.setColor(this.phase() == 3 ? BossEvent.BossBarColor.YELLOW : BossEvent.BossBarColor.WHITE);
		// In der letzten Phase wird die Welt etwas dunkler, wie beim Wither.
		this.bossEvent.setDarkenScreen(this.phase() == 3);
	}

	// ---------- Rest ----------
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurtServer(level, source, amount);
		if (source.getEntity() == null) return false;
		// In der Luft fängt der Pelz viel ab, Pfeile noch mehr.
		if (this.state() != STUNNED) amount *= source.is(DamageTypeTags.IS_PROJECTILE) ? 0.4F : 0.6F;
		return super.hurtServer(level, source, amount);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (!(this.level() instanceof ServerLevel level) || this.home == null) return;
		this.set(STUNNED);
		for (NightMoth m : level.getEntitiesOfClass(NightMoth.class, new AABB(this.home).inflate(40), e -> e.isAlive())) m.fade(level);
		for (SilkThread t : level.getEntitiesOfClass(SilkThread.class, new AABB(this.home).inflate(40))) t.discard();
		// Zum Schluss gehen alle Laternen des Kreises wieder an.
		for (BlockPos p : this.ring) RingLanternBlock.set(level, p, true);
	}

	/** Sie trudelt zu Boden und zerfällt zu Goldstaub. */
	@Override
	protected void tickDeath() {
		this.deathTime++;
		if (!(this.level() instanceof ServerLevel level)) return;
		if (this.home != null) this.setPos(this.getX(), Math.max(this.ground(level, this.getX(), this.getZ(), this.home.getY()), this.getY() - 0.02 * this.deathTime), this.getZ());
		if (this.deathTime % 3 == 0) level.sendParticles(GOLD_DUST, this.getX(), this.getY() + 1, this.getZ(), 6 + this.deathTime / 2, 1 + this.deathTime * 0.03, 0.5, 1 + this.deathTime * 0.03, 0.02);
		if (this.deathTime < 80 || this.isRemoved()) return;
		level.broadcastEntityEvent(this, (byte) 60);
		this.remove(Entity.RemovalReason.KILLED);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide()) return;
		this.clientTime++;
		int s = this.state();
		this.oFlat = this.flat;
		this.oFold = this.fold;
		this.oGaze = this.gaze;
		this.oDark = this.dark;
		this.oBank = this.bank;
		this.oBeat = this.beat;
		boolean dead = this.isDeadOrDying();
		this.flat = Mth.lerp(0.22F, this.flat, s == STUNNED || s == SWOOP || s == DIVE || dead ? 1 : 0);
		this.fold = Mth.lerp(0.25F, this.fold, s == DIVE ? 1 : s == AIM && this.clientTime > 18 ? 0.8F : 0);
		this.gaze = Mth.lerp(0.2F, this.gaze, s == GAZE && this.clientTime > 8 && this.clientTime < GAZE_END ? 1 : 0);
		this.dark = Mth.lerp(0.05F, this.dark, this.phase() == 3 && !dead ? 1 : 0);
		this.bank = Mth.lerp(0.15F, this.bank, Math.clamp(Mth.wrapDegrees(this.getYRot() - this.yRotO) * 3, -22, 22));
		this.beat += s == DUST || s == GUST ? 0.55F : s == SWOOP ? 0.25F : s == RISE ? 0.5F : 0.33F;
	}

	/** Die Flügel sind viel größer als der Körper: Licht von der Mitte nehmen. */
	@Override
	public Vec3 getLightProbePosition(float partial) {
		return this.getPosition(partial).add(0, 2.5, 0);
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
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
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
	public SoundSource getSoundSource() {
		return SoundSource.HOSTILE;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return QueenSounds.AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return QueenSounds.HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return QueenSounds.DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 3.0F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Phase", this.phase());
		output.putInt("Wary", this.wary);
		output.putBoolean("Scaled", this.scaled);
		if (this.home != null) output.store("Home", BlockPos.CODEC, this.home);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(PHASE, Math.clamp(input.getIntOr("Phase", 1), 1, 3));
		this.wary = input.getIntOr("Wary", 60);
		this.scaled = input.getBooleanOr("Scaled", false);
		this.home = input.read("Home", BlockPos.CODEC).orElse(null);
		this.updateBar();
	}
}
