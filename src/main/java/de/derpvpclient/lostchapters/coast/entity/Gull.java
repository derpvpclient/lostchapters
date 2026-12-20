package de.derpvpclient.lostchapters.coast.entity;

import de.derpvpclient.lostchapters.coast.CoastEntities;
import de.derpvpclient.lostchapters.coast.CoastTags;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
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
 * Möwe: frech, laut und immer hungrig. Ist sie hungrig und hältst du Essen in der Hand, schnappt sie sich ab und zu
 * einen Bissen und fliegt davon. Fütterst du sie mit Fisch, ist sie einen ganzen Tag satt und lässt dich in Ruhe.
 * Droppt Möwenfedern.
 */
public class Gull extends CoastBird {
	/** Ticks, die sie nach dem Füttern oder einem Diebstahl noch satt ist. */
	private int fullTicks;

	public Gull(EntityType<? extends Gull> type, Level level) {
		super(type, level);
	}

	@Override
	protected Flight flight() {
		return new Flight(8, 16, 7.0F, 300, 0.0);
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
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.2, s -> s.is(CoastTags.GULL_FOOD), false));
		this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, Player.class, 4.0F, 1.2, 1.6, p -> this.fullTicks > 23500));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.fullTicks > 0) this.fullTicks--;
		if (!(this.level() instanceof ServerLevel level) || this.fullTicks > 0 || this.isBaby() || this.random.nextInt(40) != 0) return;
		Player player = level.getNearestPlayer(this, 2.5);
		if (player == null || player.isCreative() || player.isSpectator()) return;
		ItemStack food = player.getMainHandItem();
		if (!food.has(net.minecraft.core.component.DataComponents.FOOD) || this.random.nextInt(3) != 0) return;
		// Schnapp! Ein Bissen ist weg, danach ist sie satt und hält kurz Abstand.
		level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, food.getItem()), player.getX(), player.getEyeY() - 0.4, player.getZ(), 8, 0.2, 0.2, 0.2, 0.05);
		food.shrink(1);
		this.playSound(SoundEvents.PARROT_EAT, 1.0F, 1.4F);
		this.fullTicks = 24000;
		this.setDeltaMovement(this.getDeltaMovement().add(0.0, 0.6, 0.0));
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(CoastTags.GULL_FOOD) && this.fullTicks == 0 && !this.isBaby()) {
			if (!this.level().isClientSide()) {
				this.usePlayerItem(player, hand, stack);
				this.fullTicks = 23000;
				this.playSound(SoundEvents.PARROT_EAT, 1.0F, 1.2F);
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(CoastTags.GULL_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return CoastEntities.GULL.create(level, EntitySpawnReason.BREEDING);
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
		return super.getVoicePitch() * 1.25F;
	}
}
