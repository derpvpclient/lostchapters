package de.derpvpclient.lostchapters.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;

/** Schratwurzel: wie Knochenmehl, aber auf einer Fläche von 5x5 Blöcken auf einmal. */
public class SchratRootItem extends Item {
	public SchratRootItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
		BlockPos center = context.getClickedPos();
		boolean grew = false;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 1, 2))) {
			if (BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), level, pos.immutable())) {
				level.levelEvent(1505, pos, 6);
				grew = true;
			}
		}
		if (!grew) return InteractionResult.PASS;
		level.playSound(null, center, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1.0F, 0.8F);
		if (context.getPlayer() == null || !context.getPlayer().hasInfiniteMaterials()) context.getItemInHand().shrink(1);
		return InteractionResult.SUCCESS;
	}
}
