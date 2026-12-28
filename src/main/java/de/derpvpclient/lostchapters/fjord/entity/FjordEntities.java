package de.derpvpclient.lostchapters.fjord.entity;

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
import net.minecraft.world.entity.animal.AgeableWaterCreature;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;

/** Tiere, Troll, Statue und Langboot des Fjords. */
public final class FjordEntities {
	private FjordEntities() {}

	public static final EntityType<Reindeer> REINDEER = register("reindeer", EntityType.Builder.of(Reindeer::new, MobCategory.CREATURE).sized(1.2F, 1.5F).eyeHeight(1.45F).passengerAttachments(1.35F).clientTrackingRange(10));
	public static final EntityType<Orca> ORCA = register("orca", EntityType.Builder.of(Orca::new, MobCategory.WATER_CREATURE).sized(1.6F, 1.2F).eyeHeight(0.7F).clientTrackingRange(10));
	public static final EntityType<Troll> TROLL = register("troll", EntityType.Builder.of(Troll::new, MobCategory.MONSTER).sized(1.8F, 3.1F).eyeHeight(2.5F).clientTrackingRange(10));
	public static final EntityType<TrollStatue> TROLL_STATUE = register("troll_statue", EntityType.Builder.<TrollStatue>of(TrollStatue::new, MobCategory.MISC).sized(1.8F, 3.1F).fireImmune().clientTrackingRange(10).updateInterval(20));
	public static final EntityType<Longship> LONGSHIP = register("longship", EntityType.Builder.<Longship>of(Longship::new, MobCategory.MISC).noLootTable().sized(2.6F, 0.8F).eyeHeight(0.8F).clientTrackingRange(12));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(REINDEER, Reindeer.createAttributes());
		FabricDefaultAttributeRegistry.register(ORCA, Orca.createAttributes());
		FabricDefaultAttributeRegistry.register(TROLL, Troll.createAttributes());
		SpawnPlacements.register(REINDEER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
		SpawnPlacements.register(ORCA, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, AgeableWaterCreature::checkSurfaceAgeableWaterCreatureSpawnRules);
		SpawnPlacements.register(TROLL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
	}
}
