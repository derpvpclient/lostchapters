package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.caravan.CaravanBlocks.*;

import de.derpvpclient.lostchapters.caravan.CaravanTags;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Tags des Karawanen-Updates. Wird aus BlockTagGen und ItemTagGen mit je einer Zeile aufgerufen. */
public final class CaravanTagGen {
	private CaravanTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		b.tag(CaravanTags.DATE_PALM_LOGS, DATE_PALM.logs());
		s.tag(BlockItemTags.LOGS_THAT_BURN, DATE_PALM.logs());
		s.tag(BlockItemTags.PLANKS, DATE_PALM.planks);
		s.tag(BlockItemTags.WOODEN_STAIRS, DATE_PALM.stairs);
		s.tag(BlockItemTags.WOODEN_SLABS, DATE_PALM.slab);
		s.tag(BlockItemTags.WOODEN_FENCES, DATE_PALM.fence);
		s.tag(BlockItemTags.FENCE_GATES, DATE_PALM.fenceGate);
		s.tag(BlockItemTags.WOODEN_DOORS, DATE_PALM.door);
		s.tag(BlockItemTags.WOODEN_TRAPDOORS, DATE_PALM.trapdoor);
		s.tag(BlockItemTags.WOODEN_PRESSURE_PLATES, DATE_PALM.pressurePlate);
		s.tag(BlockItemTags.WOODEN_BUTTONS, DATE_PALM.button);
		s.tag(BlockItemTags.SIGNS, DATE_PALM.sign);
		s.tag(BlockItemTags.HANGING_SIGNS, DATE_PALM.hangingSign);
		s.tag(BlockItemTags.WOODEN_SHELVES, DATE_PALM_SHELF);
		b.tag(BlockTags.WALL_SIGNS, DATE_PALM.wallSign);
		b.tag(BlockTags.WALL_HANGING_SIGNS, DATE_PALM.wallHangingSign);
		s.tag(BlockItemTags.SAPLINGS, DATE_PALM_SAPLING);
		s.tag(BlockItemTags.LEAVES, DATE_PALM_LEAVES);
		b.tag(BlockTags.FLOWER_POTS, POTTED_DATE_PALM_SAPLING);
		b.tag(CaravanTags.SUN_SAILS, SUN_SAILS.values().toArray(Block[]::new));
		s.tag(BlockItemTags.WOOL, SHAGGY_WOOL);
		s.tag(BlockItemTags.STAIRS, TURQUOISE_TILE_STAIRS);
		s.tag(BlockItemTags.SLABS, TURQUOISE_TILE_SLAB);
		s.tag(BlockItemTags.WALLS, TURQUOISE_TILE_WALL);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, TURQUOISE_TILES, TURQUOISE_TILE_STAIRS, TURQUOISE_TILE_SLAB, TURQUOISE_TILE_WALL, ORNATE_TURQUOISE_TILES, WIND_LATTICE, CANAL_TILE, PETROGLYPH, CLAY_JAR);
		b.tag(BlockTags.MINEABLE_WITH_AXE, CARAVAN_BELL);
		b.tag(BlockTags.MINEABLE_WITH_SHOVEL, CITY_SAND);
		b.tag(BlockTags.MINEABLE_WITH_HOE, DATE_PALM_LEAVES);
		b.tag(CaravanTags.DUNE_GROUND, Blocks.SAND, Blocks.RED_SAND, Blocks.SANDSTONE, Blocks.RED_SANDSTONE, Blocks.SMOOTH_RED_SANDSTONE, Blocks.GRASS_BLOCK, Blocks.TERRACOTTA, CITY_SAND);
	}

	public static void items(CoastTagGen.Copier c) {
		c.copy(CaravanTags.DATE_PALM_LOGS, CaravanTags.DATE_PALM_LOGS_ITEM);
		c.copy(CaravanTags.SUN_SAILS, CaravanTags.SUN_SAILS_ITEM);
	}
}
