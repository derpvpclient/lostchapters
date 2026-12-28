package de.derpvpclient.lostchapters.storm.entity;

import de.derpvpclient.lostchapters.storm.StormAdvancements;
import de.derpvpclient.lostchapters.storm.StormEntities;
import de.derpvpclient.lostchapters.storm.StormSounds;
import de.derpvpclient.lostchapters.storm.StormTags;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Murmeltier: steht aufrecht Wache und pfeift, sobald sich ein Monster nähert. Danach verschwindet es für eine Weile
 * im Bau. Wer auf den Pfiff hört, wird im Hochland nicht überrascht.
 */
public class Marmot extends Animal {
	public enum Pose { NORMAL, GUARD, BURROW }

	private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(Marmot.class, EntityDataSerializers.INT);
	private int poseTicks;
	/** 0 = auf allen vieren, 1 = aufrecht / im Boden (nur Client). */
	public float guard, oGuard, sink, oSink;

	public Marmot(EntityType<? extends Marmot> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.25);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, s -> s.is(StormTags.MARMOT_FOOD), true));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(POSE, 0);
	}

	public Pose pose() {
		return Pose.values()[Math.floorMod(this.entityData.get(POSE), 3)];
	}

	private void pose(Pose pose, int ticks) {
		this.entityData.set(POSE, pose.ordinal());
		this.poseTicks = ticks;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		Pose pose = this.pose();
		if (this.level().isClientSide()) {
			this.oGuard = this.guard;
			this.oSink = this.sink;
			this.guard = Math.clamp(this.guard + (pose == Pose.GUARD ? 0.2F : -0.2F), 0.0F, 1.0F);
			this.sink = Math.clamp(this.sink + (pose == Pose.BURROW ? 0.1F : -0.1F), 0.0F, 1.0F);
			return;
		}
		if (pose != Pose.NORMAL) this.getNavigation().stop();
		if (this.poseTicks > 0) this.poseTicks--;
		if (this.tickCount % 10 != 0) return;
		LivingEntity danger = this.danger();
		switch (pose) {
			case BURROW -> {
				if (this.poseTicks == 0 && danger == null) {
					this.dig();
					this.pose(Pose.NORMAL, 100);
				}
			}
			case GUARD -> {
				if (danger != null) this.warn(danger);
				else if (this.poseTicks == 0) this.pose(Pose.NORMAL, 0);
			}
			default -> {
				if (danger != null && !this.isBaby()) this.warn(danger);
				else if (this.poseTicks == 0 && this.onGround() && !this.isInLove() && !this.isBaby() && this.random.nextInt(30) == 0) this.pose(Pose.GUARD, 120 + this.random.nextInt(160));
			}
		}
	}

	private @Nullable LivingEntity danger() {
		if (!(this.level() instanceof ServerLevel level)) return null;
		return level.getNearestEntity(level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(14, 6, 14),
				e -> e instanceof Enemy && !(e instanceof TempleGuard) && this.getSensing().hasLineOfSight(e)),
			net.minecraft.world.entity.ai.targeting.TargetingConditions.forNonCombat().ignoreLineOfSight(), this, this.getX(), this.getY(), this.getZ());
	}

	/** Pfiff, dann ab in den Bau. Alle Spieler in der Nähe sind gewarnt. */
	private void warn(LivingEntity danger) {
		this.playSound(StormSounds.MARMOT_WHISTLE, 1.0F, 0.95F + this.random.nextFloat() * 0.1F);
		for (Player p : this.level().players()) if (p instanceof ServerPlayer sp && p.distanceToSqr(this) < 24 * 24) StormAdvancements.award(sp, "marmot_warning");
		if (this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).is(BlockTags.MINEABLE_WITH_SHOVEL) && this.onGround()) {
			this.dig();
			this.pose(Pose.BURROW, 160 + this.random.nextInt(100));
		} else {
			this.pose(Pose.NORMAL, 60);
			var away = this.position().subtract(danger.position()).normalize().scale(10).add(this.position());
			this.getNavigation().moveTo(away.x, away.y, away.z, 1.6);
		}
	}

	private void dig() {
		if (this.level() instanceof ServerLevel level) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, this.getBlockStateOn()), this.getX(), this.getY() + 0.1, this.getZ(), 24, 0.25, 0.1, 0.25, 0.05);
			this.playSound(StormSounds.MARMOT_DIG, 0.8F, 1.1F);
		}
	}

	public boolean isBurrowed() {
		return this.pose() == Pose.BURROW;
	}

	@Override
	public boolean isPushable() {
		return !this.isBurrowed() && super.isPushable();
	}

	@Override
	public boolean isPickable() {
		return !this.isBurrowed() && super.isPickable();
	}

	@Override
	public boolean canBeSeenAsEnemy() {
		return !this.isBurrowed() && super.canBeSeenAsEnemy();
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		if (this.isBurrowed() && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
		if (this.pose() == Pose.GUARD) this.pose(Pose.NORMAL, 60);
		return super.hurtServer(level, source, amount);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(StormTags.MARMOT_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return StormEntities.MARMOT.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isBurrowed() ? null : StormSounds.MARMOT_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return StormSounds.MARMOT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return StormSounds.MARMOT_DEATH;
	}
}
