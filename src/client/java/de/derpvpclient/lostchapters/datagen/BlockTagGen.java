package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.ModBlocks.*;

import de.derpvpclient.lostchapters.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;

public class BlockTagGen extends FabricTagsProvider.BlockTagsProvider {
	public BlockTagGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	private void tag(net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> t, net.minecraft.world.level.block.Block... blocks) {
		var a = builder(t);
		for (var b : blocks) a.add(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getResourceKey(b).orElseThrow());
	}

	private void tag(net.minecraft.tags.BlockItemTagId t, net.minecraft.world.level.block.Block... blocks) {
		var a = builder(t);
		for (var b : blocks) a.add(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getResourceKey(b).orElseThrow());
	}

	@Override
	protected void addTags(HolderLookup.Provider registries) {
		tag(ModTags.ALDER_LOGS, ALDER_LOG, ALDER_WOOD, STRIPPED_ALDER_LOG, STRIPPED_ALDER_WOOD);
		builder(BlockItemTags.LOGS_THAT_BURN).addTag(ModTags.ALDER_LOGS);
		tag(BlockItemTags.PLANKS, ALDER_PLANKS);
		tag(BlockItemTags.WOODEN_STAIRS, ALDER_STAIRS);
		tag(BlockItemTags.WOODEN_SLABS, ALDER_SLAB);
		tag(BlockItemTags.WOODEN_FENCES, ALDER_FENCE);
		tag(BlockItemTags.FENCE_GATES, ALDER_FENCE_GATE);
		tag(BlockItemTags.WOODEN_DOORS, ALDER_DOOR);
		tag(BlockItemTags.WOODEN_TRAPDOORS, ALDER_TRAPDOOR);
		tag(BlockItemTags.WOODEN_PRESSURE_PLATES, ALDER_PRESSURE_PLATE);
		tag(BlockItemTags.WOODEN_BUTTONS, ALDER_BUTTON);
		tag(BlockItemTags.SIGNS, ALDER_SIGN);
		tag(BlockItemTags.HANGING_SIGNS, ALDER_HANGING_SIGN);
		tag(BlockTags.WALL_SIGNS, ALDER_WALL_SIGN);
		tag(BlockTags.WALL_HANGING_SIGNS, ALDER_WALL_HANGING_SIGN);
		tag(BlockItemTags.LEAVES, ALDER_LEAVES);
		tag(BlockItemTags.SAPLINGS, ALDER_SAPLING);
		tag(BlockTags.FLOWER_POTS, POTTED_ALDER_SAPLING);
		tag(BlockItemTags.STAIRS, PEAT_BRICK_STAIRS, MOSSY_PEAT_BRICK_STAIRS);
		tag(BlockItemTags.SLABS, PEAT_BRICK_SLAB, MOSSY_PEAT_BRICK_SLAB);
		tag(BlockItemTags.WALLS, PEAT_BRICK_WALL, MOSSY_PEAT_BRICK_WALL);

		tag(BlockTags.MINEABLE_WITH_AXE, BEAVER_DAM);
		tag(BlockTags.MINEABLE_WITH_SHOVEL, PEAT, DRIED_PEAT, BOG_SOIL, SUSPICIOUS_PEAT, BOG_IRON_ORE);
		tag(BlockTags.MINEABLE_WITH_PICKAXE, PEAT_BRICKS, PEAT_BRICK_STAIRS, PEAT_BRICK_SLAB, PEAT_BRICK_WALL, CRACKED_PEAT_BRICKS,
			CHISELED_PEAT_BRICKS, MOSSY_PEAT_BRICKS, MOSSY_PEAT_BRICK_STAIRS, MOSSY_PEAT_BRICK_SLAB, MOSSY_PEAT_BRICK_WALL, AMBER_BLOCK, AMBER_LANTERN,
			de.derpvpclient.lostchapters.meteor.Meteors.METEORITE, de.derpvpclient.lostchapters.meteor.Meteors.IRON_METEORITE, de.derpvpclient.lostchapters.meteor.Meteors.STAR_METEORITE,
			de.derpvpclient.lostchapters.meteor.Meteors.STAR_LAMP, de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_METEORITE, de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_METEORITE, de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_LAMP);
		tag(BlockTags.NEEDS_STONE_TOOL, de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_METEORITE, de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_METEORITE, de.derpvpclient.lostchapters.meteor.Meteors.METEORITE, de.derpvpclient.lostchapters.meteor.Meteors.IRON_METEORITE, de.derpvpclient.lostchapters.meteor.Meteors.STAR_METEORITE);
		tag(BlockTags.MINEABLE_WITH_SHOVEL, de.derpvpclient.lostchapters.meteor.Meteors.SCORCHED_EARTH);
		for (var c : de.derpvpclient.lostchapters.meteor.MeteorBlocks.ALL) {
			tag(BlockItemTags.STAIRS, c.stairs);
			tag(BlockItemTags.SLABS, c.slab);
			tag(BlockItemTags.WALLS, c.wall);
			tag(BlockTags.MINEABLE_WITH_PICKAXE, c.stone().toArray(net.minecraft.world.level.block.Block[]::new));
		}
		tag(BlockItemTags.STAIRS, de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_STAIRS);
		tag(BlockItemTags.SLABS, de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_SLAB);
		tag(BlockItemTags.WALLS, de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_WALL);
		tag(BlockTags.MINEABLE_WITH_PICKAXE, de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_ALL.toArray(net.minecraft.world.level.block.Block[]::new));
		tag(BlockTags.MINEABLE_WITH_HOE, ALDER_LEAVES, SPHAGNUM_MOSS, WET_SPHAGNUM_MOSS, BOG_SOIL);

		tag(ModTags.BOG_PLANTABLE, PEAT, DRIED_PEAT, SPHAGNUM_MOSS, WET_SPHAGNUM_MOSS, BOG_SOIL, Blocks.MUD, Blocks.MOSS_BLOCK);
		tag(BlockTags.SUPPORTS_VEGETATION, PEAT, SPHAGNUM_MOSS, WET_SPHAGNUM_MOSS, BOG_SOIL);
		tag(BlockItemTags.DIRT, PEAT);
		CoastTagGen.blocks(this::tag, this::tag);
		VolcanoTagGen.blocks(this::tag, this::tag);
		BetaTagGen.blocks(this::tag, this::tag);
		PrehistoricTagGen.blocks(this::tag, this::tag);
		StormTagGen.blocks(this::tag, this::tag);
		WeatherTagGen.blocks(this::tag);
		DeadSeaTagGen.blocks(this::tag, this::tag);
	}
}
