package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.fjord.FjordBlocks.*;
import net.minecraft.tags.BlockTags;

/** Tags des Fjord-Updates. Wird aus BlockTagGen aufgerufen. */
public final class FjordTagGen {
	private FjordTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, RUNE_STONE);
		b.tag(BlockTags.MINEABLE_WITH_HOE, TROLL_MOSS);
	}
}
