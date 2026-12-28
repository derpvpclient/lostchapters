package de.derpvpclient.lostchapters.springs;

import de.derpvpclient.lostchapters.springs.block.HotSpringWaterBlock;
import de.derpvpclient.lostchapters.springs.block.LanternGlowBlock;
import de.derpvpclient.lostchapters.springs.block.PaperLanternBlock;
import de.derpvpclient.lostchapters.springs.block.SpringStoneBlock;
import de.derpvpclient.lostchapters.springs.block.StoneLanternBlock;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Blöcke des Heiße-Quellen-Updates. */
public final class SpringBlocks {
	private SpringBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();

	/** Quellstein: heizt das Wasser um sich herum. */
	public static final Block SPRING_STONE = register("spring_stone", SpringStoneBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5F, 6.0F).lightLevel(s -> 6).sound(BlockSoundSets.STONE));
	public static final Block STONE_LANTERN = register("stone_lantern", StoneLanternBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.STONE).requiresCorrectToolForDrops().strength(1.5F, 6.0F).noOcclusion().lightLevel(s -> 13).sound(BlockSoundSets.STONE));

	public static final Map<DyeColor, Block> PAPER_LANTERNS = new EnumMap<>(DyeColor.class);
	static {
		for (DyeColor c : DyeColor.values()) PAPER_LANTERNS.put(c, register(c.getSerializedName() + "_paper_lantern", p -> new PaperLanternBlock(c, p),
			BlockBehaviour.Properties.of().mapColor(MapColor.DYE_TO_DEFAULT_COLOR.pick(c)).strength(0.2F).noOcclusion().ignitedByLava().lightLevel(s -> s.getValue(PaperLanternBlock.LIT) ? 13 : 0)
				.sound(BlockSoundSets.SCAFFOLDING).pushReaction(PushReaction.POPPED)));
	}

	/** Heißes Quellwasser. Kein Item, es entsteht aus Wasser neben Quellstein. */
	public static final Block HOT_SPRING_WATER = VolcanoBlocks.registerNoItem("hot_spring_water", HotSpringWaterBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_WART_BLOCK).replaceable().noCollision().strength(100.0F).noLootTable().pushReaction(PushReaction.POPPED).liquid().noSound());
	/** Unsichtbares Licht um eine angeleinte Papierlaterne. Kein Item. */
	public static final Block LANTERN_GLOW = VolcanoBlocks.registerNoItem("lantern_glow", LanternGlowBlock::new,
		BlockBehaviour.Properties.of().replaceable().noCollision().noOcclusion().noLootTable().lightLevel(s -> 13).pushReaction(PushReaction.POPPED).noSound().air());

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	static void init() {}
}
