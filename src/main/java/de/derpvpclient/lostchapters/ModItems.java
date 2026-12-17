package de.derpvpclient.lostchapters;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Alle Items des Mods. Ein neues Item = eine Zeile hier, dazu Textur und Name. */
public final class ModItems {
	private ModItems() {}

	public static final List<Item> CREATIVE = new ArrayList<>();

	public static final Item ALDER_DOOR = register("alder_door", p -> new DoubleHighBlockItem(ModBlocks.ALDER_DOOR, p.useBlockDescriptionPrefix()),
		new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));
	public static final Item ALDER_SIGN = register("alder_sign", p -> new StandingAndWallBlockItem(ModBlocks.ALDER_SIGN, ModBlocks.ALDER_WALL_SIGN, Direction.DOWN, p.useBlockDescriptionPrefix()),
		new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE).stacksTo(16).signText());
	public static final Item ALDER_HANGING_SIGN = register("alder_hanging_sign", p -> new HangingSignItem(ModBlocks.ALDER_HANGING_SIGN, ModBlocks.ALDER_WALL_HANGING_SIGN, p.useBlockDescriptionPrefix()),
		new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_HANGING_SIGNS).stacksTo(16).signText());

	public static final Item PEAT_BRICK = register("peat_brick", Item::new, new Item.Properties());
	public static final Item BOG_AMBER = register("bog_amber", Item::new, new Item.Properties());
	public static final Item CRANBERRIES = register("cranberries", p -> new BlockItem(ModBlocks.CRANBERRY_BUSH, p.useItemDescriptionPrefix()),
		new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2f).build()).compostable(ContextIntProviders.COMPOSTABLE_LOW));
	public static final Item CRANBERRY_PIE = register("cranberry_pie", Item::new,
		new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.4f).build()).compostable(ContextIntProviders.COMPOSTABLE_ALWAYS_ADD_ONE));

	static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
		CREATIVE.add(item);
		return item;
	}

	static void init() {}
}
