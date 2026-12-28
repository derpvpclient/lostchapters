package de.derpvpclient.lostchapters.roots;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.roots.entity.RootEntities;
import de.derpvpclient.lostchapters.roots.world.AncientTreeStructure;
import de.derpvpclient.lostchapters.roots.world.RootFeature;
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

/** Einstieg für das Wurzelhöhlen-Update. Wird aus LostChapters.onInitialize aufgerufen. */
public final class RootSetup {
	private RootSetup() {}

	/** Auch leuchtende Wurzeln lassen sich schälen, dann ist das Leuchten weg. */
	private static final Map<Block, Block> STRIPPING = Map.of(RootBlocks.ROOT.log, RootBlocks.ROOT.strippedLog, RootBlocks.ROOT.wood, RootBlocks.ROOT.strippedWood, RootBlocks.GLOWING_ROOT, RootBlocks.ROOT.strippedLog);

	public static void init() {
		RootBlocks.init();
		RootEntities.init();
		RootItems.init();
		RootSounds.init();
		RootFeature.init();
		AncientTreeStructure.init();

		BlockEntityTypes.SIGN.addValidBlock(RootBlocks.ROOT.sign);
		BlockEntityTypes.SIGN.addValidBlock(RootBlocks.ROOT.wallSign);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(RootBlocks.ROOT.hangingSign);
		BlockEntityTypes.HANGING_SIGN.addValidBlock(RootBlocks.ROOT.wallHangingSign);
		BlockEntityTypes.SHELF.addValidBlock(RootBlocks.ROOTWOOD_SHELF);
		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		for (Block b : RootBlocks.ROOT.logs()) fire.add(b, 5, 5);
		fire.add(RootBlocks.GLOWING_ROOT, 5, 5);
		for (Block b : new Block[] {RootBlocks.ROOT.planks, RootBlocks.ROOT.stairs, RootBlocks.ROOT.slab, RootBlocks.ROOT.fence, RootBlocks.ROOT.fenceGate}) fire.add(b, 5, 20);
		fire.add(RootBlocks.ROOT_STRAND, 30, 60);

		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("roots"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 6)
			.title(Component.translatable("itemGroup.lostchapters.roots"))
			.icon(() -> new ItemStack(RootBlocks.GLOW_TUBER))
			.displayItems((params, out) -> RootBlocks.CREATIVE.stream().filter(i -> !i.components().has(DataComponents.FOOD)).forEach(out::accept))
			.build());

		UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
			ItemStack stack = player.getItemInHand(hand);
			if (!stack.is(ItemTags.AXES)) return InteractionResult.PASS;
			BlockPos pos = hit.getBlockPos();
			BlockState state = level.getBlockState(pos);
			Block stripped = STRIPPING.get(state.getBlock());
			if (stripped == null) return InteractionResult.PASS;
			level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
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
