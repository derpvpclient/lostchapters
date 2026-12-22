package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.*;

import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;

/** Block-Tags des Urzeittals. Wird aus BlockTagGen mit einer Zeile aufgerufen. */
public final class PrehistoricTagGen {
	private PrehistoricTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		s.tag(BlockItemTags.JUNGLE_LOGS, FERN_TRUNK, SCALE_LOG);
		s.tag(BlockItemTags.LEAVES, SCALE_LEAVES);
		s.tag(BlockItemTags.SAPLINGS, FERN_SPROUT, SCALE_SAPLING);
		b.tag(BlockTags.MINEABLE_WITH_HOE, SCALE_LEAVES);
		// Bäume, Knochen und Gruben dürfen Schachtelhalme verdrängen, wie hohe Farne.
		b.tag(BlockTags.REPLACEABLE_BY_TREES, HORSETAIL);
	}
}
