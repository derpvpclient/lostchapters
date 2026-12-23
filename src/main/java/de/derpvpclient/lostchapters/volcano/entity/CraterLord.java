package de.derpvpclient.lostchapters.volcano.entity;

import de.derpvpclient.lostchapters.entity.BossHazard;
import de.derpvpclient.lostchapters.entity.BossMonster;
import de.derpvpclient.lostchapters.entity.BossPose;
import de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters;
import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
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
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Der Kraterfürst: ein Riese aus Basalt und Glut, geweckt am Altar des Kratertempels.
 * <ul>
 * <li>Glutregen: er reckt die Arme zum Himmel, Flammenkreise zeigen die Stellen, dort schlagen Lavabrocken ein.</li>
 * <li>Erdstoß (nah): er schlägt auf den Boden, ein Glutring läuft nach außen. Überspringen!</li>
 * <li>Glutspalten: drei Risse laufen im Fächer von ihm weg, aus ihnen brechen Lavasäulen. Dazwischen ist man sicher.</li>
 * <li>Lavaspucke (fern): er legt den Kopf in den Nacken und spuckt einen Fächer aus Feuerkugeln.</li>
 * <li>Ansturm: er duckt sich und stürmt geradeaus. Rennt er gegen eine Wand, ist er kurz benommen.</li>
 * <li>Unter der Hälfte Leben ruft er Magmakriecher und ein Glutgerippe, wird schneller und greift öfter an.</li>
 * </ul>
 */
public class CraterLord extends BossMonster {
	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),
		BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
	public static final int METEORS = 0, STOMP = 1, SPIT = 2, CRACKS = 3, CHARGE = 4;
	private int chargeTicks;
	private int stunTicks;
	private final List<Entity> rammed = new ArrayList<>();
	private int phase;

	public CraterLord(EntityType<? extends CraterLord> type, Level level) {
		super(type, level);
		this.xpReward = 200;
		this.setPersistenceRequired();
		this.setPathfindingMalus(PathType.LAVA, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes()
			.add(Attributes.MAX_HEALTH, 340.0)
			.add(Attributes.ARMOR, 8.0)
			.add(Attributes.ATTACK_DAMAGE, 12.0)
			.add(Attributes.ATTACK_KNOCKBACK, 2.0)
			.add(Attributes.MOVEMENT_SPEED, 0.22)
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
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this, Monster.class));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			if (this.random.nextInt(2) == 0) this.level().addParticle(ParticleTypes.LAVA, this.getRandomX(0.8), this.getRandomY(), this.getRandomZ(0.8), 0, 0, 0);
			this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.6), this.getY() + this.getBbHeight(), this.getRandomZ(0.6), 0, 0.05, 0);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		if (this.chargeTicks > 0) this.tickCharge(level);
		if (this.stunTicks > 0) {
			this.stunTicks--;
			this.holdStill();
		}
		this.tickAttacks(level);
		if (this.phase == 0 && this.getHealth() < this.getMaxHealth() / 2) {
			this.phase = 1;
			this.bossEvent.setColor(BossEvent.BossBarColor.YELLOW);
			this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.27);
			this.playSound(SoundEvents.BLAZE_AMBIENT, 4.0F, 0.4F);
			for (ServerPlayer p : this.bossEvent.getPlayers()) p.sendOverlayMessage(Component.translatable("lostchapters.crater_lord.rage"));
			this.summon(level, VolcanoMonsters.MAGMA_CREEPER, 2);
			this.summon(level, VolcanoMonsters.EMBER_SKELETON, 1);
		}
	}

	@Override
	protected List<Integer> attackOptions(LivingEntity target, float d) {
		boolean sees = this.hasLineOfSight(target);
		List<Integer> options = new ArrayList<>(List.of(METEORS));
		if (d < 8.0F) options.add(STOMP);
		if (d < 14.0F) options.add(CRACKS);
		if (d > 6.0F && sees) options.add(SPIT);
		if (d > 5.0F && d < 18.0F && sees && Math.abs(target.getY() - this.getY()) < 2.0) options.add(CHARGE);
		return options;
	}

	@Override
	protected int attackPause() {
		return this.phase >= 1 ? 32 : 50;
	}

	@Override
	protected boolean isActing() {
		return this.chargeTicks > 0 || this.stunTicks > 0;
	}

	@Override
	protected BossPose prepareAttack(ServerLevel level, int attack) {
		return switch (attack) {
			case STOMP -> { this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 0.6F); yield BossPose.SLAM; }
			case CRACKS -> { this.playSound(SoundEvents.WARDEN_DIG, 2.0F, 0.8F); yield BossPose.SPREAD; }
			case SPIT -> { this.playSound(SoundEvents.LAVA_POP, 3.0F, 0.4F); yield BossPose.SPIT; }
			case CHARGE -> { this.playSound(SoundEvents.HOGLIN_ANGRY, 3.0F, 0.4F); yield BossPose.CHARGE; }
			default -> { this.playSound(SoundEvents.BLAZE_AMBIENT, 3.0F, 0.4F); yield BossPose.RAISE; }
		};
	}

	@Override
	protected void fireAttack(ServerLevel level, int attack, @Nullable LivingEntity target) {
		switch (attack) {
			case STOMP -> {
				this.playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2.5F, 0.6F);
				BossHazard.spawn(level, BossHazard.Kind.EMBER_RING, this, this.position(), 0.0F, 0);
			}
			case CRACKS -> {
				this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.5F);
				for (int i = -1; i <= 1; i++) this.line(level, BossHazard.Kind.LAVA, i * 0.55F, 10, 10);
			}
			case SPIT -> {
				if (target == null || !target.isAlive()) return;
				this.playSound(SoundEvents.BLAZE_SHOOT, 2.0F, 0.5F);
				Vec3 eye = this.getEyePosition();
				Vec3 dir = target.getEyePosition().subtract(eye).normalize();
				for (int i = -2; i <= 2; i++) {
					Vec3 d = dir.yRot(i * 0.2F);
					SmallFireball ball = new SmallFireball(level, this, d);
					ball.setPos(eye.x + d.x, eye.y, eye.z + d.z);
					level.addFreshEntity(ball);
				}
			}
			case CHARGE -> {
				this.rammed.clear();
				this.chargeTicks = 22;
			}
			case METEORS -> {
				Vec3 center = target != null ? target.position() : this.aimPos;
				for (int i = 0; i < (this.phase >= 1 ? 8 : 5); i++) {
					Vec3 p = BossHazard.ground(level, i == 0 ? center : center.add(this.random.nextInt(11) - 5, 0, this.random.nextInt(11) - 5));
					if (p != null) BossHazard.spawn(level, BossHazard.Kind.BOMB, this, p, this.random.nextFloat() * 360.0F, 24 + i * 4);
				}
			}
			default -> {}
		}
	}

	/** Ansturm: geradeaus, bis er müde ist oder gegen eine Wand rennt. */
	private void tickCharge(ServerLevel level) {
		this.holdStill();
		this.chargeTicks--;
		// Eine Stufe schafft er, bei allem Höheren bleibt er hängen.
		if (this.chargeTicks < 20 && this.horizontalCollision) {
			this.chargeTicks = 0;
			this.stunTicks = 50;
			this.strike(level, BossPose.STUNNED);
			this.playSound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
			return;
		}
		this.setDeltaMovement(this.aimDir.x * 0.8, this.getDeltaMovement().y, this.aimDir.z * 0.8);
		level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + 0.2, this.getZ(), 10, 0.8, 0.1, 0.8, 0.02);
		if (this.chargeTicks % 4 == 0) this.playSound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.4),
			e -> e != this && (!(e instanceof Monster) || e == this.getTarget()) && !this.rammed.contains(e))) {
			this.rammed.add(e);
			if (!e.hurtServer(level, this.damageSources().mobAttack(this), 10.0F)) continue;
			e.setDeltaMovement(this.aimDir.x * 1.4, 0.6, this.aimDir.z * 1.4);
			e.needsSync = true;
		}
	}

	private void summon(ServerLevel level, EntityType<? extends Mob> type, int count) {
		for (int i = 0; i < count; i++) {
			Mob mob = type.create(level, EntitySpawnReason.MOB_SUMMONED);
			if (mob == null) continue;
			double angle = this.random.nextDouble() * Math.PI * 2;
			mob.snapTo(this.getX() + Math.cos(angle) * 4, this.getY(), this.getZ() + Math.sin(angle) * 4, this.random.nextFloat() * 360.0F, 0.0F);
			mob.setTarget(this.getTarget());
			level.addFreshEntity(mob);
			level.sendParticles(ParticleTypes.LAVA, mob.getX(), mob.getY() + 0.5, mob.getZ(), 20, 0.4, 0.6, 0.4, 0.1);
		}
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
		return SoundEvents.BLAZE_BURN;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.IRON_GOLEM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.RAVAGER_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return 0.5F;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("Phase", this.phase);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.phase = input.getIntOr("Phase", 0);
		if (this.phase >= 1) this.bossEvent.setColor(BossEvent.BossBarColor.YELLOW);
		if (this.hasCustomName()) this.bossEvent.setName(this.getDisplayName());
	}
}
