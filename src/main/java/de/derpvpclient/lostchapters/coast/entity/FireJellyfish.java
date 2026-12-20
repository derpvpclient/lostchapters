package de.derpvpclient.lostchapters.coast.entity;

import de.derpvpclient.lostchapters.coast.CoastItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Feuerqualle: treibt bei Flut langsam durch Priele und Wattwasser und pulsiert dabei. Wer sie berührt, verbrennt sich
 * (Schaden und kurz Übelkeit). Mit dem Eimer fangbar, droppt Quallenschleim.
 */
public class FireJellyfish extends AbstractFish {
	public FireJellyfish(EntityType<? extends FireJellyfish> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, 6.0).add(Attributes.MOVEMENT_SPEED, 0.5);
	}

	@Override
	protected void registerGoals() {
		// Quallen fliehen nicht, sie treiben.
		this.goalSelector.addGoal(4, new RandomSwimmingGoal(this, 0.4, 60));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (!(this.level() instanceof ServerLevel level) || !this.isAlive() || this.tickCount % 10 != 0) return;
		for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.3),
			e -> e != this && !(e instanceof FireJellyfish) && !(e instanceof Player p && (p.isCreative() || p.isSpectator())))) {
			if (e.hurtServer(level, this.damageSources().mobAttack(this), 3.0F)) {
				e.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0), this);
				this.playSound(SoundEvents.PUFFER_FISH_STING, 1.0F, 1.3F);
			}
		}
	}

	@Override
	public ItemStack getBucketItemStack() {
		return new ItemStack(CoastItems.FIRE_JELLYFISH_BUCKET);
	}

	@Override
	protected SoundEvent getFlopSound() {
		return SoundEvents.SLIME_SQUISH_SMALL;
	}

	@Override
	protected SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource source) {
		return SoundEvents.SLIME_HURT_SMALL;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SLIME_DEATH_SMALL;
	}
}
