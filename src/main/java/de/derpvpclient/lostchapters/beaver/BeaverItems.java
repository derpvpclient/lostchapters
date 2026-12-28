package de.derpvpclient.lostchapters.beaver;

import de.derpvpclient.lostchapters.beaver.entity.BeaverEntities;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.function.Function;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** Items des Biberfluss-Updates ohne eigenen Block. */
public final class BeaverItems {
	private BeaverItems() {}

	/** Unter Wasser angelegt wächst daraus eine Muschelbank. */
	public static final Item RAW_MUSSEL = register("raw_mussel", p -> new BlockItem(BeaverBlocks.MUSSEL_BED, p.useItemDescriptionPrefix()), food(1, 0.2F));
	public static final Item COOKED_MUSSEL = register("cooked_mussel", Item::new, food(4, 0.6F));
	public static final Item RAW_OTTER = register("raw_otter", Item::new, food(2, 0.3F));
	public static final Item COOKED_OTTER = register("cooked_otter", Item::new, food(6, 0.6F));
	public static final Item LOG_RAFT = register("log_raft", BoatItem::new, new Item.Properties().stacksTo(1).spawns(BeaverEntities.LOG_RAFT).dispensed(DispenseBehaviorIds.BOAT));
	public static final Item OTTER_SPAWN_EGG = register("otter_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(BeaverEntities.OTTER));

	private static Item.Properties food(int nutrition, float saturation) {
		return new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build());
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(BeaverBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
