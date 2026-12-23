package de.derpvpclient.lostchapters.coast.entity;

import de.derpvpclient.lostchapters.coast.CoastEntities;
import de.derpvpclient.lostchapters.entity.BossHazard;
import de.derpvpclient.lostchapters.entity.BossMonster;
import de.derpvpclient.lostchapters.entity.BossPose;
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
 * Der Wrackkrebs (id storm_warden, damit alte Welten heil bleiben). Ein riesiger Einsiedlerkrebs aus dem Watt, der ein Schiffswrack als Haus trägt
 * und den Anker in der Schere. Geweckt von der Sturmglocke im Rathaus von Rungholt.
 * <ul>
 * <li>Wellenschlag: er schlägt den Anker auf den Boden, eine Welle rollt in gerader Linie los. In der Flut drei Wellen im Fächer.</li>
 * <li>Ankerwurf: er wirft den Anker an der Kette und reißt mit, wen er trifft. Zur Seite gehen oder Schild hoch.</li>
 * <li>Strudel: er wirbelt mit dem Anker im Kreis, dann zieht Wasser alle heran und eine Fontäne schießt hoch.</li>
 * <li>Sturmblitze (ab zwei Dritteln Leben): er reckt den Anker zum Himmel, Funken zeigen drei Stellen, dort schlagen Blitze ein.</li>
 * <li>Unter zwei Dritteln Leben ruft er Laternenmänner aus dem Watt.</li>
 * <li>Unter einem Drittel holt er die Flut in die Halle: das Wasser steigt Block für Block. Im Wasser wird er schneller.</li>
 * </ul>
 * Fällt er, läuft das Wasser wieder ab.
 */
public class StormWarden extends BossMonster {
	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),
		BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
	public static final int WAVE = 0, ANCHOR = 1, WHIRLPOOL = 2, LIGHTNING = 3;
	private final List<Vec3> strikes = new ArrayList<>();
	/** 0 = Anfang, 1 = Laternenmänner gerufen, 2 = Flut. */
	private int phase;
	private int floodLevel;
	private int floodTicks;
	private @Nullable BlockPos floodCenter;
	private final List<BlockPos> floodWater = new ArrayList<>();
	/** Clientseitig: Ticks, die der Anker noch aus der Hand ist. */
	public int anchorOut;

	public StormWarden(EntityType<? extends StormWarden> type, Level level) {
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
		if (this.anchorOut > 0) this.anchorOut--;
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
		if (this.tickCount % 3 == 0) {
			for (Vec3 p : this.strikes) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.2, p.z, 12, 0.7, 0.1, 0.7, 0.05);
		}
		this.tickAttacks(level);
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
			for (ServerPlayer p : this.bossEvent.getPlayers()) p.sendOverlayMessage(Component.translatable("lostchapters.storm_warden.flood"));
		}
		if (this.phase == 2 && this.floodLevel < 3 && ++this.floodTicks % 60 == 0) this.raiseFlood(level);
		if (this.isInWater()) {
			this.addEffect(new MobEffectInstance(MobEffects.SPEED, 40, 1, false, false));
			if (this.tickCount % 40 == 0) this.heal(1.0F);
		}
	}

	@Override
	protected List<Integer> attackOptions(LivingEntity target, float d) {
		List<Integer> options = new ArrayList<>();
		if (d < 16.0F) options.add(WAVE);
		if (d > 5.0F && this.hasLineOfSight(target)) options.add(ANCHOR);
		if (d < 8.0F) options.add(WHIRLPOOL);
		if (this.phase >= 1) options.add(LIGHTNING);
		return options;
	}

	@Override
	protected int attackPause() {
		return this.phase >= 2 ? 32 : 50;
	}

	@Override
	protected BossPose prepareAttack(ServerLevel level, int attack) {
		return switch (attack) {
			case WAVE -> { this.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 2.0F, 0.6F); yield BossPose.SLAM; }
			case ANCHOR -> { this.playSound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 2.0F, 0.5F); yield BossPose.THROW; }
			case WHIRLPOOL -> { this.playSound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 3.0F, 0.6F); yield BossPose.SPIN; }
			default -> {
				this.strikes.clear();
				this.strikes.add(this.aimPos);
				for (int i = 0; i < 2; i++) this.strikes.add(this.aimPos.add(this.random.nextInt(7) - 3, 0, this.random.nextInt(7) - 3));
				this.playSound(SoundEvents.TRIDENT_THUNDER.value(), 2.0F, 1.4F);
				yield BossPose.RAISE;
			}
		};
	}

	@Override
	protected void fireAttack(ServerLevel level, int attack, @Nullable LivingEntity target) {
		switch (attack) {
			case WAVE -> {
				this.playSound(SoundEvents.GENERIC_SPLASH, 3.0F, 0.5F);
				this.rollWave(level, 0.0F);
				if (this.phase >= 2) {
					this.rollWave(level, 0.6F);
					this.rollWave(level, -0.6F);
				}
			}
			case ANCHOR -> {
				Vec3 hand = this.position().add(this.aimDir.scale(2.0)).add(0, 2.2, 0);
				Vec3 to = this.aimPos.add(0, 0.9, 0).subtract(hand);
				BossHazard anchor = BossHazard.spawn(level, BossHazard.Kind.ANCHOR, this, hand, aimYaw(this.aimDir), 0);
				anchor.setXRot((float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance())));
				this.playSound(SoundEvents.TRIDENT_THROW.value(), 3.0F, 0.5F);
			}
			case WHIRLPOOL -> de.derpvpclient.lostchapters.coast.StormAnchorItem.whirlpool(level, this, this.position());
			case LIGHTNING -> {
				for (Vec3 p : this.strikes) {
					var bolt = net.minecraft.world.entity.EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
					if (bolt == null) continue;
					// Nur sichtbar: sonst brennt Rungholt ab. Den Schaden macht er selbst.
					bolt.setVisualOnly(true);
					bolt.snapTo(p.x, p.y, p.z);
					level.addFreshEntity(bolt);
					for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p, p).inflate(2.0, 3.0, 2.0), e -> e != this && !(e instanceof LanternMan))) {
						e.hurtServer(level, this.damageSources().mobAttack(this), 8.0F);
						e.igniteForSeconds(3.0F);
					}
				}
				this.strikes.clear();
			}
			default -> {}
		}
	}

	private void rollWave(ServerLevel level, float angle) {
		Vec3 dir = this.aimDir.yRot(angle);
		BossHazard.spawn(level, BossHazard.Kind.WAVE, this, this.position().add(dir.scale(1.5)), aimYaw(dir), 0);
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
