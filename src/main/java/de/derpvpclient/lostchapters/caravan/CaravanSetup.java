package de.derpvpclient.lostchapters.caravan;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.entity.CaravanEntities;
import de.derpvpclient.lostchapters.caravan.world.CaravanFeature;
import de.derpvpclient.lostchapters.caravan.world.CaravanRoutes;
import de.derpvpclient.lostchapters.caravan.world.CaravanStructure;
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

/** Einstieg für das Karawanen-Update. Wird aus LostChapters.onInitialize aufgerufen. */
public final class CaravanSetup {
	private CaravanSetup() {}

	private static final Map<Block, Block> STRIPPING = Map.of(CaravanBlocks.DATE_PALM.log, CaravanBlocks.DATE_PALM.strippedLog, CaravanBlocks.DATE_PALM.wood, CaravanBlocks.DATE_PALM.strippedWood);

	public static void init() {
		CaravanBlocks.init();
		CaravanItems.init();
		CaravanSounds.init();
		CaravanEntities.init();
		CaravanFeature.init();
		CaravanStructure.init();
		CaravanRoutes.init();
		de.derpvpclient.lostchapters.caravan.world.Mirages.init();

		BlockEntityTypes.SIGN.addValidBlock(CaravanBlocks.DATE_PALM.sign);
		BlockEntityTypes.SIGN.addValidBlock(CaravanBlocks.DATE_PALM.wallSign);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(CaravanBlocks.DATE_PALM.hangingSign);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(CaravanBlocks.DATE_PALM.wallHangingSign);
		BlockEntityTypes.SHELF.addValidBlock(CaravanBlocks.DATE_PALM_SHELF);
		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		for (Block b : CaravanBlocks.DATE_PALM.logs()) fire.add(b, 5, 5);
		for (Block b : new Block[] {CaravanBlocks.DATE_PALM.planks, CaravanBlocks.DATE_PALM.stairs, CaravanBlocks.DATE_PALM.slab, CaravanBlocks.DATE_PALM.fence, CaravanBlocks.DATE_PALM.fenceGate}) fire.add(b, 5, 20);
		fire.add(CaravanBlocks.DATE_PALM_LEAVES, 30, 60);
		fire.add(CaravanBlocks.SHAGGY_WOOL, 30, 60);
		CaravanBlocks.SUN_SAILS.values().forEach(b -> fire.add(b, 30, 60));

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("caravan"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 5)
			.title(Component.translatable("itemGroup.lostchapters.caravan"))
			.icon(() -> new ItemStack(CaravanBlocks.CARAVAN_BELL))
			.displayItems((params, out) -> CaravanBlocks.CREATIVE.stream().filter(i -> !i.components().has(DataComponents.FOOD)).forEach(out::accept))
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
