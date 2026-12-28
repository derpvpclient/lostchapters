package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.silkwood.queen.QueenBlocks.*;

import net.minecraft.tags.BlockTags;

/** Tags des End-Updates (Königin). Wird aus BlockTagGen aufgerufen. */
public final class QueenTagGen {
	private QueenTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b) {
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, RING_LANTERN, MOON_DAIS);
	}
}
