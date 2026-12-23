package de.derpvpclient.lostchapters.shroom;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.ModItems;
import de.derpvpclient.lostchapters.shroom.entity.MorelLurker;
import de.derpvpclient.lostchapters.shroom.entity.Mushling;
import de.derpvpclient.lostchapters.shroom.entity.Puffroller;
import de.derpvpclient.lostchapters.shroom.entity.Veilcap;
import java.util.List;
import java.util.function.Function;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Bewohner und Monster des Riesenpilzwalds. Beute, Handel, Spawns, Rezepte und Errungenschaften schreibt tools/shroom-mobs.js,
 * die Texturen tools/shroom-textures.js. Modelle in client/shroom.
 */
public final class ShroomMobs {
	private ShroomMobs() {}

	public static final SoundEvent MUSHLING_AMBIENT = sound("mushling.ambient");
	public static final SoundEvent MUSHLING_YES = sound("mushling.yes");
	public static final SoundEvent MUSHLING_NO = sound("mushling.no");
	public static final SoundEvent MUSHLING_HIDE = sound("mushling.hide");
	public static final SoundEvent MUSHLING_HURT = sound("mushling.hurt");
	public static final SoundEvent MUSHLING_DEATH = sound("mushling.death");
	public static final SoundEvent PUFFROLLER_AMBIENT = sound("puffroller.ambient");
	public static final SoundEvent PUFFROLLER_WINDUP = sound("puffroller.windup");
	public static final SoundEvent PUFFROLLER_ROLL = sound("puffroller.roll");
	public static final SoundEvent PUFFROLLER_CRASH = sound("puffroller.crash");
	public static final SoundEvent PUFFROLLER_HURT = sound("puffroller.hurt");
	public static final SoundEvent PUFFROLLER_DEATH = sound("puffroller.death");
	public static final SoundEvent MOREL_LURKER_AMBIENT = sound("morel_lurker.ambient");
	public static final SoundEvent MOREL_LURKER_TREMBLE = sound("morel_lurker.tremble");
	public static final SoundEvent MOREL_LURKER_EMERGE = sound("morel_lurker.emerge");
	public static final SoundEvent MOREL_LURKER_HURT = sound("morel_lurker.hurt");
	public static final SoundEvent MOREL_LURKER_DEATH = sound("morel_lurker.death");
	public static final SoundEvent VEILCAP_AMBIENT = sound("veilcap.ambient");
	public static final SoundEvent VEILCAP_CLOSE = sound("veilcap.close");
	public static final SoundEvent VEILCAP_PUFF = sound("veilcap.puff");
	public static final SoundEvent VEILCAP_HURT = sound("veilcap.hurt");
	public static final SoundEvent VEILCAP_DEATH = sound("veilcap.death");

	// Nicht breiter als 0.6: Mehr passt mittig nicht am offenen Türblatt vorbei.
	public static final EntityType<Mushling> MUSHLING = entity("mushling",
		EntityType.Builder.of(Mushling::new, MobCategory.MISC).sized(0.6F, 1.2F).eyeHeight(0.75F).clientTrackingRange(10));
	public static final EntityType<Puffroller> PUFFROLLER = entity("puffroller",
		EntityType.Builder.of(Puffroller::new, MobCategory.MONSTER).sized(0.9F, 0.95F).eyeHeight(0.55F).clientTrackingRange(8));
	public static final EntityType<MorelLurker> MOREL_LURKER = entity("morel_lurker",
		EntityType.Builder.of(MorelLurker::new, MobCategory.MONSTER).sized(0.7F, 1.75F).eyeHeight(0.8F).clientTrackingRange(8));
	public static final EntityType<Veilcap> VEILCAP = entity("veilcap",
		EntityType.Builder.of(Veilcap::new, MobCategory.MONSTER).sized(0.8F, 1.0F).eyeHeight(0.5F).clientTrackingRange(8));
	public static final EntityType<SporePouchItem.Thrown> SPORE_POUCH_PROJECTILE = entity("spore_pouch",
		EntityType.Builder.<SporePouchItem.Thrown>of(SporePouchItem.Thrown::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

	public static final Item RAW_PUFFBALL = item("raw_puffball", Item::new, food(2, 0.3F));
	public static final Item COOKED_PUFFBALL = item("cooked_puffball", Item::new, food(6, 0.6F));
	public static final Item SPORE_POUCH = item("spore_pouch", SporePouchItem::new, new Item.Properties().stacksTo(16));
	public static final Item MUSHLING_SPAWN_EGG = egg("mushling", MUSHLING);
	public static final Item PUFFROLLER_SPAWN_EGG = egg("puffroller", PUFFROLLER);
	public static final Item MOREL_LURKER_SPAWN_EGG = egg("morel_lurker", MOREL_LURKER);
	public static final Item VEILCAP_SPAWN_EGG = egg("veilcap", VEILCAP);

	/** Sporenwolke von Schleierling und Sporenbeutel. Pilzwesen sind immun gegen Gift (Tag immune_to_poison). */
	public static void sporeCloud(ServerLevel level, Vec3 pos, @Nullable LivingEntity owner, boolean slow) {
		AreaEffectCloud cloud = new AreaEffectCloud(level, pos.x, pos.y, pos.z);
		cloud.setOwner(owner);
		cloud.setRadius(2.2F);
		cloud.setWaitTime(8);
		cloud.setDuration(70);
		cloud.addEffect(new MobEffectInstance(MobEffects.POISON, 80));
		if (slow) cloud.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 1));
		level.addFreshEntity(cloud);
	}

	private static SoundEvent sound(String name) {
		var id = Ids.of("entity." + name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	private static <T extends Entity> EntityType<T> entity(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static Item.Properties food(int nutrition, float saturation) {
		return new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build());
	}

	private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
	}

	private static Item egg(String name, EntityType<?> type) {
		return item(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type));
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(MUSHLING, Mushling.createAttributes());
		FabricDefaultAttributeRegistry.register(PUFFROLLER, Puffroller.createAttributes());
		FabricDefaultAttributeRegistry.register(MOREL_LURKER, MorelLurker.createAttributes());
		FabricDefaultAttributeRegistry.register(VEILCAP, Veilcap.createAttributes());
		for (EntityType<? extends Monster> type : List.of(PUFFROLLER, MOREL_LURKER, VEILCAP))
			SpawnPlacements.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("mushroom_house"), MushroomHouseFeature.CODEC);
		// Das Essen steht automatisch im Essens-Reiter.
		ModItems.CREATIVE.addAll(List.of(SPORE_POUCH, MUSHLING_SPAWN_EGG, PUFFROLLER_SPAWN_EGG, MOREL_LURKER_SPAWN_EGG, VEILCAP_SPAWN_EGG));
	}
}
