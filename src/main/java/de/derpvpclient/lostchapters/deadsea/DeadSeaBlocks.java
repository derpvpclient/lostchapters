package de.derpvpclient.lostchapters.deadsea;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.deadsea.block.AmmoniteShellBlock;
import de.derpvpclient.lostchapters.deadsea.block.PetrifiedHeartBlock;
import de.derpvpclient.lostchapters.deadsea.block.SaltCrystalBlock;
import de.derpvpclient.lostchapters.deadsea.block.SaltLampBlock;
import de.derpvpclient.lostchapters.deadsea.block.SaltTrailBlock;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Blöcke des Nether-Updates: Salz, Riff und Lauge. Texturen malt tools/deadsea-textures.py, Namen stehen in DeadSeaLang. */
public final class DeadSeaBlocks {
	private DeadSeaBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();

	// --- Salz ---
	/** Salzkruste: die rissige Oberfläche des Salzmeers. */
	public static final Block SALT_CRUST = register("salt_crust", Block::new, salt());
	public static final Block SALT_BLOCK = register("salt_block", Block::new, salt());
	public static final Block SALT_STAIRS = register("salt_stairs", p -> new StairBlock(SALT_BLOCK.defaultBlockState(), p), salt());
	public static final Block SALT_SLAB = register("salt_slab", SlabBlock::new, salt());
	public static final Block SALT_WALL = register("salt_wall", WallBlock::new, salt().forceSolidOn());
	public static final Block SALT_BRICKS = register("salt_bricks", Block::new, salt());
	public static final Block SALT_BRICK_STAIRS = register("salt_brick_stairs", p -> new StairBlock(SALT_BRICKS.defaultBlockState(), p), salt());
	public static final Block SALT_BRICK_SLAB = register("salt_brick_slab", SlabBlock::new, salt());
	public static final Block SALT_BRICK_WALL = register("salt_brick_wall", WallBlock::new, salt().forceSolidOn());
	public static final Block CHISELED_SALT_BRICKS = register("chiseled_salt_bricks", Block::new, salt());
	public static final Block SALT_CRYSTAL_BLOCK = register("salt_crystal_block", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).instrument(NoteBlockInstrument.CHIME).requiresCorrectToolForDrops().strength(1.0f, 1.5f)
			.sound(BlockSoundSets.AMETHYST_BLOCK).lightLevel(s -> 4));
	public static final Block SALT_CRYSTAL = register("salt_crystal", SaltCrystalBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).forceSolidOn().noOcclusion().strength(0.6f).sound(BlockSoundSets.AMETHYST_CLUSTER)
			.lightLevel(s -> 7).pushReaction(PushReaction.POPPED));
	/** Salzlampe: ein ausgehöhlter Kristall mit warmem rosa Licht. */
	public static final Block SALT_LAMP = register("salt_lamp", SaltLampBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).instrument(NoteBlockInstrument.CHIME).strength(0.8f).sound(BlockSoundSets.AMETHYST_BLOCK)
			.noOcclusion().lightLevel(s -> 14));

	// --- Riff ---
	public static final Block REEF_ROCK = register("reef_rock", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f, 2.0f)
			.sound(BlockSoundSets.CALCITE));
	/** Riffholz: versteinerte Koralle, brennt darum nicht. */
	public static final VolcanoBlocks.WoodSet REEFWOOD = new VolcanoBlocks.WoodSet("reefwood", MapColor.COLOR_MAGENTA, MapColor.COLOR_PURPLE, CREATIVE);
	public static final Block REEFWOOD_SHELF = register("reefwood_shelf", ShelfBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).strength(2.0f, 3.0f));
	public static final Block REEF_POLYPS = register("reef_polyps", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.6f).sound(BlockSoundSets.WART_BLOCK));
	public static final Block REEF_SPROUT = register("reef_sprout", p -> new SaplingBlock(DeadSeaTrees.GROWER, p) {
		@Override
		protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
			return state.is(DeadSeaTags.SEABED) || super.mayPlaceOn(state, level, pos);
		}
	}, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).noCollision().instabreak().randomTicks().sound(BlockSoundSets.FUNGUS).pushReaction(PushReaction.POPPED));
	public static final Block POTTED_REEF_SPROUT = VolcanoBlocks.registerNoItem("potted_reef_sprout", p -> new FlowerPotBlock(REEF_SPROUT, p),
		BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.POPPED));

	// --- Besonderes ---
	/** Haus eines Ammoniten, seltene Beute und Schmuck. */
	public static final Block AMMONITE_SHELL = register("ammonite_shell", AmmoniteShellBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.0f, 3.0f).sound(BlockSoundSets.BONE_BLOCK).noOcclusion());
	/** Versteinertes Herz im großen Gerippe: ein Salzherz darin ruft den Leviathan. */
	public static final Block PETRIFIED_HEART = register("petrified_heart", PetrifiedHeartBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SAND).requiresCorrectToolForDrops().strength(50.0f, 1200.0f).sound(BlockSoundSets.BONE_BLOCK)
			.lightLevel(s -> s.getValue(PetrifiedHeartBlock.BEATING) ? 12 : 3));
	/** Salzspur: Untote kommen nicht darüber. Das Item dazu ist das Salz selbst (DeadSeaItems.SALT). */
	public static final Block SALT_TRAIL = VolcanoBlocks.registerNoItem("salt_trail", SaltTrailBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).noCollision().instabreak().sound(BlockSoundSets.SAND).pushReaction(PushReaction.POPPED));

	// --- Lauge ---
	public static final BrineFluid BRINE_FLUID = Registry.register(BuiltInRegistries.FLUID, Ids.of("brine"), new BrineFluid());
	public static final Block BRINE = VolcanoBlocks.registerNoItem("brine", p -> new LiquidBlock(BRINE_FLUID, p),
		BlockBehaviour.Properties.of().mapColor(MapColor.WARPED_WART_BLOCK).replaceable().noCollision().strength(100.0f).pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound());

	private static BlockBehaviour.Properties salt() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.SNARE).requiresCorrectToolForDrops().strength(0.8f, 2.0f)
			.sound(BlockSoundSets.CALCITE);
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	static void init() {}
}
