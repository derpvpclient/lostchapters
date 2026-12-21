package de.derpvpclient.lostchapters.volcano.entity;

import de.derpvpclient.lostchapters.volcano.VolcanoEntities;
import de.derpvpclient.lostchapters.volcano.VolcanoTags;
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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Vulkanwaran: große Echse mit Schuppen wie abgekühlte Lava. Sonnt sich auf warmem Gestein und ist friedlich,
 * beißt aber zurück, wenn man sie angreift. Droppt rohes Waranfleisch und manchmal Schuppen.
 */
public class Monitor extends Animal {
	/** Ticks, die er noch reglos in der Sonne liegt (auch auf dem Client gezählt). */
	public int baskTicks;

	public Monitor(EntityType<? extends Monitor> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 18.0).add(Attributes.MOVEMENT_SPEED, 0.22)
			.add(Attributes.ATTACK_DAMAGE, 4.0).add(Attributes.ARMOR, 2.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.4, true));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, s -> s.is(VolcanoTags.MONITOR_FOOD), false));
		this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.baskTicks > 0) {
			this.baskTicks--;
			if (this.getTarget() == null) this.getNavigation().stop();
		} else if (!this.level().isClientSide() && this.onGround() && this.getTarget() == null && this.level().isBrightOutside() && this.random.nextInt(400) == 0) {
			this.baskTicks = 200;
			this.level().broadcastEntityEvent(this, (byte) 64);
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 64) this.baskTicks = 200;
		else super.handleEntityEvent(id);
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		this.baskTicks = 0;
		return super.hurtServer(level, source, amount);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(VolcanoTags.MONITOR_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return VolcanoEntities.MONITOR.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.TURTLE_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.TURTLE_DEATH;
	}
}
