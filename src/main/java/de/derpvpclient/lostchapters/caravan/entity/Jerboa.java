package de.derpvpclient.lostchapters.caravan.entity;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import java.util.EnumSet;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jspecify.annotations.Nullable;

/** Springmaus: nachts hüpft sie über die Dünen und gräbt hin und wieder etwas Verlorenes aus dem Sand. Tagsüber döst sie. */
public class Jerboa extends Animal {
	private static final ResourceKey<LootTable> FINDS = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("gameplay/jerboa_digging"));
	private static final EntityDataAccessor<Boolean> DIGGING = SynchedEntityData.defineId(Jerboa.class, EntityDataSerializers.BOOLEAN);
	private int digDelay = 600;
	/** Nur Client. */
	public float dig, oDig, hop, oHop;

	public Jerboa(EntityType<? extends Jerboa> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 4.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.SAFE_FALL_DISTANCE, 8.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, s -> s.is(CaravanTags.DESERT_ANIMAL_FOOD), true));
		this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, Player.class, 6.0F, 1.2, 1.5, e -> !e.isDiscrete()));
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(6, new DigGoal());
		this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 1.0, 0.01F) {
			@Override
			public boolean canUse() {
				// Am Tag bleibt sie meist sitzen.
				return (Jerboa.this.level().isDarkOutside() || Jerboa.this.random.nextInt(5) == 0) && super.canUse();
			}
		});
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(DIGGING, false);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			this.oDig = this.dig;
			this.oHop = this.hop;
			this.dig = Math.clamp(this.dig + (this.entityData.get(DIGGING) ? 0.2F : -0.2F), 0.0F, 1.0F);
			this.hop = Math.clamp(this.hop + (this.onGround() ? -0.3F : 0.25F), 0.0F, 1.0F);
			return;
		}
		if (this.digDelay > 0) this.digDelay--;
		// Läuft nie, sie hüpft.
		if (this.onGround() && !this.getNavigation().isDone() && !this.isInWater()) this.setDeltaMovement(this.getDeltaMovement().multiply(1.25, 0, 1.25).add(0, 0.3, 0));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(CaravanTags.DESERT_ANIMAL_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return CaravanEntities.JERBOA.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.level().isDarkOutside() ? CaravanSounds.JERBOA_AMBIENT : null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return CaravanSounds.JERBOA_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return CaravanSounds.JERBOA_HURT;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putInt("DigDelay", this.digDelay);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.digDelay = input.getIntOr("DigDelay", 600);
	}

	private class DigGoal extends Goal {
		private int ticks;

		DigGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
		}

		@Override
		public boolean canUse() {
			return Jerboa.this.digDelay == 0 && !Jerboa.this.isBaby() && Jerboa.this.level().isDarkOutside() && Jerboa.this.onGround() && Jerboa.this.getBlockStateOn().is(BlockTags.SAND) && Jerboa.this.random.nextInt(40) == 0;
		}

		@Override
		public boolean canContinueToUse() {
			return this.ticks < 70 && Jerboa.this.hurtTime == 0;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void start() {
			this.ticks = 0;
			Jerboa.this.getNavigation().stop();
			Jerboa.this.entityData.set(DIGGING, true);
		}

		@Override
		public void tick() {
			if (!(Jerboa.this.level() instanceof ServerLevel level)) return;
			if (++this.ticks % 6 == 0) {
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Jerboa.this.getBlockStateOn()), Jerboa.this.getX(), Jerboa.this.getY() + 0.1, Jerboa.this.getZ(), 6, 0.15, 0.05, 0.15, 0.05);
				Jerboa.this.playSound(SoundEvents.BRUSH_SAND, 0.6F, 1.4F);
			}
			if (this.ticks < 70) return;
			Jerboa.this.digDelay = 6000 + Jerboa.this.random.nextInt(6000);
			Jerboa.this.dropFromGiftLootTable(level, FINDS, (l, stack) -> Jerboa.this.spawnAtLocation(l, stack));
			Jerboa.this.playSound(CaravanSounds.JERBOA_AMBIENT, 0.8F, 1.3F);
		}

		@Override
		public void stop() {
			Jerboa.this.entityData.set(DIGGING, false);
		}
	}
}
