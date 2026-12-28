package de.derpvpclient.lostchapters.silkwood;

import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;

/** Items des End-Updates ohne eigenen Block, die von mehreren Teilen gebraucht werden. */
public final class SilkItems {
	private SilkItems() {}

	public static final Item MOONWOOD_DOOR = register("moonwood_door", p -> new DoubleHighBlockItem(SilkBlocks.MOONWOOD.door, p.useBlockDescriptionPrefix()), new Item.Properties());
	public static final Item MOONWOOD_SIGN = register("moonwood_sign",
		p -> new StandingAndWallBlockItem(SilkBlocks.MOONWOOD.sign, SilkBlocks.MOONWOOD.wallSign, Direction.DOWN, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());
	public static final Item MOONWOOD_HANGING_SIGN = register("moonwood_hanging_sign",
		p -> new HangingSignItem(SilkBlocks.MOONWOOD.hangingSign, SilkBlocks.MOONWOOD.wallHangingSign, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());

	/** Mondseide: von Seidenraupen, Fadenspinnern und Kokons. */
	public static final Item MOON_SILK = register("moon_silk", Item::new, new Item.Properties());
	/** Käferpanzer: Rüstungsplatte einer leeren Hülle. */
	public static final Item BEETLE_PLATE = register("beetle_plate", Item::new, new Item.Properties());

	public static Item food(String name, int nutrition, float saturation) {
		return register(name, Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(SilkBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
