package de.derpvpclient.lostchapters.volcano.entity;

import de.derpvpclient.lostchapters.volcano.MagmaHammerItem;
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
 * <li>Glutregen: Flammen zeigen fünf Stellen um sein Ziel, eine Sekunde später schlagen dort Glutbrocken ein.</li>
 * <li>Erdstoß (nah): er stampft auf, eine Druckwelle schleudert alle in die Luft und setzt sie in Brand.</li>
 * <li>Lavaspucke (fern): ein Fächer aus drei Feuerkugeln.</li>
 * <li>Unter der Hälfte Leben ruft er Magmakriecher und ein Glutgerippe, wird schneller und greift öfter an.</li>
 * </ul>
 */
public class CraterLord extends Monster {
	private final ServerBossEvent bossEvent = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(),
		BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
	private static final byte SLAM_EVENT = 64;
	private static final int METEORS = 0, STOMP = 1, SPIT = 2;
	private int attackCooldown = 70;
	private int attackDelay = -1;
	private int attack = -1;
	private int lastAttack = -1;
	private final List<Vec3> strikes = new ArrayList<>();
	private int phase;
	/** Clientseitig: Ticks der Schlag-Animation (gleiches Modell wie der Sturmwächter). */
	public int slamTicks;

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
		if (this.slamTicks > 0) this.slamTicks--;
		if (this.level().isClientSide()) {
			if (this.random.nextInt(2) == 0) this.level().addParticle(ParticleTypes.LAVA, this.getRandomX(0.8), this.getRandomY(), this.getRandomZ(0.8), 0, 0, 0);
			this.level().addParticle(ParticleTypes.LARGE_SMOKE, this.getRandomX(0.6), this.getY() + this.getBbHeight(), this.getRandomZ(0.6), 0, 0.05, 0);
		}
	}

	@Override
	protected void customServerAiStep(ServerLevel level) {
		super.customServerAiStep(level);
		this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
		LivingEntity target = this.getTarget();
		if (this.attack == METEORS && this.attackDelay % 3 == 0)
			for (Vec3 p : this.strikes) level.sendParticles(ParticleTypes.FLAME, p.x, p.y + 0.2, p.z, 10, 0.6, 0.1, 0.6, 0.02);
		if (this.attackDelay > 0 && --this.attackDelay == 0) this.fireAttack(level, target);
		else if (target != null && target.isAlive() && this.attackDelay <= 0 && --this.attackCooldown <= 0 && this.distanceTo(target) < 24.0F)
			this.startAttack(level, target);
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

	private void startAttack(ServerLevel level, LivingEntity target) {
		float d = this.distanceTo(target);
		List<Integer> options = new ArrayList<>(List.of(METEORS));
		if (d < 7.0F) options.add(STOMP);
		if (d > 5.0F && this.hasLineOfSight(target)) options.add(SPIT);
		if (options.size() > 1) options.remove((Integer) this.lastAttack);
		this.attack = options.get(this.random.nextInt(options.size()));
		this.lastAttack = this.attack;
		this.attackCooldown = this.phase >= 1 ? 45 : 70;
		level.broadcastEntityEvent(this, SLAM_EVENT);
		switch (this.attack) {
			case STOMP -> { this.attackDelay = 12; this.playSound(SoundEvents.RAVAGER_ROAR, 2.0F, 0.6F); }
			case SPIT -> { this.attackDelay = 10; this.playSound(SoundEvents.BLAZE_SHOOT, 2.0F, 0.5F); }
			default -> {
				this.attackDelay = 24;
				this.strikes.clear();
				this.strikes.add(target.position());
				for (int i = 0; i < 4; i++) this.strikes.add(target.position().add(this.random.nextInt(9) - 4, 0, this.random.nextInt(9) - 4));
				this.playSound(SoundEvents.GENERIC_EXPLODE.value(), 2.0F, 0.5F);
			}
		}
	}

	private void fireAttack(ServerLevel level, @Nullable LivingEntity target) {
		int a = this.attack;
		this.attack = -1;
		switch (a) {
			case STOMP -> MagmaHammerItem.shockwave(level, this, this.position(), 7.0, 10.0F);
			case SPIT -> {
				if (target == null || !target.isAlive()) return;
				Vec3 eye = this.getEyePosition();
				Vec3 dir = target.getEyePosition().subtract(eye).normalize();
				for (int i = -1; i <= 1; i++) {
					Vec3 d = dir.yRot(i * 0.25F);
					SmallFireball ball = new SmallFireball(level, this, d);
					ball.setPos(eye.x + d.x, eye.y, eye.z + d.z);
					level.addFreshEntity(ball);
				}
			}
			case METEORS -> {
				for (Vec3 p : this.strikes) {
					SmallFireball ball = new SmallFireball(level, p.x, p.y + 14, p.z, new Vec3(0, -1, 0));
					ball.setOwner(this);
					level.addFreshEntity(ball);
				}
				this.strikes.clear();
			}
			default -> {}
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
	public void handleEntityEvent(byte id) {
		if (id == SLAM_EVENT) this.slamTicks = 20;
		else super.handleEntityEvent(id);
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
