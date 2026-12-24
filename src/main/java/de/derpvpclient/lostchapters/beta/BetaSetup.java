package de.derpvpclient.lostchapters.beta;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.ModBlocks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.ColorRGBA;
import net.minecraft.util.random.Weighted;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Beta-Land: die Blöcke von damals mit alten Bildern und Klängen. Die alten Bilder liegen nicht im Mod, sondern kommen aus
 * dem Paket "Programmer Art", das jedes Minecraft mitbringt (client/beta/BetaTexturePack). Daten: tools/beta-worldgen.js.
 */
public final class BetaSetup {
	private BetaSetup() {}

	/** Heutiger Block → Block von damals. Damit stellt BetaConvertFeature das Gelände um. */
	public static final Map<Block, Block> OLD = new HashMap<>();

	static final ResourceKey<BlockSoundSet> GRASS_SOUND = sound("beta_grass"), STONE_SOUND = sound("beta_stone"), WOOD_SOUND = sound("beta_wood"),
		GRAVEL_SOUND = sound("beta_gravel"), SAND_SOUND = sound("beta_sand");

	private static final ResourceKey<Feature> OAK_TREE = ResourceKey.create(Registries.FEATURE, Ids.of("beta_oak"));
	private static final ResourceKey<Feature> FANCY_OAK_TREE = ResourceKey.create(Registries.FEATURE, Ids.of("beta_fancy_oak"));
	private static final TreeGrower OAK_GROWER = new TreeGrower(WeightedList.of(new Weighted<>(OAK_TREE, 9), new Weighted<>(FANCY_OAK_TREE, 1)),
		WeightedList.of(), WeightedList.of(), OAK_TREE);

	public static final Block DIRT = register("beta_dirt", Blocks.DIRT, Block::new, GRAVEL_SOUND);
	public static final Block SHORT_GRASS = register("beta_short_grass", Blocks.SHORT_GRASS, p -> new TallGrassBlock(p) {
		// Hohes Gras aus zwei Blöcken gab es noch nicht.
		@Override
		public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
			return false;
		}
	}, GRASS_SOUND);
	public static final Block ROSE = register("beta_rose", Blocks.POPPY, p -> new FlowerBlock(MobEffects.NIGHT_VISION, 5.0F, p), GRASS_SOUND);
	public static final Block DANDELION = register("beta_dandelion", Blocks.DANDELION, p -> new FlowerBlock(MobEffects.SATURATION, 0.35F, p), GRASS_SOUND);
	public static final Block GRASS_BLOCK = register("beta_grass_block", Blocks.GRASS_BLOCK, BetaGrassBlock::new, GRASS_SOUND);
	public static final Block STONE = register("beta_stone", Blocks.STONE, Block::new, STONE_SOUND);
	public static final Block COBBLESTONE = register("beta_cobblestone", Blocks.COBBLESTONE, Block::new, STONE_SOUND);
	public static final Block MOSSY_COBBLESTONE = register("beta_mossy_cobblestone", Blocks.MOSSY_COBBLESTONE, Block::new, STONE_SOUND);
	public static final Block SAND = register("beta_sand", Blocks.SAND, p -> new SandBlock(new ColorRGBA(14406560), p), SAND_SOUND);
	public static final Block GRAVEL = register("beta_gravel", Blocks.GRAVEL, p -> new ColoredFallingBlock(new ColorRGBA(-8356741), p), GRAVEL_SOUND);
	public static final Block CLAY = register("beta_clay", Blocks.CLAY, Block::new, GRAVEL_SOUND);
	public static final Block COAL_ORE = register("beta_coal_ore", Blocks.COAL_ORE, p -> new DropExperienceBlock(UniformInt.of(0, 2), p), STONE_SOUND);
	public static final Block IRON_ORE = register("beta_iron_ore", Blocks.IRON_ORE, p -> new DropExperienceBlock(ConstantInt.of(0), p), STONE_SOUND);
	public static final Block GOLD_ORE = register("beta_gold_ore", Blocks.GOLD_ORE, p -> new DropExperienceBlock(ConstantInt.of(0), p), STONE_SOUND);
	public static final Block REDSTONE_ORE = register("beta_redstone_ore", Blocks.REDSTONE_ORE, p -> new RedStoneOreBlock(UniformInt.of(1, 5), p), STONE_SOUND);
	public static final Block DIAMOND_ORE = register("beta_diamond_ore", Blocks.DIAMOND_ORE, p -> new DropExperienceBlock(UniformInt.of(3, 7), p), STONE_SOUND);
	public static final Block LAPIS_ORE = register("beta_lapis_ore", Blocks.LAPIS_ORE, p -> new DropExperienceBlock(UniformInt.of(2, 5), p), STONE_SOUND);
	public static final Block OAK_LOG = register("beta_oak_log", Blocks.OAK_LOG, RotatedPillarBlock::new, WOOD_SOUND);
	public static final Block OAK_PLANKS = register("beta_oak_planks", Blocks.OAK_PLANKS, Block::new, WOOD_SOUND);
	public static final Block OAK_LEAVES = register("beta_oak_leaves", Blocks.OAK_LEAVES, p -> new LeavesBlock(java.util.Optional.empty(), p), GRASS_SOUND);
	public static final Block OAK_SAPLING = register("beta_oak_sapling", Blocks.OAK_SAPLING, p -> new SaplingBlock(OAK_GROWER, p), GRASS_SOUND);
	public static final Block SUGAR_CANE = register("beta_sugar_cane", Blocks.SUGAR_CANE, SugarCaneBlock::new, GRASS_SOUND);
	public static final Block PUMPKIN = register("beta_pumpkin", Blocks.CARVED_PUMPKIN, CarvedPumpkinBlock::new, WOOD_SOUND);
	public static final Block BROWN_MUSHROOM = register("beta_brown_mushroom", Blocks.BROWN_MUSHROOM, p -> new MushroomBlock(TreeFeatures.HUGE_BROWN_MUSHROOM, p), GRASS_SOUND);
	public static final Block RED_MUSHROOM = register("beta_red_mushroom", Blocks.RED_MUSHROOM, p -> new MushroomBlock(TreeFeatures.HUGE_RED_MUSHROOM, p), GRASS_SOUND);

	private static ResourceKey<BlockSoundSet> sound(String name) {
		event("block." + name);
		return ResourceKey.create(Registries.BLOCK_SOUND_SET, Ids.of(name));
	}

	private static SoundEvent event(String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, Ids.of(name), SoundEvent.createVariableRangeEvent(Ids.of(name)));
	}

	private static Block register(String name, Block today, Function<BlockBehaviour.Properties, Block> factory, ResourceKey<BlockSoundSet> sound) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Ids.of(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(BlockBehaviour.Properties.ofFullCopy(today).sound(sound).setId(key)));
		ResourceKey<Item> item = ResourceKey.create(Registries.ITEM, Ids.of(name));
		Registry.register(BuiltInRegistries.ITEM, item, new BlockItem(block, new Item.Properties().setId(item).useBlockDescriptionPrefix()));
		ModBlocks.CREATIVE.add(block);
		OLD.put(today, block);
		return block;
	}

	public static void init() {
		event("music.beta_land");
		// Schmerzlaut des Spielers und Stille für alles, was damals kein Geräusch machte: siehe client/beta/BetaSounds.
		event("entity.player.beta_hurt");
		event("beta_silence");
		event("block.beta_door");
		// Tiefenschiefer und die übrigen Gesteine gab es nicht: alles Stein bis zum Grundgestein.
		for (Block b : List.of(Blocks.DEEPSLATE, Blocks.TUFF, Blocks.GRANITE, Blocks.DIORITE, Blocks.ANDESITE, Blocks.INFESTED_STONE, Blocks.INFESTED_DEEPSLATE,
			Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE, Blocks.RAW_IRON_BLOCK, Blocks.RAW_COPPER_BLOCK)) OLD.put(b, STONE);
		OLD.put(Blocks.DEEPSLATE_COAL_ORE, COAL_ORE);
		OLD.put(Blocks.DEEPSLATE_IRON_ORE, IRON_ORE);
		OLD.put(Blocks.DEEPSLATE_GOLD_ORE, GOLD_ORE);
		OLD.put(Blocks.DEEPSLATE_REDSTONE_ORE, REDSTONE_ORE);
		OLD.put(Blocks.DEEPSLATE_DIAMOND_ORE, DIAMOND_ORE);
		OLD.put(Blocks.DEEPSLATE_LAPIS_ORE, LAPIS_ORE);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("beta_convert"), BetaConvertFeature.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("beta_beach"), BetaBeachFeature.CODEC);
		Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Ids.of("beta_terrain"), BetaTerrain.CODEC);

		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		fire.add(OAK_LOG, 5, 5);
		fire.add(OAK_PLANKS, 5, 20);
		fire.add(OAK_LEAVES, 30, 60);
		for (Block b : List.of(SHORT_GRASS, ROSE, DANDELION)) fire.add(b, 60, 100);
	}
}
