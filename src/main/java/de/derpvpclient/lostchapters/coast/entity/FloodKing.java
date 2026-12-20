package de.derpvpclient.lostchapters.coast.entity;

import de.derpvpclient.lostchapters.coast.CoastEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Der Flutkönig: der Boss von Kapitel 2. Die Sturmflut als Riese aus Wasser und Treibholz, geweckt von der Sturmglocke
 * im Rathaus von Rungholt.
 * <ul>
 * <li>Wellenschlag: schlägt beide Arme auf den Boden, eine Welle rollt in gerader Linie auf sein Ziel zu.</li>
 * <li>Unter zwei Dritteln Leben ruft er Laternenmänner aus dem Watt.</li>
 * <li>Unter einem Drittel holt er die Flut in die Halle: das Wasser steigt Block für Block. Im Wasser wird er schneller.</li>
 * </ul>
 * Fällt er, läuft das Wasser wieder ab.
 */
public class FloodKing extends Monster {
	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),
		BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
	private static final byte SLAM_EVENT = 64;
	private int waveCooldown = 80;
	/** Ticks bis die angekündigte Welle losrollt (Arme oben). */
	private int waveDelay = -1;
	private @Nullable Vec3 waveDir;
	/** 0 = Anfang, 1 = Laternenmänner gerufen, 2 = Flut. */
	private int phase;
	private int floodLevel;
	private int floodTicks;
	private @Nullable BlockPos floodCenter;
	private final List<BlockPos> floodWater = new ArrayList<>();
	/** Clientseitig: Ticks der Schlag-Animation. */
	public int slamTicks;

	public FloodKing(EntityType<? extends FloodKing> type, Level level) {
		super(type, level);
		this.xpReward = 200;
		this.setPersistenceRequired();
		this.setPathfindingMalus(PathType.WATER, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 320.0)
			.add(Attributes.ARMOR, 6.0)
			.add(Attributes.ATTACK_DAMAGE, 11.0)
			.add(Attributes.ATTACK_KNOCKBACK, 2.0)
			.add(Attributes.MOVEMENT_SPEED, 0.23)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.FOLLOW_RANGE, 48.0)
			.add(Attributes.STEP_HEIGHT, 1.5);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.6));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 20.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, LanternMan.class));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.slamTicks > 0) this.slamTicks--;
		if (this.level().isClientSide()) {
			// Gischt rieselt von ihm herab.
			for (int i = 0; i < 2; i++) {
				this.level().addParticle(ParticleTypes.FALLING_WATER, this.getRandomX(0.8), this.getRandomY(), this.getRandomZ(0.8), 0, 0, 0);
			}
			if (this.random.nextInt(3) == 0) this.level().addParticle(ParticleTypes.SPLASH, this.getRandomX(1.0), this.getY() + 0.2, this.getRandomZ(1.0), 0, 0.1, 0);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		LivingEntity target = this.getTarget();
		if (this.waveDelay > 0 && --this.waveDelay == 0 && this.waveDir != null) this.rollWave(level, this.waveDir);
		if (target != null && target.isAlive() && this.waveDelay <= 0 && --this.waveCooldown <= 0 && this.distanceTo(target) < 16.0F) {
			this.waveCooldown = this.phase >= 2 ? 70 : 110;
			this.waveDelay = 12;
			this.waveDir = new Vec3(target.getX() - this.getX(), 0, target.getZ() - this.getZ()).normalize();
			level.broadcastEntityEvent(this, SLAM_EVENT);
			this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 2.0F, 0.6F);
		}
		float health = this.getHealth() / this.getMaxHealth();
		if (this.phase == 0 && health < 0.67F) {
			this.phase = 1;
			this.callLanternMen(level, 3);
		}
		if (this.phase == 1 && health < 0.34F) {
			this.phase = 2;
			this.floodCenter = this.blockPosition();
			this.bossEvent.setColor(BossEvent.BossBarColor.PURPLE);
			this.playSound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 4.0F, 0.5F);
			this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.28);
			for (ServerPlayer p : this.bossEvent.getPlayers()) p.sendOverlayMessage(Component.translatable("lostchapters.flood_king.flood"));
		}
		if (this.phase == 2 && this.floodLevel < 3 && ++this.floodTicks % 60 == 0) this.raiseFlood(level);
		if (this.isInWater()) {
			this.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 1, false, false));
			if (this.tickCount % 40 == 0) this.heal(1.0F);
		}
	}

	/** Die Welle rollt zehn Blöcke weit; wer in ihrem Weg steht, wird getroffen und mitgerissen. */
	private void rollWave(ServerLevel level, Vec3 dir) {
		this.playSound(SoundEvents.GENERIC_SPLASH, 3.0F, 0.5F);
		List<Entity> hit = new ArrayList<>();
		for (int step = 1; step <= 10; step++) {
			Vec3 p = this.position().add(dir.scale(step * 1.2));
			level.sendParticles(ParticleTypes.SPLASH, p.x, p.y + 0.5, p.z, 30, 0.8, 0.4, 0.8, 0.2);
			level.sendParticles(ParticleTypes.CLOUD, p.x, p.y + 0.3, p.z, 4, 0.6, 0.2, 0.6, 0.02);
			for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p, p).inflate(1.4, 1.5, 1.4),
				e -> e != this && !(e instanceof LanternMan) && !hit.contains(e))) {
				hit.add(e);
				e.hurtServer(level, this.damageSources().mobAttack(this), 9.0F);
				e.setDeltaMovement(dir.x * 1.4, 0.5, dir.z * 1.4);
				e.needsSync = true;
				e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), this);
			}
		}
	}

	/** Laternenmänner steigen rings um ihn aus dem Watt, mit erloschenen Laternen. */
	private void callLanternMen(ServerLevel level, int count) {
		this.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 3.0F, 0.5F);
		for (int i = 0; i < count; i++) {
			double angle = Math.PI * 2 * i / count;
			LanternMan man = CoastEntities.LANTERN_MAN.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (man == null) continue;
			man.snapTo(this.getX() + Math.cos(angle) * 5, this.getY(), this.getZ() + Math.sin(angle) * 5, this.random.nextFloat() * 360.0F, 0.0F);
			man.setTarget(this.getTarget());
			man.setPersistenceRequired();
			level.addFreshEntity(man);
			level.sendParticles(ParticleTypes.SPLASH, man.getX(), man.getY() + 0.5, man.getZ(), 40, 0.4, 0.8, 0.4, 0.1);
		}
	}

	/** Eine Schicht Wasser mehr in der Halle: nur Luft wird geflutet, nichts wird zerstört. */
	private void raiseFlood(ServerLevel level) {
		if (this.floodCenter == null) return;
		int y = this.floodCenter.getY() + this.floodLevel;
		this.floodLevel++;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = -9; dx <= 9; dx++) for (int dz = -9; dz <= 9; dz++) {
			if (dx * dx + dz * dz > 81) continue;
			pos.set(this.floodCenter.getX() + dx, y, this.floodCenter.getZ() + dz);
			if (!level.getBlockState(pos).isAir()) continue;
			var below = level.getBlockState(pos.below());
			if (!below.isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP) && !below.is(Blocks.WATER)) continue;
			level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
			this.floodWater.add(pos.immutable());
		}
		this.playSound(SoundEvents.AMBIENT_UNDERWATER_ENTER, 3.0F, 0.5F);
	}

	private void drainFlood() {
		if (!(this.level() instanceof ServerLevel level)) return;
		this.floodWater.clear();
		if (this.floodCenter == null || this.floodLevel == 0) return;
		// Das Wasser breitet sich aus und bildet neue Quellen, darum wird der ganze Bereich der Flut geleert, nicht nur die gesetzten Blöcke.
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dy = this.floodLevel + 1; dy >= 0; dy--) for (int dx = -14; dx <= 14; dx++) for (int dz = -14; dz <= 14; dz++) {
			pos.set(this.floodCenter.getX() + dx, this.floodCenter.getY() + dy, this.floodCenter.getZ() + dz);
			if (level.getBlockState(pos).is(Blocks.WATER)) level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
		}
		this.floodLevel = 0;
	}

	@Override
	public void die(DamageSource source) {
		super.die(source);
		this.drainFlood();
	}

	@Override
	public void remove(Entity.RemovalReason reason) {
		if (reason.shouldDestroy()) this.drainFlood();
		super.remove(reason);
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == SLAM_EVENT) this.slamTicks = 20;
		else super.handleEntityEvent(id);
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public boolean isPushedByFluid() {
		return false;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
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
		this.bossEvent.setName(this.getDisplayName());
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.ELDER_GUARDIAN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.DROWNED_HURT_WATER;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.ELDER_GUARDIAN_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.5F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Phase", this.phase);
		output.putInt("FloodLevel", this.floodLevel);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.phase = input.getIntOr("Phase", 0);
		this.floodLevel = input.getIntOr("FloodLevel", 0);
		if (this.phase == 2) this.floodCenter = this.blockPosition();
		if (this.hasCustomName()) this.bossEvent.setName(this.getDisplayName());
	}
}
