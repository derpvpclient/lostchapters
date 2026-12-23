package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Der Moorwächter: ein riesiger Moorschrat, den der Altar im Moorkloster weckt.
 * <ul>
 * <li>Wurzelreihe: er schlägt beide Fäuste in den Boden, Wurzeln brechen in einer Linie auf sein Ziel zu hervor und halten es fest. Wütend drei Reihen.</li>
 * <li>Moorsprung: er geht in die Hocke und springt auf sein Ziel, vom Aufprall läuft ein Schlammring nach außen. Überspringen!</li>
 * <li>Mooswurf: er holt mit dem Arm aus und wirft Moosbrocken, wütend fünf im Fächer.</li>
 * <li>Sporenwolke: er breitet die Arme aus und atmet Moorgas aus.</li>
 * <li>Bei zwei Dritteln und einem Drittel Leben steigen Moorleichen aus dem Boden.</li>
 * <li>Unter der Hälfte wird er wütend und schneller.</li>
 * </ul>
 */
public class BogWarden extends BossMonster {
	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),
		BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
	public static final int ROOTS = 0, LEAP = 1, MOSS = 2, SPORES = 3;
	/** Ticks in der Luft beim Moorsprung, 0 = am Boden. */
	private int leapTicks;
	/** Wie viele Wellen Moorleichen schon gerufen wurden (0 bis 2). */
	private int waves;
	private boolean enraged;

	public BogWarden(EntityType<? extends BogWarden> type, Level level) {
		super(type, level);
		this.xpReward = 150;
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 240.0)
			.add(Attributes.ARMOR, 8.0)
			.add(Attributes.ATTACK_DAMAGE, 12.0)
			.add(Attributes.ATTACK_KNOCKBACK, 1.5)
			.add(Attributes.MOVEMENT_SPEED, 0.24)
			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0)
			.add(Attributes.FOLLOW_RANGE, 40.0)
			.add(Attributes.STEP_HEIGHT, 1.5);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, true));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, BogBody.class));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		if (this.leapTicks > 0) this.tickLeap(level);
		this.tickAttacks(level);
		float health = this.getHealth() / this.getMaxHealth();
		if (this.waves == 0 && health < 0.67F || this.waves == 1 && health < 0.34F) {
			this.waves++;
			this.raiseDead(level, 2 + this.waves);
		}
		if (!this.enraged && health < 0.5F) {
			this.enraged = true;
			this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.32);
			this.playSound(SoundEvents.WARDEN_ROAR, 3.0F, 0.7F);
			this.bossEvent.setColor(BossEvent.BossBarColor.RED);
		}
	}

	@Override
	protected List<Integer> attackOptions(LivingEntity target, float d) {
		boolean sees = this.hasLineOfSight(target);
		List<Integer> options = new ArrayList<>();
		if (d < 16.0F) options.add(ROOTS);
		if (d < 14.0F && sees) options.add(LEAP);
		if (d > 4.0F && sees) options.add(MOSS);
		if (d < 6.0F) options.add(SPORES);
		return options;
	}

	@Override
	protected int attackPause() {
		return this.enraged ? 30 : 50;
	}

	@Override
	protected boolean isActing() {
		return this.leapTicks > 0;
	}

	@Override
	protected BossPose prepareAttack(ServerLevel level, int attack) {
		return switch (attack) {
			case ROOTS -> { this.playSound(SoundEvents.CREAKING_ACTIVATE, 2.0F, 0.5F); yield BossPose.SLAM; }
			case LEAP -> { this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 0.6F); yield BossPose.LEAP; }
			case MOSS -> { this.playSound(SoundEvents.SLIME_SQUISH, 2.0F, 0.4F); yield BossPose.THROW; }
			default -> { this.playSound(SoundEvents.PUFFER_FISH_BLOW_UP, 2.0F, 0.4F); yield BossPose.SPREAD; }
		};
	}

	@Override
	protected void fireAttack(ServerLevel level, int attack, @Nullable LivingEntity target) {
		switch (attack) {
			case ROOTS -> {
				this.playSound(SoundEvents.CREAKING_ATTACK, 2.0F, 0.5F);
				this.line(level, BossHazard.Kind.ROOT, 0.0F, 11, 5);
				if (this.enraged) {
					this.line(level, BossHazard.Kind.ROOT, 0.5F, 11, 5);
					this.line(level, BossHazard.Kind.ROOT, -0.5F, 11, 5);
				}
			}
			case LEAP -> {
				// In etwa 23 Ticks landet er dort, wo sein Ziel beim Ausholen stand.
				double distance = Math.min(14.0, this.aimPos.subtract(this.position()).horizontalDistance());
				this.setDeltaMovement(this.aimDir.x * distance * 0.1, 0.95, this.aimDir.z * distance * 0.1);
				this.needsSync = true;
				this.leapTicks = 1;
			}
			case MOSS -> { if (target != null) this.throwMoss(level, target); }
			default -> this.sporeCloud(level);
		}
	}

	/** In der Luft zeigt aufgewühlter Schlamm die Landestelle; der Aufprall schickt einen Ring los. */
	private void tickLeap(ServerLevel level) {
		this.holdStill();
		this.leapTicks++;
		BlockParticleOption mud = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState());
		if (this.leapTicks % 2 == 0) level.sendParticles(mud, this.aimPos.x, this.aimPos.y + 0.1, this.aimPos.z, 12, 1.0, 0.05, 1.0, 0.0);
		if (this.leapTicks < 5 || !this.onGround() && !this.isInWater() && this.leapTicks < 80) return;
		this.leapTicks = 0;
		this.playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.5F, 0.6F);
		level.sendParticles(mud, this.getX(), this.getY() + 0.1, this.getZ(), 80, 1.5, 0.1, 1.5, 0.2);
		BossHazard.spawn(level, BossHazard.Kind.MUD_RING, this, this.position(), 0.0F, 0);
	}

	/** Moos werfen: drei Brocken im Fächer, wütend fünf. */
	private void throwMoss(ServerLevel level, LivingEntity target) {
		int count = this.enraged ? 5 : 3;
		for (int i = 0; i < count; i++) {
			MossClump clump = new MossClump(level, this);
			clump.setPos(this.getX(), this.getEyeY() - 0.4, this.getZ());
			double dx = target.getX() - this.getX(), dz = target.getZ() - this.getZ();
			double dy = target.getY(0.5) - clump.getY();
			double spread = (i - (count - 1) / 2.0) * 0.25;
			clump.shoot(dx - dz * spread, dy + Math.sqrt(dx * dx + dz * dz) * 0.18, dz + dx * spread, 1.3F, 2.0F);
			level.addFreshEntity(clump);
		}
		this.playSound(SoundEvents.SLIME_SQUISH, 2.0F, 0.5F);
	}

	/** Sporenwolke: eine giftige Moorgas-Wolke um den Wächter, die sich langsam ausbreitet. */
	private void sporeCloud(ServerLevel level) {
		net.minecraft.world.entity.AreaEffectCloud cloud = new net.minecraft.world.entity.AreaEffectCloud(level, this.getX(), this.getY(), this.getZ());
		cloud.setOwner(this);
		cloud.setRadius(2.5F);
		cloud.setRadiusPerTick(0.03F);
		cloud.setDuration(120);
		cloud.setWaitTime(10);
		cloud.setCustomParticle(ParticleTypes.SNEEZE);
		cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
		cloud.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 100, 0));
		level.addFreshEntity(cloud);
		this.playSound(SoundEvents.PUFFER_FISH_BLOW_OUT, 2.0F, 0.5F);
	}

	/** Lässt Moorleichen um den Wächter herum aus dem Boden steigen. */
	private void raiseDead(ServerLevel level, int count) {
		this.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 3.0F, 0.6F);
		this.strike(level, BossPose.RAISE);
		for (int i = 0; i < count; i++) {
			double angle = (Math.PI * 2 * i) / count;
			BlockPos pos = BlockPos.containing(this.getX() + Math.cos(angle) * 4, this.getY(), this.getZ() + Math.sin(angle) * 4);
			BogBody body = ModEntities.BOG_BODY.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (body == null) continue;
			body.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, this.random.nextFloat() * 360.0F, 0.0F);
			body.setTarget(this.getTarget());
			body.setPersistenceRequired();
			level.addFreshEntity(body);
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), body.getX(), body.getY() + 0.3, body.getZ(), 30, 0.4, 0.3, 0.4, 0.1);
		}
	}

	@Override
	public void makeStuckInBlock(BlockState state, Vec3 speedMultiplier) {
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
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.CREAKING_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.CREAKING_SWAY;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.CREAKING_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.4F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Waves", this.waves);
		output.putBoolean("Enraged", this.enraged);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.waves = input.getIntOr("Waves", 0);
		this.enraged = input.getBooleanOr("Enraged", false);
		if (this.hasCustomName()) this.bossEvent.setName(this.getDisplayName());
	}
}
