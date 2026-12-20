package de.derpvpclient.lostchapters.coast;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.coast.entity.StormWarden;
import de.derpvpclient.lostchapters.coast.entity.BrentGoose;
import de.derpvpclient.lostchapters.coast.entity.Gull;
import de.derpvpclient.lostchapters.coast.entity.HermitCrab;
import de.derpvpclient.lostchapters.coast.entity.LanternMan;
import de.derpvpclient.lostchapters.coast.entity.Oystercatcher;
import de.derpvpclient.lostchapters.coast.entity.Seal;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import java.util.List;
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
import net.minecraft.world.level.levelgen.Heightmap;

/** Mobs von Kapitel 2. Ein neuer Mob = Eintrag hier, Modell und Renderer in client/coast, Beute und Spawns in tools/coast-worldgen.js. */
public final class CoastEntities {
	private CoastEntities() {}

	public static final EntityType<Seal> SEAL = register("seal",
		EntityType.Builder.of(Seal::new, MobCategory.CREATURE).sized(1.0F, 0.7F).eyeHeight(0.55F).clientTrackingRange(10));
	public static final EntityType<Oystercatcher> OYSTERCATCHER = register("oystercatcher",
		EntityType.Builder.of(Oystercatcher::new, MobCategory.CREATURE).sized(0.4F, 0.6F).eyeHeight(0.5F).clientTrackingRange(10));
	public static final EntityType<BrentGoose> BRENT_GOOSE = register("brent_goose",
		EntityType.Builder.of(BrentGoose::new, MobCategory.CREATURE).sized(0.5F, 0.8F).eyeHeight(0.7F).clientTrackingRange(10));

	public static final EntityType<Gull> GULL = register("gull",
		EntityType.Builder.of(Gull::new, MobCategory.CREATURE).sized(0.5F, 0.6F).eyeHeight(0.5F).clientTrackingRange(10));
	public static final EntityType<HermitCrab> HERMIT_CRAB = register("hermit_crab",
		EntityType.Builder.of(HermitCrab::new, MobCategory.CREATURE).sized(0.5F, 0.45F).eyeHeight(0.3F).clientTrackingRange(8));
	public static final EntityType<LanternMan> LANTERN_MAN = register("lantern_man",
		EntityType.Builder.of(LanternMan::new, MobCategory.MONSTER).sized(0.8F, 2.4F).eyeHeight(2.2F).clientTrackingRange(16));
	public static final EntityType<StormWarden> STORM_WARDEN = register("storm_warden",
		EntityType.Builder.of(StormWarden::new, MobCategory.MONSTER).sized(2.0F, 4.0F).eyeHeight(3.5F).clientTrackingRange(16).fireImmune());

	// Wassermobs der Priele.
	public static final EntityType<de.derpvpclient.lostchapters.coast.entity.FireJellyfish> FIRE_JELLYFISH = register("fire_jellyfish",
		EntityType.Builder.of(de.derpvpclient.lostchapters.coast.entity.FireJellyfish::new, MobCategory.WATER_CREATURE).sized(0.7F, 0.7F).eyeHeight(0.35F).clientTrackingRange(8));
	public static final EntityType<de.derpvpclient.lostchapters.coast.entity.TidalEel> TIDAL_EEL = register("tidal_eel",
		EntityType.Builder.of(de.derpvpclient.lostchapters.coast.entity.TidalEel::new, MobCategory.WATER_CREATURE).sized(0.5F, 0.4F).eyeHeight(0.2F).clientTrackingRange(8));
	public static final EntityType<de.derpvpclient.lostchapters.coast.entity.Seahorse> SEAHORSE = register("seahorse",
		EntityType.Builder.of(de.derpvpclient.lostchapters.coast.entity.Seahorse::new, MobCategory.WATER_AMBIENT).sized(0.3F, 0.5F).eyeHeight(0.4F).clientTrackingRange(4));

	public static final EntityType<de.derpvpclient.lostchapters.coast.entity.Seat> SEAT = register("seat",
		EntityType.Builder.of(de.derpvpclient.lostchapters.coast.entity.Seat::new, MobCategory.MISC).sized(0.4F, 0.2F).noSummon().clientTrackingRange(10));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	/** Küstentiere spawnen auch auf Wattboden, Muschelschill und Sand, nicht nur auf Gras. */
	public static boolean checkCoastAnimalSpawnRules(EntityType<? extends Animal> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos,
		RandomSource random) {
		var below = level.getBlockState(pos.below());
		boolean ground = below.is(BlockTags.ANIMALS_SPAWNABLE_ON) || below.is(CoastTags.COAST_PLANTABLE);
		return ground && (EntitySpawnReason.ignoresLightRequirements(reason) || level.getRawBrightness(pos, 0) > 8);
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(SEAL, Seal.createAttributes());
		FabricDefaultAttributeRegistry.register(OYSTERCATCHER, Oystercatcher.createAttributes());
		FabricDefaultAttributeRegistry.register(BRENT_GOOSE, BrentGoose.createAttributes());
		FabricDefaultAttributeRegistry.register(STORM_WARDEN, StormWarden.createAttributes());
		FabricDefaultAttributeRegistry.register(GULL, Gull.createAttributes());
		FabricDefaultAttributeRegistry.register(HERMIT_CRAB, HermitCrab.createAttributes());
		FabricDefaultAttributeRegistry.register(LANTERN_MAN, LanternMan.createAttributes());
		FabricDefaultAttributeRegistry.register(FIRE_JELLYFISH, de.derpvpclient.lostchapters.coast.entity.FireJellyfish.createAttributes());
		FabricDefaultAttributeRegistry.register(TIDAL_EEL, de.derpvpclient.lostchapters.coast.entity.TidalEel.createAttributes());
		FabricDefaultAttributeRegistry.register(SEAHORSE, de.derpvpclient.lostchapters.coast.entity.Seahorse.createAttributes());
		for (EntityType<? extends net.minecraft.world.entity.animal.fish.WaterAnimal> t : List.of(FIRE_JELLYFISH, TIDAL_EEL, SEAHORSE)) {
			SpawnPlacements.register(t, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, net.minecraft.world.entity.animal.fish.WaterAnimal::checkSurfaceWaterAnimalSpawnRules);
		}
		SpawnPlacements.register(GULL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CoastEntities::checkCoastAnimalSpawnRules);
		SpawnPlacements.register(HERMIT_CRAB, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CoastEntities::checkCoastAnimalSpawnRules);
		SpawnPlacements.register(LANTERN_MAN, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, LanternMan::checkLanternManSpawnRules);
		SpawnPlacements.register(SEAL, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CoastEntities::checkCoastAnimalSpawnRules);
		SpawnPlacements.register(OYSTERCATCHER, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CoastEntities::checkCoastAnimalSpawnRules);
		SpawnPlacements.register(BRENT_GOOSE, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CoastEntities::checkCoastAnimalSpawnRules);
	}
}
