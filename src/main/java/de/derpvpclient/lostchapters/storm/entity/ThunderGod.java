package de.derpvpclient.lostchapters.storm.entity;

import de.derpvpclient.lostchapters.storm.DrumColor;
import de.derpvpclient.lostchapters.storm.StormAdvancements;
import de.derpvpclient.lostchapters.storm.StormEntities;
import de.derpvpclient.lostchapters.storm.StormSounds;
import de.derpvpclient.lostchapters.storm.StormWeather;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.core.BlockPos;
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
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Der Donnergott: ein Riese aus Gewitterwolken mit einem Bogen aus vier Trommeln auf dem Rücken. Jeder Angriff gehört zu einer Trommel:
 * zwei Schläge kündigen ihn an, der dritte trifft. Wer die Töne kennt, kann jedem Angriff ausweichen.
 * <ul>
 * <li>Blau: ein Blitzring läuft über den Boden. Überspringen!</li>
 * <li>Gelb: ein Spieler wird aufgeladen, dort schlägt der Blitz ein. Steht ein Blitzableiter in der Nähe, geht der Blitz in ihn.</li>
 * <li>Rot: er schleudert seinen Keil, ein Blitz folgt ihm auf gerader Linie.</li>
 * <li>Grün: eine Böe stößt alle weg, die nicht hinter festen Blöcken stehen.</li>
 * <li>Schlägt ein Spieler auf den geladenen Blitzableiter, springt der Blitz zurück: der Gott ist betäubt und eine Trommel zerbricht.</li>
 * <li>Unter zwei Dritteln läuft er und schlägt zwei Trommeln nacheinander. Unter einem Drittel fällt der Bogen ab, dann schlägt er mit den Fäusten
 * immer schneller auf den Boden.</li>
 * </ul>
 */
public class ThunderGod extends Monster {
	public static final int BLUE = 0, YELLOW = 1, RED = 2, GREEN = 3, POUND = 4, CALL = 5;
	private static final int ATTACK_EVENT = 80;
	private static final int[] POUND_TIMES = {18, 32, 44, 54, 62, 69};
	private static final int STUN = 100, ROD_RANGE = 9, ROD_CHARGE = 200;
	private static final EntityDataAccessor<Integer> BROKEN = SynchedEntityData.defineId(ThunderGod.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(ThunderGod.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> STUNNED = SynchedEntityData.defineId(ThunderGod.class, EntityDataSerializers.BOOLEAN);

	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
	private final Map<BlockPos, Integer> chargedRods = new HashMap<>();
	private int attack = -1, lastAttack = -1, attackTime, pause = 60, stun;
	private boolean second, scaled;
	private @Nullable LivingEntity marked;
	private Vec3 aimPos = Vec3.ZERO, aimDir = new Vec3(0, 0, 1);

	/** Für die Animation auf dem Client. */
	public int clientAttack = -1, clientTime;
	public float stunAmount, oStunAmount;

	public ThunderGod(EntityType<? extends ThunderGod> type, Level level) {
		super(type, level);
		this.xpReward = 300;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 400.0).add(Attributes.ARMOR, 8.0).add(Attributes.ATTACK_DAMAGE, 10.0)
			.add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.STEP_HEIGHT, 1.5);
	}

	/** Ein Schlag auf einen geladenen Blitzableiter schickt den Blitz zurück. */
	public static void init() {
		AttackBlockCallback.EVENT.register((player, level, hand, pos, side) -> {
			if (!(level instanceof ServerLevel server) || !(server.getBlockState(pos).getBlock() instanceof LightningRodBlock)) return InteractionResult.PASS;
			for (ThunderGod god : server.getEntitiesOfClass(ThunderGod.class, new AABB(pos).inflate(64))) if (god.discharge(server, pos, player)) return InteractionResult.SUCCESS;
			return InteractionResult.PASS;
		});
	}

	/** Die Trommel ruft ihn: er steigt aus dem Blitz. */
	public static @Nullable ThunderGod summon(ServerLevel level, Vec3 at) {
		ThunderGod god = StormEntities.THUNDER_GOD.create(level, EntitySpawnReason.TRIGGERED);
		if (god == null) return null;
		god.snapTo(at.x, at.y, at.z, 0, 0);
		level.addFreshEntity(god);
		god.playSound(StormSounds.GOD_THUNDER, 6.0F, 0.7F);
		level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 2, at.z, 120, 1.6, 2.0, 1.6, 0.08);
		return god;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Monster.class));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(BROKEN, 0).define(PHASE, 1).define(STUNNED, false);
	}

	public boolean isBroken(int drum) {
		return (this.entityData.get(BROKEN) >> drum & 1) == 1;
	}

	/** 1 bis 3. */
	public int phase() {
		return this.entityData.get(PHASE);
	}

	public boolean isStunned() {
		return this.entityData.get(STUNNED);
	}

	/** Ticks zwischen zwei Schlägen. Auch der Client rechnet damit, die Phase ist abgeglichen. */
	public static int beat(int phase) {
		return phase == 1 ? 15 : phase == 2 ? 12 : 11;
	}

	/** Zeitpunkte der Schläge eines Angriffs. */
	public static int[] times(int attack, int phase) {
		int b = beat(phase);
		return attack == POUND ? POUND_TIMES : new int[] {b, 2 * b, 3 * b};
	}

	// ---------- Ablauf ----------
	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		if (!this.scaled) this.scaleToPlayers(level);
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		this.tickRods(level);
		this.checkPhase(level);
		if (this.stun > 0) {
			this.getNavigation().stop();
			if (--this.stun == 0) {
				this.entityData.set(STUNNED, false);
				this.pause = 20;
			}
			return;
		}
		LivingEntity target = this.getTarget();
		if (this.attack >= 0) {
			this.tickAttack(level);
			return;
		}
		if (target == null || !target.isAlive()) return;
		this.face(target.position());
		if (this.phase() >= 2 && this.distanceTo(target) > 5.0F) {
			if (this.tickCount % 10 == 0) this.getNavigation().moveTo(target, 1.0);
		} else this.getNavigation().stop();
		if (this.phase() == 1) this.getNavigation().stop();
		if (this.getNavigation().isInProgress() && this.tickCount % 12 == 0) this.playSound(StormSounds.GOD_STEP, 1.6F, 0.9F + this.random.nextFloat() * 0.2F);
		if (--this.pause > 0 || this.distanceTo(target) > 32.0F) return;
		List<Integer> options = this.options(target);
		if (options.size() > 1) options.remove((Integer) this.lastAttack);
		if (!options.isEmpty()) this.startAttack(level, options.get(this.random.nextInt(options.size())), target);
	}

	/** Mehr Leben, wenn mehrere Spieler kämpfen: 40 % je weiterem Spieler. */
	private void scaleToPlayers(ServerLevel level) {
		this.scaled = true;
		int extra = Math.min(5, level.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(this) < 48 * 48).size() - 1);
		if (extra <= 0) return;
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400.0 * (1 + 0.4 * extra));
		this.setHealth(this.getMaxHealth());
	}

	private List<Integer> options(LivingEntity target) {
		double d = this.distanceTo(target);
		List<Integer> options = new ArrayList<>();
		if (this.phase() == 3) {
			if (d < 14) options.add(POUND);
			options.add(CALL);
			return options;
		}
		if (!this.isBroken(BLUE) && d < 13) options.add(BLUE);
		if (!this.isBroken(YELLOW)) options.add(YELLOW);
		if (!this.isBroken(RED) && d < 20) options.add(RED);
		if (!this.isBroken(GREEN) && d < 13) options.add(GREEN);
		// Ist nur noch eine Nahtrommel übrig, schlägt er sie trotzdem.
		if (options.isEmpty()) for (int i = 0; i < 4; i++) if (!this.isBroken(i)) options.add(i);
		return options;
	}

	/** Beginnt einen bestimmten Angriff; der Spieltest ruft das direkt auf. */
	public void startAttack(ServerLevel level, int attack, LivingEntity target) {
		this.attack = attack;
		this.lastAttack = attack;
		this.attackTime = 0;
		this.marked = target;
		this.aim(target);
		this.getNavigation().stop();
		level.broadcastEntityEvent(this, (byte) (ATTACK_EVENT + attack));
	}

	private void aim(LivingEntity target) {
		this.aimPos = target.position();
		Vec3 flat = new Vec3(target.getX() - this.getX(), 0, target.getZ() - this.getZ());
		if (flat.lengthSqr() > 0.01) this.aimDir = flat.normalize();
	}

	private void face(Vec3 at) {
		float yaw = (float) Math.toDegrees(Math.atan2(this.getX() - at.x, at.z - this.getZ()));
		this.setYRot(Mth.approachDegrees(this.getYRot(), yaw, 8.0F));
		this.setYBodyRot(this.getYRot());
		this.setYHeadRot(this.getYRot());
	}

	private void tickAttack(ServerLevel level) {
		this.getNavigation().stop();
		this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
		int[] times = times(this.attack, this.phase());
		int t = ++this.attackTime, last = times[times.length - 1];
		// Bis zum zweiten Schlag verfolgt er das Ziel, danach steht die Stelle fest: Zeit zum Ausweichen.
		if (t <= times[1] && this.marked != null && this.marked.isAlive()) this.aim(this.marked);
		this.face(this.position().add(this.aimDir));
		this.warn(level, t, times);
		for (int i = 0; i < times.length; i++) {
			if (t != times[i]) continue;
			this.playSound(StormSounds.DRUMS[this.attack < 4 ? this.attack : this.attack == POUND ? BLUE : YELLOW], 4.0F, this.attack == POUND ? 0.8F : 1.0F);
			if (this.attack == POUND) this.pound(level);
			else if (t == last) this.fire(level, this.attack);
			// Jeder letzte Schlag ist ein Donner: die Tempelwachen rücken einen Zug vor.
			if (t == last) TempleGuard.onThunder(level, this.position());
		}
		if (t < last + 8) return;
		this.attack = -1;
		if (this.phase() == 2 && !this.second && this.getTarget() != null) {
			// Zwei Trommeln direkt nacheinander.
			this.second = true;
			this.pause = 1;
		} else {
			this.second = false;
			this.pause = this.phase() == 1 ? 45 : 40;
		}
	}

	/** Zeigt, wo es gleich einschlägt. */
	private void warn(ServerLevel level, int t, int[] times) {
		if (this.attack == YELLOW || this.attack == CALL) {
			if (t < times[1] && this.marked != null) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.marked.getX(), this.marked.getY(0.5), this.marked.getZ(), 3, 0.35, 0.6, 0.35, 0.02);
			else if (t >= times[1] && t < times[2]) for (int i = 0; i < 10; i++) {
				double a = (i + t * 0.3) * Math.PI / 5;
				level.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.aimPos.x + Math.cos(a) * 2.5, this.aimPos.y + 0.15, this.aimPos.z + Math.sin(a) * 2.5, 1, 0, 0, 0, 0);
			}
		} else if (this.attack == RED && t >= times[1] && t < times[2] && t % 2 == 0) {
			Vec3 end = this.lineEnd(level), start = this.position().add(0, 0.2, 0);
			for (double f = 0.1; f <= 1; f += 0.05) {
				Vec3 p = start.lerp(end, f);
				level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.1, p.z, 1, 0.05, 0.02, 0.05, 0);
			}
		} else if (this.attack == GREEN && t % 3 == 0) {
			double a = this.random.nextDouble() * Math.PI * 2, r = 5 + this.random.nextDouble() * 4;
			for (int i = 0; i < 6; i++, a += Math.PI / 3)
				level.sendParticles(ParticleTypes.CLOUD, this.getX() + Math.cos(a) * r, this.getY() + 1.5, this.getZ() + Math.sin(a) * r, 0, -Math.cos(a), 0, -Math.sin(a), 0.5);
		}
	}

	/** Ende der Keillinie: 18 Blöcke weit oder bis zum ersten festen Block in Brusthöhe. */
	private Vec3 lineEnd(ServerLevel level) {
		Vec3 from = this.position().add(0, 1.2, 0);
		HitResult hit = level.clip(new ClipContext(from, from.add(this.aimDir.scale(18)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
		return hit.getLocation().subtract(0, 1.0, 0);
	}

	private void pound(ServerLevel level) {
		Vec3 at = this.position().add(this.aimDir.scale(1.5));
		StormEffect.ring(level, at, 13, 8.0F, this);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockStateOn().isAir() ? Blocks.STONE.defaultBlockState() : this.getBlockStateOn()), at.x, at.y + 0.1, at.z, 30, 1.2, 0.1, 1.2, 0.1);
	}

	private void fire(ServerLevel level, int attack) {
		switch (attack) {
			case BLUE -> StormEffect.ring(level, this.position(), 15, 9.0F, this);
			case YELLOW, CALL -> {
				BlockPos rod = this.findRod(level, BlockPos.containing(this.aimPos));
				Vec3 at = rod == null ? this.aimPos : Vec3.atBottomCenterOf(rod).add(0, 0.9, 0);
				StormEffect.line(level, at, at.add(this.random.nextInt(9) - 4, 40, this.random.nextInt(9) - 4), 2.2F);
				this.sound(level, at, StormSounds.GOD_THUNDER, 4.0F, 1.0F);
				if (rod != null) {
					if (level.getBlockState(rod).getBlock() instanceof LightningRodBlock block) block.onLightningStrike(level.getBlockState(rod), level, rod);
					this.chargedRods.put(rod, ROD_CHARGE);
					return;
				}
				level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.5, at.z, 40, 1.0, 0.4, 1.0, 0.3);
				// Wer daneben steht, bekommt den Blitz auch ab: Aufgeladene halten Abstand zu ihren Freunden.
				for (LivingEntity e : this.victims(level, new AABB(at, at).inflate(2.5, 2.0, 2.5))) if (e.position().subtract(at).horizontalDistance() < 2.6) this.zap(level, e, 11.0F, Vec3.ZERO);
			}
			case RED -> {
				Vec3 start = this.position().add(0, 0.2, 0), end = this.lineEnd(level);
				StormEffect.line(level, this.position().add(this.aimDir.scale(1.6)).add(0, 2.6, 0), end.add(0, 0.5, 0), 1.6F);
				ThrownWedge.prop(level, end.add(0, 0.4, 0), this.aimDir);
				this.playSound(StormSounds.GOD_THUNDER, 2.0F, 1.2F);
				for (LivingEntity e : this.victims(level, new AABB(start, end).inflate(1.5, 3.0, 1.5))) {
					Vec3 rel = e.position().subtract(this.position());
					double along = rel.dot(this.aimDir), side = Math.abs(rel.x * this.aimDir.z - rel.z * this.aimDir.x);
					if (along > 0 && along < end.subtract(start).horizontalDistance() + 0.8 && side < 1.0 + e.getBbWidth() / 2) this.zap(level, e, 11.0F, new Vec3(0, 0.3, 0));
				}
			}
			case GREEN -> {
				Vec3 chest = this.position().add(0, 2.0, 0);
				level.sendParticles(ParticleTypes.GUST_EMITTER_LARGE, chest.x, chest.y, chest.z, 1, 0, 0, 0, 0);
				for (int i = 0; i < 48; i++) {
					double a = i * Math.PI / 24;
					level.sendParticles(ParticleTypes.CLOUD, chest.x + Math.cos(a) * 2, chest.y - 0.8, chest.z + Math.sin(a) * 2, 0, Math.cos(a), 0.05, Math.sin(a), 0.9);
				}
				for (LivingEntity e : this.victims(level, this.getBoundingBox().inflate(13, 4, 13))) {
					Vec3 middle = e.position().add(0, e.getBbHeight() * 0.5, 0);
					// Hinter einem festen Block ist man sicher.
					if (level.clip(new ClipContext(chest, middle, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) continue;
					Vec3 out = new Vec3(e.getX() - this.getX(), 0, e.getZ() - this.getZ()).normalize();
					this.zap(level, e, 4.0F, out.scale(1.9).add(0, 0.55, 0));
				}
			}
			default -> {}
		}
	}

	private List<LivingEntity> victims(ServerLevel level, AABB box) {
		return level.getEntitiesOfClass(LivingEntity.class, box, e -> StormEffect.canHit(this, e));
	}

	private void zap(ServerLevel level, LivingEntity e, float damage, Vec3 push) {
		if (!e.hurtServer(level, this.damageSources().mobAttack(this), damage) || push.lengthSqr() == 0) return;
		e.setDeltaMovement(push);
		e.needsSync = true;
	}

	private void sound(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
		level.playSound(null, at.x, at.y, at.z, sound, this.getSoundSource(), volume, pitch);
	}

	// ---------- Kupfermasten ----------
	private @Nullable BlockPos findRod(ServerLevel level, BlockPos around) {
		for (BlockPos p : BlockPos.withinManhattan(around, ROD_RANGE)) if (level.getBlockState(p).getBlock() instanceof LightningRodBlock) return p.immutable();
		return null;
	}

	public boolean isRodCharged(BlockPos rod) {
		return this.chargedRods.containsKey(rod);
	}

	private void tickRods(ServerLevel level) {
		this.chargedRods.entrySet().removeIf(e -> {
			BlockPos p = e.getKey();
			if (e.getValue() % 3 == 0) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 0.7, p.getZ() + 0.5, 4, 0.2, 0.4, 0.2, 0.05);
			e.setValue(e.getValue() - 1);
			return e.getValue() <= 0 || !(level.getBlockState(p).getBlock() instanceof LightningRodBlock);
		});
	}

	/** Der Blitz springt vom Mast auf ihn über. */
	private boolean discharge(ServerLevel level, BlockPos rod, Player player) {
		if (this.chargedRods.remove(rod) == null || !this.isAlive()) return false;
		StormEffect.line(level, Vec3.atCenterOf(rod).add(0, 0.4, 0), this.position().add(0, 3.0, 0), 1.8F);
		this.playSound(StormSounds.GOD_THUNDER, 4.0F, 1.1F);
		this.stun(level);
		this.hurtServer(level, this.damageSources().playerAttack(player), 20.0F);
		this.setTarget(player);
		return true;
	}

	private void stun(ServerLevel level) {
		this.attack = -1;
		this.second = false;
		this.stun = STUN;
		this.entityData.set(STUNNED, true);
		if (this.phase() == 3) return;
		List<Integer> whole = new ArrayList<>();
		for (int i = 0; i < 4; i++) if (!this.isBroken(i)) whole.add(i);
		if (whole.size() < 2) return;
		int drum = whole.get(this.random.nextInt(whole.size()));
		this.breakDrums(1 << drum);
		this.playSound(StormSounds.GOD_BREAK, 3.0F, 1.0F);
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COPPER_BLOCK.weathering().unaffected().defaultBlockState()), this.getX(), this.getY() + 4.0, this.getZ(), 50, 0.9, 0.6, 0.9, 0.15);
		for (ServerPlayer p : this.bossEvent.getPlayers()) StormAdvancements.award(p, "out_of_beat");
	}

	private void breakDrums(int mask) {
		this.entityData.set(BROKEN, this.entityData.get(BROKEN) | mask);
		this.updateBar();
	}

	/** Die Leiste zeigt die Trommeln; welche zerbrochen sind, steht als unsichtbarer Wert im Namen. */
	private void updateBar() {
		this.bossEvent.setName(this.hasCustomName() ? this.getDisplayName() : Component.translatable("entity.lostchapters.thunder_god", this.entityData.get(BROKEN)));
		this.bossEvent.setColor(this.phase() == 3 ? BossEvent.BossBarColor.BLUE : BossEvent.BossBarColor.YELLOW);
	}

	private void checkPhase(ServerLevel level) {
		float left = this.getHealth() / this.getMaxHealth();
		int now = left < 1 / 3.0F ? 3 : left < 2 / 3.0F ? 2 : 1;
		if (now <= this.phase()) return;
		this.entityData.set(PHASE, now);
		this.attack = -1;
		this.pause = 30;
		this.playSound(StormSounds.GOD_AMBIENT, 5.0F, 0.8F);
		if (now == 3) {
			// Der Trommelbogen fällt ab, jetzt sprechen die Fäuste.
			this.breakDrums(15);
			this.playSound(StormSounds.GOD_BREAK, 4.0F, 0.7F);
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COPPER_BLOCK.weathering().oxidized().defaultBlockState()), this.getX(), this.getY() + 4.0, this.getZ(), 120, 1.4, 1.0, 1.4, 0.2);
		}
		this.updateBar();
	}

	// ---------- Rest ----------
	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (source.is(DamageTypeTags.IS_LIGHTNING)) return false;
		return super.hurtServer(level, source, this.isStunned() ? amount * 1.5F : amount);
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (!(this.level() instanceof ServerLevel level)) return;
		// Mit ihm verzieht sich das Gewitter.
		StormWeather.force(level, StormWeather.Phase.CALM, 12000);
		for (int i = 0; i < 5; i++) StormEffect.line(level, this.position().add(0, 2.5, 0), this.position().add(this.random.nextInt(13) - 6, 25, this.random.nextInt(13) - 6), 1.5F);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide()) return;
		this.oStunAmount = this.stunAmount;
		this.stunAmount = Math.clamp(this.stunAmount + (this.isStunned() ? 0.12F : -0.08F), 0.0F, 1.0F);
		if (this.isStunned()) this.clientAttack = -1;
		if (this.clientAttack >= 0) {
			int[] times = times(this.clientAttack, this.phase());
			if (++this.clientTime > times[times.length - 1] + 10) this.clientAttack = -1;
		}
		if (this.random.nextInt(this.isStunned() ? 1 : 3) == 0) this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getRandomX(0.9), this.getRandomY(), this.getRandomZ(0.9), 0, 0.02, 0);
		if (this.random.nextInt(3) == 0) this.level().addParticle(ParticleTypes.CLOUD, this.getRandomX(0.8), this.getY() + 3.4 + this.random.nextDouble(), this.getRandomZ(0.8), 0, 0.01, 0);
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id >= ATTACK_EVENT && id <= ATTACK_EVENT + CALL) {
			this.clientAttack = id - ATTACK_EVENT;
			this.clientTime = 0;
		} else super.handleEntityEvent(id);
	}

	@Override
	public void thunderHit(ServerLevel level, LightningBolt bolt) {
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
	public boolean isPushable() {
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
		return StormSounds.GOD_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return StormSounds.GOD_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return StormSounds.GOD_DEATH;
	}

	@Override
	protected float getSoundVolume() {
		return 2.5F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Phase", this.phase());
		output.putInt("BrokenDrums", this.entityData.get(BROKEN));
		output.putBoolean("Scaled", this.scaled);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(PHASE, Math.clamp(input.getIntOr("Phase", 1), 1, 3));
		this.entityData.set(BROKEN, input.getIntOr("BrokenDrums", 0));
		this.scaled = input.getBooleanOr("Scaled", false);
		this.updateBar();
	}

	/** Farbe der Trommel, für Schreine und Anzeige. */
	public static DrumColor color(int drum) {
		return DrumColor.values()[drum];
	}
}
