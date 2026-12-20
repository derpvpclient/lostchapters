package de.derpvpclient.lostchapters.coast.entity;

import de.derpvpclient.lostchapters.coast.CoastEntities;
import de.derpvpclient.lostchapters.coast.CoastTags;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Austernfischer: schwarz-weißer Watvogel mit langem rotem Schnabel. Stochert im Watt und lässt dabei Schlick spritzen.
 * Flieht schnell und laut. Droppt rohes Watvogelfleisch und Federn.
 */
public class Oystercatcher extends CoastBird {
	/** Ticks, die er noch im Boden stochert (auch auf dem Client gezählt). */
	public int probeTicks;

	public Oystercatcher(EntityType<? extends Oystercatcher> type, Level level) {
		super(type, level);
	}

	@Override
	protected Flight flight() {
		return new Flight(3, 6, 5.0F, 600, 5.0);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FLYING_SPEED, 0.35);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.addFlightGoals(1);
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.8));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, s -> s.is(CoastTags.OYSTERCATCHER_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.probeTicks > 0) {
			this.probeTicks--;
			this.getNavigation().stop();
			if (this.level() instanceof ServerLevel level && this.probeTicks % 10 == 0) {
				var ground = this.level().getBlockState(this.blockPosition().below());
				level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX() + this.getLookAngle().x * 0.4, this.getY(),
					this.getZ() + this.getLookAngle().z * 0.4, 4, 0.05, 0.05, 0.05, 0.05);
			}
		} else if (!this.level().isClientSide() && this.onGround() && this.random.nextInt(300) == 0
			&& this.level().getBlockState(this.blockPosition().below()).is(CoastTags.COAST_PLANTABLE)) {
			this.probeTicks = 60;
			this.level().broadcastEntityEvent(this, (byte) 62);
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 62) this.probeTicks = 60;
		else super.handleEntityEvent(id);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(CoastTags.OYSTERCATCHER_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return CoastEntities.OYSTERCATCHER.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return SoundEvents.PARROT_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.PARROT_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.PARROT_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 1.5F;
	}
}
