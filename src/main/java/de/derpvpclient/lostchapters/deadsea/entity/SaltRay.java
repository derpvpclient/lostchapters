package de.derpvpclient.lostchapters.deadsea.entity;

import de.derpvpclient.lostchapters.deadsea.DeadSeaAdvancements;
import de.derpvpclient.lostchapters.deadsea.DeadSeaEntities;
import de.derpvpclient.lostchapters.deadsea.DeadSeaSounds;
import de.derpvpclient.lostchapters.deadsea.DeadSeaTags;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Salzrochen: gleitet in Schwärmen knapp über dem Boden, auch über Lava und Lauge. Mit Riffholztrieben gezähmt,
 * trägt er einen Reiter ohne Sattel.
 */
public class SaltRay extends Animal {
	private static final EntityDataAccessor<Boolean> TAME = SynchedEntityData.defineId(SaltRay.class, EntityDataSerializers.BOOLEAN);

	public SaltRay(EntityType<? extends SaltRay> type, Level level) {
		super(type, level);
		this.blocksBuilding = true;
		for (PathType t : new PathType[] {PathType.LAVA, PathType.WATER, PathType.FIRE, PathType.FIRE_IN_NEIGHBOR}) this.setPathfindingMalus(t, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 24.0).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.15, s -> s.is(DeadSeaTags.SALT_RAY_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new SchoolGoal());
		this.goalSelector.addGoal(6, new RandomStrollGoal(this, 1.0, 40));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(TAME, false);
	}

	public boolean isTame() {
		return this.entityData.get(TAME);
	}

	public void setTame(boolean tame) {
		this.entityData.set(TAME, tame);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (this.isFood(stack) && !this.isTame() && !this.isBaby()) {
			if (this.level() instanceof ServerLevel level) {
				this.usePlayerItem(player, hand, stack);
				boolean tamed = this.random.nextInt(3) == 0;
				if (tamed) this.setTame(true);
				level.sendParticles(tamed ? ParticleTypes.HEART : ParticleTypes.SMOKE, this.getX(), this.getY() + 1.0, this.getZ(), 7, 0.6, 0.3, 0.6, 0.02);
				this.playSound(DeadSeaSounds.RAY_AMBIENT, 1.0F, tamed ? 1.3F : 0.9F);
			}
			return InteractionResult.SUCCESS;
		}
		if (this.isTame() && !this.isFood(stack) && !this.isVehicle() && !this.isBaby() && !player.isSecondaryUseActive()) {
			if (!this.level().isClientSide()) player.startRiding(this);
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	// ---------- Reiten ----------

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		return this.isTame() && this.getFirstPassenger() instanceof Player player ? player : super.getControllingPassenger();
	}

	@Override
	protected void tickRidden(Player rider, Vec3 input) {
		this.setRot(rider.getYRot(), rider.getXRot() * 0.4F);
		this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
		super.tickRidden(rider, input);
		if (rider instanceof ServerPlayer player && player.tickCount % 10 == 0 && this.level().getFluidState(this.blockPosition().below()).is(FluidTags.LAVA) | this.isInLava())
			DeadSeaAdvancements.award(player, "ray_taxi");
	}

	@Override
	protected Vec3 getRiddenInput(Player rider, Vec3 input) {
		return new Vec3(rider.xxa * 0.5, 0, rider.zza < 0 ? rider.zza * 0.35 : rider.zza);
	}

	@Override
	protected float getRiddenSpeed(Player rider) {
		return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * (rider.isSprinting() ? 1.35F : 1.0F);
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return !this.isVehicle();
	}

	@Override
	public boolean dismountsUnderwater() {
		return false;
	}

	/** Absteigen: auf festen Boden in der Nähe, sonst bleibt man oben stehen. */
	@Override
	public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
		BlockPos at = this.blockPosition();
		for (int r = 1; r <= 2; r++) for (BlockPos p : BlockPos.betweenClosed(at.offset(-r, -1, -r), at.offset(r, 1, r))) {
			if (this.level().getBlockState(p.below()).isFaceSturdy(this.level(), p.below(), net.minecraft.core.Direction.UP) && this.level().getFluidState(p).isEmpty()
				&& this.level().noCollision(passenger, passenger.getDimensions(passenger.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(p)))) return Vec3.atBottomCenterOf(p);
		}
		return new Vec3(this.getX(), this.getBoundingBox().maxY, this.getZ());
	}

	// ---------- Gleiten auf Lava und Lauge ----------

	@Override
	public boolean canStandOnFluid(FluidState fluid) {
		return fluid.is(FluidTags.LAVA) || fluid.is(FluidTags.WATER);
	}

	@Override
	public VoxelShape getLiquidCollisionShape() {
		return Block.column(16.0, 0.0, 14.0);
	}

	@Override
	public void tick() {
		super.tick();
		if (this.isInLava() || this.isInWater()) {
			boolean above = CollisionContext.of(this).isAbove(this.getLiquidCollisionShape(), this.blockPosition(), true);
			if (above && this.level().getFluidState(this.blockPosition().above()).isEmpty()) this.setOnGround(true);
			else this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(0.0, 0.08, 0.0));
		}
	}

	@Override
	protected void checkFallDamage(boolean onGround, BlockState state, BlockPos pos) {
		// Er gleitet zu Boden, auch mit Reiter.
		this.resetFallDistance();
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.onGround() && this.getDeltaMovement().y < -0.18 && !this.isInLava()) this.setDeltaMovement(this.getDeltaMovement().multiply(1, 0.8, 1));
	}

	@Override
	public boolean isOnFire() {
		return false;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
	}

	@Override
	protected boolean shouldPassengersInheritMalus() {
		return true;
	}

	@Override
	public float getWalkTargetValue(BlockPos pos, LevelReader level) {
		return level.getBlockState(pos.below()).is(DeadSeaTags.SEABED) ? 6.0F : 0.0F;
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new GroundPathNavigation(this, level) {
			@Override
			protected PathFinder createPathFinder(int nodes) {
				this.nodeEvaluator = new WalkNodeEvaluator();
				return new PathFinder(this.nodeEvaluator, nodes);
			}

			@Override
			public boolean isStableDestination(BlockPos pos) {
				return !this.level.getFluidState(pos).isEmpty() || super.isStableDestination(pos);
			}
		};
	}

	// ---------- Übliches ----------

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(DeadSeaTags.SALT_RAY_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		SaltRay baby = DeadSeaEntities.SALT_RAY.create(level, EntitySpawnReason.BREEDING);
		if (baby != null) baby.setTame(this.isTame());
		return baby;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return DeadSeaSounds.RAY_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return DeadSeaSounds.RAY_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return DeadSeaSounds.RAY_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Tame", this.isTame());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setTame(input.getBooleanOr("Tame", false));
	}

	/** Bleibt beim Schwarm: wer zu weit abkommt, folgt dem ältesten Rochen in der Nähe. */
	private class SchoolGoal extends Goal {
		private @Nullable SaltRay leader;

		SchoolGoal() {
			this.setFlags(java.util.EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (SaltRay.this.isVehicle() || SaltRay.this.random.nextInt(reducedTickDelay(20)) != 0) return false;
			List<SaltRay> school = SaltRay.this.level().getEntitiesOfClass(SaltRay.class, SaltRay.this.getBoundingBox().inflate(20, 8, 20), r -> !r.isBaby() && r.getId() < SaltRay.this.getId());
			this.leader = school.stream().min(java.util.Comparator.comparingInt(Entity::getId)).orElse(null);
			return this.leader != null && SaltRay.this.distanceToSqr(this.leader) > 25;
		}

		@Override
		public void start() {
			SaltRay.this.getNavigation().moveTo(this.leader, 1.15);
		}

		@Override
		public boolean canContinueToUse() {
			return !SaltRay.this.getNavigation().isDone() && this.leader != null && SaltRay.this.distanceToSqr(this.leader) > 9;
		}
	}
}
