package de.derpvpclient.lostchapters.springs;

import de.derpvpclient.lostchapters.springs.entity.SpringEntities;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.function.Function;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** Items des Heiße-Quellen-Updates ohne eigenen Block. */
public final class SpringItems {
	private SpringItems() {}

	public static final Item RAW_TANUKI = register("raw_tanuki", Item::new, food(2, 0.3F));
	public static final Item COOKED_TANUKI = register("cooked_tanuki", Item::new, food(6, 0.7F));
	public static final Item TANUKI_SPAWN_EGG = register("tanuki_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(SpringEntities.TANUKI));

	private static Item.Properties food(int nutrition, float saturation) {
		return new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build());
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(SpringBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
