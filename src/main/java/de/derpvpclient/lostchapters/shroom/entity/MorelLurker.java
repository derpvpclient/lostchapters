package de.derpvpclient.lostchapters.shroom.entity;

import de.derpvpclient.lostchapters.shroom.ShroomMobs;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Morchelschreck: steckt bis zum Hut im Boden und sieht aus wie eine große Morchel. Kommt jemand näher, zittert der Hut, dann springt er heraus.
 * Wer schleicht, kommt an ihm vorbei. Wer ihn zuerst trifft, solange er noch steckt, macht doppelten Schaden.
 */
public class MorelLurker extends ShroomMonster {
	public static final int TREMBLING = 1;
	public static final int UP = 2;
	/** So lange klettert er heraus, bevor er zuschlagen kann. */
	private static final int EMERGE_TICKS = 15;
	private int upTime;
	private int calmTime;

	public MorelLurker(EntityType<? extends MorelLurker> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24.0).add(Attributes.MOVEMENT_SPEED, 0.29)
			.add(Attributes.ATTACK_DAMAGE, 5.0).add(Attributes.FOLLOW_RANGE, 16.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.7));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	public boolean isBuried() {
		return this.phase() != UP;
	}

	@Override
	protected boolean posed(int phase) {
		return phase == UP;
	}

	@Override
	protected EntityDimensions getDefaultDimensions(Pose pose) {
		EntityDimensions size = super.getDefaultDimensions(pose);
		return this.isBuried() ? size.scale(1.0F, 0.5F) : size;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level) || this.isNoAi() || !this.isAlive()) return;
		if (!this.isBuried()) {
			this.upTime++;
			this.calmTime = this.getTarget() == null ? this.calmTime + 1 : 0;
			// Beute weg: wieder eingraben.
			if (this.calmTime > 200 && this.onGround() && !this.isInWater()) {
				this.getNavigation().stop();
				this.setPhase(0);
				this.dig(level);
			}
			return;
		}
		// Ohne Boden oder im Wasser gibt es nichts zum Eingraben.
		if (this.isInWater()) {
			this.emerge(level);
			return;
		}
		Player near = level.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 8.0, EntitySelector.NO_CREATIVE_OR_SPECTATOR);
		if (near != null && this.distanceTo(near) < (near.isCrouching() ? 1.3 : 3.5)) {
			this.setTarget(near);
			this.emerge(level);
		} else {
			int next = near != null && !near.isCrouching() ? TREMBLING : 0;
			if (next == TREMBLING && (this.phase() == 0 || this.tickCount % 25 == 0)) this.playSound(ShroomMobs.MOREL_LURKER_TREMBLE, 0.6F, 1.0F);
			this.setPhase(next);
		}
	}

	private void emerge(ServerLevel level) {
		this.upTime = 0;
		this.calmTime = 0;
		this.setPhase(UP);
		this.playSound(ShroomMobs.MOREL_LURKER_EMERGE, 1.0F, 1.0F);
		this.dig(level);
	}

	private void dig(ServerLevel level) {
		level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockStateOn()), this.getX(), this.getY() + 0.1, this.getZ(), 30, 0.4, 0.1, 0.4, 0.1);
	}

	@Override
	protected boolean isImmobile() {
		return super.isImmobile() || this.isBuried() || this.upTime < EMERGE_TICKS;
	}

	@Override
	public boolean isPushable() {
		return !this.isBuried() && super.isPushable();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		boolean surprised = this.isBuried() && source.getEntity() != null;
		boolean hurt = super.hurtServer(level, source, surprised ? damage * 2.0F : damage);
		if (hurt && this.isAlive() && this.isBuried() && !this.isNoAi()) this.emerge(level);
		return hurt;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return this.isBuried() ? null : ShroomMobs.MOREL_LURKER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ShroomMobs.MOREL_LURKER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ShroomMobs.MOREL_LURKER_DEATH;
	}
}
