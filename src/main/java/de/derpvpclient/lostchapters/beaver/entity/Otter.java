package de.derpvpclient.lostchapters.beaver.entity;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.beaver.BeaverAdvancements;
import de.derpvpclient.lostchapters.beaver.BeaverBlocks;
import de.derpvpclient.lostchapters.beaver.BeaverItems;
import de.derpvpclient.lostchapters.beaver.BeaverSounds;
import de.derpvpclient.lostchapters.beaver.BeaverTags;
import de.derpvpclient.lostchapters.beaver.block.MusselBedBlock;
import de.derpvpclient.lostchapters.beaver.world.DamPlan;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Otter: treibt auf dem Rücken, holt Muscheln vom Grund und knackt sie auf dem Bauch. Wer ihm Fisch gibt, dem bringt er etwas vom Flussbett mit. */
public class Otter extends Animal {
	public static final int SWIMS = 0, FLOATS = 1, CRACKS = 2;
	private static final ResourceKey<LootTable> FINDS = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("gameplay/otter_diving"));
	private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(Otter.class, EntityDataSerializers.INT);
	/** Für diesen Spieler taucht er gerade. */
	private @Nullable UUID friend;
	private int feastDelay = 200;
	/** Nur Client: 0 auf dem Bauch, 1 auf dem Rücken, und das Klopfen auf die Muschel. */
	public float back, oBack, crack, oCrack;

	public Otter(EntityType<? extends Otter> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.WATER, 0.0F);
		this.moveControl = new SmoothSwimmingMoveControl<>(this, 85, 10, 0.1F, 0.5F, false);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.7).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(2, new DiveGoal());
		this.goalSelector.addGoal(3, new BreedGoal(this, 0.8));
		this.goalSelector.addGoal(4, new TemptGoal(this, 0.9, s -> this.isFood(s) || s.is(ItemTags.FISHES), false));
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 0.9));
		this.goalSelector.addGoal(6, new HomeGoal());
		this.goalSelector.addGoal(7, new FeastGoal());
		this.goalSelector.addGoal(8, new BackGoal());
		this.goalSelector.addGoal(9, new RandomSwimmingGoal(this, 0.7, 30) {
			@Override
			public boolean canUse() {
				return Otter.this.isInWater() && super.canUse();
			}
		});
		this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.5) {
			@Override
			public boolean canUse() {
				return !Otter.this.isInWater() && super.canUse();
			}
		});
		this.goalSelector.addGoal(11, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(12, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(MODE, SWIMS);
	}

	public int mode() {
		return this.entityData.get(MODE);
	}

	private void mode(int mode) {
		this.entityData.set(MODE, mode);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		return new AmphibiousPathNavigation(this, level);
	}

	/** Höhe der Wasseroberfläche über ihm, NaN ohne Wasser. */
	private double surface() {
		BlockPos p = this.blockPosition();
		for (int i = 0; i < 12; i++, p = p.above()) {
			if (!this.level().getFluidState(p).is(FluidTags.WATER)) return i == 0 ? Double.NaN : p.getY() - 0.12;
		}
		return Double.NaN;
	}

	@Override
	protected void travelInWater(Vec3 input, double gravity, boolean falling, double oldY) {
		this.moveRelative(this.getSpeed(), input);
		if (this.mode() != SWIMS) {
			double surface = this.surface();
			// Je näher an der Oberfläche, desto langsamer, sonst springt er aus dem Wasser.
			if (!Double.isNaN(surface)) this.setDeltaMovement(this.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, Math.clamp((surface - 0.32 - this.getY()) * 0.15, -0.08, 0.12)));
		}
		this.move(MoverType.SELF, this.getDeltaMovement());
		this.setDeltaMovement(this.getDeltaMovement().scale(0.9));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!this.level().isClientSide()) {
			if (this.feastDelay > 0) this.feastDelay--;
			if (this.mode() != SWIMS && !this.isInWater()) this.mode(SWIMS);
			return;
		}
		this.oBack = this.back;
		this.oCrack = this.crack;
		this.back = Math.clamp(this.back + (this.mode() != SWIMS ? 0.08F : -0.12F), 0.0F, 1.0F);
		this.crack = Math.clamp(this.crack + (this.mode() == CRACKS ? 0.2F : -0.2F), 0.0F, 1.0F);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!stack.is(ItemTags.FISHES) || this.isBaby() || this.friend != null) return super.mobInteract(player, hand);
		if (this.level() instanceof ServerLevel level) {
			if (!this.isInWater() && DamPlan.find(this.blockPosition(), 8, 4, p -> level.getFluidState(p).is(FluidTags.WATER)) == null) return InteractionResult.PASS;
			this.feed(level, player, stack);
		}
		return InteractionResult.SUCCESS;
	}

	private void feed(ServerLevel level, Player player, ItemStack fish) {
		level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(fish)), this.getX(), this.getEyeY(), this.getZ(), 8, 0.15, 0.1, 0.15, 0.03);
		fish.consume(1, player);
		this.heal(4);
		this.friend = player.getUUID();
		this.setPersistenceRequired();
		this.playSound(BeaverSounds.OTTER_AMBIENT, 1.0F, 1.2F);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(BeaverTags.OTTER_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		Otter baby = BeaverEntities.OTTER.create(level, EntitySpawnReason.BREEDING);
		if (baby != null) baby.setPersistenceRequired();
		return baby;
	}

	@Override
	public boolean checkSpawnObstruction(LevelReader level) {
		return level.isUnobstructed(this);
	}

	public static boolean checkSpawn(EntityType<Otter> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		int sea = level.getSeaLevel();
		return pos.getY() >= sea - 8 && pos.getY() <= sea + 2 && level.getFluidState(pos).is(FluidTags.WATER);
	}

	@Override
	public float getWalkTargetValue(BlockPos pos, LevelReader level) {
		return level.getFluidState(pos).is(FluidTags.WATER) ? 5.0F : level.getPathfindingCostFromLightLevels(pos);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isEyeInFluid(FluidTags.WATER) ? null : BeaverSounds.OTTER_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return BeaverSounds.OTTER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return BeaverSounds.OTTER_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.storeNullable("Friend", UUIDUtil.CODEC, this.friend);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.friend = input.read("Friend", UUIDUtil.CODEC).orElse(null);
	}

	// ---------- Verhalten ----------

	/** Grund unter Wasser in der Nähe, am liebsten tief. */
	private @Nullable BlockPos bottom() {
		BlockPos best = null;
		int deepest = 0;
		for (int i = 0; i < 24; i++) {
			BlockPos p = this.blockPosition().offset(this.random.nextInt(17) - 8, 2, this.random.nextInt(17) - 8);
			int steps = 0;
			while (steps++ < 8 && !this.level().getFluidState(p).is(FluidTags.WATER)) p = p.below();
			int depth = 0;
			while (depth < 12 && this.level().getFluidState(p.below()).is(FluidTags.WATER)) {
				p = p.below();
				depth++;
			}
			if (this.level().getFluidState(p).is(FluidTags.WATER) && depth + 1 > deepest) {
				deepest = depth + 1;
				best = p;
			}
		}
		return best;
	}

	/** Für Fisch: hinab, im Grund wühlen, zurück zum Spieler und das Gefundene hinlegen. */
	private class DiveGoal extends Goal {
		private @Nullable BlockPos bottom;
		private int ticks, digging;
		private ItemStack found = ItemStack.EMPTY;

		DiveGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return Otter.this.friend != null && (this.bottom = Otter.this.bottom()) != null;
		}

		@Override
		public boolean canContinueToUse() {
			return Otter.this.friend != null && this.ticks < 900;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.ticks = this.digging = 0;
			this.found = ItemStack.EMPTY;
			Otter.this.mode(SWIMS);
		}

		@Override
		public void tick() {
			if (!(Otter.this.level() instanceof ServerLevel level)) return;
			this.ticks++;
			if (this.found.isEmpty()) {
				Vec3 to = Vec3.atBottomCenterOf(this.bottom);
				if (Otter.this.distanceToSqr(to) > 3 && this.ticks < 300) {
					if (this.ticks % 10 == 1) Otter.this.getNavigation().moveTo(to.x, to.y, to.z, 1, 1.1);
					return;
				}
				Otter.this.getNavigation().stop();
				if (this.digging++ % 5 == 0) {
					BlockState ground = level.getBlockState(this.bottom.below());
					if (!ground.isAir()) level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), to.x, to.y + 0.1, to.z, 6, 0.25, 0.05, 0.25, 0.05);
					Otter.this.playSound(SoundEvents.BRUSH_GRAVEL, 0.5F, 1.0F);
				}
				if (this.digging < 40) return;
				LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Otter.this.position()).withParameter(LootContextParams.THIS_ENTITY, Otter.this).create(LootContextParamSets.GIFT);
				this.found = level.getServer().reloadableRegistries().getLootTable(FINDS).getRandomItems(params).stream().findFirst().orElse(new ItemStack(BeaverItems.RAW_MUSSEL));
				return;
			}
			Player player = level.getPlayerByUUID(Otter.this.friend);
			boolean near = player == null || player.distanceToSqr(Otter.this) > 40 * 40 || Otter.this.distanceToSqr(player) < 7;
			if (!near && this.ticks < 880) {
				if (this.ticks % 10 == 1) Otter.this.getNavigation().moveTo(player, 1.2);
				return;
			}
			ItemEntity item = new ItemEntity(level, Otter.this.getX(), Otter.this.getEyeY(), Otter.this.getZ(), this.found);
			if (player != null && near) item.setDeltaMovement(player.position().subtract(Otter.this.position()).scale(0.12).add(0, 0.25, 0));
			level.addFreshEntity(item);
			Otter.this.playSound(BeaverSounds.OTTER_AMBIENT, 1.0F, 1.2F);
			level.sendParticles(ParticleTypes.HEART, Otter.this.getX(), Otter.this.getY() + 0.8, Otter.this.getZ(), 4, 0.2, 0.2, 0.2, 0);
			if (player instanceof ServerPlayer p && near) BeaverAdvancements.award(p, "fishy_friendship");
			this.found = ItemStack.EMPTY;
			Otter.this.friend = null;
		}

		@Override
		public void stop() {
			if (!this.found.isEmpty() && Otter.this.level() instanceof ServerLevel level) Otter.this.spawnAtLocation(level, this.found);
			this.found = ItemStack.EMPTY;
			if (this.ticks >= 900) Otter.this.friend = null;
		}
	}

	/** Muschel vom Grund holen und oben auf dem Bauch knacken. */
	private class FeastGoal extends Goal {
		private @Nullable BlockPos bed;
		private int ticks, cracking;
		private boolean has;

		FeastGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (Otter.this.feastDelay > 0 || Otter.this.isBaby() || !Otter.this.isInWater() || Otter.this.random.nextInt(this.adjustedTickDelay(20)) != 0) return false;
			this.bed = DamPlan.find(Otter.this.blockPosition(), 10, 8, p -> Otter.this.level().getBlockState(p).is(BeaverBlocks.MUSSEL_BED));
			if (this.bed == null) Otter.this.feastDelay = 200;
			return this.bed != null;
		}

		@Override
		public boolean canContinueToUse() {
			return this.bed != null && this.ticks < 500;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.ticks = this.cracking = 0;
			this.has = false;
		}

		@Override
		public void tick() {
			if (this.bed == null || !(Otter.this.level() instanceof ServerLevel level)) return;
			this.ticks++;
			if (!this.has) {
				BlockState at = level.getBlockState(this.bed);
				if (!at.is(BeaverBlocks.MUSSEL_BED)) {
					this.bed = null;
				} else if (Otter.this.distanceToSqr(Vec3.atCenterOf(this.bed)) > 3.2) {
					if (this.ticks % 10 == 1) Otter.this.getNavigation().moveTo(this.bed.getX() + 0.5, this.bed.getY() + 0.3, this.bed.getZ() + 0.5, 1, 1.0);
				} else {
					// Eine lässt er immer stehen, damit die Bank nachwächst.
					if (at.getValue(MusselBedBlock.MUSSELS) > 1) MusselBedBlock.takeOne(level, this.bed, at);
					this.has = true;
					Otter.this.getNavigation().stop();
					Otter.this.mode(CRACKS);
				}
				return;
			}
			Otter.this.mode(CRACKS);
			if (Double.isNaN(Otter.this.surface()) || Otter.this.surface() - Otter.this.getY() > 0.7) return;
			if (++this.cracking % 14 == 0) {
				Otter.this.playSound(BeaverSounds.OTTER_CRACK, 0.7F, 0.9F + Otter.this.random.nextFloat() * 0.2F);
				level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, BeaverItems.RAW_MUSSEL), Otter.this.getX(), Otter.this.getY() + 0.55, Otter.this.getZ(), 4, 0.05, 0.05, 0.05, 0.04);
			}
			if (this.cracking < 100) return;
			Otter.this.heal(2);
			this.bed = null;
		}

		@Override
		public void stop() {
			Otter.this.mode(SWIMS);
			Otter.this.feastDelay = 1200 + Otter.this.random.nextInt(1200);
		}
	}

	/** Lässt sich auf dem Rücken treiben. */
	private class BackGoal extends Goal {
		private int ticks;

		BackGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return Otter.this.isInWater() && !Otter.this.isEyeInFluidDeep() && Otter.this.random.nextInt(this.adjustedTickDelay(120)) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return this.ticks > 0 && Otter.this.isInWater() && Otter.this.hurtTime == 0;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.ticks = 200 + Otter.this.random.nextInt(400);
			Otter.this.getNavigation().stop();
			Otter.this.mode(FLOATS);
		}

		@Override
		public void tick() {
			this.ticks--;
			Otter.this.setYRot(Otter.this.getYRot() + 0.4F);
			Otter.this.yBodyRot = Otter.this.yHeadRot = Otter.this.getYRot();
		}

		@Override
		public void stop() {
			Otter.this.mode(SWIMS);
		}
	}

	/** Mehr als drei Blöcke Wasser über ihm. */
	private boolean isEyeInFluidDeep() {
		double surface = this.surface();
		return Double.isNaN(surface) || surface - this.getY() > 3.5;
	}

	/** An Land will er nach einer Weile zurück ins Wasser. */
	private class HomeGoal extends Goal {
		private @Nullable BlockPos water;

		HomeGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (Otter.this.isInWater() || Otter.this.random.nextInt(this.adjustedTickDelay(80)) != 0) return false;
			this.water = DamPlan.find(Otter.this.blockPosition(), 14, 6, p -> Otter.this.level().getFluidState(p).is(FluidTags.WATER));
			return this.water != null;
		}

		@Override
		public boolean canContinueToUse() {
			return !Otter.this.isInWater() && !Otter.this.getNavigation().isDone();
		}

		@Override
		public void start() {
			Otter.this.getNavigation().moveTo(this.water.getX() + 0.5, this.water.getY(), this.water.getZ() + 0.5, 0, 0.8);
		}
	}
}
