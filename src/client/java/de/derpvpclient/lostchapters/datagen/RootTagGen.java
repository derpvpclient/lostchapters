package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.roots.RootBlocks.*;

import de.derpvpclient.lostchapters.roots.RootTags;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;

/** Tags des Wurzelhöhlen-Updates. Wird aus BlockTagGen und ItemTagGen mit je einer Zeile aufgerufen. Was der Maulwurf kann, steht in tools/roots-worldgen.js. */
public final class RootTagGen {
	private RootTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		b.tag(RootTags.ROOTWOOD_LOGS, ROOT.logs());
		b.tag(RootTags.ROOTWOOD_LOGS, GLOWING_ROOT);
		s.tag(BlockItemTags.LOGS_THAT_BURN, ROOT.logs());
		s.tag(BlockItemTags.LOGS_THAT_BURN, GLOWING_ROOT);
		s.tag(BlockItemTags.PLANKS, ROOT.planks);
		s.tag(BlockItemTags.WOODEN_STAIRS, ROOT.stairs);
		s.tag(BlockItemTags.WOODEN_SLABS, ROOT.slab);
		s.tag(BlockItemTags.WOODEN_FENCES, ROOT.fence);
		s.tag(BlockItemTags.FENCE_GATES, ROOT.fenceGate);
		s.tag(BlockItemTags.WOODEN_DOORS, ROOT.door);
		s.tag(BlockItemTags.WOODEN_TRAPDOORS, ROOT.trapdoor);
		s.tag(BlockItemTags.WOODEN_PRESSURE_PLATES, ROOT.pressurePlate);
		s.tag(BlockItemTags.WOODEN_BUTTONS, ROOT.button);
		s.tag(BlockItemTags.SIGNS, ROOT.sign);
		s.tag(BlockItemTags.HANGING_SIGNS, ROOT.hangingSign);
		s.tag(BlockItemTags.WOODEN_SHELVES, ROOTWOOD_SHELF);
		b.tag(BlockTags.WALL_SIGNS, ROOT.wallSign);
		b.tag(BlockTags.WALL_HANGING_SIGNS, ROOT.wallHangingSign);
		b.tag(BlockTags.MINEABLE_WITH_SHOVEL, HUMUS, MOLEHILL);
		b.tag(BlockTags.SUPPORTS_VEGETATION, HUMUS);
		b.tag(BlockTags.CLIMBABLE, ROOT_STRAND);
	}

	public static void items(CoastTagGen.Copier c) {
		c.copy(RootTags.ROOTWOOD_LOGS, RootTags.ROOTWOOD_LOGS_ITEM);
	}
}
