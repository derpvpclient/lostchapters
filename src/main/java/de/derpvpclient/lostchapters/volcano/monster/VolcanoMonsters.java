package de.derpvpclient.lostchapters.volcano.monster;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;

/** Verbrannte Monster der Vulkaninseln. Spawns, Beute und Errungenschaft schreibt tools/volcano-worldgen.js. */
public final class VolcanoMonsters {
	private VolcanoMonsters() {}

	public static final EntityType<CharredZombie> CHARRED_ZOMBIE = register("charred_zombie",
		EntityType.Builder.of(CharredZombie::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.74F).clientTrackingRange(8).fireImmune());
	public static final EntityType<EmberSkeleton> EMBER_SKELETON = register("ember_skeleton",
		EntityType.Builder.of(EmberSkeleton::new, MobCategory.MONSTER).sized(0.6F, 1.99F).eyeHeight(1.74F).clientTrackingRange(8).fireImmune());
	public static final EntityType<MagmaCreeper> MAGMA_CREEPER = register("magma_creeper",
		EntityType.Builder.of(MagmaCreeper::new, MobCategory.MONSTER).sized(0.6F, 1.7F).clientTrackingRange(8).fireImmune());
	public static final EntityType<LavaSpider> LAVA_SPIDER = register("lava_spider",
		EntityType.Builder.of(LavaSpider::new, MobCategory.MONSTER).sized(1.4F, 0.9F).clientTrackingRange(8).fireImmune());

	private static <T extends Mob> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
		VolcanoBlocks.registerItem(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type));
		return type;
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(CHARRED_ZOMBIE, Zombie.createAttributes());
		FabricDefaultAttributeRegistry.register(EMBER_SKELETON, Skeleton.createAttributes());
		FabricDefaultAttributeRegistry.register(MAGMA_CREEPER, Creeper.createAttributes());
		FabricDefaultAttributeRegistry.register(LAVA_SPIDER, Spider.createAttributes());
		for (EntityType<? extends Monster> type : java.util.List.of(CHARRED_ZOMBIE, EMBER_SKELETON, MAGMA_CREEPER, LAVA_SPIDER))
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
	}
}
