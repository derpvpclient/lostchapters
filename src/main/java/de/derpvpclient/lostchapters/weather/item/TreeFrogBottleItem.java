package de.derpvpclient.lostchapters.weather.item;

import de.derpvpclient.lostchapters.weather.entity.TreeFrog;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;

/** Eingefangener Laubfrosch. Auf dem Boden benutzt, hüpft er wieder heraus, die Flasche bleibt übrig. */
public class TreeFrogBottleItem extends Item {
	public TreeFrogBottleItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null) return InteractionResult.PASS;
		if (context.getLevel() instanceof ServerLevel level) {
			BlockPos pos = level.getBlockState(context.getClickedPos()).getCollisionShape(level, context.getClickedPos()).isEmpty() ? context.getClickedPos() : context.getClickedPos().relative(context.getClickedFace());
			ItemStack stack = context.getItemInHand();
			TreeFrog.release(level, pos, stack, EntitySpawnReason.BUCKET);
			level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.NEUTRAL, 1.0F, 1.2F);
			player.setItemInHand(context.getHand(), ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
		}
		return InteractionResult.SUCCESS;
	}
}
