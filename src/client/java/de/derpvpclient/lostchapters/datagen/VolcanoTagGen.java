package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.volcano.VolcanoBlocks.*;

import de.derpvpclient.lostchapters.volcano.VolcanoTags;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

/** Tags der Vulkaninseln. Wird aus BlockTagGen und ItemTagGen mit je einer Zeile aufgerufen. */
public final class VolcanoTagGen {
	private VolcanoTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		b.tag(VolcanoTags.EMBER_LOGS, EMBER.logs());
		// Glutholz brennt nicht: darum LOGS statt LOGS_THAT_BURN.
		s.tag(BlockItemTags.LOGS, EMBER.logs());
		s.tag(BlockItemTags.PLANKS, EMBER.planks);
		s.tag(BlockItemTags.WOODEN_STAIRS, EMBER.stairs);
		s.tag(BlockItemTags.WOODEN_SLABS, EMBER.slab);
		s.tag(BlockItemTags.WOODEN_FENCES, EMBER.fence);
		s.tag(BlockItemTags.FENCE_GATES, EMBER.fenceGate);
		s.tag(BlockItemTags.WOODEN_DOORS, EMBER.door);
		s.tag(BlockItemTags.WOODEN_TRAPDOORS, EMBER.trapdoor);
		s.tag(BlockItemTags.WOODEN_PRESSURE_PLATES, EMBER.pressurePlate);
		s.tag(BlockItemTags.WOODEN_BUTTONS, EMBER.button);
		s.tag(BlockItemTags.SIGNS, EMBER.sign);
		s.tag(BlockItemTags.HANGING_SIGNS, EMBER.hangingSign);
		b.tag(BlockTags.WALL_SIGNS, EMBER.wallSign);
		b.tag(BlockTags.WALL_HANGING_SIGNS, EMBER.wallHangingSign);
		s.tag(BlockItemTags.LEAVES, EMBER_LEAVES);
		s.tag(BlockItemTags.SAPLINGS, EMBER_SAPLING);
		s.tag(BlockItemTags.SMALL_FLOWERS, FIRE_LILY);
		b.tag(BlockTags.FLOWER_POTS, POTTED_EMBER_SAPLING, POTTED_FIRE_LILY);
		s.tag(BlockItemTags.STAIRS, BASALT_BRICK_STAIRS);
		s.tag(BlockItemTags.SLABS, BASALT_BRICK_SLAB);
		s.tag(BlockItemTags.WALLS, BASALT_BRICK_WALL);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, PUMICE, BASALT_BRICKS, BASALT_BRICK_STAIRS, BASALT_BRICK_SLAB, BASALT_BRICK_WALL, CHISELED_BASALT_BRICKS,
			SULFUR_ORE, BASALT_SULFUR_ORE, SULFUR_BLOCK, OBSIDIAN_GLASS);
		b.tag(BlockTags.NEEDS_DIAMOND_TOOL, OBSIDIAN_GLASS);
		b.tag(BlockTags.MINEABLE_WITH_SHOVEL, VOLCANIC_ASH, BLACK_SAND);
		// Schwarzer Sand verhält sich wie Sand: Glas schmelzen, Zuckerrohr und Kaktus tragen.
		s.tag(BlockItemTags.SAND, BLACK_SAND);
		s.tag(BlockItemTags.SMELTS_TO_GLASS, BLACK_SAND);
		b.tag(BlockTags.MINEABLE_WITH_HOE, EMBER_LEAVES, de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.FERN_FROND);
		s.tag(BlockItemTags.LEAVES, de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.FERN_FROND);
		b.tag(BlockTags.MINEABLE_WITH_SHOVEL, de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.TAR);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.AMBER_ORE);
		b.tag(BlockTags.MINEABLE_WITH_AXE, de.derpvpclient.lostchapters.shroom.ShroomSetup.GLOWCAP_BLOCK);
		b.tag(BlockTags.FLOWER_POTS, de.derpvpclient.lostchapters.shroom.ShroomSetup.POTTED_GLOWSHROOM);
		b.tag(BlockTags.SUPPORTS_VEGETATION, VOLCANIC_ASH);
		b.tag(VolcanoTags.VOLCANO_PLANTABLE, VOLCANIC_ASH, BLACK_SAND, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.MUD);
	}

	public static void items(CoastTagGen.Copier c) {
		c.copy(VolcanoTags.EMBER_LOGS, VolcanoTags.EMBER_LOGS_ITEM);
	}
}
