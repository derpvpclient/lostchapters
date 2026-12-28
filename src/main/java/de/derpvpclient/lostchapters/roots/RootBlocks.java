package de.derpvpclient.lostchapters.roots;

import de.derpvpclient.lostchapters.roots.block.BeetleJarBlock;
import de.derpvpclient.lostchapters.roots.block.GlowTuberBlock;
import de.derpvpclient.lostchapters.roots.block.MolehillBlock;
import de.derpvpclient.lostchapters.roots.block.RootStrandBlock;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Blöcke des Wurzelhöhlen-Updates. */
public final class RootBlocks {
	private RootBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();

	public static final VolcanoBlocks.WoodSet ROOT = new VolcanoBlocks.WoodSet("rootwood", MapColor.TERRACOTTA_ORANGE, MapColor.COLOR_BROWN, CREATIVE);
	public static final Block ROOTWOOD_SHELF = register("rootwood_shelf", ShelfBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).strength(2.0F, 3.0F));
	/** Wurzel, in deren Rissen es leuchtet. */
	public static final Block GLOWING_ROOT = register("glowing_root", RotatedPillarBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.WOOD).strength(2.0F).lightLevel(s -> 8));
	/** Dunkle, warme Erde voller Engerlinge. */
	public static final Block HUMUS = register("humus", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.5F).sound(BlockSoundSets.ROOTED_DIRT));
	public static final Block ROOT_STRAND = register("root_strand", RootStrandBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).noCollision().strength(0.2F).sound(BlockSoundSets.HANGING_ROOTS).ignitedByLava().pushReaction(PushReaction.POPPED));
	public static final Block GLOW_TUBER = register("glow_tuber", GlowTuberBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).noOcclusion().noCollision().strength(0.2F).randomTicks().sound(BlockSoundSets.SHROOMLIGHT).lightLevel(GlowTuberBlock::light).pushReaction(PushReaction.POPPED));
	public static final Block MOLEHILL = register("molehill", MolehillBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(0.4F).sound(BlockSoundSets.ROOTED_DIRT).pushReaction(PushReaction.POPPED));
	public static final Block BEETLE_JAR = register("ember_beetle_jar", BeetleJarBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).noOcclusion().strength(0.3F).sound(BlockSoundSets.GLASS).lightLevel(s -> 13).pushReaction(PushReaction.POPPED));

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	static void init() {}
}
