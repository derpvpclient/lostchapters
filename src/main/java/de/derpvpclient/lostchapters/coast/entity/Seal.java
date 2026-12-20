package de.derpvpclient.lostchapters.coast.entity;

import de.derpvpclient.lostchapters.coast.CoastEntities;
import de.derpvpclient.lostchapters.coast.CoastTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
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
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.core.registries.Registries;
import org.jspecify.annotations.Nullable;

/**
 * Seehund: liegt am liebsten auf Sandbänken und schwimmt flink. Fütterst du ihn mit Fisch, taucht er ab und bringt
 * nach einer Weile Treibgut aus dem Meer mit (Beute-Tabelle lostchapters:gameplay/seal_gift). Droppt rohen Hering.
 */
public class Seal extends Animal {
	public static final ResourceKey<LootTable> GIFT = ResourceKey.create(Registries.LOOT_TABLE, de.derpvpclient.lostchapters.Ids.of("gameplay/seal_gift"));
	/** Ticks bis das Treibgut kommt, 0 = keins unterwegs. */
	private int giftTicks;

	public Seal(EntityType<? extends Seal> type, Level level) {
		super(type, level);
		this.setPathfindingMalus(PathType.WATER, 0.0F);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.16);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new PanicGoal(this, 1.6));
		this.goalSelector.addGoal(1, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(2, new TemptGoal(this, 1.1, s -> s.is(CoastTags.SEAL_FOOD), false));
		this.goalSelector.addGoal(3, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(4, new RandomSwimmingGoal(this, 1.6, 40));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 0.8, 200));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.isInWater()) {
			// Seehunde treiben oben und schwimmen schneller als sie robben.
			var move = this.getDeltaMovement();
			this.setDeltaMovement(move.x * 1.12, this.isUnderWater() ? move.y + 0.012 : move.y, move.z * 1.12);
		}
		if (this.level() instanceof ServerLevel level && this.giftTicks > 0 && --this.giftTicks == 0) {
			LootTable table = level.getServer().reloadableRegistries().getLootTable(GIFT);
			LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, this.position())
				.withParameter(LootContextParams.THIS_ENTITY, this).create(LootContextParamSets.GIFT);
			for (ItemStack gift : table.getRandomItems(params)) this.spawnAtLocation(level, gift);
			level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.5, this.getZ(), 20, 0.4, 0.2, 0.4, 0.1);
		}
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(CoastTags.SEAL_FOOD) && !this.isBaby() && this.giftTicks == 0 && !this.isInLove()) {
			// Einmal satt: er bringt etwas, statt sich zu verlieben. Zweiter Fisch in kurzer Zeit = Liebe wie gewohnt.
			if (!this.level().isClientSide()) {
				this.usePlayerItem(player, hand, stack);
				this.giftTicks = 200 + this.random.nextInt(400);
				this.playSound(SoundEvents.DOLPHIN_EAT, 1.0F, 0.8F);
			}
			return InteractionResult.SUCCESS;
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(CoastTags.SEAL_FOOD);
	}

	@Override
	public boolean canBreatheUnderwater() {
		return true;
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return CoastEntities.SEAL.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return this.isInWater() ? SoundEvents.DOLPHIN_AMBIENT_WATER : SoundEvents.DOLPHIN_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.DOLPHIN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.DOLPHIN_DEATH;
	}

	@Override
	public float getVoicePitch() {
		return super.getVoicePitch() * 0.7F;
	}
}
