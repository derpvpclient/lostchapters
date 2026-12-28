package de.derpvpclient.lostchapters.caravan;

import de.derpvpclient.lostchapters.caravan.block.CanalTileBlock;
import de.derpvpclient.lostchapters.caravan.block.CaravanBellBlock;
import de.derpvpclient.lostchapters.caravan.block.CityWellBlock;
import de.derpvpclient.lostchapters.caravan.block.CityWellBlockEntity;
import de.derpvpclient.lostchapters.caravan.block.ClayJarBlock;
import de.derpvpclient.lostchapters.caravan.block.DateClusterBlock;
import de.derpvpclient.lostchapters.caravan.block.OstrichEggBlock;
import de.derpvpclient.lostchapters.caravan.block.PetroglyphBlock;
import de.derpvpclient.lostchapters.caravan.block.SluiceWheelBlock;
import de.derpvpclient.lostchapters.caravan.block.SunSailBlock;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Blöcke des Karawanen-Updates. */
public final class CaravanBlocks {
	private CaravanBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();

	// --- Dattelpalme ---
	public static final VolcanoBlocks.WoodSet DATE_PALM = new VolcanoBlocks.WoodSet("date_palm", MapColor.TERRACOTTA_YELLOW, MapColor.TERRACOTTA_BROWN, CREATIVE);
	public static final Block DATE_PALM_SHELF = register("date_palm_shelf", ShelfBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.SHELF).strength(2.0f, 3.0f));
	public static final Block DATE_PALM_LEAVES = register("date_palm_leaves", p -> new UntintedParticleLeavesBlock(0.0f, ParticleTypes.ASH, java.util.Optional.empty(), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS).noOcclusion()
			.isValidSpawn((s, l, pos, e) -> false).isSuffocating((s, l, pos) -> false).pushReaction(PushReaction.POPPED).isRedstoneConductor((s, l, pos) -> false));
	public static final Block DATE_PALM_SAPLING = register("date_palm_sapling", p -> new SaplingBlock(CaravanTrees.GROWER, p) {
		@Override
		protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
			return state.is(CaravanTags.DUNE_GROUND) || super.mayPlaceOn(state, level, pos);
		}
	}, plant(MapColor.PLANT).randomTicks());
	public static final Block POTTED_DATE_PALM_SAPLING = VolcanoBlocks.registerNoItem("potted_date_palm_sapling", p -> new FlowerPotBlock(DATE_PALM_SAPLING, p),
		BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.POPPED));
	/** Dattelrispe: hängt unter den Wedeln und wächst nach dem Pflücken nach. */
	public static final Block DATE_CLUSTER = VolcanoBlocks.registerNoItem("date_cluster", DateClusterBlock::new, plant(MapColor.COLOR_ORANGE).randomTicks());

	// --- Stadt ---
	public static final Block TURQUOISE_TILES = register("turquoise_tiles", Block::new, tiles());
	public static final Block TURQUOISE_TILE_STAIRS = register("turquoise_tile_stairs", p -> new StairBlock(TURQUOISE_TILES.defaultBlockState(), p), tiles());
	public static final Block TURQUOISE_TILE_SLAB = register("turquoise_tile_slab", SlabBlock::new, tiles());
	public static final Block TURQUOISE_TILE_WALL = register("turquoise_tile_wall", WallBlock::new, tiles().forceSolidOn());
	public static final Block ORNATE_TURQUOISE_TILES = register("ornate_turquoise_tiles", Block::new, tiles());
	/** Windgitter: lässt Licht durch. */
	public static final Block WIND_LATTICE = register("wind_lattice", Block::new, sandstone().noOcclusion().isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p, b) -> false));
	/** Verwehter Sand: liegt nur über der versunkenen Stadt. Nur er verschwindet, wenn das Wasser zurückkommt. */
	public static final Block CITY_SAND = register("city_sand", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.SNARE).strength(0.5f).sound(BlockSoundSets.SAND));
	public static final Block CLAY_JAR = register("clay_jar", ClayJarBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(0.2f).noOcclusion().sound(BlockSoundSets.DECORATED_POT).pushReaction(PushReaction.POPPED));
	public static final Block CANAL_TILE = register("canal_tile", CanalTileBlock::new, sandstone().noOcclusion());
	public static final Block SLUICE_WHEEL = register("sluice_wheel", SluiceWheelBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(-1.0f, 3600000.0f).noLootTable().noCollision().noOcclusion().sound(BlockSoundSets.COPPER));
	public static final Block CITY_WELL = register("city_well", CityWellBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(-1.0f, 3600000.0f).noLootTable().noOcclusion().lightLevel(s -> s.getValue(CityWellBlock.STAGE) * 4).sound(BlockSoundSets.STONE));
	public static final BlockEntityType<CityWellBlockEntity> CITY_WELL_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Ids.of("city_well"),
		FabricBlockEntityTypeBuilder.create(CityWellBlockEntity::new, CITY_WELL).build());
	/** Felszeichnung: zeigt in den Schluchten den Weg zur Stadt. */
	public static final Block PETROGLYPH = register("petroglyph", PetroglyphBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f));

	// --- Karawane ---
	public static final Block CARAVAN_BELL = register("caravan_bell", CaravanBellBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(2.5f).noOcclusion().sound(BlockSoundSets.ANVIL).pushReaction(PushReaction.POPPED));
	public static final Block SHAGGY_WOOL = register("shaggy_wool", Block::new, wool(MapColor.TERRACOTTA_BROWN).strength(0.8f));
	public static final Block SHAGGY_CARPET = register("shaggy_carpet", CarpetBlock::new, wool(MapColor.TERRACOTTA_BROWN).strength(0.1f));
	/** Sonnensegel: Stoffdach, verbindet sich mit seinen Nachbarn. */
	public static final Map<DyeColor, Block> SUN_SAILS = new EnumMap<>(DyeColor.class);
	static {
		for (DyeColor c : DyeColor.values()) SUN_SAILS.put(c, register(c.getSerializedName() + "_sun_sail", SunSailBlock::new, wool(MapColor.DYE_TO_DEFAULT_COLOR.pick(c)).strength(0.3f).noOcclusion()));
	}
	public static final Block OSTRICH_EGG = register("ostrich_egg", OstrichEggBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5f).randomTicks().noOcclusion().sound(BlockSoundSets.METAL).pushReaction(PushReaction.POPPED));

	private static BlockBehaviour.Properties plant(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).noCollision().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED);
	}

	private static BlockBehaviour.Properties tiles() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(BlockSoundSets.STONE);
	}

	private static BlockBehaviour.Properties sandstone() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.SAND).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f).sound(BlockSoundSets.STONE);
	}

	private static BlockBehaviour.Properties wool(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.GUITAR).ignitedByLava().sound(BlockSoundSets.WOOL);
	}

	static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return VolcanoBlocks.register(CREATIVE, name, factory, props);
	}

	static void init() {}
}
