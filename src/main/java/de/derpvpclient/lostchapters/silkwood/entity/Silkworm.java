package de.derpvpclient.lostchapters.silkwood.entity;

import de.derpvpclient.lostchapters.silkwood.SilkAdvancements;
import de.derpvpclient.lostchapters.silkwood.SilkItems;
import de.derpvpclient.lostchapters.silkwood.SilkTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.ConversionParams;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** Seidenraupe: frisst Laub und spinnt daraus Mondseide. Nach drei guten Mahlzeiten verpuppt sie sich und wird zum Mondfalter. */
public class Silkworm extends Animal {
	private static final EntityDataAccessor<Boolean> SILKY = SynchedEntityData.defineId(Silkworm.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> COCOON = SynchedEntityData.defineId(Silkworm.class, EntityDataSerializers.BOOLEAN);
	public static final int MEALS = 3, DIGEST = 600, PUPATE = 1200;
	private int meals, timer;
	/** Für die weiche Bewegung (nur Client): 1 = ganz eingesponnen. */
	public float wrap, oWrap;

	public Silkworm(EntityType<? extends Silkworm> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 12.0).add(Attributes.MOVEMENT_SPEED, 0.14).add(Attributes.STEP_HEIGHT, 1.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new PanicGoal(this, 1.5));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, s -> s.is(SilkTags.SILKWORM_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.2));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder data) {
		super.defineSynchedData(data);
		data.define(SILKY, false);
		data.define(COCOON, false);
	}

	/** Hat gefressen und trägt frische Seide. */
	public boolean isSilky() {
		return this.entityData.get(SILKY);
	}

	public boolean isCocoon() {
		return this.entityData.get(COCOON);
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (this.isCocoon()) return InteractionResult.PASS;
		if (this.isSilky() && stack.is(Items.SHEARS)) {
			if (this.level() instanceof ServerLevel level) {
				this.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.2F);
				this.shed(level, 1 + this.random.nextInt(2));
				stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			}
			return InteractionResult.SUCCESS;
		}
		if (this.isFood(stack) && !this.isBaby()) {
			if (this.isSilky()) return InteractionResult.PASS;
			if (player instanceof ServerPlayer server) {
				this.usePlayerItem(player, hand, stack);
				this.feed(server);
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	/** Eine gute Mahlzeit. Zählt erst wieder, wenn die Seide der letzten herunter ist. */
	public void feed(ServerPlayer player) {
		if (this.isSilky() || this.isCocoon() || !(this.level() instanceof ServerLevel level)) return;
		this.playEatingSound();
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.0, this.getZ(), 6, 0.5, 0.3, 0.5, 0.0);
		if (++this.meals >= MEALS) {
			this.entityData.set(COCOON, true);
			this.timer = PUPATE;
			this.getNavigation().stop();
			this.playSound(SilkMobSounds.WORM_SPIN, 1.0F, 0.8F);
			SilkAdvancements.award(player, "hungry_caterpillar");
			return;
		}
		this.entityData.set(SILKY, true);
		this.timer = DIGEST;
		if (this.getAge() == 0 && this.canFallInLove()) this.setInLove(player);
	}

	/** Lässt die Zeit für Seide und Puppe schneller vergehen. */
	public void hurry(int ticks) {
		this.timer = Math.max(1, this.timer - ticks);
	}

	private void shed(ServerLevel level, int count) {
		this.entityData.set(SILKY, false);
		this.timer = 0;
		this.playSound(SilkMobSounds.WORM_SPIN, 0.8F, this.getVoicePitch());
		this.spawnAtLocation(level, new ItemStack(SilkItems.MOON_SILK, count));
	}

	private void hatch(ServerLevel level) {
		this.playSound(SilkMobSounds.WORM_HATCH, 1.0F, 1.0F);
		this.spawnAtLocation(level, new ItemStack(SilkItems.MOON_SILK, 2));
		level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.7, this.getZ(), 12, 0.4, 0.4, 0.4, 0.02);
		this.convertTo(SilkMobs.MOON_MOTH, ConversionParams.single(this, false, false), moth -> moth.setDeltaMovement(0, 0.25, 0));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.level() instanceof ServerLevel level) {
			if (this.isAlive() && this.timer > 0 && --this.timer == 0) {
				if (this.isCocoon()) this.hatch(level);
				else if (this.isSilky()) this.shed(level, 1);
			}
		} else {
			this.oWrap = this.wrap;
			this.wrap = Math.clamp(this.wrap + (this.isCocoon() ? 0.05F : -0.2F), 0.0F, 1.0F);
		}
	}

	@Override
	public boolean isImmobile() {
		return super.isImmobile() || this.isCocoon();
	}

	@Override
	public boolean canFallInLove() {
		return super.canFallInLove() && !this.isCocoon();
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(SilkTags.SILKWORM_FOOD);
	}

	@Override
	protected void playEatingSound() {
		this.playSound(SilkMobSounds.WORM_EAT, 0.8F, this.getVoicePitch());
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return SilkMobs.SILKWORM.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isCocoon() ? null : SilkMobSounds.WORM_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SilkMobSounds.WORM_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SilkMobSounds.WORM_DEATH;
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		output.putBoolean("Silky", this.isSilky());
		output.putBoolean("Cocoon", this.isCocoon());
		output.putInt("Meals", this.meals);
		output.putInt("Timer", this.timer);
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.entityData.set(SILKY, input.getBooleanOr("Silky", false));
		this.entityData.set(COCOON, input.getBooleanOr("Cocoon", false));
		this.meals = input.getIntOr("Meals", 0);
		this.timer = input.getIntOr("Timer", this.isCocoon() ? PUPATE : 0);
	}
}
