package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.storm.StormBlocks.*;

import de.derpvpclient.lostchapters.storm.StormTags;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;

/** Tags des Gewitter-Updates. Wird aus BlockTagGen und ItemTagGen mit je einer Zeile aufgerufen. */
public final class StormTagGen {
	private StormTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		b.tag(StormTags.LIGHTNING_PINE_LOGS, PINE.logs());
		b.tag(StormTags.LIGHTNING_PINE_LOGS, SPLIT_PINE_LOG);
		s.tag(BlockItemTags.LOGS_THAT_BURN, PINE.logs());
		s.tag(BlockItemTags.LOGS_THAT_BURN, SPLIT_PINE_LOG);
		s.tag(BlockItemTags.PLANKS, PINE.planks);
		s.tag(BlockItemTags.WOODEN_STAIRS, PINE.stairs);
		s.tag(BlockItemTags.WOODEN_SLABS, PINE.slab);
		s.tag(BlockItemTags.WOODEN_FENCES, PINE.fence);
		s.tag(BlockItemTags.FENCE_GATES, PINE.fenceGate);
		s.tag(BlockItemTags.WOODEN_DOORS, PINE.door);
		s.tag(BlockItemTags.WOODEN_TRAPDOORS, PINE.trapdoor);
		s.tag(BlockItemTags.WOODEN_PRESSURE_PLATES, PINE.pressurePlate);
		s.tag(BlockItemTags.WOODEN_BUTTONS, PINE.button);
		s.tag(BlockItemTags.SIGNS, PINE.sign);
		s.tag(BlockItemTags.HANGING_SIGNS, PINE.hangingSign);
		b.tag(BlockTags.WALL_SIGNS, PINE.wallSign);
		b.tag(BlockTags.WALL_HANGING_SIGNS, PINE.wallHangingSign);
		s.tag(BlockItemTags.LEAVES, PINE_LEAVES);
		s.tag(BlockItemTags.SAPLINGS, PINE_SAPLING);
		b.tag(BlockTags.FLOWER_POTS, POTTED_PINE_SAPLING);
		s.tag(BlockItemTags.STAIRS, SCHIST_BRICK_STAIRS);
		s.tag(BlockItemTags.SLABS, SCHIST_BRICK_SLAB);
		s.tag(BlockItemTags.WALLS, SCHIST_BRICK_WALL);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, SCHIST, SCHIST_BRICKS, SCHIST_BRICK_STAIRS, SCHIST_BRICK_SLAB, SCHIST_BRICK_WALL, CHISELED_SCHIST_BRICKS, LIGHTNING_GLASS, STORM_LAMP);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, SHRINE_DRUMS);
		b.tag(BlockTags.MINEABLE_WITH_AXE, THUNDER_DRUM);
		b.tag(BlockTags.MINEABLE_WITH_HOE, PINE_LEAVES);
		// Schiefer ist ein Naturstein: Höhlen und Erze entstehen in ihm wie in Stein.
		b.tag(BlockTags.BASE_STONE_OVERWORLD, SCHIST);
		b.tag(BlockTags.STONE_ORE_REPLACEABLES, SCHIST);
	}

	public static void items(CoastTagGen.Copier c) {
		c.copy(StormTags.LIGHTNING_PINE_LOGS, StormTags.LIGHTNING_PINE_LOGS_ITEM);
	}
}
