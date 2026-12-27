package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import de.derpvpclient.lostchapters.weather.entity.ThrownHailstone;
import java.util.function.Function;
import net.minecraft.world.item.Item;

/** Items des Wetter-Updates ohne eigenen Block. */
public final class WeatherItems {
	private WeatherItems() {}

	/** Hagelkorn: liegt nur bei Hagel kurz auf dem Boden. Lässt sich werfen wie ein Schneeball, trifft aber härter. */
	public static final Item HAILSTONE = register("hailstone", ThrownHailstone.HailstoneItem::new, new Item.Properties().stacksTo(16));

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(WeatherBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
