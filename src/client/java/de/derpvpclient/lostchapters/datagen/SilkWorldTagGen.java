package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.silkwood.SilkBlocks.*;

import de.derpvpclient.lostchapters.silkwood.SilkTags;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

/** Tags des End-Updates (Welt). Wird aus BlockTagGen und ItemTagGen mit je einer Zeile aufgerufen. */
public final class SilkWorldTagGen {
	private SilkWorldTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		b.tag(SilkTags.MOONWOOD_LOGS, MOONWOOD.logs());
		b.tag(BlockTags.LOGS, MOONWOOD.logs());
		s.tag(BlockItemTags.PLANKS, MOONWOOD.planks);
		s.tag(BlockItemTags.WOODEN_STAIRS, MOONWOOD.stairs);
		s.tag(BlockItemTags.WOODEN_SLABS, MOONWOOD.slab);
		s.tag(BlockItemTags.WOODEN_FENCES, MOONWOOD.fence);
		s.tag(BlockItemTags.FENCE_GATES, MOONWOOD.fenceGate);
		s.tag(BlockItemTags.WOODEN_DOORS, MOONWOOD.door);
		s.tag(BlockItemTags.WOODEN_TRAPDOORS, MOONWOOD.trapdoor);
		s.tag(BlockItemTags.WOODEN_PRESSURE_PLATES, MOONWOOD.pressurePlate);
		s.tag(BlockItemTags.WOODEN_BUTTONS, MOONWOOD.button);
		s.tag(BlockItemTags.SIGNS, MOONWOOD.sign);
		s.tag(BlockItemTags.HANGING_SIGNS, MOONWOOD.hangingSign);
		s.tag(BlockItemTags.WOODEN_SHELVES, MOONWOOD_SHELF);
		b.tag(BlockTags.WALL_SIGNS, MOONWOOD.wallSign);
		b.tag(BlockTags.WALL_HANGING_SIGNS, MOONWOOD.wallHangingSign);
		s.tag(BlockItemTags.SAPLINGS, MOON_SAPLING);
		s.tag(BlockItemTags.LEAVES, MOON_LEAVES);
		s.tag(BlockItemTags.SMALL_FLOWERS, MOONBLOOM);
		b.tag(BlockTags.FLOWER_POTS, POTTED_MOON_SAPLING, POTTED_MOONBLOOM);
		s.tag(BlockItemTags.WOOL, SILK_BLOCK);
		s.tag(BlockItemTags.STAIRS, CHITIN_TILE_STAIRS);
		s.tag(BlockItemTags.SLABS, CHITIN_TILE_SLAB);
		s.tag(BlockItemTags.WALLS, CHITIN_TILE_WALL);
		b.tag(BlockTags.CLIMBABLE, SILK_ROPE);
		b.tag(BlockTags.ENDERMAN_HOLDABLE, MOON_TURF, MOONBLOOM);
		b.tag(BlockTags.SWORD_EFFICIENT, SILK_STRANDS, COCOON);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, MOON_TURF, CHITIN_TILES, CHITIN_TILE_STAIRS, CHITIN_TILE_SLAB, CHITIN_TILE_WALL, CHISELED_CHITIN_TILES);
		b.tag(BlockTags.MINEABLE_WITH_SHOVEL, BEETLE_BALL);
		b.tag(BlockTags.MINEABLE_WITH_HOE, MOON_LEAVES);
		b.tag(SilkTags.SILK_GROUND, MOON_TURF, Blocks.END_STONE);
	}

	public static void items(CoastTagGen.Copier c) {
		c.copy(SilkTags.MOONWOOD_LOGS, SilkTags.MOONWOOD_LOGS_ITEM);
	}
}
