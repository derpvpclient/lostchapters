package de.derpvpclient.lostchapters.crow;

import de.derpvpclient.lostchapters.crow.entity.CrowEntities;
import de.derpvpclient.lostchapters.crow.item.ScarecrowItem;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.function.Function;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.core.component.DataComponents;

/** Items des Krähenfelder-Updates ohne eigenen Block. */
public final class CrowItems {
	private CrowItems() {}

	public static final Item SCARECROW = register("scarecrow", ScarecrowItem::new, new Item.Properties().stacksTo(16));
	/** Mit Hut halten Krähen den Träger für harmlos, und der Strohmann erkennt ihn erst aus der Nähe. */
	public static final Item STRAW_HAT = register("straw_hat", Item::new, new Item.Properties().stacksTo(1)
		.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER).setDamageOnHurt(false).build())
		.loweredMobVisibility(CrowEntities.STRAWMAN_KEY));
	public static final Item RAW_CROW = register("raw_crow", Item::new, food(1, 0.3F));
	public static final Item COOKED_CROW = register("cooked_crow", Item::new, food(5, 0.6F));
	public static final Item CROW_SPAWN_EGG = register("crow_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CrowEntities.CROW));
	public static final Item STRAWMAN_SPAWN_EGG = register("strawman_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CrowEntities.STRAWMAN));

	private static Item.Properties food(int nutrition, float saturation) {
		return new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build());
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(CrowBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
