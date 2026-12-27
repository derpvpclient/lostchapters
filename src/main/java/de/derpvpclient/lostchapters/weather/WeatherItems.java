package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import de.derpvpclient.lostchapters.weather.entity.ThrownHailstone;
import de.derpvpclient.lostchapters.weather.item.TreeFrogBottleItem;
import java.util.function.Function;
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

	private static Item food(String name, int nutrition, float saturation) {
		return register(name, Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(WeatherBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
