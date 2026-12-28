package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.beaver.BeaverBlocks.*;

import de.derpvpclient.lostchapters.ModTags;
import de.derpvpclient.lostchapters.beaver.BeaverTags;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

/** Tags des Biberfluss-Updates. Wird aus BlockTagGen aufgerufen, die Item-Tags folgen den Block-Tags. */
public final class BeaverTagGen {
	private BeaverTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		s.tag(BlockItemTags.OAK_LOGS, GNAWED_OAK_LOG);
		s.tag(BlockItemTags.BIRCH_LOGS, GNAWED_BIRCH_LOG);
		s.tag(BlockItemTags.SPRUCE_LOGS, GNAWED_SPRUCE_LOG);
		s.tag(BlockItemTags.LOGS_THAT_BURN, GNAWED_ALDER_LOG);
		b.tag(ModTags.ALDER_LOGS, GNAWED_ALDER_LOG);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, MUSSEL_BED);
		b.tag(BeaverTags.REED_GROUND, Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.MUD, Blocks.CLAY, Blocks.SAND, Blocks.GRAVEL, Blocks.MOSS_BLOCK, Blocks.MUDDY_MANGROVE_ROOTS);
	}
}
