package de.derpvpclient.lostchapters.storm;

import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;

/** Items des Gewitter-Updates ohne eigenen Block. */
public final class StormItems {
	private StormItems() {}

	public static final Item PINE_DOOR = register("lightning_pine_door", p -> new DoubleHighBlockItem(StormBlocks.PINE.door, p.useBlockDescriptionPrefix()), new Item.Properties());
	public static final Item PINE_SIGN = register("lightning_pine_sign",
		p -> new StandingAndWallBlockItem(StormBlocks.PINE.sign, StormBlocks.PINE.wallSign, Direction.DOWN, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());
	public static final Item PINE_HANGING_SIGN = register("lightning_pine_hanging_sign",
		p -> new HangingSignItem(StormBlocks.PINE.hangingSign, StormBlocks.PINE.wallHangingSign, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());

	/** Funkenkern: das Herz des Kugelblitzes. Lädt die große Trommel und steckt in der Sturmlampe. */
	public static final Item SPARK_CORE = register("spark_core", Item::new, new Item.Properties());

	public static final Item RAW_BISON = food("raw_bison", 3, 0.3F);
	public static final Item COOKED_BISON = food("cooked_bison", 9, 0.8F);
	public static final Item RAW_MARMOT = food("raw_marmot", 2, 0.3F);
	public static final Item COOKED_MARMOT = food("cooked_marmot", 5, 0.6F);

	/** Donnerkeil: Beute des Donnergottes. 7 Schaden, 1,2 Angriffstempo. */
	public static final Item THUNDER_WEDGE = register("thunder_wedge", ThunderWedgeItem::new,
		new Item.Properties().sword(net.minecraft.world.item.ToolMaterial.DIAMOND, 3.0F, -2.8F).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC));

	private static Item food(String name, int nutrition, float saturation) {
		return register(name, Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(StormBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
