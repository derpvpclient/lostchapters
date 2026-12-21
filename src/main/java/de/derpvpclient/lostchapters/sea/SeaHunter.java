package de.derpvpclient.lostchapters.sea;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Meeresräuber. Greifen nur an, wer im Wasser ist, und nie auf Friedlich.
 * Hai: riecht Blut, verletzte Schwimmer (unter halber Gesundheit) wittert er von weit her.
 * Seeteufel: lauert in der Tiefe, sein Biss nimmt die Sicht.
 */
public class SeaHunter extends AbstractFish implements Enemy {
	private final boolean shark;

	public SeaHunter(EntityType<? extends SeaHunter> type, Level level, boolean shark) {
		super(type, level);
		this.shark = shark;
	}

	public static AttributeSupplier.Builder shark() {
		return AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, 30.0).add(Attributes.MOVEMENT_SPEED, 1.3).add(Attributes.ATTACK_DAMAGE, 6.0)
			.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	public static AttributeSupplier.Builder anglerfish() {
		return AbstractFish.createAttributes().add(Attributes.MAX_HEALTH, 16.0).add(Attributes.MOVEMENT_SPEED, 0.9).add(Attributes.ATTACK_DAMAGE, 4.0)
			.add(Attributes.FOLLOW_RANGE, 10.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, this.shark ? 1.5 : 1.3, true));
		this.goalSelector.addGoal(4, new RandomSwimmingGoal(this, this.shark ? 1.0 : 0.5, this.shark ? 20 : 80));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (target, level) -> {
			if (!target.isInWater() || level.getDifficulty() == Difficulty.PEACEFUL) return false;
			if (!this.shark) return this.distanceToSqr(target) < 64;
			// Blut im Wasser: Verletzte riecht er auf 32 Blöcke, Gesunde erst ab 12.
			return target.getHealth() < target.getMaxHealth() / 2 || this.distanceToSqr(target) < 144;
		}));
	}

	@Override
	public boolean doHurtTarget(ServerLevel level, Entity target) {
		boolean hit = super.doHurtTarget(level, target);
		if (hit && !this.shark && target instanceof LivingEntity living)
			living.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60), this);
		return hit;
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		return InteractionResult.PASS;
	}

	@Override
	public ItemStack getBucketItemStack() {
		return ItemStack.EMPTY;
	}

	@Override
	protected SoundEvent getFlopSound() {
		return SoundEvents.SALMON_FLOP;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.GUARDIAN_HURT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.GUARDIAN_DEATH;
	}
}
