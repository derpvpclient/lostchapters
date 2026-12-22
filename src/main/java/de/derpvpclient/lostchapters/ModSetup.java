package de.derpvpclient.lostchapters;

import java.util.Map;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;

/** Alles, was nach dem Registrieren noch verdrahtet wird: Kreativ-Reiter, Brennbarkeit, Entrinden. */
public final class ModSetup {
	private ModSetup() {}

	/** Entrinden mit der Axt. Neue Holzart = ein Eintrag mehr. */
	public static final Map<Block, Block> STRIPPING = Map.of(
		ModBlocks.ALDER_LOG, ModBlocks.STRIPPED_ALDER_LOG,
		ModBlocks.ALDER_WOOD, ModBlocks.STRIPPED_ALDER_WOOD
	);

	static void init() {
		de.derpvpclient.lostchapters.block.BogSoilBlock.init();
		// Seltsamer Torf nutzt den Block-Entity-Typ von seltsamem Kies und Sand.
		net.minecraft.world.level.block.entity.BlockEntityTypes.BRUSHABLE_BLOCK.addValidBlock(ModBlocks.SUSPICIOUS_PEAT);
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Ids.of("moor"), CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
			.title(Component.translatable("itemGroup.lostchapters.moor"))
			.icon(() -> new ItemStack(ModBlocks.PEAT))
			.displayItems((params, out) -> {
				ModBlocks.CREATIVE.forEach(out::accept);
				ModItems.CREATIVE.stream().filter(i -> !i.components().has(net.minecraft.core.component.DataComponents.FOOD)).forEach(out::accept);
			})
			.build());

		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		for (Block b : new Block[] {ModBlocks.ALDER_LOG, ModBlocks.ALDER_WOOD, ModBlocks.STRIPPED_ALDER_LOG, ModBlocks.STRIPPED_ALDER_WOOD}) fire.add(b, 5, 5);
		for (Block b : new Block[] {ModBlocks.ALDER_PLANKS, ModBlocks.ALDER_STAIRS, ModBlocks.ALDER_SLAB, ModBlocks.ALDER_FENCE, ModBlocks.ALDER_FENCE_GATE, ModBlocks.BEAVER_DAM}) fire.add(b, 5, 20);
		fire.add(ModBlocks.ALDER_LEAVES, 30, 60);
		fire.add(ModBlocks.COTTON_GRASS, 60, 100);
		fire.add(ModBlocks.DRIED_PEAT, 5, 5);
		fire.add(ModBlocks.SPHAGNUM_MOSS, 30, 60);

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
				// Erlenrinde: zum Zähmen von Bibern.
				Block.popResourceFromFace(level, pos, hit.getDirection(), new ItemStack(ModItems.ALDER_BARK));
				stack.hurtAndBreak(1, player, hand == net.minecraft.world.InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
			}
			return InteractionResult.SUCCESS;
		});
	}
}
