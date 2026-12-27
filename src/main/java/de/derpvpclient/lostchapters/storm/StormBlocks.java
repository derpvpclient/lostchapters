package de.derpvpclient.lostchapters.storm;

import de.derpvpclient.lostchapters.storm.block.ShrineDrumBlock;
import de.derpvpclient.lostchapters.storm.block.SparkWoolBlock;
import de.derpvpclient.lostchapters.storm.block.StormLitBlock;
import de.derpvpclient.lostchapters.storm.block.ThunderDrumBlock;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks.WoodSet;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Blöcke des Gewitter-Updates. Ein neuer Block = eine Zeile hier, dazu Textur (tools/storm-textures.py),
 * Name (StormLang) und Modell, Beute, Rezept (Storm*Gen).
 */
public final class StormBlocks {
	private StormBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();

	// --- Blitzkiefer ---
	public static final WoodSet PINE = new WoodSet("lightning_pine", MapColor.TERRACOTTA_LIGHT_GRAY, MapColor.COLOR_BROWN, CREATIVE);
	/** Vom Blitz gespaltener Stamm: in den Rissen glimmt es noch. */
	public static final Block SPLIT_PINE_LOG = register("split_lightning_pine_log", RotatedPillarBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.WOOD).strength(2.0f).lightLevel(s -> 5));
	public static final Block PINE_LEAVES = register("lightning_pine_leaves", p -> new TintedParticleLeavesBlock(0.005f, p),
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS).noOcclusion()
			.isValidSpawn((s, l, pos, e) -> false).isSuffocating((s, l, pos) -> false).pushReaction(PushReaction.POPPED).isRedstoneConductor((s, l, pos) -> false));
	public static final Block PINE_SAPLING = register("lightning_pine_sapling", p -> new SaplingBlock(StormTrees.GROWER, p),
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).noCollision().instabreak().randomTicks().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED));
	public static final Block POTTED_PINE_SAPLING = VolcanoBlocks.registerNoItem("potted_lightning_pine_sapling", p -> new FlowerPotBlock(PINE_SAPLING, p),
		BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.POPPED));

	// --- Schiefer ---
	public static final Block SCHIST = register("schist", Block::new, schist());
	public static final Block SCHIST_BRICKS = register("schist_bricks", Block::new, schist());
	public static final Block SCHIST_BRICK_STAIRS = register("schist_brick_stairs", p -> new StairBlock(SCHIST_BRICKS.defaultBlockState(), p), schist());
	public static final Block SCHIST_BRICK_SLAB = register("schist_brick_slab", SlabBlock::new, schist());
	public static final Block SCHIST_BRICK_WALL = register("schist_brick_wall", WallBlock::new, schist().forceSolidOn());
	public static final Block CHISELED_SCHIST_BRICKS = register("chiseled_schist_bricks", Block::new, schist());

	// --- Blitz und Funken ---
	/** Blitzglas: entsteht, wo der Blitz in Sand schlägt. Die Adern leuchten, wenn es gewittert. */
	public static final Block LIGHTNING_GLASS = register("lightning_glass", p -> new StormLitBlock(p, StormLitBlock::onlyHere),
		BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.HAT).strength(0.6f).sound(BlockSoundSets.GLASS).randomTicks()
			.lightLevel(s -> s.getValue(StormLitBlock.LEVEL) == 0 ? 0 : 10));
	/** Sturmlampe: leuchtet heller, je näher ein Gewitter ist. */
	public static final Block STORM_LAMP = register("storm_lamp", p -> new StormLitBlock(p, StormWeather::nearness),
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.0f).sound(BlockSoundSets.COPPER).randomTicks()
			.lightLevel(s -> new int[] {4, 8, 12, 15}[s.getValue(StormLitBlock.LEVEL)]));
	public static final Block SPARK_WOOL = register("spark_wool", SparkWoolBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).instrument(NoteBlockInstrument.GUITAR).strength(0.8f).sound(BlockSoundSets.WOOL)
			.lightLevel(s -> s.getValue(SparkWoolBlock.POWERED) ? 7 : 0));

	// --- Trommeln ---
	/** Die große Donnertrommel in der Mitte des Tempels. */
	public static final Block THUNDER_DRUM = register("thunder_drum", ThunderDrumBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).strength(4.0f, 1200.0f).sound(BlockSoundSets.WOOD).noOcclusion()
			.lightLevel(s -> s.getValue(ThunderDrumBlock.CHARGED) ? 12 : 0));
	/** Die vier Schrein-Trommeln in der Reihenfolge des Pilgerpfads: blau, gelb, rot, grün. */
	public static final Block[] SHRINE_DRUMS = new Block[4];

	static {
		for (DrumColor color : DrumColor.values()) {
			SHRINE_DRUMS[color.ordinal()] = register("shrine_drum_" + color.id, p -> new ShrineDrumBlock(color, p),
				schist().lightLevel(s -> s.getValue(ShrineDrumBlock.LIT) ? 10 : 0));
		}
	}

	private static BlockBehaviour.Properties schist() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLUE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f)
			.sound(BlockSoundSets.DEEPSLATE);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	static void init() {}
}
