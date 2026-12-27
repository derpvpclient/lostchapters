package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.weather.entity.CloudRocket;
import de.derpvpclient.lostchapters.weather.entity.Deer;
import de.derpvpclient.lostchapters.weather.entity.DustDevil;
import de.derpvpclient.lostchapters.weather.entity.ThrownHailstone;
import de.derpvpclient.lostchapters.weather.entity.TreeFrog;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** Tiere, Staubteufel und Geschosse des Wetter-Updates. Beute und Spawns schreibt tools/weather-data.js. */
public final class WeatherEntities {
	private WeatherEntities() {}

	public static final EntityType<ThrownHailstone> HAILSTONE = register("hailstone",
		EntityType.Builder.<ThrownHailstone>of(ThrownHailstone::new, MobCategory.MISC).noLootTable().sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10));

	public static final EntityType<CloudRocket> CLOUD_ROCKET = register("cloud_rocket",
		EntityType.Builder.<CloudRocket>of(CloudRocket::new, MobCategory.MISC).noLootTable().sized(0.3F, 0.6F).clientTrackingRange(8).updateInterval(5));

	public static final EntityType<Deer> DEER = mob("deer", EntityType.Builder.of(Deer::new, MobCategory.CREATURE).sized(0.9F, 2.0F).eyeHeight(1.95F).clientTrackingRange(10));
	public static final EntityType<TreeFrog> TREE_FROG = mob("tree_frog", EntityType.Builder.of(TreeFrog::new, MobCategory.CREATURE).sized(0.4F, 0.35F).eyeHeight(0.28F).clientTrackingRange(8));
	public static final EntityType<DustDevil> DUST_DEVIL = mob("dust_devil", EntityType.Builder.of(DustDevil::new, MobCategory.MONSTER).sized(1.2F, 2.8F).eyeHeight(1.9F).clientTrackingRange(10).fireImmune());

	private static <T extends Mob> EntityType<T> mob(String name, EntityType.Builder<T> builder) {
		EntityType<T> type = register(name, builder);
		WeatherItems.register(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type));
		return type;
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	static void init() {
		FabricDefaultAttributeRegistry.register(DEER, Deer.createAttributes());
		FabricDefaultAttributeRegistry.register(TREE_FROG, TreeFrog.createAttributes());
		FabricDefaultAttributeRegistry.register(DUST_DEVIL, DustDevil.createAttributes());
	}
}
