package de.derpvpclient.lostchapters.marble;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.beta.BetaBiomes;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.BlockFamily;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.material.MapColor;

/** Marmor: ein Stein, der roh wie Granit und Diorit in großen Nestern unter der Erde liegt, mit allen Bauformen. */
public final class Marble {
	private Marble() {}

	/** Alle Blöcke in der Reihenfolge des Kreativmenüs. */
	public static final List<Block> ALL = new ArrayList<>();

	/** So liegt er unter der Erde. Steinsäge und Werkbank machen daraus alles andere. */
	public static final Block RAW_MARBLE = block("raw_marble", Block::new);
	public static final Block MARBLE = block("marble", Block::new);
	public static final Block MARBLE_STAIRS = block("marble_stairs", p -> new StairBlock(MARBLE.defaultBlockState(), p));
	public static final Block MARBLE_SLAB = block("marble_slab", SlabBlock::new);
	public static final Block MARBLE_WALL = block("marble_wall", WallBlock::new);
	public static final Block CHISELED_MARBLE = block("chiseled_marble", Block::new);
	public static final Block MARBLE_PILLAR = block("marble_pillar", RotatedPillarBlock::new);
	public static final Block POLISHED_MARBLE = block("polished_marble", Block::new);
	public static final Block POLISHED_MARBLE_STAIRS = block("polished_marble_stairs", p -> new StairBlock(POLISHED_MARBLE.defaultBlockState(), p));
	public static final Block POLISHED_MARBLE_SLAB = block("polished_marble_slab", SlabBlock::new);
	public static final Block POLISHED_MARBLE_WALL = block("polished_marble_wall", WallBlock::new);
	public static final Block MARBLE_BRICKS = block("marble_bricks", Block::new);
	public static final Block CRACKED_MARBLE_BRICKS = block("cracked_marble_bricks", Block::new);
	public static final Block MARBLE_BRICK_STAIRS = block("marble_brick_stairs", p -> new StairBlock(MARBLE_BRICKS.defaultBlockState(), p));
	public static final Block MARBLE_BRICK_SLAB = block("marble_brick_slab", SlabBlock::new);
	public static final Block MARBLE_BRICK_WALL = block("marble_brick_wall", WallBlock::new);

	public static final BlockFamily FAMILY = new BlockFamily.Builder(MARBLE).stairs(MARBLE_STAIRS).slab(MARBLE_SLAB).wall(MARBLE_WALL)
		.chiseled(CHISELED_MARBLE).getFamily();
	public static final BlockFamily POLISHED_FAMILY = new BlockFamily.Builder(POLISHED_MARBLE).stairs(POLISHED_MARBLE_STAIRS).slab(POLISHED_MARBLE_SLAB)
		.wall(POLISHED_MARBLE_WALL).getFamily();
	public static final BlockFamily BRICK_FAMILY = new BlockFamily.Builder(MARBLE_BRICKS).stairs(MARBLE_BRICK_STAIRS).slab(MARBLE_BRICK_SLAB)
		.wall(MARBLE_BRICK_WALL).cracked(CRACKED_MARBLE_BRICKS).dontGenerateSmeltingRecipe().getFamily();
	public static final List<BlockFamily> FAMILIES = List.of(FAMILY, POLISHED_FAMILY, BRICK_FAMILY);
	public static final List<Block> SLABS = List.of(MARBLE_SLAB, POLISHED_MARBLE_SLAB, MARBLE_BRICK_SLAB);

	public static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(out -> out.insertAfter(Blocks.POLISHED_ANDESITE_SLAB, ALL.toArray(Block[]::new)));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(out -> out.insertAfter(Blocks.ANDESITE, RAW_MARBLE));
		// Überall in der Oberwelt, nur das Beta-Land bleibt wie früher.
		var biomes = BiomeSelectors.foundInOverworld().and(BiomeSelectors.excludeByKey(BetaBiomes.BETA_LAND));
		for (String ore : new String[] {"ore_marble_lower", "ore_marble_upper"})
			BiomeModifications.addFeature(biomes, GenerationStep.Decoration.UNDERGROUND_ORES, ResourceKey.create(Registries.PLACED_FEATURE, Ids.of(ore)));
	}

	private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory) {
		// So hart wie Granit und Diorit.
		var props = BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f);
		if (name.endsWith("_wall")) props.forceSolidOn();
		Block block = Registry.register(BuiltInRegistries.BLOCK, Ids.of(name), factory.apply(props.setId(ResourceKey.create(Registries.BLOCK, Ids.of(name)))));
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
		ALL.add(block);
		return block;
	}
}
