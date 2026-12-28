package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.springs.SpringBlocks.*;

import de.derpvpclient.lostchapters.springs.SpringTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;

/** Tags des Heiße-Quellen-Updates. Wird aus BlockTagGen und ItemTagGen mit je einer Zeile aufgerufen. */
public final class SpringTagGen {
	private SpringTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, SPRING_STONE, STONE_LANTERN);
		b.tag(SpringTags.PAPER_LANTERNS, PAPER_LANTERNS.values().toArray(Block[]::new));
	}

	public static void items(CoastTagGen.Copier c) {
		c.copy(SpringTags.PAPER_LANTERNS, SpringTags.PAPER_LANTERNS_ITEM);
	}
}
