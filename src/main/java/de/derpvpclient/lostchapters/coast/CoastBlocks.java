package de.derpvpclient.lostchapters.coast;

import de.derpvpclient.lostchapters.Ids;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/**
 * Blöcke von Kapitel 2: Die Küste. Ein neuer Block = eine Zeile hier, dazu Textur (tools/coast-textures.js),
 * Name (CoastLang) und Modell, Beute, Rezept (CoastDataGen).
 */
public final class CoastBlocks {
	private CoastBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü (Blöcke und Items von Kapitel 2). */
	public static final List<Item> CREATIVE = new ArrayList<>();
	private static final UnaryOperator<Item.Properties> FUEL_WOOD = i -> i.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
	private static final UnaryOperator<Item.Properties> COMPOST_LOW = i -> i.compostable(ContextIntProviders.COMPOSTABLE_LOW);

	/** Ein komplettes Holz-Set. Neue Holzart = new WoodSet(...). */
	public static final class WoodSet {
		public final String name;
		public final BlockSetType setType;
		public final WoodType woodType;
		public final Block log, wood, strippedLog, strippedWood, planks, stairs, slab, fence, fenceGate, door, trapdoor, pressurePlate, button,
			sign, wallSign, hangingSign, wallHangingSign;

		WoodSet(String name, MapColor inner, MapColor bark) {
			this.name = name;
			this.setType = BlockSetTypeBuilder.copyOf(BlockSetType.DEFAULT_WOOD).build();
			this.woodType = WoodTypeBuilder.copyOf(WoodType.OAK).build(Ids.of(name), setType);
			log = register(name + "_log", RotatedPillarBlock::new, wood(bark).strength(2.0f), FUEL_WOOD);
			wood = register(name + "_wood", RotatedPillarBlock::new, wood(bark).strength(2.0f), FUEL_WOOD);
			strippedLog = register("stripped_" + name + "_log", RotatedPillarBlock::new, wood(inner).strength(2.0f), FUEL_WOOD);
			strippedWood = register("stripped_" + name + "_wood", RotatedPillarBlock::new, wood(inner).strength(2.0f), FUEL_WOOD);
			planks = register(name + "_planks", Block::new, wood(inner).strength(2.0f, 3.0f), FUEL_WOOD);
			Block p = planks;
			stairs = register(name + "_stairs", props -> new StairBlock(p.defaultBlockState(), props), BlockBehaviour.Properties.ofFullCopy(planks), FUEL_WOOD);
			slab = register(name + "_slab", SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(planks), i -> i.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_SLABS));
			fence = register(name + "_fence", FenceBlock::new, wood(inner).strength(2.0f, 3.0f), FUEL_WOOD);
			fenceGate = register(name + "_fence_gate", props -> new FenceGateBlock(woodType, props), wood(inner).forceSolidOn().strength(2.0f, 3.0f), FUEL_WOOD);
			door = registerNoItem(name + "_door", props -> new DoorBlock(setType, props), wood(inner).strength(3.0f).noOcclusion().pushReaction(PushReaction.POPPED));
			trapdoor = register(name + "_trapdoor", props -> new TrapDoorBlock(setType, props), wood(inner).strength(3.0f).noOcclusion().isValidSpawn((s, l, pos, e) -> false), FUEL_WOOD);
			pressurePlate = register(name + "_pressure_plate", props -> new PressurePlateBlock(setType, props), wood(inner).forceSolidOn().noCollision().strength(0.5f).pushReaction(PushReaction.POPPED), FUEL_WOOD);
			button = register(name + "_button", props -> new ButtonBlock(setType, 30, props), BlockBehaviour.Properties.of().noCollision().strength(0.5f).pushReaction(PushReaction.POPPED),
				i -> i.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL));
			sign = registerNoItem(name + "_sign", props -> new StandingSignBlock(woodType, props), signProps(inner));
			Block s = sign;
			wallSign = registerNoItem(name + "_wall_sign", props -> new WallSignBlock(woodType, props), signProps(inner).overrideLootTable(s.getLootTable()).overrideDescription(s.getDescriptionId()));
			hangingSign = registerNoItem(name + "_hanging_sign", props -> new CeilingHangingSignBlock(woodType, props), signProps(inner));
			Block h = hangingSign;
			wallHangingSign = registerNoItem(name + "_wall_hanging_sign", props -> new WallHangingSignBlock(woodType, props), signProps(inner).overrideLootTable(h.getLootTable()).overrideDescription(h.getDescriptionId()));
		}

		public Block[] logs() {
			return new Block[] {log, wood, strippedLog, strippedWood};
		}
	}

	// --- Treibholz: wächst nicht, das Meer spült es an ---
	public static final WoodSet DRIFTWOOD = new WoodSet("driftwood", MapColor.COLOR_LIGHT_GRAY, MapColor.STONE);

	// --- Tamariske: Baum der Salzwiese mit rosa Blütenwedeln ---
	public static final WoodSet TAMARISK = new WoodSet("tamarisk", MapColor.COLOR_PINK, MapColor.TERRACOTTA_BROWN);
	public static final Block TAMARISK_LEAVES = register("tamarisk_leaves", p -> new TintedParticleLeavesBlock(0.01f, p), leaves(), COMPOST_LOW);
	public static final Block TAMARISK_SAPLING = register("tamarisk_sapling", p -> new SaplingBlock(CoastTrees.TAMARISK_GROWER, p) {
		@Override
		protected boolean mayPlaceOn(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
			return state.is(CoastTags.COAST_PLANTABLE) || super.mayPlaceOn(state, level, pos);
		}
	}, plant(MapColor.COLOR_PINK).randomTicks(), i -> i.compostable(ContextIntProviders.COMPOSTABLE_LOW).cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS));
	public static final Block POTTED_TAMARISK_SAPLING = registerNoItem("potted_tamarisk_sapling", p -> new FlowerPotBlock(TAMARISK_SAPLING, p),
		BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.POPPED));

	// --- Kreide: die weißen Klippen ---
	public static final Block CHALK = register("chalk", Block::new, chalk());
	public static final Block CHALK_STAIRS = register("chalk_stairs", p -> new StairBlock(CHALK.defaultBlockState(), p), chalk());
	public static final Block CHALK_SLAB = register("chalk_slab", SlabBlock::new, chalk());
	public static final Block CHALK_WALL = register("chalk_wall", WallBlock::new, chalk().forceSolidOn());
	public static final Block CHALK_BRICKS = register("chalk_bricks", Block::new, chalk());
	public static final Block CHALK_BRICK_STAIRS = register("chalk_brick_stairs", p -> new StairBlock(CHALK_BRICKS.defaultBlockState(), p), chalk());
	public static final Block CHALK_BRICK_SLAB = register("chalk_brick_slab", SlabBlock::new, chalk());
	public static final Block CHALK_BRICK_WALL = register("chalk_brick_wall", WallBlock::new, chalk().forceSolidOn());
	public static final Block CHISELED_CHALK_BRICKS = register("chiseled_chalk_bricks", Block::new, chalk());
	/** Feuersteinknolle: steckt in der Kreide und gibt Feuerstein. */
	public static final Block FLINT_NODULE = register("flint_nodule", p -> new DropExperienceBlock(UniformInt.of(0, 1), p), chalk().strength(1.2f, 3.0f));

	// --- Watt und Strand ---
	/** Wattboden: grauer Schlick, man läuft etwas langsamer. */
	public static final Block TIDAL_MUD = register("tidal_mud", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(0.5f).speedFactor(0.85f).sound(BlockSoundSets.MUD));
	public static final Block SHELL_GRIT = register("shell_grit", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.6f).sound(BlockSoundSets.GRAVEL));
	public static final Block REED_THATCH = register("reed_thatch", Block::new, thatch());
	public static final Block REED_THATCH_STAIRS = register("reed_thatch_stairs", p -> new StairBlock(REED_THATCH.defaultBlockState(), p), thatch());
	public static final Block REED_THATCH_SLAB = register("reed_thatch_slab", SlabBlock::new, thatch());

	// --- Salz ---
	public static final Block SALT_ORE = register("salt_ore", p -> new DropExperienceBlock(UniformInt.of(0, 2), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 3.0f));
	public static final Block DEEPSLATE_SALT_ORE = register("deepslate_salt_ore", p -> new DropExperienceBlock(UniformInt.of(0, 2), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(4.5f, 3.0f).sound(BlockSoundSets.DEEPSLATE));
	public static final Block SALT_BLOCK = register("salt_block", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).requiresCorrectToolForDrops().strength(1.0f).sound(BlockSoundSets.CALCITE));

	// --- Pflanzen ---
	public static final Block SAMPHIRE = registerNoItem("samphire", p -> new CoastPlantBlock(p, 12.0, 10.0), plant(MapColor.PLANT).offsetType(BlockBehaviour.OffsetType.XZ));
	public static final Block SEA_LAVENDER = register("sea_lavender", p -> new CoastPlantBlock(p, 12.0, 12.0), plant(MapColor.COLOR_PURPLE).offsetType(BlockBehaviour.OffsetType.XZ), COMPOST_LOW);
	public static final Block BEACH_GRASS = register("beach_grass", p -> new CoastPlantBlock(p, 14.0, 13.0), plant(MapColor.SAND).replaceable().offsetType(BlockBehaviour.OffsetType.XZ), COMPOST_LOW);
	/** Queller: essbar, darum ist das Item zugleich Essen (wie Süßbeeren). */
	public static final Item SAMPHIRE_ITEM = registerItem("samphire", p -> new BlockItem(SAMPHIRE, p.useBlockDescriptionPrefix()),
		new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).build()).compostable(ContextIntProviders.COMPOSTABLE_LOW));

	// --- Eigenschaften ---
	private static BlockBehaviour.Properties wood(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.WOOD).ignitedByLava();
	}

	private static BlockBehaviour.Properties signProps(MapColor color) {
		return wood(color).forceSolidOn().noCollision().strength(1.0f);
	}

	private static BlockBehaviour.Properties chalk() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f, 2.0f).sound(BlockSoundSets.CALCITE);
	}

	private static BlockBehaviour.Properties thatch() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.5f).sound(BlockSoundSets.GRASS).ignitedByLava();
	}

	private static BlockBehaviour.Properties plant(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).noCollision().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED);
	}

	private static BlockBehaviour.Properties leaves() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS).noOcclusion()
			.isValidSpawn((s, l, pos, e) -> false).isSuffocating((s, l, pos) -> false)
			.ignitedByLava().pushReaction(PushReaction.POPPED).isRedstoneConductor((s, l, pos) -> false);
	}

	// --- Registrierung ---
	/** Geisterlaterne: Beute vom Laternenmann. Leuchtet kalt und blass, wie eine Laterne. */
	public static final Block GHOST_LANTERN = register("ghost_lantern", net.minecraft.world.level.block.LanternBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.METAL).forceSolidOn().strength(3.5f).sound(BlockSoundSets.LANTERN)
			.lightLevel(s -> 12).noOcclusion().pushReaction(PushReaction.POPPED));

	// --- Sachen aus Treibholz ---
	/** Reuse: fängt im Wasser Fisch und Krebse. */
	public static final Block FISH_TRAP = register("fish_trap", FishTrapBlock::new,
		wood(MapColor.COLOR_LIGHT_GRAY).strength(1.0f).noOcclusion().randomTicks(), FUEL_WOOD);
	/** Pökelfass: Salzlake für Salzhering. */
	public static final Block BRINE_BARREL = register("brine_barrel", BrineBarrelBlock::new, wood(MapColor.COLOR_LIGHT_GRAY).strength(2.5f), FUEL_WOOD);
	/** Strandkorb: zum Hineinsetzen. */
	public static final Block BEACH_CHAIR = register("beach_chair", BeachChairBlock::new, wood(MapColor.SAND).strength(1.5f).noOcclusion(), FUEL_WOOD);

	static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return register(name, factory, props, UnaryOperator.identity());
	}

	static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props, UnaryOperator<Item.Properties> item) {
		Block block = registerNoItem(name, factory, props);
		registerItem(name, p -> new BlockItem(block, p.useBlockDescriptionPrefix()), item.apply(new Item.Properties()));
		return block;
	}

	static Block registerNoItem(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Ids.of(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
	}

	static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
		CREATIVE.add(item);
		return item;
	}

	static void init() {}
}
