package de.derpvpclient.lostchapters;

import de.derpvpclient.lostchapters.block.CottonGrassBlock;
import de.derpvpclient.lostchapters.block.CranberryBushBlock;
import de.derpvpclient.lostchapters.block.PeatBlock;
import de.derpvpclient.lostchapters.block.BogSoilBlock;
import de.derpvpclient.lostchapters.block.SphagnumMossBlock;
import de.derpvpclient.lostchapters.block.SundewBlock;
import de.derpvpclient.lostchapters.block.WetSphagnumMossBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Alle Blöcke des Mods. Ein neuer Block = eine Zeile hier, dazu Textur, Name und (über die Datengenerierung)
 * Modell, Beute und Rezept. Blöcke, die im Kreativ-Menü erscheinen, landen automatisch in {@link #CREATIVE}.
 */
public final class ModBlocks {
	private ModBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Block> CREATIVE = new ArrayList<>();
	private static final UnaryOperator<Item.Properties> FUEL_WOOD = i -> i.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
	private static final UnaryOperator<Item.Properties> COMPOST_LOW = i -> i.compostable(ContextIntProviders.COMPOSTABLE_LOW);

	// --- Erle (neue Holzart) ---
	public static final BlockSetType ALDER_SET = BlockSetTypeBuilder.copyOf(BlockSetType.DEFAULT_WOOD).build();
	public static final WoodType ALDER_WOOD_TYPE = WoodTypeBuilder.copyOf(WoodType.OAK).build(Ids.of("alder"), ALDER_SET);

	public static final Block ALDER_LOG = register("alder_log", RotatedPillarBlock::new, wood(MapColor.TERRACOTTA_ORANGE).strength(2.0f), FUEL_WOOD);
	public static final Block ALDER_WOOD = register("alder_wood", RotatedPillarBlock::new, wood(MapColor.COLOR_GRAY).strength(2.0f), FUEL_WOOD);
	public static final Block STRIPPED_ALDER_LOG = register("stripped_alder_log", RotatedPillarBlock::new, wood(MapColor.TERRACOTTA_ORANGE).strength(2.0f), FUEL_WOOD);
	public static final Block STRIPPED_ALDER_WOOD = register("stripped_alder_wood", RotatedPillarBlock::new, wood(MapColor.TERRACOTTA_ORANGE).strength(2.0f), FUEL_WOOD);
	public static final Block ALDER_PLANKS = register("alder_planks", Block::new, wood(MapColor.TERRACOTTA_ORANGE).strength(2.0f, 3.0f), FUEL_WOOD);
	public static final Block ALDER_STAIRS = register("alder_stairs", p -> new StairBlock(ALDER_PLANKS.defaultBlockState(), p), BlockBehaviour.Properties.ofFullCopy(ALDER_PLANKS), FUEL_WOOD);
	public static final Block ALDER_SLAB = register("alder_slab", SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(ALDER_PLANKS), i -> i.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
	public static final Block ALDER_FENCE = register("alder_fence", FenceBlock::new, wood(MapColor.TERRACOTTA_ORANGE).strength(2.0f, 3.0f), FUEL_WOOD);
	public static final Block ALDER_FENCE_GATE = register("alder_fence_gate", p -> new FenceGateBlock(ALDER_WOOD_TYPE, p), wood(MapColor.TERRACOTTA_ORANGE).forceSolidOn().strength(2.0f, 3.0f), FUEL_WOOD);
	public static final Block ALDER_DOOR = registerNoItem("alder_door", p -> new DoorBlock(ALDER_SET, p), wood(MapColor.TERRACOTTA_ORANGE).strength(3.0f).noOcclusion().pushReaction(PushReaction.POPPED));
	public static final Block ALDER_TRAPDOOR = register("alder_trapdoor", p -> new TrapDoorBlock(ALDER_SET, p), wood(MapColor.TERRACOTTA_ORANGE).strength(3.0f).noOcclusion().isValidSpawn((s, l, pos, e) -> false), FUEL_WOOD);
	public static final Block ALDER_PRESSURE_PLATE = register("alder_pressure_plate", p -> new PressurePlateBlock(ALDER_SET, p), wood(MapColor.TERRACOTTA_ORANGE).forceSolidOn().noCollision().strength(0.5f).pushReaction(PushReaction.POPPED), FUEL_WOOD);
	public static final Block ALDER_BUTTON = register("alder_button", p -> new ButtonBlock(ALDER_SET, 30, p), BlockBehaviour.Properties.of().noCollision().strength(0.5f).pushReaction(PushReaction.POPPED), i -> i.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL));
	public static final Block ALDER_SIGN = registerNoItem("alder_sign", p -> new StandingSignBlock(ALDER_WOOD_TYPE, p), signProps());
	public static final Block ALDER_WALL_SIGN = registerNoItem("alder_wall_sign", p -> new WallSignBlock(ALDER_WOOD_TYPE, p), signProps().overrideLootTable(ALDER_SIGN.getLootTable()).overrideDescription(ALDER_SIGN.getDescriptionId()));
	public static final Block ALDER_HANGING_SIGN = registerNoItem("alder_hanging_sign", p -> new CeilingHangingSignBlock(ALDER_WOOD_TYPE, p), signProps());
	public static final Block ALDER_WALL_HANGING_SIGN = registerNoItem("alder_wall_hanging_sign", p -> new WallHangingSignBlock(ALDER_WOOD_TYPE, p), signProps().overrideLootTable(ALDER_HANGING_SIGN.getLootTable()).overrideDescription(ALDER_HANGING_SIGN.getDescriptionId()));
	public static final Block ALDER_LEAVES = register("alder_leaves", p -> new TintedParticleLeavesBlock(0.01f, p), leaves(), COMPOST_LOW);
	public static final Block ALDER_SAPLING = register("alder_sapling", p -> new SaplingBlock(ModTrees.ALDER_GROWER, p), plant(MapColor.PLANT).randomTicks(), i -> i.compostable(ContextIntProviders.COMPOSTABLE_LOW).cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS));
	public static final Block POTTED_ALDER_SAPLING = registerNoItem("potted_alder_sapling", p -> new FlowerPotBlock(ALDER_SAPLING, p), BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.POPPED));

	// --- Torf ---
	public static final Block PEAT = register("peat", PeatBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(0.6f).sound(BlockSoundSets.MUD).randomTicks());
	public static final Block DRIED_PEAT = register("dried_peat", Block::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.6f).sound(BlockSoundSets.ROOTED_DIRT), i -> i.cookingFuel(ModFuels.DRIED_PEAT));
	public static final Block PEAT_BRICKS = register("peat_bricks", Block::new, bricks());
	public static final Block PEAT_BRICK_STAIRS = register("peat_brick_stairs", p -> new StairBlock(PEAT_BRICKS.defaultBlockState(), p), bricks());
	public static final Block PEAT_BRICK_SLAB = register("peat_brick_slab", SlabBlock::new, bricks());
	public static final Block PEAT_BRICK_WALL = register("peat_brick_wall", WallBlock::new, bricks().forceSolidOn());
	public static final Block CRACKED_PEAT_BRICKS = register("cracked_peat_bricks", Block::new, bricks());
	public static final Block CHISELED_PEAT_BRICKS = register("chiseled_peat_bricks", Block::new, bricks());
	public static final Block MOSSY_PEAT_BRICKS = register("mossy_peat_bricks", Block::new, bricks());
	public static final Block MOSSY_PEAT_BRICK_STAIRS = register("mossy_peat_brick_stairs", p -> new StairBlock(MOSSY_PEAT_BRICKS.defaultBlockState(), p), bricks());
	public static final Block MOSSY_PEAT_BRICK_SLAB = register("mossy_peat_brick_slab", SlabBlock::new, bricks());
	public static final Block MOSSY_PEAT_BRICK_WALL = register("mossy_peat_brick_wall", WallBlock::new, bricks().forceSolidOn());
	public static final Block SUSPICIOUS_PEAT = register("suspicious_peat", p -> new BrushableBlock(PEAT, SoundEvents.BRUSH_GRAVEL, SoundEvents.BRUSH_GRAVEL_COMPLETED, p),
		BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(0.25f).sound(BlockSoundSets.SUSPICIOUS_GRAVEL).pushReaction(PushReaction.POPPED));

	// --- Moor ---
	public static final Block BOG_SOIL = register("bog_soil", BogSoilBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.5f).sound(BlockSoundSets.MUD).dynamicShape().noOcclusion());
	public static final Block SPHAGNUM_MOSS = register("sphagnum_moss", SphagnumMossBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(0.3f).sound(BlockSoundSets.MOSS).randomTicks(), i -> i.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
	public static final Block WET_SPHAGNUM_MOSS = register("wet_sphagnum_moss", WetSphagnumMossBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.3f).sound(BlockSoundSets.MOSS).randomTicks(), i -> i.compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
	public static final Block COTTON_GRASS = register("cotton_grass", CottonGrassBlock::new, plant(MapColor.SNOW).replaceable().offsetType(BlockBehaviour.OffsetType.XZ), COMPOST_LOW);
	public static final Block SUNDEW = register("sundew", SundewBlock::new, plant(MapColor.COLOR_RED).offsetType(BlockBehaviour.OffsetType.XZ).lightLevel(s -> 2), COMPOST_LOW);
	public static final Block CRANBERRY_BUSH = registerNoItem("cranberry_bush", CranberryBushBlock::new, plant(MapColor.PLANT).randomTicks().sound(BlockSoundSets.SWEET_BERRY_BUSH));
	public static final Block BOG_IRON_ORE = register("bog_iron_ore", p -> new DropExperienceBlock(UniformInt.of(0, 1), p), BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BROWN).strength(0.9f).sound(BlockSoundSets.MUD));
	public static final Block AMBER_BLOCK = register("amber_block", TransparentBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.5f).sound(BlockSoundSets.AMETHYST_BLOCK).noOcclusion().lightLevel(s -> 6));
	public static final Block AMBER_LANTERN = register("amber_lantern", LanternBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).forceSolidOn().strength(3.5f).sound(BlockSoundSets.LANTERN).lightLevel(s -> 15).noOcclusion().pushReaction(PushReaction.POPPED));
	public static final Block BEAVER_DAM = register("beaver_dam", de.derpvpclient.lostchapters.beaver.block.DamBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5f).sound(BlockSoundSets.WOOD).ignitedByLava(), FUEL_WOOD);
	public static final Block BOG_ALTAR = register("bog_altar", de.derpvpclient.lostchapters.block.BogAltarBlock::new,
		bricks().strength(25.0f, 1200.0f).lightLevel(s -> 7), p -> p.rarity(net.minecraft.world.item.Rarity.RARE));

	// --- Eigenschaften ---
	private static BlockBehaviour.Properties wood(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.WOOD).ignitedByLava();
	}

	private static BlockBehaviour.Properties signProps() {
		return wood(MapColor.TERRACOTTA_ORANGE).forceSolidOn().noCollision().strength(1.0f);
	}

	private static BlockBehaviour.Properties bricks() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).requiresCorrectToolForDrops().strength(1.5f, 3.0f).sound(BlockSoundSets.MUD_BRICKS);
	}

	private static BlockBehaviour.Properties plant(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).noCollision().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED);
	}

	private static BlockBehaviour.Properties leaves() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS).noOcclusion()
			.isValidSpawn((s, l, pos, e) -> false).isSuffocating((s, l, pos) -> false)
			.ignitedByLava().pushReaction(PushReaction.POPPED).isRedstoneConductor((s, l, pos) -> false);
	}

	// --- Registrierung ---
	static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return register(name, factory, props, UnaryOperator.identity());
	}

	static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props, UnaryOperator<Item.Properties> item) {
		Block block = registerNoItem(name, factory, props);
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Ids.of(name));
		Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, item.apply(new Item.Properties()).setId(itemKey).useBlockDescriptionPrefix()));
		CREATIVE.add(block);
		return block;
	}

	static Block registerNoItem(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Ids.of(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
	}

	static void init() {}
}
