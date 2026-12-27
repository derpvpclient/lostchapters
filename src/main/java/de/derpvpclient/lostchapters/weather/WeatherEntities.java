package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.weather.entity.ThrownHailstone;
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

	private static <T extends Mob> EntityType<T> mob(String name, EntityType.Builder<T> builder) {
		EntityType<T> type = register(name, builder);
		WeatherItems.register(name + "_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(type));
		return type;
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Ids.of(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	static void init() {}
}
