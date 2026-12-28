package de.derpvpclient.lostchapters.beaver;

import de.derpvpclient.lostchapters.ModBlocks;
import de.derpvpclient.lostchapters.beaver.block.GnawedLogBlock;
import de.derpvpclient.lostchapters.beaver.block.MusselBedBlock;
import de.derpvpclient.lostchapters.beaver.block.PondWaterBlock;
import de.derpvpclient.lostchapters.beaver.block.RapidsBlock;
import de.derpvpclient.lostchapters.beaver.block.ReedsBlock;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Blöcke des Biberfluss-Updates. Der Biberdamm selbst steht seit dem Moor in ModBlocks. */
public final class BeaverBlocks {
	private BeaverBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();

	public static final Block GNAWED_OAK_LOG = gnawed("oak", MapColor.PODZOL);
	public static final Block GNAWED_BIRCH_LOG = gnawed("birch", MapColor.QUARTZ);
	public static final Block GNAWED_SPRUCE_LOG = gnawed("spruce", MapColor.PODZOL);
	public static final Block GNAWED_ALDER_LOG = gnawed("alder", MapColor.TERRACOTTA_ORANGE);
	/** Welcher Stamm zu welchem angenagten Stamm wird. */
	public static final Map<Block, Block> GNAWING = Map.of(Blocks.OAK_LOG, GNAWED_OAK_LOG, Blocks.BIRCH_LOG, GNAWED_BIRCH_LOG, Blocks.SPRUCE_LOG, GNAWED_SPRUCE_LOG, ModBlocks.ALDER_LOG, GNAWED_ALDER_LOG);

	public static final Block REEDS = register("reeds", ReedsBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollision().instabreak().sound(BlockSoundSets.WET_GRASS).ignitedByLava().pushReaction(PushReaction.POPPED));
	public static final Block MUSSEL_BED = VolcanoBlocks.registerNoItem("mussel_bed", MusselBedBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.3f).noOcclusion().randomTicks().sound(BlockSoundSets.BONE_BLOCK).pushReaction(PushReaction.POPPED));

	/** Stromschnelle: Wasser, das mitreißt. Kein Item. */
	public static final Block RAPIDS = VolcanoBlocks.registerNoItem("rapids", RapidsBlock::new, water());
	/** Stauwasser: die zusätzliche Wasserschicht hinter einem Biberdamm. Kein Item. */
	public static final Block POND_WATER = VolcanoBlocks.registerNoItem("pond_water", PondWaterBlock::new, water());

	private static BlockBehaviour.Properties water() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.WATER).replaceable().noCollision().strength(100.0f).noLootTable().pushReaction(PushReaction.POPPED).liquid().noSound();
	}

	private static Block gnawed(String wood, MapColor bark) {
		return register("gnawed_" + wood + "_log", GnawedLogBlock::new,
			BlockBehaviour.Properties.of().mapColor(bark).instrument(NoteBlockInstrument.BASS).strength(1.5f).noOcclusion().sound(BlockSoundSets.WOOD).ignitedByLava());
	}

	static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	static void init() {}
}
