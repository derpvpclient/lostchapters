package de.derpvpclient.lostchapters.fjord.entity;

import de.derpvpclient.lostchapters.fjord.FjordAdvancements;
import de.derpvpclient.lostchapters.fjord.FjordSounds;
import de.derpvpclient.lostchapters.fjord.FjordTags;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

/** Rentier: lässt sich wie ein Pferd zureiten. Auf Schnee läuft es schneller als auf Gras und sinkt nicht ein. Am liebsten frisst es Trollmoos. */
public class Reindeer extends AbstractHorse {
	private static final double SNOW_SPEED = 1.5;
	private double ridden;

	public Reindeer(EntityType<? extends Reindeer> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createBaseHorseAttributes().add(Attributes.MAX_HEALTH, 22.0).add(Attributes.MOVEMENT_SPEED, 0.21);
	}

	/** Wer sein Rentier nach dem berühmtesten benennt, bekommt die rote Nase dazu. */
	public boolean hasRedNose() {
		if (!this.hasCustomName()) return false;
		String name = this.getCustomName().getString();
		return name.equalsIgnoreCase("Rudolph") || name.equalsIgnoreCase("Rudolf");
	}

	@Override
	protected void randomizeAttributes(RandomSource random) {
		this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(generateMaxHealth(random::nextInt));
		this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.19 + random.nextDouble() * 0.05);
		this.getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(0.55 + random.nextDouble() * 0.2);
	}

	@Override
	protected void addBehaviourGoals() {
		super.addBehaviourGoals();
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, this::isFood, false));
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(FjordTags.REINDEER_FOOD);
	}

	/** Trollmoos heilt, beruhigt beim Zureiten und macht gezähmte Rentiere bereit für Nachwuchs. */
	@Override
	protected boolean handleEating(Player player, ItemStack stack) {
		if (!this.isFood(stack)) return super.handleEating(player, stack);
		boolean eaten = false, server = !this.level().isClientSide();
		if (this.getHealth() < this.getMaxHealth()) {
			this.heal(4);
			eaten = true;
		}
		if (this.isBaby() && !this.isAgeLocked()) {
			if (server) this.ageUp(60);
			eaten = true;
		} else if (this.isTamed() && this.getAge() == 0 && !this.isInLove()) {
			if (server) this.setInLove(player);
			eaten = true;
		}
		if (!this.isTamed() && this.getTemper() < this.getMaxTemper()) {
			if (server) this.modifyTemper(12);
			eaten = true;
		}
		if (eaten) {
			this.playSound(SoundEvents.HORSE_EAT, 1.0F, 0.9F);
			this.gameEvent(GameEvent.EAT);
		}
		return eaten;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!this.isVehicle() && !stack.isEmpty() && (this.isFood(stack) || stack.is(ItemTags.HORSE_FOOD))) return this.fedFood(player, stack);
		return super.mobInteract(player, hand);
	}

	// ---------- Schnee ----------

	private boolean onSnow() {
		return this.getInBlockState().is(Blocks.SNOW) || this.getBlockStateOn().is(BlockTags.SNOW);
	}

	@Override
	protected float getRiddenSpeed(Player rider) {
		return (float) (super.getRiddenSpeed(rider) * (this.onSnow() ? SNOW_SPEED : 1));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			if (this.hasRedNose() && this.isVehicle() && this.onSnow() && this.random.nextInt(3) == 0) this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.6), this.getY() + 0.2, this.getRandomZ(0.6), 0, 0.03, 0);
		} else if (this.getFirstPassenger() instanceof ServerPlayer rider && this.isTamed() && this.onSnow()) {
			this.ridden += Math.min(2, Math.hypot(this.getX() - this.xo, this.getZ() - this.zo));
			if (this.ridden > 100) FjordAdvancements.award(rider, "sleigh_ride");
		} else if (this.tickCount % 40 == 0 && this.hasRedNose()) {
			FjordAdvancements.awardNear((ServerLevel) this.level(), this.position(), 8, "red_nose");
		}
	}

	// ---------- Herde ----------

	@Override
	public boolean canMate(Animal partner) {
		return partner != this && partner instanceof Reindeer other && this.canParent() && other.canParent();
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		Reindeer baby = FjordEntities.REINDEER.create(level, EntitySpawnReason.BREEDING);
		if (baby != null) this.setOffspringAttributes(partner, baby);
		return baby;
	}

	@Override
	public float getAgeScale() {
		return this.isBaby() ? 0.6F : 1.0F;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return FjordSounds.REINDEER_AMBIENT;
	}

	@Override
	protected SoundEvent getAngrySound() {
		return FjordSounds.REINDEER_ANGRY;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return FjordSounds.REINDEER_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return FjordSounds.REINDEER_DEATH;
	}
}
