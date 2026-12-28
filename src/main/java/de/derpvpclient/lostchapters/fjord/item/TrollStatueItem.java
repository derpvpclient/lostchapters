package de.derpvpclient.lostchapters.fjord.item;

import de.derpvpclient.lostchapters.fjord.FjordItems;
import de.derpvpclient.lostchapters.fjord.entity.TrollStatue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/** Trollstatue zum Aufstellen. Sie steht so da, wie der Troll erstarrt ist, und blickt den Spieler an. */
public class TrollStatueItem extends Item {
	public TrollStatueItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if (context.getClickedFace() == Direction.DOWN) return InteractionResult.FAIL;
		BlockPos pos = new BlockPlaceContext(context).getClickedPos();
		ItemStack stack = context.getItemInHand();
		float yaw = Math.round((context.getRotation() + 180) / 22.5F) * 22.5F;
		int pose = stack.getOrDefault(FjordItems.STATUE_POSE, 0);
		if (!TrollStatue.fits(context.getLevel(), Vec3.atBottomCenterOf(pos), pose)) return InteractionResult.FAIL;
		if (context.getLevel() instanceof ServerLevel level) {
			TrollStatue statue = TrollStatue.place(level, Vec3.atBottomCenterOf(pos), yaw, pose);
			if (statue == null) return InteractionResult.FAIL;
			statue.setCustomName(stack.get(DataComponents.CUSTOM_NAME));
			statue.playSound(SoundEvents.STONE.placeSound().orElseThrow().value(), 1.0F, 0.7F);
			statue.gameEvent(GameEvent.ENTITY_PLACE, context.getPlayer());
			stack.consume(1, context.getPlayer());
		}
		return InteractionResult.SUCCESS;
	}
}
