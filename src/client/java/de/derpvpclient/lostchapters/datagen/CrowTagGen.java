package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.crow.CrowBlocks.*;

import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;

/** Tags des Krähenfelder-Updates. Wird aus BlockTagGen aufgerufen, die Item-Tags folgen den Block-Tags. */
public final class CrowTagGen {
	private CrowTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		s.tag(BlockItemTags.STAIRS, STRAW_THATCH_STAIRS);
		s.tag(BlockItemTags.SLABS, STRAW_THATCH_SLAB);
		b.tag(BlockTags.MINEABLE_WITH_HOE, STRAW_THATCH, STRAW_THATCH_STAIRS, STRAW_THATCH_SLAB, WILD_GRAIN);
		b.tag(BlockTags.MINEABLE_WITH_AXE, CROW_NEST, BAMBOO_WIND_CHIME);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, COPPER_WIND_CHIME, AMETHYST_WIND_CHIME);
	}
}
