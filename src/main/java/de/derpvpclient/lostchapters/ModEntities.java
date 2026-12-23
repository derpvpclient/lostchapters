package de.derpvpclient.lostchapters;

import de.derpvpclient.lostchapters.entity.Beaver;
import de.derpvpclient.lostchapters.entity.Crane;
import de.derpvpclient.lostchapters.entity.Wisp;
import de.derpvpclient.lostchapters.entity.Owl;
import de.derpvpclient.lostchapters.entity.BlackGrouse;
import de.derpvpclient.lostchapters.entity.Dragonfly;
import de.derpvpclient.lostchapters.entity.BogBody;
import de.derpvpclient.lostchapters.entity.BogWarden;
import de.derpvpclient.lostchapters.entity.BogSchrat;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;

/** Alle Mobs. Ein neuer Mob = Eintrag hier, Attribute in init(), Modell und Renderer im Client. */
public final class ModEntities {
	private ModEntities() {}

	public static final EntityType<Crane> CRANE = register("crane",
		EntityType.Builder.of(Crane::new, MobCategory.CREATURE).sized(0.6F, 1.7F).eyeHeight(1.55F).clientTrackingRange(10));
	public static final EntityType<Beaver> BEAVER = register("beaver",
		EntityType.Builder.of(Beaver::new, MobCategory.CREATURE).sized(0.7F, 0.6F).eyeHeight(0.45F).clientTrackingRange(10));
	public static final EntityType<BogBody> BOG_BODY = register("bog_body",
		EntityType.Builder.of(BogBody::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.74F).clientTrackingRange(8));
	public static final EntityType<BogSchrat> BOG_SCHRAT = register("bog_schrat",
		EntityType.Builder.of(BogSchrat::new, MobCategory.CREATURE).sized(1.0F, 2.2F).eyeHeight(1.9F).clientTrackingRange(10));
	public static final EntityType<BogWarden> BOG_WARDEN = register("bog_warden",
		EntityType.Builder.of(BogWarden::new, MobCategory.MONSTER).sized(1.6F, 3.5F).eyeHeight(3.0F).fireImmune().clientTrackingRange(12));
	public static final EntityType<Owl> OWL = register("owl",
		EntityType.Builder.of(Owl::new, MobCategory.CREATURE).sized(0.5F, 0.8F).eyeHeight(0.65F).clientTrackingRange(10));
	public static final EntityType<BlackGrouse> BLACK_GROUSE = register("black_grouse",
		EntityType.Builder.of(BlackGrouse::new, MobCategory.CREATURE).sized(0.5F, 0.7F).eyeHeight(0.6F).clientTrackingRange(10));
	public static final EntityType<Dragonfly> DRAGONFLY = register("dragonfly",
		EntityType.Builder.of(Dragonfly::new, MobCategory.AMBIENT).sized(0.5F, 0.25F).eyeHeight(0.12F).clientTrackingRange(8));
	public static final EntityType<Wisp> WISP = register("wisp",
		EntityType.Builder.of(Wisp::new, MobCategory.AMBIENT).sized(0.4F, 0.4F).eyeHeight(0.2F).fireImmune().clientTrackingRange(10));

	public static final EntityType<de.derpvpclient.lostchapters.entity.MossClump> MOSS_CLUMP = register("moss_clump",
		EntityType.Builder.<de.derpvpclient.lostchapters.entity.MossClump>of(de.derpvpclient.lostchapters.entity.MossClump::new, MobCategory.MISC).sized(0.4F, 0.4F).clientTrackingRange(6).updateInterval(10));

	/** Sichtbare Teile der Boss-Angriffe (Wurzeln, Welle, Anker und so weiter). */
	public static final EntityType<de.derpvpclient.lostchapters.entity.BossHazard> BOSS_HAZARD = register("boss_hazard",
		EntityType.Builder.<de.derpvpclient.lostchapters.entity.BossHazard>of(de.derpvpclient.lostchapters.entity.BossHazard::new, MobCategory.MISC)
			.noLootTable().noSave().noSummon().sized(1.0F, 1.0F).fireImmune().clientTrackingRange(8).updateInterval(1));

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(CRANE, Crane.createAttributes());
		FabricDefaultAttributeRegistry.register(BEAVER, Beaver.createAttributes());
		FabricDefaultAttributeRegistry.register(WISP, Wisp.createAttributes());
		FabricDefaultAttributeRegistry.register(OWL, Owl.createAttributes());
		FabricDefaultAttributeRegistry.register(BLACK_GROUSE, BlackGrouse.createAttributes());
		FabricDefaultAttributeRegistry.register(DRAGONFLY, Dragonfly.createAttributes());
		net.minecraft.world.entity.SpawnPlacements.register(DRAGONFLY, net.minecraft.world.entity.SpawnPlacementTypes.NO_RESTRICTIONS,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Dragonfly::checkDragonflySpawnRules);
		ModSounds.init();
		FabricDefaultAttributeRegistry.register(BOG_BODY, BogBody.createAttributes());
		FabricDefaultAttributeRegistry.register(BOG_WARDEN, BogWarden.createAttributes());
		FabricDefaultAttributeRegistry.register(BOG_SCHRAT, BogSchrat.createAttributes());
		net.minecraft.world.entity.SpawnPlacements.register(BOG_BODY, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, net.minecraft.world.entity.monster.Monster::checkMonsterSpawnRules);
		net.minecraft.world.entity.SpawnPlacements.register(BOG_SCHRAT, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, net.minecraft.world.entity.Mob::checkMobSpawnRules);
		for (EntityType<? extends net.minecraft.world.entity.Mob> animal : java.util.List.of(CRANE, BEAVER, OWL, BLACK_GROUSE)) {
			net.minecraft.world.entity.SpawnPlacements.register(animal, net.minecraft.world.entity.SpawnPlacementTypes.ON_GROUND,
				net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, net.minecraft.world.entity.Mob::checkMobSpawnRules);
		}
		addWildSpawns();
		net.minecraft.world.entity.SpawnPlacements.register(WISP, net.minecraft.world.entity.SpawnPlacementTypes.NO_RESTRICTIONS,
			net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, Wisp::checkWispSpawnRules);
	}

	/** Die Moortiere leben auch draußen in passenden Vanilla- und Mod-Biomen, nur seltener als im Moor. */
	private static void addWildSpawns() {
		var forest = BiomeSelectors.tag(BiomeTags.IS_FOREST).or(BiomeSelectors.tag(BiomeTags.IS_TAIGA));
		var wet = BiomeSelectors.includeByKey(Biomes.SWAMP, Biomes.MANGROVE_SWAMP).or(BiomeSelectors.tag(BiomeTags.IS_RIVER));
		BiomeModifications.addSpawn(forest.and(BiomeSelectors.foundInOverworld()), MobCategory.CREATURE, OWL, 3, 1, 2);
		BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_TAIGA).or(BiomeSelectors.includeByKey(Biomes.MEADOW, Biomes.CHERRY_GROVE)), MobCategory.CREATURE, BLACK_GROUSE, 4, 2, 3);
		BiomeModifications.addSpawn(wet, MobCategory.CREATURE, CRANE, 3, 1, 2);
		BiomeModifications.addSpawn(wet, MobCategory.CREATURE, BEAVER, 4, 1, 2);
		BiomeModifications.addSpawn(wet, MobCategory.AMBIENT, DRAGONFLY, 6, 2, 4);
	}
}
