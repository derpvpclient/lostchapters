package de.derpvpclient.lostchapters.caravan.entity;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.CaravanItems;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;

/** Tiere, Gegner und Fahrzeuge des Karawanen-Updates. Modelle in client/caravan, Beute und Spawns in tools/caravan-worldgen.js. */
public final class CaravanEntities {
	private CaravanEntities() {}

	public static final EntityType<LoadGiant> LOAD_GIANT = mob("load_giant", EntityType.Builder.of(LoadGiant::new, MobCategory.CREATURE).sized(LoadGiant.WIDTH, LoadGiant.HEIGHT).eyeHeight(4.6F).clientTrackingRange(12).updateInterval(2));
	public static final EntityType<Ostrich> OSTRICH = mob("ostrich", EntityType.Builder.of(Ostrich::new, MobCategory.CREATURE).sized(0.9F, 2.1F).eyeHeight(1.95F).clientTrackingRange(10));
	public static final EntityType<Jerboa> JERBOA = mob("jerboa", EntityType.Builder.of(Jerboa::new, MobCategory.CREATURE).sized(0.4F, 0.5F).eyeHeight(0.35F).clientTrackingRange(8));
	public static final EntityType<JarCrawler> JAR_CRAWLER = mob("jar_crawler", EntityType.Builder.of(JarCrawler::new, MobCategory.MONSTER).sized(0.85F, 1.1F).eyeHeight(0.8F).clientTrackingRange(8));
	public static final EntityType<SandScorpion> SAND_SCORPION = mob("sand_scorpion", EntityType.Builder.of(SandScorpion::new, MobCategory.MONSTER).sized(1.4F, 0.7F).eyeHeight(0.5F).clientTrackingRange(8));
	public static final EntityType<CaravanTrader> TRADER = mob("caravan_trader", EntityType.Builder.of(CaravanTrader::new, MobCategory.MISC).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10));
	public static final EntityType<SandSailer> SAND_SAILER = register("sand_sailer", EntityType.Builder.<SandSailer>of(SandSailer::new, MobCategory.MISC).sized(1.5F, 0.6F).eyeHeight(0.5F).clientTrackingRange(10));

	private static <T extends Mob> EntityType<T> mob(String name, EntityType.Builder<T> builder) {
		EntityType<T> type = register(name, builder);
		CaravanItems.register(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type));
		return type;
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	/** Wüstentiere stehen auf Sand statt auf Gras. */
	private static boolean onSand(EntityType<? extends Animal> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getBlockState(pos.below()).is(CaravanTags.DUNE_GROUND) && level.getRawBrightness(pos, 0) > 8;
	}

	private static boolean nightOnSand(EntityType<? extends Animal> type, LevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
		return level.getBlockState(pos.below()).is(CaravanTags.DUNE_GROUND);
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(LOAD_GIANT, LoadGiant.createAttributes());
		FabricDefaultAttributeRegistry.register(OSTRICH, Ostrich.createAttributes());
		FabricDefaultAttributeRegistry.register(JERBOA, Jerboa.createAttributes());
		FabricDefaultAttributeRegistry.register(JAR_CRAWLER, JarCrawler.createAttributes());
		FabricDefaultAttributeRegistry.register(SAND_SCORPION, SandScorpion.createAttributes());
		FabricDefaultAttributeRegistry.register(TRADER, Mob.createMobAttributes());
		for (EntityType<? extends Animal> type : List.of(LOAD_GIANT, OSTRICH))
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CaravanEntities::onSand);
		SpawnPlacements.register(JERBOA, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, CaravanEntities::nightOnSand);
		for (EntityType<? extends Monster> type : List.of(JAR_CRAWLER, SAND_SCORPION))
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
	}
}
