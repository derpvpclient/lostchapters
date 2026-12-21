package de.derpvpclient.lostchapters.volcano;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.coast.entity.HermitCrab;
import de.derpvpclient.lostchapters.volcano.entity.Flamingo;
import de.derpvpclient.lostchapters.volcano.entity.LavaCrab;
import de.derpvpclient.lostchapters.volcano.entity.Monitor;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

/** Tiere der Vulkaninseln. Modelle und Renderer in client/volcano, Beute und Spawns in tools/volcano-worldgen.js. */
public final class VolcanoEntities {
	private VolcanoEntities() {}

	public static final EntityType<Flamingo> FLAMINGO = register("flamingo",
		EntityType.Builder.of(Flamingo::new, MobCategory.CREATURE).sized(0.6F, 1.5F).eyeHeight(1.35F).clientTrackingRange(10));
	public static final EntityType<LavaCrab> LAVA_CRAB = register("lava_crab",
		EntityType.Builder.of(LavaCrab::new, MobCategory.CREATURE).sized(0.6F, 0.5F).eyeHeight(0.35F).clientTrackingRange(8).fireImmune());
	public static final EntityType<Monitor> MONITOR = register("monitor_lizard",
		EntityType.Builder.of(Monitor::new, MobCategory.CREATURE).sized(0.8F, 0.5F).eyeHeight(0.35F).clientTrackingRange(10));
	public static final EntityType<de.derpvpclient.lostchapters.volcano.entity.CraterLord> CRATER_LORD = register("crater_lord",
		EntityType.Builder.of(de.derpvpclient.lostchapters.volcano.entity.CraterLord::new, MobCategory.MONSTER).sized(2.0F, 4.0F).eyeHeight(3.5F).clientTrackingRange(16).fireImmune());

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	/** Inseltiere spawnen auch auf Asche, schwarzem Sand und Basalt. */
	public static boolean checkIslandAnimalSpawnRules(EntityType<? extends Animal> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos,
		RandomSource random) {
		var below = level.getBlockState(pos.below());
		boolean ground = below.is(BlockTags.ANIMALS_SPAWNABLE_ON) || below.is(VolcanoTags.VOLCANO_PLANTABLE) || below.is(Blocks.BASALT);
		return ground && (EntitySpawnReason.ignoresLightRequirements(reason) || level.getRawBrightness(pos, 0) > 8);
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(FLAMINGO, Flamingo.createAttributes());
		FabricDefaultAttributeRegistry.register(LAVA_CRAB, HermitCrab.createAttributes());
		FabricDefaultAttributeRegistry.register(MONITOR, Monitor.createAttributes());
		FabricDefaultAttributeRegistry.register(CRATER_LORD, de.derpvpclient.lostchapters.volcano.entity.CraterLord.createAttributes());
		SpawnPlacements.register(FLAMINGO, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, VolcanoEntities::checkIslandAnimalSpawnRules);
		SpawnPlacements.register(LAVA_CRAB, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, VolcanoEntities::checkIslandAnimalSpawnRules);
		SpawnPlacements.register(MONITOR, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, VolcanoEntities::checkIslandAnimalSpawnRules);
	}
}
