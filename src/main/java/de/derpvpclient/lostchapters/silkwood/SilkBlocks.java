package de.derpvpclient.lostchapters.silkwood;

import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Blöcke des End-Updates „Der Seidenwald“. */
public final class SilkBlocks {
	private SilkBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();

	// --- Boden und Bäume ---
	/** Mondrasen: blaugraues Gras auf Endstein. */
	public static final Block MOON_TURF = register("moon_turf", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 9.0f).sound(BlockSoundSets.NYLIUM));
	/** Mondholz: dunkelblauer Stamm, tiefblaue Bretter. */
	public static final VolcanoBlocks.WoodSet MOONWOOD = new VolcanoBlocks.WoodSet("moonwood", MapColor.COLOR_BLUE, MapColor.TERRACOTTA_BLUE, CREATIVE);
	public static final Block MOONWOOD_SHELF = register("moonwood_shelf", ShelfBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).strength(2.0f, 3.0f));
	public static final Block MOON_LEAVES = register("moon_leaves", p -> new UntintedParticleLeavesBlock(0.01f, ParticleTypes.WHITE_ASH, java.util.Optional.empty(), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_NYLIUM).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS).noOcclusion()
			.isValidSpawn((s, l, pos, e) -> false).isSuffocating((s, l, pos) -> false).pushReaction(PushReaction.POPPED).isRedstoneConductor((s, l, pos) -> false));

	// --- Seide ---
	public static final Block SILK_BLOCK = register("silk_block", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).instrument(NoteBlockInstrument.GUITAR).strength(0.8f).sound(BlockSoundSets.WOOL));

	// --- Käfervolk: schillernde Panzerkacheln, gebaut aus Käferpanzern ---
	public static final Block CHITIN_TILES = register("chitin_tiles", Block::new, chitin());
	public static final Block CHITIN_TILE_STAIRS = register("chitin_tile_stairs", p -> new StairBlock(CHITIN_TILES.defaultBlockState(), p), chitin());
	public static final Block CHITIN_TILE_SLAB = register("chitin_tile_slab", SlabBlock::new, chitin());
	public static final Block CHITIN_TILE_WALL = register("chitin_tile_wall", WallBlock::new, chitin().forceSolidOn());
	public static final Block CHISELED_CHITIN_TILES = register("chiseled_chitin_tiles", Block::new, chitin());

	private static BlockBehaviour.Properties chitin() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.0f, 6.0f).sound(BlockSoundSets.DEEPSLATE_TILES);
	}

	public static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	public static Block pot(String name, Block plant) {
		return VolcanoBlocks.registerNoItem(name, p -> new FlowerPotBlock(plant, p), BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.POPPED));
	}

	static void init() {}
}
