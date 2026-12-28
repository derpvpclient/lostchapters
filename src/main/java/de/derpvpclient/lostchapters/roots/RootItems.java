package de.derpvpclient.lostchapters.roots;

import de.derpvpclient.lostchapters.roots.entity.RootEntities;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.StandingAndWallBlockItem;

/** Items des Wurzelhöhlen-Updates ohne eigenen Block. */
public final class RootItems {
	private RootItems() {}

	public static final Item ROOTWOOD_DOOR = register("rootwood_door", p -> new DoubleHighBlockItem(RootBlocks.ROOT.door, p.useBlockDescriptionPrefix()), new Item.Properties());
	public static final Item ROOTWOOD_SIGN = register("rootwood_sign",
		p -> new StandingAndWallBlockItem(RootBlocks.ROOT.sign, RootBlocks.ROOT.wallSign, Direction.DOWN, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());
	public static final Item ROOTWOOD_HANGING_SIGN = register("rootwood_hanging_sign",
		p -> new HangingSignItem(RootBlocks.ROOT.hangingSign, RootBlocks.ROOT.wallHangingSign, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());

	/** Engerling: Leckerbissen für Maulwürfe, zur Not auch für Spieler. */
	public static final Item GRUB = register("grub", Item::new, food(1, 0.1F));
	public static final Item COOKED_GRUB = register("cooked_grub", Item::new, food(3, 0.4F));
	public static final Item RAW_MOLE = register("raw_mole", Item::new, food(2, 0.3F));
	public static final Item COOKED_MOLE = register("cooked_mole", Item::new, food(5, 0.6F));
	public static final Item MOLE_SPAWN_EGG = register("mole_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(RootEntities.MOLE));
	public static final Item EMBER_BEETLE_SPAWN_EGG = register("ember_beetle_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(RootEntities.EMBER_BEETLE));
	public static final Item ROOT_SPIDER_SPAWN_EGG = register("root_spider_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(RootEntities.ROOT_SPIDER));

	private static Item.Properties food(int nutrition, float saturation) {
		return new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build());
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(RootBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
