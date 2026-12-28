package de.derpvpclient.lostchapters.fjord.entity;

import de.derpvpclient.lostchapters.fjord.FjordAdvancements;
import de.derpvpclient.lostchapters.fjord.FjordSounds;
import de.derpvpclient.lostchapters.fjord.block.RuneStoneBlock;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Troll: schläft tagsüber zusammengerollt wie ein bemooster Felsen. Nachts, oder wenn man ihn stört, steht er auf, und vorher
 * knirschen seine Steine. Sonnenlicht macht aus ihm für immer eine Statue. Um Runensteine macht er einen Bogen.
 */
public class Troll extends Monster {
	public static final int SLEEPS = 0, WAKES = 1, AWAKE = 2, HARDENS = 3;
	public static final EntityDimensions CURLED = EntityDimensions.scalable(2.0F, 1.7F).withEyeHeight(1.0F);
	/** Dauer in Ticks: aufwachen, ausholen, erstarren. */
	public static final int WAKING = 60, WINDUP = 20, HARDENING = 50;
	private static final byte SWING = 64;
	private static final int ANGRY = 200;
	private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(Troll.class, EntityDataSerializers.INT);
	private @Nullable BlockPos home;
	/** Ticks im jetzigen Zustand. */
	private int since, angry, disturbed, sunlit;
	/** Nur Client: 0 steht, 1 eingerollt; 0 lebendig, 1 Stein; laufender Schlag in Ticks, -1 keiner. */
	public float curl = 1, oCurl = 1, stone, oStone;
	public int swing = -1;
	private boolean seen;

	public Troll(EntityType<? extends Troll> type, Level level) {
		super(type, level);
		this.xpReward = 15;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 80.0).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.ATTACK_DAMAGE, 11.0).add(Attributes.FOLLOW_RANGE, 28.0)
			.add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.ATTACK_KNOCKBACK, 1.2).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.ARMOR, 4.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new SlamGoal());
		this.goalSelector.addGoal(2, new HomeGoal());
		this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.6));
		this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 10.0F));
		this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
			@Override
			public boolean canUse() {
				return super.canUse() && Troll.this.mayHunt(Troll.this.getLastHurtByMob());
			}
		});
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (target, level) -> this.mayHunt(target)));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(MODE, SLEEPS);
	}

	public int mode() {
		return this.entityData.get(MODE);
	}

	public void mode(int mode) {
		this.entityData.set(MODE, mode);
		this.since = 0;
		this.disturbed = 0;
		this.refreshDimensions();
	}

	/** Wach heißt auch: gerade am Aufwachen. Darauf achten die Runensteine. */
	public boolean isAwake() {
		return this.mode() == WAKES || this.mode() == AWAKE;
	}

	public void home(BlockPos home) {
		this.home = home;
		this.setPersistenceRequired();
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
		super.onSyncedDataUpdated(data);
		if (MODE.equals(data)) this.refreshDimensions();
	}

	@Override
	protected EntityDimensions getDefaultDimensions(Pose pose) {
		return this.mode() == SLEEPS || this.mode() == WAKES ? CURLED : super.getDefaultDimensions(pose);
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
		if (this.home == null) this.home = this.blockPosition();
		return super.finalizeSpawn(level, difficulty, reason, group);
	}

	// ---------- Licht ----------

	private boolean inSun(ServerLevel level, BlockPos pos) {
		return level.isBrightOutside() && level.canSeeSky(pos);
	}

	/** Erst nach einer halben Sekunde: gleich nach Umbauten stimmt das Himmelslicht noch nicht. */
	private boolean sunTouches(ServerLevel level) {
		boolean sun = !this.isInWater() && this.inSun(level, BlockPos.containing(this.getX(), this.getEyeY(), this.getZ()));
		this.sunlit = sun ? this.sunlit + 1 : 0;
		return this.sunlit > 10;
	}

	/** Kurz vor Sonnenaufgang wird es Zeit für den Heimweg. */
	private static boolean dawns(Level level) {
		long time = level.getOverworldClockTime() % 24000;
		return time > 22000 && time < 23600;
	}

	/** Wütend läuft er jedem nach, sogar ins Licht. Sonst meidet er Sonne und Runensteine. */
	private boolean mayHunt(@Nullable LivingEntity target) {
		if (target == null || !this.isAwake() || !(this.level() instanceof ServerLevel level)) return false;
		if (RuneStoneBlock.guards(level, target.blockPosition())) return false;
		return this.angry > 0 || !this.inSun(level, target.blockPosition());
	}

	// ---------- Ablauf ----------

	@Override
	public void aiStep() {
		if (this.level() instanceof ServerLevel level) {
			this.since++;
			if (this.angry > 0) this.angry--;
			switch (this.mode()) {
				case SLEEPS -> this.sleep(level);
				case WAKES -> this.wake(level);
				case AWAKE -> this.live(level);
				default -> {
					if (this.since >= HARDENING) this.turnToStone(level);
				}
			}
			if (this.isRemoved()) return;
			if (this.isAwake() && this.tickCount % 20 == 0) RuneStoneBlock.sense(level, this.blockPosition());
		} else {
			this.animate();
		}
		super.aiStep();
	}

	private void sleep(ServerLevel level) {
		if (this.sunTouches(level)) {
			this.harden(level);
			return;
		}
		if (this.tickCount % 10 != 0) return;
		if (level.isDarkOutside() && !dawns(level)) {
			if (this.random.nextInt(12) == 0) this.mode(WAKES);
			return;
		}
		// Wer neben ihm herumläuft, statt zu schleichen, weckt ihn auch am Tag.
		boolean loud = false;
		for (ServerPlayer p : level.players())
			if (!p.isSpectator() && !p.isCreative() && !p.isCrouching() && p.distanceToSqr(this) < 6 * 6 && p.getKnownMovement().horizontalDistanceSqr() > 0.004) loud = true;
		this.disturbed = Math.max(0, this.disturbed + (loud ? 3 : -1));
		if (this.disturbed > 9) {
			this.angry = ANGRY / 2;
			this.mode(WAKES);
		}
	}

	private void wake(ServerLevel level) {
		if (this.since % 12 == 1) {
			this.playSound(FjordSounds.TROLL_CRUNCH, 1.6F, 0.7F + this.since * 0.005F);
			this.crumble(level, 10);
		}
		if (this.since < WAKING) return;
		// Unter einer zu niedrigen Decke bleibt er liegen.
		if (!level.noCollision(this, super.getDefaultDimensions(Pose.STANDING).makeBoundingBox(this.position()).deflate(0.05))) {
			this.mode(SLEEPS);
			return;
		}
		this.mode(AWAKE);
		this.playSound(FjordSounds.TROLL_AMBIENT, 1.5F, 0.8F);
	}

	private void live(ServerLevel level) {
		if (this.sunTouches(level)) {
			this.harden(level);
			return;
		}
		if (this.getTarget() != null && this.tickCount % 10 == 0 && !this.mayHunt(this.getTarget())) this.setTarget(null);
		if (this.getTarget() != null || this.angry > 0 || this.tickCount % 20 != 0 || !this.onGround()) return;
		boolean late = level.isBrightOutside() || dawns(level);
		// Zu Hause legt er sich hin. Findet er nicht heim, tut es jeder dunkle Winkel.
		if (late && (this.isHome() || this.since > 1200 && !level.canSeeSky(this.blockPosition()))) this.mode(SLEEPS);
	}

	private boolean isHome() {
		return this.home == null || this.home.distToCenterSqr(this.position()) < 4;
	}

	private void crumble(ServerLevel level, int count) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), this.getX(), this.getY(0.6), this.getZ(), count, this.getBbWidth() * 0.35, this.getBbHeight() * 0.3, this.getBbWidth() * 0.35, 0.05);
	}

	private void harden(ServerLevel level) {
		boolean curled = this.mode() == SLEEPS;
		this.getNavigation().stop();
		this.setTarget(null);
		this.playSound(FjordSounds.TROLL_HARDEN, 1.6F, 1.0F);
		this.crumble(level, 20);
		if (curled) this.turnToStone(level);
		else this.mode(HARDENS);
	}

	/** In dieser Haltung erstarrt er. */
	public int statuePose() {
		return this.getId() % 3 == 0 ? TrollStatue.STRIKES : TrollStatue.SHIELDS;
	}

	private void turnToStone(ServerLevel level) {
		int pose = this.mode() == SLEEPS ? TrollStatue.CURLED : this.statuePose();
		TrollStatue statue = TrollStatue.place(level, this.position(), this.yBodyRot, pose);
		if (statue == null) return;
		statue.setCustomName(this.getCustomName());
		this.crumble(level, 40);
		FjordAdvancements.awardNear(level, this.position(), 48, "statue");
		this.discard();
	}

	private void animate() {
		this.oCurl = this.curl;
		this.oStone = this.stone;
		float curl = switch (this.mode()) {
			case SLEEPS -> 1;
			// Erst rüttelt er nur, in der zweiten Hälfte richtet er sich auf.
			case WAKES -> this.since++ < WAKING / 2 ? 1 : 0.55F;
			default -> 0;
		};
		if (this.mode() != WAKES) this.since = 0;
		this.curl += Math.clamp(curl - this.curl, -0.06F, 0.05F);
		this.stone = Math.clamp(this.stone + (this.mode() == HARDENS ? 1F / (HARDENING - 8) : -0.1F), 0, 1);
		if (!this.seen) {
			// Beim Laden gleich in der richtigen Haltung.
			this.seen = true;
			this.curl = this.oCurl = curl;
		}
		if (this.swing >= 0 && ++this.swing > WINDUP + 14) this.swing = -1;
	}

	@Override
	protected boolean isImmobile() {
		return super.isImmobile() || this.mode() != AWAKE;
	}

	@Override
	protected void tickHeadTurn(float yBodyRotT) {
		if (this.mode() == AWAKE) super.tickHeadTurn(yBodyRotT);
		else this.yHeadRot = this.yBodyRot;
	}

	@Override
	public boolean isPushable() {
		return this.mode() == AWAKE && super.isPushable();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		if (this.mode() == HARDENS) return false;
		boolean hurt = super.hurtServer(level, source, damage);
		if (hurt && source.getEntity() != null) {
			this.angry = ANGRY;
			if (this.mode() == SLEEPS) this.mode(WAKES);
		}
		return hurt;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		if (source.getEntity() instanceof ServerPlayer player) FjordAdvancements.award(player, "troll");
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == SWING) this.swing = 0;
		else super.handleEntityEvent(id);
	}

	@Override
	public boolean removeWhenFarAway(double distance) {
		return false;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.storeNullable("Home", BlockPos.CODEC, this.home);
		output.putInt("Mode", this.mode());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.home = input.read("Home", BlockPos.CODEC).orElse(null);
		this.mode(Math.clamp(input.getIntOr("Mode", SLEEPS), SLEEPS, HARDENS));
	}

	// ---------- Klang ----------

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return switch (this.mode()) {
			case SLEEPS -> FjordSounds.TROLL_SNORE;
			case AWAKE -> FjordSounds.TROLL_AMBIENT;
			default -> null;
		};
	}

	@Override
	protected float getSoundVolume() {
		return this.mode() == SLEEPS ? 0.7F : 1.3F;
	}

	/** Auch beim Gehen knirscht er, man hört ihn, bevor man ihn sieht. */
	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(FjordSounds.TROLL_CRUNCH, 1.1F, 0.8F + this.random.nextFloat() * 0.2F);
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return FjordSounds.TROLL_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return FjordSounds.TROLL_DEATH;
	}

	// ---------- Verhalten ----------

	/** Läuft hin, hebt sichtbar beide Fäuste und schlägt vor sich auf den Boden. Wer rechtzeitig zurückweicht, bleibt heil. */
	private class SlamGoal extends Goal {
		private int path, swinging = -1, rest;

		SlamGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return Troll.this.getTarget() != null && Troll.this.getTarget().isAlive();
		}

		@Override
		public boolean canContinueToUse() {
			return this.swinging >= 0 || this.canUse();
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.path = this.rest = 0;
			this.swinging = -1;
		}

		@Override
		public void stop() {
			this.swinging = -1;
			Troll.this.getNavigation().stop();
		}

		@Override
		public void tick() {
			if (!(Troll.this.level() instanceof ServerLevel level)) return;
			LivingEntity target = Troll.this.getTarget();
			if (this.rest > 0) this.rest--;
			if (this.swinging >= 0) {
				// Während des Ausholens dreht er sich nicht mehr mit.
				if (++this.swinging == WINDUP) this.slam(level);
				if (this.swinging >= WINDUP + 14) {
					this.swinging = -1;
					this.rest = 16;
				}
				return;
			}
			if (target == null) return;
			Troll.this.getLookControl().setLookAt(target, 30, 30);
			if (Troll.this.distanceToSqr(target) < 3.1 * 3.1 && Troll.this.hasLineOfSight(target)) {
				Troll.this.getNavigation().stop();
				if (this.rest > 0) return;
				Troll.this.lookAt(target, 60, 60);
				Troll.this.yBodyRot = Troll.this.getYRot();
				this.swinging = 0;
				level.broadcastEntityEvent(Troll.this, SWING);
				Troll.this.playSound(FjordSounds.TROLL_WINDUP, 1.4F, 1.0F);
			} else if (--this.path <= 0) {
				this.path = 6 + Troll.this.random.nextInt(6);
				Troll.this.getNavigation().moveTo(target, 1.0);
			}
		}

		private void slam(ServerLevel level) {
			Vec3 at = Troll.this.position().add(Vec3.directionFromRotation(0, Troll.this.yBodyRot).scale(2.0));
			BlockState ground = level.getBlockState(BlockPos.containing(at.x, at.y - 0.3, at.z));
			if (!ground.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, at.y + 0.1, at.z, 50, 0.9, 0.1, 0.9, 0.15);
			Troll.this.playSound(FjordSounds.TROLL_SLAM, 1.6F, 1.0F);
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at.add(0, 0.8, 0), 3.4, 2.6, 3.4), e -> e != Troll.this && !(e instanceof Troll) && e.isAlive() && !e.isSpectator()))
				if (e.position().distanceToSqr(at) < 2.2 * 2.2) Troll.this.doHurtTarget(level, e);
		}
	}

	/** Vor Sonnenaufgang geht er heim. */
	private class HomeGoal extends Goal {
		private int path;

		HomeGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return Troll.this.getTarget() == null && Troll.this.home != null && !Troll.this.isHome()
				&& (dawns(Troll.this.level()) || Troll.this.level().isBrightOutside() || Troll.this.home.distToCenterSqr(Troll.this.position()) > 48 * 48);
		}

		@Override
		public void start() {
			this.path = 0;
		}

		@Override
		public void tick() {
			if (--this.path > 0) return;
			this.path = 10;
			Vec3 to = Vec3.atBottomCenterOf(Troll.this.home);
			if (Troll.this.position().distanceToSqr(to) < 9) Troll.this.getMoveControl().setWantedPosition(to.x, to.y, to.z, 0.8);
			else Troll.this.getNavigation().moveTo(to.x, to.y, to.z, 0, 1.0);
		}

		@Override
		public void stop() {
			Troll.this.getNavigation().stop();
		}
	}
}
