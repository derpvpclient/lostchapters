package de.derpvpclient.lostchapters.storm;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.storm.world.SummitTempleStructure;
import java.util.Map;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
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

/** Einstieg für das Gewitter-Update. Wird aus LostChapters.onInitialize aufgerufen. */
public final class StormSetup {
	private StormSetup() {}

	private static final Map<Block, Block> STRIPPING = Map.of(StormBlocks.PINE.log, StormBlocks.PINE.strippedLog,
		StormBlocks.PINE.wood, StormBlocks.PINE.strippedWood, StormBlocks.SPLIT_PINE_LOG, StormBlocks.PINE.strippedLog);

	public static void init() {
		StormSounds.init();
		StormBlocks.init();
		StormItems.init();
		StormEntities.init();
		StormWeather.init();
		SummitTempleStructure.init();

		BlockEntityTypes.SIGN.addValidBlock(StormBlocks.PINE.sign);
		BlockEntityTypes.SIGN.addValidBlock(StormBlocks.PINE.wallSign);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(StormBlocks.PINE.hangingSign);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(StormBlocks.PINE.wallHangingSign);
		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		for (Block b : StormBlocks.PINE.logs()) fire.add(b, 5, 5);
		fire.add(StormBlocks.SPLIT_PINE_LOG, 5, 5);
		for (Block b : new Block[] {StormBlocks.PINE.planks, StormBlocks.PINE.stairs, StormBlocks.PINE.slab, StormBlocks.PINE.fence, StormBlocks.PINE.fenceGate}) fire.add(b, 5, 20);
		fire.add(StormBlocks.PINE_LEAVES, 30, 60);
		fire.add(StormBlocks.SPARK_WOOL, 30, 60);

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("storm"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 5)
			.title(Component.translatable("itemGroup.lostchapters.storm"))
			.icon(() -> new ItemStack(StormBlocks.THUNDER_DRUM))
			.displayItems((params, out) -> StormBlocks.CREATIVE.stream().filter(i -> !i.components().has(DataComponents.FOOD)).forEach(out::accept))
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
