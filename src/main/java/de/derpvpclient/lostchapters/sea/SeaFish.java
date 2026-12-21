package de.derpvpclient.lostchapters.sea;

import java.util.function.Supplier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Friedlicher Fisch. Ohne Eimer (bucket == null) lässt er sich nicht einfangen, etwa der große Thunfisch oder der Mantarochen. */
public class SeaFish extends AbstractFish {
	private final Supplier<Item> bucket;

	public SeaFish(EntityType<? extends SeaFish> type, Level level, Supplier<Item> bucket) {
		super(type, level);
		this.bucket = bucket;
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		return this.bucket == null ? InteractionResult.PASS : super.mobInteract(player, hand);
	}

	@Override
	public ItemStack getBucketItemStack() {
		return this.bucket == null ? ItemStack.EMPTY : new ItemStack(this.bucket.get());
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.COD_AMBIENT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.COD_DEATH;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.COD_HURT;
	}

	@Override
	protected SoundEvent getFlopSound() {
		return SoundEvents.COD_FLOP;
	}
}
