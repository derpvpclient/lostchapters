package de.derpvpclient.lostchapters.storm.entity;

import de.derpvpclient.lostchapters.storm.StormBlocks;
import de.derpvpclient.lostchapters.storm.StormEntities;
import de.derpvpclient.lostchapters.storm.StormSounds;
import de.derpvpclient.lostchapters.storm.StormTags;
import de.derpvpclient.lostchapters.storm.StormWeather;
import java.util.EnumSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Gewitterbison: Herdentier des Hochlands. Die Herde spürt das Gewitter vor dem Spieler und legt sich hin.
 * Schlägt ein Blitz in der Nähe ein, lädt sich das Fell auf und lässt sich zu Funkenwolle scheren.
 */
public class StormBison extends Animal implements Shearable {
	private static final EntityDataAccessor<Boolean> LYING = SynchedEntityData.defineId(StormBison.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> CHARGED = SynchedEntityData.defineId(StormBison.class, EntityDataSerializers.BOOLEAN);
	/** Für die weiche Bewegung beim Hinlegen (nur Client). */
	public float lieAmount, oLieAmount;

	public StormBison(EntityType<? extends StormBison> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 0.2)
			.add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.ATTACK_KNOCKBACK, 1.5).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.7, true));
		this.goalSelector.addGoal(2, new LieDownGoal());
		this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(4, new TemptGoal(this, 1.1, s -> s.is(StormTags.BISON_FOOD), false));
		this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
		this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
		// Wer einen angreift, hat die Herde am Hals. Kälber laufen nur mit.
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(LYING, false).define(CHARGED, false);
	}

	public boolean isLying() {
		return this.entityData.get(LYING);
	}

	public boolean isCharged() {
		return this.entityData.get(CHARGED);
	}

	public void setCharged(boolean charged) {
		this.entityData.set(CHARGED, charged && !this.isBaby());
	}

	/** Blitze schaden ihm nicht, sie laden nur das Fell. */
	@Override
	public void thunderHit(ServerLevel level, LightningBolt bolt) {
		this.setCharged(true);
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level().isClientSide()) {
			this.oLieAmount = this.lieAmount;
			this.lieAmount = Math.clamp(this.lieAmount + (this.isLying() ? 0.08F : -0.08F), 0.0F, 1.0F);
			if (this.isCharged() && this.random.nextInt(8) == 0)
				this.level().addParticle(ParticleTypes.ELECTRIC_SPARK, this.getRandomX(0.6), this.getRandomY(), this.getRandomZ(0.6), 0, 0.05, 0);
		}
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, net.minecraft.world.entity.Entity target) {
		return !this.isBaby() && super.doHurtTarget(level, target);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(Items.SHEARS) && this.readyForShearing()) {
			if (this.level() instanceof ServerLevel level) {
				this.shear(level, SoundSource.PLAYERS, stack);
				stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public void shear(ServerLevel level, SoundSource source, ItemStack tool) {
		this.setCharged(false);
		level.playSound(null, this, SoundEvents.SHEEP_SHEAR, source);
		level.playSound(null, this.blockPosition(), StormSounds.CRACKLE, source, 0.6F, 1.4F);
		this.spawnAtLocation(level, new ItemStack(StormBlocks.SPARK_WOOL, 1 + this.random.nextInt(2)), 1.2F);
	}

	@Override
	public boolean readyForShearing() {
		return this.isAlive() && this.isCharged();
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(StormTags.BISON_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return StormEntities.BISON.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return StormSounds.BISON_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return StormSounds.BISON_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return StormSounds.BISON_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Charged", this.isCharged());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(CHARGED, input.getBooleanOr("Charged", false));
	}

	/** Liegt, solange ein Gewitter aufzieht oder tobt. Ein Angriff schreckt ihn auf. */
	private class LieDownGoal extends Goal {
		LieDownGoal() {
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return StormBison.this.onGround() && StormBison.this.getTarget() == null && StormBison.this.hurtTime == 0 && !StormBison.this.isInWater()
				&& (StormWeather.isWarningAt(StormBison.this.level(), StormBison.this.blockPosition()) || StormWeather.isStormAt(StormBison.this.level(), StormBison.this.blockPosition()));
		}

		@Override
		public void start() {
			StormBison.this.getNavigation().stop();
			StormBison.this.entityData.set(LYING, true);
		}

		@Override
		public void stop() {
			StormBison.this.entityData.set(LYING, false);
		}
	}
}
