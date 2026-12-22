package de.derpvpclient.lostchapters.prehistoric;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.ModBlocks;
import de.derpvpclient.lostchapters.ModItems;
import de.derpvpclient.lostchapters.entity.Dragonfly;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.TintedParticleLeavesBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;

/** Urzeittal: Blöcke, Urzeittiere, ihre Eier und ihr Fleisch. Biom und Welt als Daten (tools/prehistoric-worldgen.js). */
public final class PrehistoricSetup {
	private PrehistoricSetup() {}

	public static final TagKey<Item> PLANT_EATER_FOOD = TagKey.create(Registries.ITEM, Ids.of("plant_eater_food"));
	public static final TagKey<Item> RAPTOR_FOOD = TagKey.create(Registries.ITEM, Ids.of("raptor_food"));
	public static final TagKey<EntityType<?>> MEGANEURA_PREY = TagKey.create(Registries.ENTITY_TYPE, Ids.of("meganeura_prey"));

	private static final Map<String, SoundEvent> SOUNDS = new HashMap<>();

	public static final Block TAR = register("tar", TarBlock::new,
		BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.6F).sound(BlockSoundSets.MUD).speedFactor(0.4F).jumpFactor(0.5F).noOcclusion());
	public static final Block FERN_FROND = register("fern_frond", p -> new TintedParticleLeavesBlock(0.01F, p),
		BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES).mapColor(MapColor.PLANT));
	public static final Block AMBER_ORE = register("amber_ore", p -> new DropExperienceBlock(UniformInt.of(1, 3), p),
		BlockBehaviour.Properties.ofFullCopy(Blocks.TERRACOTTA).requiresCorrectToolForDrops());

	// Stämme der Urzeitbäume. Wie bei der Azalee gibt es kein eigenes Brett: Sie werden zu Dschungelholz.
	public static final Block FERN_TRUNK = register("fern_trunk", RotatedPillarBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LOG).mapColor(MapColor.COLOR_BROWN));
	public static final Block SCALE_LOG = register("scale_log", RotatedPillarBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LOG).mapColor(MapColor.TERRACOTTA_LIGHT_GRAY));
	public static final Block SCALE_LEAVES = register("scale_leaves", p -> new TintedParticleLeavesBlock(0.01F, p),
		BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_LEAVES).mapColor(MapColor.PLANT));
	public static final Block FERN_SPROUT = register("fern_sprout", p -> new SaplingBlock(grower("giant_fern"), p), BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_SAPLING));
	public static final Block SCALE_SAPLING = register("scale_sapling", p -> new SaplingBlock(grower("scale_tree"), p), BlockBehaviour.Properties.ofFullCopy(Blocks.JUNGLE_SAPLING));
	public static final Block HORSETAIL = register("horsetail", DoublePlantBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.LARGE_FERN));

	public static final EntityType<Meganeura> MEGANEURA = registerEntity("meganeura",
		EntityType.Builder.of(Meganeura::new, MobCategory.AMBIENT).sized(1.0F, 0.5F).eyeHeight(0.3F).clientTrackingRange(10));
	public static final EntityType<Brachiosaurus> BRACHIOSAURUS = registerEntity("brachiosaurus",
		EntityType.Builder.of(Brachiosaurus::new, MobCategory.CREATURE).sized(2.4F, 3.2F).eyeHeight(3.0F).clientTrackingRange(12));
	public static final EntityType<Triceratops> TRICERATOPS = registerEntity("triceratops",
		EntityType.Builder.of(Triceratops::new, MobCategory.CREATURE).sized(1.5F, 1.6F).eyeHeight(1.1F).clientTrackingRange(10));
	public static final EntityType<Raptor> RAPTOR = registerEntity("raptor",
		EntityType.Builder.of(Raptor::new, MobCategory.CREATURE).sized(0.7F, 1.35F).eyeHeight(1.2F).clientTrackingRange(10));
	public static final EntityType<GiantMillipede> GIANT_MILLIPEDE = registerEntity("giant_millipede",
		EntityType.Builder.of(GiantMillipede::new, MobCategory.CREATURE).sized(1.1F, 0.55F).eyeHeight(0.3F).clientTrackingRange(10));
	public static final List<EntityType<? extends PrehistoricAnimal>> ANIMALS = List.of(BRACHIOSAURUS, TRICERATOPS, RAPTOR, GIANT_MILLIPEDE);

	public static final Block BRACHIOSAURUS_EGG = egg("brachiosaurus_egg", () -> BRACHIOSAURUS, MapColor.TERRACOTTA_WHITE);
	public static final Block TRICERATOPS_EGG = egg("triceratops_egg", () -> TRICERATOPS, MapColor.TERRACOTTA_ORANGE);
	public static final Block RAPTOR_EGG = egg("raptor_egg", () -> RAPTOR, MapColor.TERRACOTTA_CYAN);

	public static final Item RAW_DINOSAUR_MEAT = food("raw_dinosaur_meat", 3, 0.3F);
	public static final Item COOKED_DINOSAUR_MEAT = food("cooked_dinosaur_meat", 9, 0.8F);
	public static final Item RAW_BUG_LEG = food("raw_bug_leg", 1, 0.2F);
	public static final Item COOKED_BUG_LEG = food("cooked_bug_leg", 5, 0.6F);
	public static final List<Item> FOOD = List.of(RAW_DINOSAUR_MEAT, COOKED_DINOSAUR_MEAT, RAW_BUG_LEG, COOKED_BUG_LEG);

	public static final List<Item> SPAWN_EGGS = List.of(spawnEgg("brachiosaurus", BRACHIOSAURUS), spawnEgg("triceratops", TRICERATOPS), spawnEgg("raptor", RAPTOR),
		spawnEgg("giant_millipede", GIANT_MILLIPEDE), spawnEgg("meganeura", MEGANEURA));

	/** Klang eines Urzeittiers, zum Beispiel sound("raptor", "warn"). Die Dateien stehen in sounds.json. */
	static SoundEvent sound(String animal, String kind) {
		return SOUNDS.get(animal + "." + kind);
	}

	private static TreeGrower grower(String feature) {
		ResourceKey<Feature> key = ResourceKey.create(Registries.FEATURE, Ids.of(feature));
		return new TreeGrower(WeightedList.of(key), WeightedList.of(), WeightedList.of(), key);
	}

	private static Block egg(String name, Supplier<EntityType<? extends PrehistoricAnimal>> animal, MapColor color) {
		return register(name, p -> new DinosaurEggBlock(animal, p), BlockBehaviour.Properties.ofFullCopy(Blocks.SNIFFER_EGG).mapColor(color));
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties props) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Ids.of(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(props.setId(key)));
		registerItem(name, p -> block instanceof DoublePlantBlock ? new DoubleHighBlockItem(block, p.useBlockDescriptionPrefix()) : new BlockItem(block, p.useBlockDescriptionPrefix()), new Item.Properties());
		ModBlocks.CREATIVE.add(block);
		return block;
	}

	private static Item registerItem(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
	}

	private static Item food(String name, int nutrition, float saturation) {
		return registerItem(name, Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
	}

	private static Item spawnEgg(String name, EntityType<? extends Mob> type) {
		Item item = registerItem(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type));
		ModItems.CREATIVE.add(item);
		return item;
	}

	private static <T extends Mob> EntityType<T> registerEntity(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static void sounds(String animal, String... kinds) {
		for (String kind : kinds) {
			var id = Ids.of("entity." + animal + "." + kind);
			SOUNDS.put(animal + "." + kind, Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id)));
		}
	}

	public static void init() {
		sounds("brachiosaurus", "ambient", "hurt", "death", "warn");
		sounds("triceratops", "ambient", "hurt", "death", "warn");
		sounds("raptor", "ambient", "hurt", "death", "warn", "attack");
		sounds("giant_millipede", "ambient", "hurt", "death");

		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("giant_fern"), PrehistoricFeatures.GiantFern.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("scale_tree"), PrehistoricFeatures.ScaleTree.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("prehistoric_pit"), PrehistoricFeatures.Pit.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("prehistoric_fossil"), PrehistoricFeatures.Fossil.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("dinosaur_nest"), PrehistoricFeatures.Nest.CODEC);

		FabricDefaultAttributeRegistry.register(MEGANEURA, Meganeura.createAttributes());
		FabricDefaultAttributeRegistry.register(BRACHIOSAURUS, Brachiosaurus.createAttributes());
		FabricDefaultAttributeRegistry.register(TRICERATOPS, Triceratops.createAttributes());
		FabricDefaultAttributeRegistry.register(RAPTOR, Raptor.createAttributes());
		FabricDefaultAttributeRegistry.register(GIANT_MILLIPEDE, GiantMillipede.createAttributes());
		SpawnPlacements.register(MEGANEURA, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Dragonfly::checkDragonflySpawnRules);
		for (EntityType<? extends PrehistoricAnimal> type : ANIMALS)
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, PrehistoricAnimal::checkSpawnRules);

		// Essen steht nur im Essens-Reiter.
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(out -> FOOD.forEach(out::accept));

		FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
		for (Block log : new Block[] {FERN_TRUNK, SCALE_LOG}) fire.add(log, 5, 5);
		for (Block leaves : new Block[] {FERN_FROND, SCALE_LEAVES}) fire.add(leaves, 30, 60);
		fire.add(HORSETAIL, 60, 100);
	}
}
