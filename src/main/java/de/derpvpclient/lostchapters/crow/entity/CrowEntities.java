package de.derpvpclient.lostchapters.crow.entity;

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

/** Krähe, Vogelscheuche und Strohmann. */
public final class CrowEntities {
	private CrowEntities() {}

	public static final EntityType<Crow> CROW = register("crow", EntityType.Builder.of(Crow::new, MobCategory.CREATURE).sized(0.45F, 0.6F).eyeHeight(0.48F).clientTrackingRange(10));
	public static final EntityType<Scarecrow> SCARECROW = register("scarecrow", EntityType.Builder.<Scarecrow>of(Scarecrow::new, MobCategory.MISC).sized(0.5F, 1.975F).eyeHeight(1.7775F).clientTrackingRange(10));
	/** Gleich groß wie die Vogelscheuche, damit er nicht auffällt. */
	public static final EntityType<Strawman> STRAWMAN = register("strawman", EntityType.Builder.of(Strawman::new, MobCategory.MONSTER).sized(0.5F, 1.975F).eyeHeight(1.7775F).clientTrackingRange(10));

	/** Für den Strohhut: Items entstehen, bevor man den Typ selbst nachschlagen kann. */
	public static final ResourceKey<EntityType<?>> STRAWMAN_KEY = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of("strawman"));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(CROW, Crow.createAttributes());
		FabricDefaultAttributeRegistry.register(SCARECROW, Scarecrow.createAttributes());
		FabricDefaultAttributeRegistry.register(STRAWMAN, Strawman.createAttributes());
		SpawnPlacements.register(CROW, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, Crow::checkAnimalSpawnRules);
		SpawnPlacements.register(STRAWMAN, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Strawman::checkSpawn);
	}
}
