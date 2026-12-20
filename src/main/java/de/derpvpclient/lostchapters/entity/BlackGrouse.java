package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.ModSounds;
import de.derpvpclient.lostchapters.ModTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Birkhuhn: schwarzes Moorhuhn mit leierförmigem Schwanz und roten Rosen über den Augen. Morgens balzt es:
 * Schwanz gefächert, Flügel hängend, dazu kullernde Rufe. Frisst Samen und Moosbeeren, lässt sich damit züchten.
 * Droppt rohes Birkhuhn und Federn.
 */
public class BlackGrouse extends Animal {
	public float flap;
	public float oFlap;
	public float flapSpeed;
	public float oFlapSpeed;
	private float flapping = 1.0F;
	/** Ticks, die das Birkhuhn noch balzt (auch auf dem Client gezählt). */
	public int lekTicks;

	public BlackGrouse(EntityType<? extends BlackGrouse> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.MOVEMENT_SPEED, 0.25);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, s -> s.is(ModTags.GROUSE_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.oFlap = this.flap;
		this.oFlapSpeed = this.flapSpeed;
		this.flapSpeed = Math.clamp(this.flapSpeed + (this.onGround() ? -1.0F : 4.0F) * 0.3F, 0.0F, 1.0F);
		if (!this.onGround() && this.flapping < 1.0F) this.flapping = 1.0F;
		this.flapping *= 0.9F;
		Vec3 movement = this.getDeltaMovement();
		if (!this.onGround() && movement.y < 0.0) this.setDeltaMovement(movement.multiply(1.0, 0.6, 1.0));
		this.flap += this.flapping * 2.0F;

		if (this.lekTicks > 0) {
			this.lekTicks--;
			this.getNavigation().stop();
			if (this.lekTicks % 25 == 0 && !this.level().isClientSide()) this.playSound(ModSounds.GROUSE_LEK, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
		} else if (!this.level().isClientSide() && !this.isBaby() && this.onGround() && this.isMorning() && this.random.nextInt(600) == 0) {
			this.lekTicks = 100;
			this.level().broadcastEntityEvent(this, (byte) 61);
		}
	}

	private boolean isMorning() {
		long time = this.level().getOverworldClockTime() % 24000L;
		return time > 23000L || time < 2500L;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 61) this.lekTicks = 100;
		else super.handleEntityEvent(id);
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ModTags.GROUSE_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return ModEntities.BLACK_GROUSE.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return ModSounds.GROUSE_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.GROUSE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.GROUSE_HURT;
	}
}
