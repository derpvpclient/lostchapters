package de.derpvpclient.lostchapters.coast.entity;

import de.derpvpclient.lostchapters.coast.CoastEntities;
import de.derpvpclient.lostchapters.coast.CoastTags;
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
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Einsiedlerkrebs: kleiner Krebs mit Schneckenhaus. Läuft seitwärts. Wird er getroffen, zieht er sich ein paar Sekunden
 * ins Haus zurück und nimmt dann kaum Schaden. Droppt Krebsfleisch und manchmal sein Muschelhaus.
 */
public class HermitCrab extends Animal {
	/** Ticks, die er sich noch im Haus versteckt (auch auf dem Client gezählt). */
	public int hideTicks;

	public HermitCrab(EntityType<? extends HermitCrab> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Animal.createAnimalAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.2).add(Attributes.ARMOR, 4.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
		this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, s -> s.is(CoastTags.CRAB_FOOD), false));
		this.goalSelector.addGoal(5, new RandomStrollGoal(this, 1.0));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 4.0F));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.hideTicks > 0) {
			this.hideTicks--;
			this.getNavigation().stop();
			this.setDeltaMovement(this.getDeltaMovement().multiply(0.0, 1.0, 0.0));
		}
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
		// Im Haus prallt fast alles ab.
		float dealt = this.hideTicks > 0 ? amount * 0.25F : amount;
		boolean hurt = super.hurtServer(level, source, dealt);
		if (hurt && this.isAlive()) {
			this.hideTicks = 80;
			level.broadcastEntityEvent(this, (byte) 63);
		}
		return hurt;
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 63) this.hideTicks = 80;
		else super.handleEntityEvent(id);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(CoastTags.CRAB_FOOD);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return CoastEntities.HERMIT_CRAB.create(level, EntitySpawnReason.BREEDING);
	}

	@Override
	protected @Nullable SoundEvent getAmbientSound() {
		return null;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.TURTLE_HURT_BABY;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.TURTLE_DEATH_BABY;
	}
}
