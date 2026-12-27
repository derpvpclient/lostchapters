package de.derpvpclient.lostchapters.storm;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.storm.entity.BallLightning;
import de.derpvpclient.lostchapters.storm.entity.Marmot;
import de.derpvpclient.lostchapters.storm.entity.StormBison;
import de.derpvpclient.lostchapters.storm.entity.StormMonsters.StormCreeper;
import de.derpvpclient.lostchapters.storm.entity.StormMonsters.StormSkeleton;
import de.derpvpclient.lostchapters.storm.entity.StormMonsters.StormSpider;
import de.derpvpclient.lostchapters.storm.entity.StormMonsters.StormZombie;
import de.derpvpclient.lostchapters.storm.entity.StormResearcher;
import de.derpvpclient.lostchapters.storm.entity.StormEffect;
import de.derpvpclient.lostchapters.storm.entity.TempleGuard;
import de.derpvpclient.lostchapters.storm.entity.ThrownWedge;
import de.derpvpclient.lostchapters.storm.entity.ThunderGod;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;

/** Tiere, Gegner und Forscher des Gewitter-Updates. Modelle in client/storm, Beute und Spawns in tools/storm-worldgen.js. */
public final class StormEntities {
	private StormEntities() {}

	public static final EntityType<StormBison> BISON = mob("storm_bison", EntityType.Builder.of(StormBison::new, MobCategory.CREATURE).sized(1.5F, 1.8F).eyeHeight(1.3F).clientTrackingRange(10));
	public static final EntityType<Marmot> MARMOT = mob("marmot", EntityType.Builder.of(Marmot::new, MobCategory.CREATURE).sized(0.5F, 0.6F).eyeHeight(0.45F).clientTrackingRange(8));
	public static final EntityType<BallLightning> BALL_LIGHTNING = mob("ball_lightning", EntityType.Builder.of(BallLightning::new, MobCategory.MONSTER).sized(0.7F, 0.7F).eyeHeight(0.35F).clientTrackingRange(8).fireImmune());
	public static final EntityType<TempleGuard> TEMPLE_GUARD = mob("temple_guard", EntityType.Builder.of(TempleGuard::new, MobCategory.MONSTER).sized(0.9F, 2.2F).eyeHeight(1.9F).clientTrackingRange(10).fireImmune());
	public static final EntityType<StormZombie> STORM_ZOMBIE = mob("storm_zombie", EntityType.Builder.of(StormZombie::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.74F).clientTrackingRange(8));
	public static final EntityType<StormSkeleton> STORM_SKELETON = mob("storm_skeleton", EntityType.Builder.of(StormSkeleton::new, MobCategory.MONSTER).sized(0.6F, 1.99F).eyeHeight(1.74F).clientTrackingRange(8));
	public static final EntityType<StormCreeper> STORM_CREEPER = mob("storm_creeper", EntityType.Builder.of(StormCreeper::new, MobCategory.MONSTER).sized(0.6F, 1.7F).clientTrackingRange(8));
	public static final EntityType<StormSpider> STORM_SPIDER = mob("storm_spider", EntityType.Builder.of(StormSpider::new, MobCategory.MONSTER).sized(1.4F, 0.9F).clientTrackingRange(8));
	public static final EntityType<StormResearcher> RESEARCHER = mob("storm_researcher", EntityType.Builder.of(StormResearcher::new, MobCategory.MISC).sized(0.6F, 1.95F).eyeHeight(1.62F).clientTrackingRange(10));

	public static final EntityType<ThunderGod> THUNDER_GOD = mob("thunder_god", EntityType.Builder.of(ThunderGod::new, MobCategory.MONSTER).sized(2.4F, 4.8F).eyeHeight(4.0F).clientTrackingRange(16).fireImmune());
	public static final EntityType<StormEffect> EFFECT = register("storm_effect", EntityType.Builder.<StormEffect>of(StormEffect::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(16).updateInterval(20).noSave().noSummon().fireImmune());
	public static final EntityType<ThrownWedge> THROWN_WEDGE = register("thrown_wedge", EntityType.Builder.<ThrownWedge>of(ThrownWedge::new, MobCategory.MISC).sized(0.4F, 0.4F).clientTrackingRange(8).updateInterval(2).noSave().noSummon().fireImmune());

	private static <T extends Mob> EntityType<T> mob(String name, EntityType.Builder<T> builder) {
		EntityType<T> type = register(name, builder);
		StormItems.register(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type));
		return type;
	}

	static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	static void init() {
		ThunderGod.init();
		FabricDefaultAttributeRegistry.register(THUNDER_GOD, ThunderGod.createAttributes());
		FabricDefaultAttributeRegistry.register(BISON, StormBison.createAttributes());
		FabricDefaultAttributeRegistry.register(MARMOT, Marmot.createAttributes());
		FabricDefaultAttributeRegistry.register(BALL_LIGHTNING, BallLightning.createAttributes());
		FabricDefaultAttributeRegistry.register(TEMPLE_GUARD, TempleGuard.createAttributes());
		FabricDefaultAttributeRegistry.register(STORM_ZOMBIE, Zombie.createAttributes());
		FabricDefaultAttributeRegistry.register(STORM_SKELETON, Skeleton.createAttributes());
		FabricDefaultAttributeRegistry.register(STORM_CREEPER, Creeper.createAttributes());
		FabricDefaultAttributeRegistry.register(STORM_SPIDER, Spider.createAttributes());
		FabricDefaultAttributeRegistry.register(RESEARCHER, Mob.createMobAttributes());
		for (EntityType<? extends Animal> type : List.of(BISON, MARMOT))
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
		for (EntityType<? extends Monster> type : List.of(STORM_ZOMBIE, STORM_SKELETON, STORM_CREEPER, STORM_SPIDER, TEMPLE_GUARD))
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
		SpawnPlacements.register(BALL_LIGHTNING, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BallLightning::checkSpawnRules);
	}
}
