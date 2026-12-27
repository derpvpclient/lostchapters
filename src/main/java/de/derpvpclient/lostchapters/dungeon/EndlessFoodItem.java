package de.derpvpclient.lostchapters.dungeon;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Essen, das nie aufgebraucht wird. Die Pause dazwischen kommt aus der Vanilla-Komponente use_cooldown. */
public class EndlessFoodItem extends Item {
	public EndlessFoodItem(Properties props) {
		super(props.stacksTo(1));
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity eater) {
		ItemStack kept = stack.copy();
		super.finishUsingItem(stack, level, eater);
		return kept;
	}
}
