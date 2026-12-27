package de.derpvpclient.lostchapters.weather.entity;

import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.Sky;
import de.derpvpclient.lostchapters.weather.WeatherEntities;
import de.derpvpclient.lostchapters.weather.WeatherItems;
import de.derpvpclient.lostchapters.weather.WeatherSounds;
import de.derpvpclient.lostchapters.weather.WeatherTags;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;

/** Laubfrosch: klein, klettert an Wänden und Blättern, quakt kurz bevor es regnet. Mit einer Glasflasche lässt er sich einfangen. */
public class TreeFrog extends Animal {
	private static final EntityDataAccessor<Boolean> CLIMBING = SynchedEntityData.defineId(TreeFrog.class, EntityDataSerializers.BOOLEAN);
	private static final byte CROAK = 61;
	/** So lange vor einer Front fangen die Frösche an zu quaken. */
	private static final int CROAK_AHEAD = 1800;
	/** Nur Client: Schallblase und Kletterhaltung. */
	public int croakTicks;
	public float climb, oClimb;

	public TreeFrog(EntityType<? extends TreeFrog> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 4.0).add(Attributes.MOVEMENT_SPEED, 0.28);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.1, s -> s.is(WeatherTags.TREE_FROG_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new ClimbIntoLeaves(this));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	/** Sucht sich eine Baumkrone in der Nähe und klettert hinauf. */
	private static class ClimbIntoLeaves extends Goal {
		private final TreeFrog frog;
		private @Nullable BlockPos target;
		private int time;

		ClimbIntoLeaves(TreeFrog frog) {
			this.frog = frog;
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (this.frog.random.nextInt(reducedTickDelay(240)) != 0) return false;
			Level level = this.frog.level();
			for (int i = 0; i < 12; i++) {
				BlockPos at = this.frog.blockPosition().offset(this.frog.random.nextInt(13) - 6, 0, this.frog.random.nextInt(13) - 6);
				BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at);
				if (top.getY() > this.frog.getY() + 1.5 && top.getY() < this.frog.getY() + 12 && level.getBlockState(top.below()).is(BlockTags.LEAVES)) {
					this.target = top;
					return true;
				}
			}
			return false;
		}

		@Override
		public void start() {
			this.time = 400;
			this.frog.getNavigation().moveTo(this.target.getX() + 0.5, this.target.getY(), this.target.getZ() + 0.5, 1.0);
		}

		@Override
		public boolean canContinueToUse() {
			return --this.time > 0 && this.frog.distanceToSqr(this.target.getX() + 0.5, this.target.getY(), this.target.getZ() + 0.5) > 1.5;
		}
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new WallClimberNavigation(this, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(CLIMBING, false);
	}

	@Override
	public boolean onClimbable() {
		return this.entityData.get(CLIMBING);
	}

	@Override
	public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			if (this.croakTicks > 0) this.croakTicks--;
			this.oClimb = this.climb;
			this.climb = Math.clamp(this.climb + (this.onClimbable() ? 0.2F : -0.2F), 0.0F, 1.0F);
			return;
		}
		this.entityData.set(CLIMBING, this.horizontalCollision);
		if (this.tickCount % 20 == 0 && !this.isBaby() && this.random.nextInt(this.feelsRain() ? 4 : 40) == 0) {
			this.playSound(WeatherSounds.TREE_FROG_CROAK, 0.7F, 0.9F + this.random.nextFloat() * 0.25F);
			this.level().broadcastEntityEvent(this, CROAK);
		}
	}

	/** Spürt eine nahende Front oder sitzt schon im Regen. */
	private boolean feelsRain() {
		if (!(this.level() instanceof ServerLevel level) || !Fronts.hasFronts(level, this.blockPosition())) return false;
		return Fronts.ticksUntilNext(level) < CROAK_AHEAD || Fronts.skyAt(level, this.blockPosition()) == Sky.RAIN;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == CROAK) this.croakTicks = 24;
		else super.handleEntityEvent(id);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(Items.GLASS_BOTTLE) || this.isBaby()) return super.mobInteract(player, hand);
		if (!this.level().isClientSide()) {
			ItemStack bottle = new ItemStack(WeatherItems.TREE_FROG_BOTTLE);
			if (this.hasCustomName()) bottle.set(DataComponents.CUSTOM_NAME, this.getCustomName());
			this.playSound(SoundEvents.BOTTLE_FILL, 1.0F, 1.2F);
			player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, bottle, false));
			this.discard();
		}
		return InteractionResult.SUCCESS;
	}

	/** Lässt einen gefangenen Frosch wieder frei. */
	public static void release(ServerLevel level, BlockPos pos, ItemStack from, EntitySpawnReason reason) {
		TreeFrog frog = WeatherEntities.TREE_FROG.create(level, reason);
		if (frog == null) return;
		frog.snapTo(pos.getX() + 0.5, pos.getY() + 0.1, pos.getZ() + 0.5, level.getRandom().nextFloat() * 360, 0);
		frog.setPersistenceRequired();
		if (from.has(DataComponents.CUSTOM_NAME)) frog.setCustomName(from.get(DataComponents.CUSTOM_NAME));
		level.addFreshEntity(frog);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(WeatherTags.TREE_FROG_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return WeatherEntities.TREE_FROG.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return WeatherSounds.TREE_FROG_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return WeatherSounds.TREE_FROG_DEATH;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(WeatherSounds.TREE_FROG_HOP, 0.1F, 1.0F + this.random.nextFloat() * 0.3F);
	}
}
