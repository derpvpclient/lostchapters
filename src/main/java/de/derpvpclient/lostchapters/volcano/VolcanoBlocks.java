package de.derpvpclient.lostchapters.volcano;

import de.derpvpclient.lostchapters.Ids;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Blöcke der Vulkaninseln. Ein neuer Block = eine Zeile hier, dazu Textur (tools/volcano-textures.js),
 * Name (VolcanoLang) und Modell, Beute, Rezept (Volcano*Gen).
 */
public final class VolcanoBlocks {
	private VolcanoBlocks() {}

	/** Reihenfolge fürs Kreativ-Menü. */
	public static final List<Item> CREATIVE = new ArrayList<>();
	private static final UnaryOperator<Item.Properties> COMPOST_LOW = i -> i.compostable(ContextIntProviders.COMPOSTABLE_LOW);

	/** Glutbaum: ein Holz, das Feuer und Lava aushält. Darum brennt es nicht und taugt nicht als Brennstoff. */
	public static final class WoodSet {
		public final String name;
		public final BlockSetType setType;
		public final WoodType woodType;
		public final Block log, wood, strippedLog, strippedWood, planks, stairs, slab, fence, fenceGate, door, trapdoor, pressurePlate, button,
			sign, wallSign, hangingSign, wallHangingSign;

		/** @param creative Liste des Kreativ-Reiters, in den der Satz gehört (auch andere Gebiete nutzen diese Klasse). */
		public WoodSet(String name, MapColor inner, MapColor bark, List<Item> creative) {
			this.name = name;
			this.setType = BlockSetTypeBuilder.copyOf(BlockSetType.DEFAULT_WOOD).build();
			this.woodType = WoodTypeBuilder.copyOf(WoodType.OAK).build(Ids.of(name), setType);
			log = register(creative, name + "_log", RotatedPillarBlock::new, wood(bark).strength(2.0f));
			wood = register(creative, name + "_wood", RotatedPillarBlock::new, wood(bark).strength(2.0f));
			strippedLog = register(creative, "stripped_" + name + "_log", RotatedPillarBlock::new, wood(inner).strength(2.0f));
			strippedWood = register(creative, "stripped_" + name + "_wood", RotatedPillarBlock::new, wood(inner).strength(2.0f));
			planks = register(creative, name + "_planks", Block::new, wood(inner).strength(2.0f, 3.0f));
			Block p = planks;
			stairs = register(creative, name + "_stairs", props -> new StairBlock(p.defaultBlockState(), props), BlockBehaviour.Properties.ofFullCopy(planks));
			slab = register(creative, name + "_slab", SlabBlock::new, BlockBehaviour.Properties.ofFullCopy(planks));
			fence = register(creative, name + "_fence", FenceBlock::new, wood(inner).strength(2.0f, 3.0f));
			fenceGate = register(creative, name + "_fence_gate", props -> new FenceGateBlock(woodType, props), wood(inner).forceSolidOn().strength(2.0f, 3.0f));
			door = registerNoItem(name + "_door", props -> new DoorBlock(setType, props), wood(inner).strength(3.0f).noOcclusion().pushReaction(PushReaction.POPPED));
			trapdoor = register(creative, name + "_trapdoor", props -> new TrapDoorBlock(setType, props), wood(inner).strength(3.0f).noOcclusion().isValidSpawn((s, l, pos, e) -> false));
			pressurePlate = register(creative, name + "_pressure_plate", props -> new PressurePlateBlock(setType, props), wood(inner).forceSolidOn().noCollision().strength(0.5f).pushReaction(PushReaction.POPPED));
			button = register(creative, name + "_button", props -> new ButtonBlock(setType, 30, props), BlockBehaviour.Properties.of().noCollision().strength(0.5f).pushReaction(PushReaction.POPPED));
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

	/** Pflanzen der Inseln wachsen auch auf Asche und schwarzem Sand. */
	public static class VolcanoPlantBlock extends VegetationBlock {
		private final VoxelShape shape;

		public VolcanoPlantBlock(Properties properties, double width, double height) {
			super(properties);
			this.shape = Block.column(width, 0.0, height);
		}

		@Override
		protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
			return state.is(VolcanoTags.VOLCANO_PLANTABLE) || super.mayPlaceOn(state, level, pos);
		}

		@Override
		protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
			return shape.move(state.getOffset(pos));
		}
	}

	// --- Glutbaum ---
	public static final WoodSet EMBER = new WoodSet("ember", MapColor.COLOR_ORANGE, MapColor.TERRACOTTA_RED, CREATIVE);
	public static final Block EMBER_LEAVES = register("ember_leaves", p -> new TintedParticleLeavesBlock(0.01f, p), leaves(), COMPOST_LOW);
	public static final Block EMBER_SAPLING = register("ember_sapling", p -> new SaplingBlock(VolcanoTrees.EMBER_GROWER, p) {
		@Override
		protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
			return state.is(VolcanoTags.VOLCANO_PLANTABLE) || super.mayPlaceOn(state, level, pos);
		}
	}, plant(MapColor.COLOR_RED).randomTicks(), COMPOST_LOW);
	public static final Block POTTED_EMBER_SAPLING = registerNoItem("potted_ember_sapling", p -> new FlowerPotBlock(EMBER_SAPLING, p),
		BlockBehaviour.Properties.of().instabreak().noOcclusion().pushReaction(PushReaction.POPPED));

	// --- Böden ---
	/** Vulkanasche: weich, rieselt wie Sand. */
	public static final Block VOLCANIC_ASH = register("volcanic_ash", p -> new ColoredFallingBlock(new ColorRGBA(0xff7a7672), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).instrument(NoteBlockInstrument.SNARE).strength(0.5f).sound(BlockSoundSets.SAND));
	/** Schwarzer Sand: die Strände der Inseln. */
	public static final Block BLACK_SAND = register("black_sand", p -> new ColoredFallingBlock(new ColorRGBA(0xff2a2a2e), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.SNARE).strength(0.5f).sound(BlockSoundSets.SAND));
	/** Bims: leichter, poröser Stein aus erstarrtem Schaum. */
	public static final Block PUMICE = register("pumice", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(0.8f, 2.0f).sound(BlockSoundSets.TUFF));

	// --- Basaltziegel ---
	public static final Block BASALT_BRICKS = register("basalt_bricks", Block::new, basalt());
	public static final Block BASALT_BRICK_STAIRS = register("basalt_brick_stairs", p -> new StairBlock(BASALT_BRICKS.defaultBlockState(), p), basalt());
	public static final Block BASALT_BRICK_SLAB = register("basalt_brick_slab", SlabBlock::new, basalt());
	public static final Block BASALT_BRICK_WALL = register("basalt_brick_wall", WallBlock::new, basalt().forceSolidOn());
	public static final Block CHISELED_BASALT_BRICKS = register("chiseled_basalt_bricks", Block::new, basalt());

	// --- Schwefel ---
	public static final Block SULFUR_ORE = register("sulfur_ore", p -> new DropExperienceBlock(UniformInt.of(0, 2), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(3.0f, 3.0f));
	public static final Block BASALT_SULFUR_ORE = register("basalt_sulfur_ore", p -> new DropExperienceBlock(UniformInt.of(0, 2), p),
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(2.5f, 4.2f).sound(BlockSoundSets.BASALT));
	public static final Block SULFUR_BLOCK = register("sulfur_block", Block::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).requiresCorrectToolForDrops().strength(1.0f).sound(BlockSoundSets.CALCITE));

	/** Obsidianglas: durchsichtig, aber so fest wie Obsidian. */
	public static final Block OBSIDIAN_GLASS = register("obsidian_glass", TransparentBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.HAT).requiresCorrectToolForDrops().strength(25.0f, 1200.0f)
			.sound(BlockSoundSets.GLASS).noOcclusion().isValidSpawn(net.minecraft.world.level.block.Blocks::never).isRedstoneConductor(net.minecraft.world.level.block.Blocks::never)
			.isSuffocating(net.minecraft.world.level.block.Blocks::never));

	// --- Pflanzen ---
	/** Feuerlilie: wächst in der Asche und glimmt schwach. */
	public static final Block FIRE_LILY = register("fire_lily", p -> new FlowerBlock(MobEffects.FIRE_RESISTANCE, 4.0f, p) {
		@Override
		protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
			return state.is(VolcanoTags.VOLCANO_PLANTABLE) || super.mayPlaceOn(state, level, pos);
		}
	}, plant(MapColor.COLOR_ORANGE).lightLevel(s -> 6).offsetType(BlockBehaviour.OffsetType.XZ), COMPOST_LOW);
	public static final Block POTTED_FIRE_LILY = registerNoItem("potted_fire_lily", p -> new FlowerPotBlock(FIRE_LILY, p),
		BlockBehaviour.Properties.of().instabreak().noOcclusion().lightLevel(s -> 6).pushReaction(PushReaction.POPPED));
	/** Dampffarn: hoher Farn aus dem Dampfdschungel. */
	public static final Block STEAM_FERN = register("steam_fern", p -> new VolcanoPlantBlock(p, 14.0, 15.0),
		plant(MapColor.PLANT).replaceable().offsetType(BlockBehaviour.OffsetType.XZ), COMPOST_LOW);

	// --- Glutfackel: aus Glutbaum-Harz, leuchtet heller als eine Fackel ---
	public static final Block EMBER_TORCH = registerNoItem("ember_torch", p -> new TorchBlock(ParticleTypes.FLAME, p),
		BlockBehaviour.Properties.of().noCollision().instabreak().lightLevel(s -> 15).sound(BlockSoundSets.WOOD).pushReaction(PushReaction.POPPED));
	public static final Block EMBER_WALL_TORCH = registerNoItem("ember_wall_torch", p -> new WallTorchBlock(ParticleTypes.FLAME, p),
		BlockBehaviour.Properties.ofFullCopy(EMBER_TORCH).overrideLootTable(EMBER_TORCH.getLootTable()).overrideDescription(EMBER_TORCH.getDescriptionId()));
	public static final Item EMBER_TORCH_ITEM = registerItem("ember_torch",
		p -> new StandingAndWallBlockItem(EMBER_TORCH, EMBER_WALL_TORCH, Direction.DOWN, p.useBlockDescriptionPrefix()), new Item.Properties());

	// --- Eigenschaften ---
	private static BlockBehaviour.Properties wood(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).instrument(NoteBlockInstrument.BASS).sound(BlockSoundSets.WOOD);
	}

	private static BlockBehaviour.Properties signProps(MapColor color) {
		return wood(color).forceSolidOn().noCollision().strength(1.0f);
	}

	private static BlockBehaviour.Properties basalt() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(1.5f, 6.0f).sound(BlockSoundSets.POLISHED_DEEPSLATE);
	}

	private static BlockBehaviour.Properties plant(MapColor color) {
		return BlockBehaviour.Properties.of().mapColor(color).noCollision().instabreak().sound(BlockSoundSets.GRASS).pushReaction(PushReaction.POPPED);
	}

	private static BlockBehaviour.Properties leaves() {
		return BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2f).randomTicks().sound(BlockSoundSets.GRASS).noOcclusion()
			.isValidSpawn((s, l, pos, e) -> false).isSuffocating((s, l, pos) -> false)
			.pushReaction(PushReaction.POPPED).isRedstoneConductor((s, l, pos) -> false);
	}

	// --- Registrierung ---
	static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		return register(name, factory, props, UnaryOperator.identity());
	}

	static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props, UnaryOperator<Item.Properties> item) {
		Block block = registerNoItem(name, factory, props);
		registerItem(name, p -> new BlockItem(block, p.useBlockDescriptionPrefix()), item.apply(new Item.Properties()));
		return block;
	}

	/** Block mit Item in der Liste eines anderen Reiters. */
	public static Block register(List<Item> creative, String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		Block block = registerNoItem(name, factory, props);
		registerItem(creative, name, p -> new BlockItem(block, p.useBlockDescriptionPrefix()), new Item.Properties());
		return block;
	}

	public static Block registerNoItem(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Ids.of(name));
		return Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
	}

	public static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return registerItem(CREATIVE, name, factory, props);
	}

	public static Item registerItem(List<Item> creative, String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
		creative.add(item);
		return item;
	}

	static void init() {}
}
