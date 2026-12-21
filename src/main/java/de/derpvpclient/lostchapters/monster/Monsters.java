package de.derpvpclient.lostchapters.monster;

import de.derpvpclient.lostchapters.Ids;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

/** Monster-Varianten für Moor und Küste. Spawns, Beute und Errungenschaften schreibt tools/monster-data.js. */
public final class Monsters {
	private Monsters() {}

	public static final List<Item> EGGS = new ArrayList<>();

	/** Eingesponnen: der Biss der Floßspinne. Langsamer laufen, kaum springen. */
	public static final Holder<MobEffect> WEBBED = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Ids.of("webbed"),
		new MobEffect(MobEffectCategory.HARMFUL, 0xD8C89A) {}
			.addAttributeModifier(Attributes.MOVEMENT_SPEED, Ids.of("effect.webbed"), -0.35, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
			.addAttributeModifier(Attributes.JUMP_STRENGTH, Ids.of("effect.webbed"), -0.6, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

	// Moor (die Moorleiche ist dort der Zombie).
	public static final EntityType<PeatSkeleton> PEAT_SKELETON = register("peat_skeleton",
		EntityType.Builder.of(PeatSkeleton::new, MobCategory.MONSTER).sized(0.6F, 1.99F).eyeHeight(1.74F).clientTrackingRange(8));
	public static final EntityType<MarshGasCreeper> MARSH_GAS_CREEPER = register("marsh_gas_creeper",
		EntityType.Builder.of(MarshGasCreeper::new, MobCategory.MONSTER).sized(0.6F, 1.7F).clientTrackingRange(8));
	public static final EntityType<RaftSpider> RAFT_SPIDER = register("raft_spider",
		EntityType.Builder.of(RaftSpider::new, MobCategory.MONSTER).sized(1.4F, 0.9F).clientTrackingRange(8));
	// Küste.
	public static final EntityType<BarnacleZombie> BARNACLE_ZOMBIE = register("barnacle_zombie",
		EntityType.Builder.of(BarnacleZombie::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.74F).clientTrackingRange(8));
	public static final EntityType<SaltSkeleton> SALT_SKELETON = register("salt_skeleton",
		EntityType.Builder.of(SaltSkeleton::new, MobCategory.MONSTER).sized(0.6F, 1.99F).eyeHeight(1.74F).clientTrackingRange(8));
	public static final EntityType<KelpCreeper> KELP_CREEPER = register("kelp_creeper",
		EntityType.Builder.of(KelpCreeper::new, MobCategory.MONSTER).sized(0.6F, 1.7F).clientTrackingRange(8));
	public static final EntityType<CliffSpider> CLIFF_SPIDER = register("cliff_spider",
		EntityType.Builder.of(CliffSpider::new, MobCategory.MONSTER).sized(1.4F, 0.9F).clientTrackingRange(8));

	private static <T extends Mob> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, Ids.of(name + "_spawn_egg"));
		EGGS.add(Registry.register(BuiltInRegistries.ITEM, itemKey, new SpawnEggItem(new Item.Properties().spawns(type).setId(itemKey))));
		return type;
	}

	public static void init() {
		FabricDefaultAttributeRegistry.register(PEAT_SKELETON, Skeleton.createAttributes());
		FabricDefaultAttributeRegistry.register(SALT_SKELETON, Skeleton.createAttributes());
		FabricDefaultAttributeRegistry.register(MARSH_GAS_CREEPER, Creeper.createAttributes());
		FabricDefaultAttributeRegistry.register(KELP_CREEPER, Creeper.createAttributes());
		FabricDefaultAttributeRegistry.register(RAFT_SPIDER, Spider.createAttributes());
		FabricDefaultAttributeRegistry.register(CLIFF_SPIDER, CliffSpider.createAttributes());
		FabricDefaultAttributeRegistry.register(BARNACLE_ZOMBIE, BarnacleZombie.createAttributes());
		for (EntityType<? extends Monster> type : List.of(PEAT_SKELETON, SALT_SKELETON, MARSH_GAS_CREEPER, KELP_CREEPER, RAFT_SPIDER, CLIFF_SPIDER, BARNACLE_ZOMBIE)) {
			spawnOnGround(type);
		}
		// Spawn-Eier in die Reiter ihrer Gegend: die ersten drei gehören ins Moor, der Rest an die Küste.
		de.derpvpclient.lostchapters.ModItems.CREATIVE.addAll(EGGS.subList(0, 3));
		de.derpvpclient.lostchapters.coast.CoastBlocks.CREATIVE.addAll(EGGS.subList(3, EGGS.size()));
	}

	private static <T extends Monster> void spawnOnGround(EntityType<T> type) {
		SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
	}
}
