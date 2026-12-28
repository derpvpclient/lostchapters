package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks.*;

import de.derpvpclient.lostchapters.deadsea.DeadSeaTags;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;

/** Tags des Nether-Updates. Wird aus BlockTagGen und ItemTagGen mit je einer Zeile aufgerufen. */
public final class DeadSeaTagGen {
	private DeadSeaTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		b.tag(DeadSeaTags.REEFWOOD_LOGS, REEFWOOD.logs());
		b.tag(BlockTags.LOGS, REEFWOOD.logs());
		s.tag(BlockItemTags.PLANKS, REEFWOOD.planks);
		s.tag(BlockItemTags.WOODEN_STAIRS, REEFWOOD.stairs);
		s.tag(BlockItemTags.WOODEN_SLABS, REEFWOOD.slab);
		s.tag(BlockItemTags.WOODEN_FENCES, REEFWOOD.fence);
		s.tag(BlockItemTags.FENCE_GATES, REEFWOOD.fenceGate);
		s.tag(BlockItemTags.WOODEN_DOORS, REEFWOOD.door);
		s.tag(BlockItemTags.WOODEN_TRAPDOORS, REEFWOOD.trapdoor);
		s.tag(BlockItemTags.WOODEN_PRESSURE_PLATES, REEFWOOD.pressurePlate);
		s.tag(BlockItemTags.WOODEN_BUTTONS, REEFWOOD.button);
		s.tag(BlockItemTags.SIGNS, REEFWOOD.sign);
		s.tag(BlockItemTags.HANGING_SIGNS, REEFWOOD.hangingSign);
		s.tag(BlockItemTags.WOODEN_SHELVES, REEFWOOD_SHELF);
		b.tag(BlockTags.WALL_SIGNS, REEFWOOD.wallSign);
		b.tag(BlockTags.WALL_HANGING_SIGNS, REEFWOOD.wallHangingSign);
		s.tag(BlockItemTags.SAPLINGS, REEF_SPROUT);
		b.tag(BlockTags.FLOWER_POTS, POTTED_REEF_SPROUT);
		s.tag(BlockItemTags.STAIRS, SALT_STAIRS, SALT_BRICK_STAIRS);
		s.tag(BlockItemTags.SLABS, SALT_SLAB, SALT_BRICK_SLAB);
		s.tag(BlockItemTags.WALLS, SALT_WALL, SALT_BRICK_WALL);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, SALT_CRUST, SALT_BLOCK, SALT_STAIRS, SALT_SLAB, SALT_WALL, SALT_BRICKS, SALT_BRICK_STAIRS, SALT_BRICK_SLAB, SALT_BRICK_WALL,
			CHISELED_SALT_BRICKS, SALT_CRYSTAL_BLOCK, SALT_CRYSTAL, SALT_LAMP, REEF_ROCK, AMMONITE_SHELL, PETRIFIED_HEART);
		b.tag(BlockTags.MINEABLE_WITH_HOE, REEF_POLYPS);
		b.tag(DeadSeaTags.SEABED, SALT_CRUST, SALT_BLOCK, REEF_ROCK);
	}

	public static void items(CoastTagGen.Copier c) {
		c.copy(DeadSeaTags.REEFWOOD_LOGS, DeadSeaTags.REEFWOOD_LOGS_ITEM);
	}
}
