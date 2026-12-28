package de.derpvpclient.lostchapters.silkwood;

import de.derpvpclient.lostchapters.silkwood.block.BeetleBallBlock;
import de.derpvpclient.lostchapters.silkwood.block.CocoonBlock;
import de.derpvpclient.lostchapters.silkwood.block.MoonPlantBlock;
import de.derpvpclient.lostchapters.silkwood.block.MoonTurfBlock;
import de.derpvpclient.lostchapters.silkwood.block.MoonbloomBlock;
import de.derpvpclient.lostchapters.silkwood.block.SilkRopeBlock;
import de.derpvpclient.lostchapters.silkwood.block.SilkStrandsBlock;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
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
	public static final Block MOON_TURF = register("moon_turf", MoonTurfBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 9.0f).randomTicks().sound(BlockSoundSets.NYLIUM));
	/** Mondholz: dunkelblauer Stamm, tiefblaue Bretter. */
	public static final VolcanoBlocks.WoodSet MOONWOOD = new VolcanoBlocks.WoodSet("moonwood", MapColor.COLOR_BLUE, MapColor.TERRACOTTA_BLUE, CREATIVE);
	public static final Block MOONWOOD_SHELF = register("moonwood_shelf", ShelfBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLUE).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).strength(2.0f, 3.0f));
	public static final Block MOON_LEAVES = register("moon_leaves", p -> new UntintedParticleLeavesBlock(0.01f, ParticleTypes.WHITE_ASH, java.util.Optional.empty(), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_NYLIUM).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS).noOcclusion()
			.isValidSpawn((s, l, pos, e) -> false).isSuffocating((s, l, pos) -> false).pushReaction(PushReaction.POPPED).isRedstoneConductor((s, l, pos) -> false));

	public static final Block MOON_SAPLING = register("moon_sapling", p -> new SaplingBlock(SilkTrees.GROWER, p) {
		@Override
		protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
			return state.is(SilkTags.SILK_GROUND) || super.mayPlaceOn(state, level, pos);
		}
	}, plant(MapColor.COLOR_LIGHT_GREEN).randomTicks());
	public static final Block POTTED_MOON_SAPLING = pot("potted_moon_sapling", MOON_SAPLING);
	public static final Block MOON_GRASS = register("moon_grass", p -> new MoonPlantBlock(p, 13.0, 11.0), plant(MapColor.COLOR_LIGHT_BLUE).replaceable().offsetType(BlockBehaviour.OffsetType.XZ));
	/** Mondblüte: leuchtet, wenn ein Mondfalter auf ihr landet. */
	public static final Block MOONBLOOM = register("moonbloom", MoonbloomBlock::new, plant(MapColor.SNOW).lightLevel(s -> s.getValue(MoonbloomBlock.LIT) ? 11 : 0));
	public static final Block POTTED_MOONBLOOM = pot("potted_moonbloom", MOONBLOOM);

	// --- Seide ---
	/** Seidenfäden unter dem Kronendach. */
	public static final Block SILK_STRANDS = register("silk_strands", SilkStrandsBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).noCollision().instabreak().ignitedByLava().sound(BlockSoundSets.MOSS_CARPET).pushReaction(PushReaction.POPPED));
	/** Leuchtender Kokon: hängt in den Bäumen, gibt Mondseide. */
	public static final Block COCOON = register("silk_cocoon", CocoonBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.4f).noOcclusion().lightLevel(s -> 12).sound(BlockSoundSets.WOOL).pushReaction(PushReaction.POPPED));
	/** Seidenseil: rollt sich nach unten ab, daran kann man klettern. */
	public static final Block SILK_ROPE = register("silk_rope", SilkRopeBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).noCollision().strength(0.2f).noOcclusion().sound(BlockSoundSets.WOOL).pushReaction(PushReaction.POPPED));
	public static final Block SILK_BLOCK = register("silk_block", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).instrument(NoteBlockInstrument.GUITAR).strength(0.8f).sound(BlockSoundSets.WOOL));

	// --- Kugelkäfer ---
	/** Käferkugel: festgerollter Endstein, manchmal mit einer Enderperle darin. */
	public static final Block BEETLE_BALL = register("beetle_ball", BeetleBallBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.8f, 4.0f).noOcclusion().sound(BlockSoundSets.GRAVEL));

	// --- Käfervolk: schillernde Panzerkacheln, gebaut aus Käferpanzern ---
	public static final Block CHITIN_TILES = register("chitin_tiles", Block::new, chitin());
	public static final Block CHITIN_TILE_STAIRS = register("chitin_tile_stairs", p -> new StairBlock(CHITIN_TILES.defaultBlockState(), p), chitin());
	public static final Block CHITIN_TILE_SLAB = register("chitin_tile_slab", SlabBlock::new, chitin());
	public static final Block CHITIN_TILE_WALL = register("chitin_tile_wall", WallBlock::new, chitin().forceSolidOn());
	public static final Block CHISELED_CHITIN_TILES = register("chiseled_chitin_tiles", Block::new, chitin());

	private static BlockBehaviour.Properties plant(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).noCollision().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED);
	}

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
