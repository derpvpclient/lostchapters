package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.beta.BetaSetup.*;

import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;

/** Tags des Beta-Lands. Wird aus BlockTagGen mit einer Zeile aufgerufen, die Item-Tags kopiert ItemTagGen (COPIED). */
public final class BetaTagGen {
	private BetaTagGen() {}

	static final BlockItemTagId[] COPIED = {BlockItemTags.GRASS_BLOCKS, BlockItemTags.SAND, BlockItemTags.SMELTS_TO_GLASS, BlockItemTags.SMALL_FLOWERS,
		BlockItemTags.COAL_ORES, BlockItemTags.IRON_ORES, BlockItemTags.GOLD_ORES, BlockItemTags.REDSTONE_ORES, BlockItemTags.DIAMOND_ORES, BlockItemTags.LAPIS_ORES};

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		s.tag(BlockItemTags.GRASS_BLOCKS, GRASS_BLOCK);
		s.tag(BlockItemTags.DIRT, DIRT);
		s.tag(BlockItemTags.SAND, SAND);
		s.tag(BlockItemTags.SMELTS_TO_GLASS, SAND);
		s.tag(BlockItemTags.LOGS_THAT_BURN, OAK_LOG);
		s.tag(BlockItemTags.PLANKS, OAK_PLANKS);
		s.tag(BlockItemTags.LEAVES, OAK_LEAVES);
		s.tag(BlockItemTags.SAPLINGS, OAK_SAPLING);
		s.tag(BlockItemTags.SMALL_FLOWERS, ROSE, DANDELION);
		s.tag(BlockItemTags.COAL_ORES, COAL_ORE);
		s.tag(BlockItemTags.IRON_ORES, IRON_ORE);
		s.tag(BlockItemTags.GOLD_ORES, GOLD_ORE);
		s.tag(BlockItemTags.REDSTONE_ORES, REDSTONE_ORE);
		s.tag(BlockItemTags.DIAMOND_ORES, DIAMOND_ORE);
		s.tag(BlockItemTags.LAPIS_ORES, LAPIS_ORE);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, STONE, COBBLESTONE, MOSSY_COBBLESTONE, COAL_ORE, IRON_ORE, GOLD_ORE, REDSTONE_ORE, DIAMOND_ORE, LAPIS_ORE);
		b.tag(BlockTags.NEEDS_STONE_TOOL, IRON_ORE, LAPIS_ORE);
		b.tag(BlockTags.NEEDS_IRON_TOOL, GOLD_ORE, REDSTONE_ORE, DIAMOND_ORE);
		b.tag(BlockTags.MINEABLE_WITH_SHOVEL, GRASS_BLOCK, DIRT, SAND, GRAVEL, CLAY);
		b.tag(BlockTags.MINEABLE_WITH_AXE, PUMPKIN);
		b.tag(BlockTags.MINEABLE_WITH_HOE, OAK_LEAVES);
		b.tag(BlockTags.OVERWORLD_NATURAL_LOGS, OAK_LOG);
		b.tag(BlockTags.ANIMALS_SPAWNABLE_ON, GRASS_BLOCK);
		b.tag(BlockTags.WOLVES_SPAWNABLE_ON, GRASS_BLOCK);
		b.tag(BlockTags.VALID_SPAWN, GRASS_BLOCK);
		b.tag(BlockTags.TURNS_INTO_FARMLAND, GRASS_BLOCK, DIRT);
		b.tag(BlockTags.TURNS_INTO_DIRT_PATH, GRASS_BLOCK, DIRT);
		b.tag(BlockTags.EDIBLE_FOR_SHEEP, SHORT_GRASS);
		b.tag(BlockTags.REPLACEABLE_BY_TREES, SHORT_GRASS);
	}
}
