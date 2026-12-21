package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.ModSounds;
import de.derpvpclient.lostchapters.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import org.jspecify.annotations.Nullable;

/**
 * Sumpfohreule: friedliche Eule des Moores. Tagsüber sitzt sie still auf Baumstümpfen und dreht nur den Kopf,
 * in der Dämmerung und nachts gleitet sie lautlos übers Wollgras und ruft. Lässt sich mit rohem Kaninchen locken
 * und züchten. Droppt Federn.
 */
public class Owl extends Animal {
	public float flap;
	public float oFlap;
	public float flapSpeed;
	public float oFlapSpeed;
	private float flapping = 1.0F;

	public Owl(EntityType<? extends Owl> type, Level level) {
		super(type, level);
		this.moveControl = new FlyingMoveControl<>(this, 10, false);
		this.setPathfindingMalus(PathType.FIRE_IN_NEIGHBOR, -1.0F);
		this.setPathfindingMalus(PathType.WATER, -1.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.FLYING_SPEED, 0.45);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation navigation = new FlyingPathNavigation(this, level);
		navigation.setCanOpenDoors(false);
		navigation.setCanFloat(true);
		return navigation;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, s -> s.is(ModTags.OWL_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new NightFlightGoal(this));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	/** Fliegt nur in der Dämmerung und nachts umher, tagsüber gelegentlich ein kurzer Ortswechsel. */
	private static class NightFlightGoal extends WaterAvoidingRandomFlyingGoal {
		private final Owl owl;

		NightFlightGoal(Owl owl) {
			super(owl, 1.2);
			this.owl = owl;
			this.setFlags(java.util.EnumSet.of(Goal.Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			// Nachts fast ständig unterwegs, tagsüber gelegentliche Flüge von Ast zu Ast.
			boolean night = this.owl.level() instanceof ServerLevel server && !server.isBrightOutside();
			this.setInterval(night ? 10 : 50);
			return super.canUse();
		}
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.oFlap = this.flap;
		this.oFlapSpeed = this.flapSpeed;
		this.flapSpeed = Math.clamp(this.flapSpeed + (this.onGround() ? -1.0F : 4.0F) * 0.3F, 0.0F, 1.0F);
		if (!this.onGround() && this.flapping < 1.0F) this.flapping = 1.0F;
		this.flapping *= 0.9F;
		// Eulen gleiten: nur jeder dritte Flügelschlag, sonst ausgebreitet.
		this.flap += this.flapping * ((this.tickCount / 20) % 3 == 0 ? 1.6F : 0.15F);
	}

	@Override
	public boolean isFlapping() {
		return !this.onGround() && (this.tickCount / 20) % 3 == 0;
	}

	@Override
	protected void onFlap() {
		this.playSound(net.minecraft.sounds.SoundEvents.PARROT_FLY, 0.05F, 0.7F);
	}

	@Override
	protected boolean omnidirectionalAirMover() {
		return true;
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ModTags.OWL_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return ModEntities.OWL.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		// Ruft nur in der Dunkelheit.
		return this.level().isBrightOutside() ? null : ModSounds.OWL_HOOT;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 240;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return ModSounds.OWL_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return ModSounds.OWL_HURT;
	}
}
