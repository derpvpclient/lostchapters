package de.derpvpclient.lostchapters.entity;

import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.ModItems;
import de.derpvpclient.lostchapters.ModTags;
import de.derpvpclient.lostchapters.springs.SpringAdvancements;
import de.derpvpclient.lostchapters.springs.SpringTags;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Kranich: großer, scheuer Watvogel im Hochmoor. Watet auch durch flaches Wasser, gleitet bei Sprüngen und Stürzen
 * mit ausgebreiteten Flügeln und tanzt im Frühling... und immer dann, wenn ihm danach ist. Lässt sich mit Fisch
 * und Moosbeeren locken und züchten. Droppt Kranichfedern und rohes Kranichfleisch. Bei Regen tanzt gleich die ganze Gruppe,
 * dabei fällt manchmal eine Feder ab. Bei den heißen Quellen lebt der weiße Kranich mit roter Kappe.
 */
public class Crane extends Animal {
	private static final EntityDataAccessor<Boolean> RED_CROWNED = SynchedEntityData.defineId(Crane.class, EntityDataSerializers.BOOLEAN);
	private static final int DANCE = 60, RAIN_DANCE = 160;
	private static final byte DANCE_EVENT = 60, RAIN_DANCE_EVENT = 61;
	public float flap;
	public float oFlap;
	public float flapSpeed;
	public float oFlapSpeed;
	private float flapping = 1.0F;
	/** Ticks, die der Kranich noch tanzt. Wird auf dem Client mitgezählt, damit die Flügel schlagen. */
	public int danceTicks;

	public Crane(EntityType<? extends Crane> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.WATER, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.25);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.6));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, s -> s.is(ModTags.CRANE_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.9));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(RED_CROWNED, false);
	}

	public boolean isRedCrowned() {
		return this.entityData.get(RED_CROWNED);
	}

	public void setRedCrowned(boolean red) {
		this.entityData.set(RED_CROWNED, red);
	}

	@Override
	public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
		if (level.getBiome(this.blockPosition()).is(SpringTags.HOT_SPRINGS)) this.setRedCrowned(true);
		return super.finalizeSpawn(level, difficulty, reason, group);
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("RedCrowned", this.isRedCrowned());
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.setRedCrowned(input.getBooleanOr("RedCrowned", false));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		this.oFlap = this.flap;
		this.oFlapSpeed = this.flapSpeed;
		boolean spread = !this.onGround() || this.danceTicks > 0;
		this.flapSpeed = Math.clamp(this.flapSpeed + (spread ? 4.0F : -1.0F) * 0.3F, 0.0F, 1.0F);
		if (spread && this.flapping < 1.0F) {
			this.flapping = 1.0F;
		}
		this.flapping *= 0.9F;
		Vec3 movement = this.getDeltaMovement();
		if (!this.onGround() && movement.y < 0.0) {
			this.setDeltaMovement(movement.multiply(1.0, 0.5, 1.0));
		}
		this.flap += this.flapping * (this.danceTicks > 0 ? 0.8F : 2.0F);

		if (this.danceTicks > 0) {
			this.danceTicks--;
			if (this.danceTicks % 12 == 0 && this.onGround()) {
				this.jumpFromGround();
			}
		} else if (this.level() instanceof ServerLevel level && this.onGround()) {
			if (this.random.nextInt(2400) == 0) this.startDance(false);
			else if (this.random.nextInt(500) == 0 && level.isRainingAt(this.blockPosition())) this.rainDance(level);
		}
	}

	private void startDance(boolean rain) {
		this.danceTicks = rain ? RAIN_DANCE : DANCE;
		this.level().broadcastEntityEvent(this, rain ? RAIN_DANCE_EVENT : DANCE_EVENT);
		this.playSound(SoundEvents.PARROT_AMBIENT, 1.2F, 0.55F);
	}

	/** Einer fängt an, alle in der Nähe machen mit. */
	private void rainDance(ServerLevel level) {
		for (Crane c : level.getEntitiesOfClass(Crane.class, this.getBoundingBox().inflate(10), c -> c.isAlive() && c.danceTicks == 0 && c.onGround())) c.startDance(true);
		if (!this.isBaby() && this.random.nextInt(3) == 0) this.spawnAtLocation(level, ModItems.CRANE_FEATHER);
		SpringAdvancements.awardNear(level, this.position(), 16, "rain_dance");
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == DANCE_EVENT || id == RAIN_DANCE_EVENT) {
			this.danceTicks = id == DANCE_EVENT ? DANCE : RAIN_DANCE;
		} else {
			super.handleEntityEvent(id);
		}
	}

	@Override
	public boolean causeFallDamage(double fallDistance, float damageModifier, DamageSource source) {
		return false;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(ModTags.CRANE_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		Crane chick = ModEntities.CRANE.create(level, EntitySpawnReason.BREEDING);
		if (chick != null) chick.setRedCrowned(this.random.nextBoolean() || !(partner instanceof Crane other) ? this.isRedCrowned() : other.isRedCrowned());
		return chick;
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
		return super.getVoicePitch() * 0.55F;
	}

	@Override
	public int getAmbientSoundInterval() {
		return 200;
	}
}
