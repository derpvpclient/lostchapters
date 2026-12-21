package de.derpvpclient.lostchapters.sea;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.coast.CoastBlocks;
import java.util.function.Function;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;

/** Neue Meeres- und Flusstiere: vier Fische, der Mantarochen und zwei Räuber (Hai, Seeteufel). */
public final class SeaSetup {
	private SeaSetup() {}

	public static final EntityType<SeaFish> MACKEREL = fish("mackerel", MobCategory.WATER_AMBIENT, 0.5F, 0.3F, () -> SeaSetup.MACKEREL_BUCKET);
	public static final EntityType<SeaFish> TROUT = fish("trout", MobCategory.WATER_AMBIENT, 0.6F, 0.35F, () -> SeaSetup.TROUT_BUCKET);
	public static final EntityType<SeaFish> CATFISH = fish("catfish", MobCategory.WATER_AMBIENT, 0.9F, 0.5F, () -> SeaSetup.CATFISH_BUCKET);
	public static final EntityType<SeaFish> TUNA = fish("tuna", MobCategory.WATER_CREATURE, 1.3F, 0.8F, null);
	public static final EntityType<SeaFish> MANTA_RAY = fish("manta_ray", MobCategory.WATER_CREATURE, 2.4F, 0.5F, null);
	public static final EntityType<SeaHunter> SHARK = entity("shark",
		EntityType.Builder.<SeaHunter>of((t, l) -> new SeaHunter(t, l, true), MobCategory.WATER_CREATURE).sized(2.2F, 1.2F).eyeHeight(0.6F).clientTrackingRange(8));
	public static final EntityType<SeaHunter> ANGLERFISH = entity("anglerfish",
		EntityType.Builder.<SeaHunter>of((t, l) -> new SeaHunter(t, l, false), MobCategory.WATER_CREATURE).sized(1.0F, 0.9F).eyeHeight(0.45F).clientTrackingRange(6));

	public static final Item RAW_MACKEREL = food("raw_mackerel", 2, 0.1F);
	public static final Item COOKED_MACKEREL = food("cooked_mackerel", 6, 0.7F);
	public static final Item RAW_TROUT = food("raw_trout", 2, 0.1F);
	public static final Item COOKED_TROUT = food("cooked_trout", 6, 0.7F);
	public static final Item RAW_CATFISH = food("raw_catfish", 3, 0.1F);
	public static final Item COOKED_CATFISH = food("cooked_catfish", 7, 0.7F);
	public static final Item RAW_TUNA = food("raw_tuna", 3, 0.3F);
	public static final Item COOKED_TUNA = food("cooked_tuna", 8, 0.8F);
	public static final Item RAW_SHARK = food("raw_shark", 3, 0.2F);
	public static final Item COOKED_SHARK = food("cooked_shark", 8, 0.8F);
	public static final Item RAW_ANGLERFISH = food("raw_anglerfish", 2, 0.2F);
	public static final Item COOKED_ANGLERFISH = food("cooked_anglerfish", 7, 0.9F);
	public static final Item MACKEREL_BUCKET = bucket("mackerel_bucket", MACKEREL);
	public static final Item TROUT_BUCKET = bucket("trout_bucket", TROUT);
	public static final Item CATFISH_BUCKET = bucket("catfish_bucket", CATFISH);
	public static final Item MACKEREL_SPAWN_EGG = egg("mackerel", MACKEREL);
	public static final Item TROUT_SPAWN_EGG = egg("trout", TROUT);
	public static final Item CATFISH_SPAWN_EGG = egg("catfish", CATFISH);
	public static final Item TUNA_SPAWN_EGG = egg("tuna", TUNA);
	public static final Item MANTA_RAY_SPAWN_EGG = egg("manta_ray", MANTA_RAY);
	public static final Item SHARK_SPAWN_EGG = egg("shark", SHARK);
	public static final Item ANGLERFISH_SPAWN_EGG = egg("anglerfish", ANGLERFISH);

	public static final Item[] ITEMS = {RAW_MACKEREL, COOKED_MACKEREL, RAW_TROUT, COOKED_TROUT, RAW_CATFISH, COOKED_CATFISH, RAW_TUNA, COOKED_TUNA,
		RAW_SHARK, COOKED_SHARK, RAW_ANGLERFISH, COOKED_ANGLERFISH, MACKEREL_BUCKET, TROUT_BUCKET, CATFISH_BUCKET, MACKEREL_SPAWN_EGG, TROUT_SPAWN_EGG,
		CATFISH_SPAWN_EGG, TUNA_SPAWN_EGG, MANTA_RAY_SPAWN_EGG, SHARK_SPAWN_EGG, ANGLERFISH_SPAWN_EGG};

	private static EntityType<SeaFish> fish(String name, MobCategory category, float w, float h, java.util.function.Supplier<Item> bucket) {
		return entity(name, EntityType.Builder.<SeaFish>of((t, l) -> new SeaFish(t, l, bucket), category).sized(w, h).eyeHeight(h / 2).clientTrackingRange(category == MobCategory.WATER_AMBIENT ? 4 : 8));
	}

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> entity(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static Item food(String name, int nutrition, float saturation) {
		return CoastBlocks.registerItem(name, Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
	}

	private static Item bucket(String name, EntityType<? extends net.minecraft.world.entity.Mob> type) {
		return CoastBlocks.registerItem(name, p -> new MobBucketItem(type, Fluids.WATER, SoundEvents.BUCKET_EMPTY_FISH, p),
			new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY));
	}

	private static Item egg(String name, EntityType<?> type) {
		return CoastBlocks.registerItem(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type));
	}

	@SafeVarargs
	private static void spawn(MobCategory category, EntityType<?> type, int weight, int min, int max, ResourceKey<Biome>... biomes) {
		BiomeModifications.addSpawn(BiomeSelectors.includeByKey(biomes), category, type, weight, min, max);
	}

	public static void init() {
		for (EntityType<SeaFish> t : java.util.List.of(MACKEREL, TROUT, CATFISH))
			FabricDefaultAttributeRegistry.register(t, AbstractFish.createAttributes());
		FabricDefaultAttributeRegistry.register(TUNA, AbstractFish.createAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 10.0));
		FabricDefaultAttributeRegistry.register(MANTA_RAY, AbstractFish.createAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 20.0));
		FabricDefaultAttributeRegistry.register(SHARK, SeaHunter.shark());
		FabricDefaultAttributeRegistry.register(ANGLERFISH, SeaHunter.anglerfish());
		for (EntityType<? extends WaterAnimal> t : java.util.List.of(MACKEREL, TROUT, CATFISH, TUNA, MANTA_RAY, SHARK))
			SpawnPlacements.register(t, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
		// Der Seeteufel lebt nur tief unten, wo kein Licht mehr hinkommt.
		SpawnPlacements.register(ANGLERFISH, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
			(t, level, reason, pos, random) -> pos.getY() < 35 && level.getFluidState(pos).is(FluidTags.WATER) && level.getFluidState(pos.above(8)).is(FluidTags.WATER));
		spawn(MobCategory.WATER_AMBIENT, MACKEREL, 15, 4, 8, Biomes.OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.WARM_OCEAN);
		spawn(MobCategory.WATER_AMBIENT, TROUT, 10, 1, 3, Biomes.RIVER, Biomes.FROZEN_RIVER);
		spawn(MobCategory.WATER_AMBIENT, CATFISH, 4, 1, 1, Biomes.SWAMP, Biomes.MANGROVE_SWAMP, Biomes.RIVER);
		spawn(MobCategory.WATER_CREATURE, TUNA, 3, 1, 3, Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.DEEP_COLD_OCEAN);
		spawn(MobCategory.WATER_CREATURE, MANTA_RAY, 2, 1, 2, Biomes.WARM_OCEAN, Biomes.LUKEWARM_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN);
		spawn(MobCategory.WATER_CREATURE, SHARK, 2, 1, 2, Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.WARM_OCEAN);
		spawn(MobCategory.WATER_CREATURE, ANGLERFISH, 3, 1, 1, Biomes.DEEP_OCEAN, Biomes.DEEP_LUKEWARM_OCEAN, Biomes.DEEP_COLD_OCEAN, Biomes.DEEP_FROZEN_OCEAN);
	}
}
