package de.derpvpclient.lostchapters.beaver.entity;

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

/** Otter und Flöße. Der Biber selbst steht seit dem Moor in ModEntities. */
public final class BeaverEntities {
	private BeaverEntities() {}

	public static final EntityType<Otter> OTTER = register("otter", EntityType.Builder.of(Otter::new, MobCategory.WATER_CREATURE).sized(0.7F, 0.5F).eyeHeight(0.38F).clientTrackingRange(10));
	public static final EntityType<LogRaft> LOG_RAFT = register("log_raft", EntityType.Builder.<LogRaft>of(LogRaft::new, MobCategory.MISC).noLootTable().sized(RaftRide.WIDTH, RaftRide.HEIGHT).eyeHeight(0.5F).clientTrackingRange(10));
	public static final EntityType<LogChestRaft> LOG_CHEST_RAFT = register("log_chest_raft", EntityType.Builder.<LogChestRaft>of(LogChestRaft::new, MobCategory.MISC).noLootTable().sized(RaftRide.WIDTH, RaftRide.HEIGHT).eyeHeight(0.5F).clientTrackingRange(10));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(OTTER, Otter.createAttributes());
		SpawnPlacements.register(OTTER, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Otter::checkSpawn);
	}
}
