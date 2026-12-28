package de.derpvpclient.lostchapters.silkwood;

import de.derpvpclient.lostchapters.Ids;
import java.util.Map;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Einstieg für das End-Update. Wird aus LostChapters.onInitialize aufgerufen. */
public final class SilkwoodSetup {
	private SilkwoodSetup() {}

	private static final Map<Block, Block> STRIPPING = Map.of(SilkBlocks.MOONWOOD.log, SilkBlocks.MOONWOOD.strippedLog, SilkBlocks.MOONWOOD.wood, SilkBlocks.MOONWOOD.strippedWood);

	public static void init() {
		SilkBlocks.init();
		SilkItems.init();
		de.derpvpclient.lostchapters.silkwood.queen.QueenSetup.init();
		de.derpvpclient.lostchapters.silkwood.entity.SilkMobs.init();
		de.derpvpclient.lostchapters.silkwood.world.SilkWorld.init();

		BlockEntityTypes.SIGN.addValidBlock(SilkBlocks.MOONWOOD.sign);
		BlockEntityTypes.SIGN.addValidBlock(SilkBlocks.MOONWOOD.wallSign);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(SilkBlocks.MOONWOOD.hangingSign);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(SilkBlocks.MOONWOOD.wallHangingSign);
		BlockEntityTypes.SHELF.addValidBlock(SilkBlocks.MOONWOOD_SHELF);

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("silkwood"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 5)
			.title(Component.translatable("itemGroup.lostchapters.silkwood"))
			.icon(() -> new ItemStack(SilkItems.MOON_SILK))
			.displayItems((params, out) -> SilkBlocks.CREATIVE.stream().filter(i -> !i.components().has(DataComponents.FOOD)).forEach(out::accept))
			.build());

		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!stack.is(ItemTags.AXES)) return InteractionResult.PASS;
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			Block stripped = STRIPPING.get(state.getBlock());
			if (stripped == null) return InteractionResult.PASS;
			level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0f, 1.0f);
			if (!level.isClientSide()) {
				BlockState next = stripped.defaultBlockState().setValue(RotatedPillarBlock.AXIS, state.getValue(RotatedPillarBlock.AXIS));
				level.setBlock(pos, next, Block.UPDATE_ALL_IMMEDIATE);
				level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, next));
				stack.hurtAndBreak(1, player, hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			}
			return InteractionResult.SUCCESS;
		});
	}
}
