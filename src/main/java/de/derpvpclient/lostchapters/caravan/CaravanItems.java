package de.derpvpclient.lostchapters.caravan;

import de.derpvpclient.lostchapters.caravan.item.SandSailerItem;
import de.derpvpclient.lostchapters.caravan.item.StingerWhipItem;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.component.Consumables;

/** Items des Karawanen-Updates ohne eigenen Block. */
public final class CaravanItems {
	private CaravanItems() {}

	public static final Item DATE_PALM_DOOR = register("date_palm_door", p -> new DoubleHighBlockItem(CaravanBlocks.DATE_PALM.door, p.useBlockDescriptionPrefix()), new Item.Properties());
	public static final Item DATE_PALM_SIGN = register("date_palm_sign",
		p -> new StandingAndWallBlockItem(CaravanBlocks.DATE_PALM.sign, CaravanBlocks.DATE_PALM.wallSign, Direction.DOWN, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());
	public static final Item DATE_PALM_HANGING_SIGN = register("date_palm_hanging_sign",
		p -> new HangingSignItem(CaravanBlocks.DATE_PALM.hangingSign, CaravanBlocks.DATE_PALM.wallHangingSign, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());

	/** Datteln: wenig Sättigung, aber in der halben Zeit gegessen. */
	public static final Item DATES = register("dates", Item::new, new Item.Properties()
		.food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build(), Consumables.defaultFood().consumeSeconds(0.8F).build()));
	public static final Item RAW_GIANT_HAUNCH = food("raw_giant_haunch", 5, 0.3F);
	public static final Item COOKED_GIANT_HAUNCH = food("cooked_giant_haunch", 12, 0.9F);
	public static final Item RAW_OSTRICH = food("raw_ostrich", 3, 0.3F);
	public static final Item COOKED_OSTRICH = food("cooked_ostrich", 8, 0.7F);
	public static final Item RAW_JERBOA = food("raw_jerboa", 2, 0.2F);
	public static final Item COOKED_JERBOA = food("cooked_jerboa", 5, 0.5F);
	public static final Item FRIED_OSTRICH_EGG = food("fried_ostrich_egg", 7, 0.6F);

	public static final Item SCORPION_STINGER = register("scorpion_stinger", Item::new, new Item.Properties());
	public static final Item SCORPION_TAIL = register("scorpion_tail", Item::new, new Item.Properties());
	/** Schleusenkurbel: liegt in einem der Krüge im Lager unter der Stadt. */
	public static final Item SLUICE_CRANK = register("sluice_crank", Item::new, new Item.Properties().stacksTo(1));
	public static final Item STINGER_WHIP = register("stinger_whip", StingerWhipItem::new, StingerWhipItem.properties());
	public static final Item SAND_SAILER = register("sand_sailer", SandSailerItem::new, new Item.Properties().stacksTo(1));

	private static Item food(String name, int nutrition, float saturation) {
		return register(name, Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(CaravanBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
