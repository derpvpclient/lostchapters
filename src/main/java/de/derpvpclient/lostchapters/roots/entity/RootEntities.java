package de.derpvpclient.lostchapters.roots.entity;

import de.derpvpclient.lostchapters.Ids;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

/** Maulwurf, Glutkäfer und Wurzelspinne. */
public final class RootEntities {
	private RootEntities() {}

	public static final EntityType<Mole> MOLE = register("mole", EntityType.Builder.of(Mole::new, MobCategory.CREATURE).sized(0.65F, 0.5F).eyeHeight(0.3F).clientTrackingRange(10));
	public static final EntityType<EmberBeetle> EMBER_BEETLE = register("ember_beetle", EntityType.Builder.of(EmberBeetle::new, MobCategory.AMBIENT).sized(0.35F, 0.3F).eyeHeight(0.18F).clientTrackingRange(6));
	public static final EntityType<RootSpider> ROOT_SPIDER = register("root_spider", EntityType.Builder.of(RootSpider::new, MobCategory.MONSTER).sized(1.1F, 0.8F).eyeHeight(0.5F).clientTrackingRange(8));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(MOLE, Mole.createAttributes());
		FabricDefaultAttributeRegistry.register(EMBER_BEETLE, EmberBeetle.createAttributes());
		FabricDefaultAttributeRegistry.register(ROOT_SPIDER, RootSpider.createAttributes());
		SpawnPlacements.register(MOLE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mole::checkSpawn);
		SpawnPlacements.register(EMBER_BEETLE, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EmberBeetle::checkSpawn);
		SpawnPlacements.register(ROOT_SPIDER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, RootSpider::checkMonsterSpawnRules);
	}
}
