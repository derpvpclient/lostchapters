package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import de.derpvpclient.lostchapters.weather.entity.ThrownHailstone;
import de.derpvpclient.lostchapters.weather.item.TreeFrogBottleItem;
import de.derpvpclient.lostchapters.weather.item.CloudRocketItem;
import de.derpvpclient.lostchapters.weather.item.Umbrellas;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;

/** Items des Wetter-Updates ohne eigenen Block. */
public final class WeatherItems {
	private WeatherItems() {}

	/** Hagelkorn: liegt nur bei Hagel kurz auf dem Boden. Lässt sich werfen wie ein Schneeball, trifft aber härter. */
	public static final Item HAILSTONE = register("hailstone", ThrownHailstone.HailstoneItem::new, new Item.Properties().stacksTo(16));

	public static final Item RAW_VENISON = food("raw_venison", 3, 0.3F);
	public static final Item COOKED_VENISON = food("cooked_venison", 8, 0.8F);
	public static final Item RAW_FROG_LEGS = food("raw_frog_legs", 1, 0.2F);
	public static final Item COOKED_FROG_LEGS = food("cooked_frog_legs", 4, 0.5F);
	public static final Item TREE_FROG_BOTTLE = register("tree_frog_bottle", TreeFrogBottleItem::new, new Item.Properties().stacksTo(1));
	public static final Item ANTLERS = WeatherBlocks.ANTLERS.asItem();

	/** Regenschirme, je Wollfarbe einer. Aufgespannt, solange man sie in der Hand hält ({@link Umbrellas}). */
	public static final Map<DyeColor, Item> UMBRELLAS = umbrellas();

	public static final Item RAIN_ROCKET = rocket("rain_rocket", Front.RAIN);
	public static final Item COLD_ROCKET = rocket("cold_rocket", Front.COLD);
	public static final Item STORM_ROCKET = rocket("storm_rocket", Front.STORM);
	public static final Item CLEAR_ROCKET = rocket("clear_rocket", null);

	private static Map<DyeColor, Item> umbrellas() {
		Map<DyeColor, Item> map = new EnumMap<>(DyeColor.class);
		for (DyeColor color : DyeColor.values()) map.put(color, register(color.getSerializedName() + "_umbrella", Item::new, new Item.Properties().durability(250).repairable(ItemTags.WOOL)));
		return Collections.unmodifiableMap(map);
	}

	private static Item rocket(String name, @Nullable Front front) {
		return register(name, p -> new CloudRocketItem(front, p), new Item.Properties().stacksTo(16));
	}

	private static Item food(String name, int nutrition, float saturation) {
		return register(name, Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(WeatherBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
