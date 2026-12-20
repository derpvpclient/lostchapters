package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.coast.CoastBlocks.*;

import de.derpvpclient.lostchapters.coast.CoastTags;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Tags von Kapitel 2. Wird aus BlockTagGen und ItemTagGen mit je einer Zeile aufgerufen. */
public final class CoastTagGen {
	private CoastTagGen() {}

	public interface BlockTagger { void tag(TagKey<Block> tag, Block... blocks); }
	public interface SharedTagger { void tag(BlockItemTagId tag, Block... blocks); }
	public interface Copier { void copy(TagKey<Block> block, TagKey<Item> item); }

	public static void blocks(BlockTagger b, SharedTagger s) {
		b.tag(CoastTags.DRIFTWOOD_LOGS, DRIFTWOOD.logs());
		b.tag(CoastTags.TAMARISK_LOGS, TAMARISK.logs());
		for (WoodSet w : new WoodSet[] {DRIFTWOOD, TAMARISK}) {
			s.tag(BlockItemTags.LOGS_THAT_BURN, w.logs());
			s.tag(BlockItemTags.PLANKS, w.planks);
			s.tag(BlockItemTags.WOODEN_STAIRS, w.stairs);
			s.tag(BlockItemTags.WOODEN_SLABS, w.slab);
			s.tag(BlockItemTags.WOODEN_FENCES, w.fence);
			s.tag(BlockItemTags.FENCE_GATES, w.fenceGate);
			s.tag(BlockItemTags.WOODEN_DOORS, w.door);
			s.tag(BlockItemTags.WOODEN_TRAPDOORS, w.trapdoor);
			s.tag(BlockItemTags.WOODEN_PRESSURE_PLATES, w.pressurePlate);
			s.tag(BlockItemTags.WOODEN_BUTTONS, w.button);
			s.tag(BlockItemTags.SIGNS, w.sign);
			s.tag(BlockItemTags.HANGING_SIGNS, w.hangingSign);
			b.tag(BlockTags.WALL_SIGNS, w.wallSign);
			b.tag(BlockTags.WALL_HANGING_SIGNS, w.wallHangingSign);
		}
		s.tag(BlockItemTags.LEAVES, TAMARISK_LEAVES);
		s.tag(BlockItemTags.SAPLINGS, TAMARISK_SAPLING);
		b.tag(BlockTags.FLOWER_POTS, POTTED_TAMARISK_SAPLING);
		s.tag(BlockItemTags.STAIRS, CHALK_STAIRS, CHALK_BRICK_STAIRS, REED_THATCH_STAIRS);
		s.tag(BlockItemTags.SLABS, CHALK_SLAB, CHALK_BRICK_SLAB, REED_THATCH_SLAB);
		s.tag(BlockItemTags.WALLS, CHALK_WALL, CHALK_BRICK_WALL);

		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, CHALK, CHALK_STAIRS, CHALK_SLAB, CHALK_WALL, CHALK_BRICKS, CHALK_BRICK_STAIRS, CHALK_BRICK_SLAB,
			CHALK_BRICK_WALL, CHISELED_CHALK_BRICKS, FLINT_NODULE, SALT_ORE, DEEPSLATE_SALT_ORE, SALT_BLOCK, GHOST_LANTERN);
		b.tag(BlockTags.MINEABLE_WITH_AXE, FISH_TRAP, BRINE_BARREL, BEACH_CHAIR);
		b.tag(BlockTags.MINEABLE_WITH_SHOVEL, TIDAL_MUD, SHELL_GRIT);
		b.tag(BlockTags.MINEABLE_WITH_HOE, TAMARISK_LEAVES, REED_THATCH, REED_THATCH_STAIRS, REED_THATCH_SLAB);
		b.tag(BlockTags.SUPPORTS_VEGETATION, TIDAL_MUD, SHELL_GRIT);
		b.tag(CoastTags.COAST_PLANTABLE, TIDAL_MUD, SHELL_GRIT, Blocks.SAND, Blocks.GRAVEL, Blocks.MUD, Blocks.GRASS_BLOCK, Blocks.DIRT);
	}

	public static void items(Copier c) {
		c.copy(CoastTags.DRIFTWOOD_LOGS, CoastTags.DRIFTWOOD_LOGS_ITEM);
		c.copy(CoastTags.TAMARISK_LOGS, CoastTags.TAMARISK_LOGS_ITEM);
	}
}
