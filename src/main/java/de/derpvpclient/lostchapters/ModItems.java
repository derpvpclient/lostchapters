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

	// Kapitel 1: Tiere, Fleisch und Moorgerichte. Rohes Fleisch muss man braten, Gerichte sind aufwendiger und sättigen besser.
	public static final Item ALDER_BARK = register("alder_bark", Item::new, new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW));
	public static final Item CRANE_FEATHER = register("crane_feather", Item::new, new Item.Properties());
	public static final Item BEAVER_PELT = register("beaver_pelt", Item::new, new Item.Properties());
	public static final Item RAW_CRANE = register("raw_crane", Item::new, new Item.Properties().food(food(2, 0.3f)));
	public static final Item COOKED_CRANE = register("cooked_crane", Item::new, new Item.Properties().food(food(6, 0.6f)));
	public static final Item RAW_BEAVER = register("raw_beaver", Item::new, new Item.Properties().food(food(3, 0.3f)));
	public static final Item COOKED_BEAVER = register("cooked_beaver", Item::new, new Item.Properties().food(food(6, 0.7f)));
	public static final Item CRANE_WITH_CRANBERRY_SAUCE = register("crane_with_cranberry_sauce", Item::new,
		new Item.Properties().stacksTo(16).food(food(8, 0.7f)));
	public static final Item BOG_STEW = register("bog_stew", Item::new,
		new Item.Properties().stacksTo(1).food(food(12, 0.7f)).usingConvertsTo(net.minecraft.world.item.Items.BOWL));
	public static final Item BRONZE_FIBULA = register("bronze_fibula", Item::new, new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON));
	public static final Item SCHRAT_ROOT = register("schrat_root", de.derpvpclient.lostchapters.item.SchratRootItem::new, new Item.Properties());
	public static final Item BOG_BOOTS = register("bog_boots", Item::new,
		new Item.Properties().humanoidArmor(ModArmor.BEAVER_PELT, net.minecraft.world.item.equipment.ArmorType.BOOTS));
	public static final Item BOG_BODY_SPAWN_EGG = register("bog_body_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(ModEntities.BOG_BODY));
	public static final Item BOG_SCHRAT_SPAWN_EGG = register("bog_schrat_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(ModEntities.BOG_SCHRAT));
	public static final Item HEART_OF_THE_BOG = register("heart_of_the_bog", de.derpvpclient.lostchapters.item.HeartOfTheBogItem::new,
		new Item.Properties().stacksTo(1).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC));
	public static final Item BOG_WARDEN_SPAWN_EGG = register("bog_warden_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(ModEntities.BOG_WARDEN));
	public static final Item WISP_EMBER = register("wisp_ember", Item::new, new Item.Properties());
	public static final Item WISP_IN_A_BOTTLE = register("wisp_in_a_bottle", de.derpvpclient.lostchapters.item.WispBottleItem::new, new Item.Properties().stacksTo(1));
	public static final Item WISP_SPAWN_EGG = register("wisp_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(ModEntities.WISP));
	public static final Item CRANE_SPAWN_EGG = register("crane_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(ModEntities.CRANE));
	public static final Item BEAVER_SPAWN_EGG = register("beaver_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(ModEntities.BEAVER));

	// Neue Moorvögel: Birkhuhn zum Braten, Eule und Libelle nur zum Anschauen.
	public static final Item RAW_GROUSE = register("raw_grouse", Item::new, new Item.Properties().food(food(2, 0.3f)));
	public static final Item COOKED_GROUSE = register("cooked_grouse", Item::new, new Item.Properties().food(food(6, 0.7f)));
	public static final Item GROUSE_WITH_MUSHROOMS = register("grouse_with_mushrooms", Item::new,
		new Item.Properties().stacksTo(1).food(food(11, 0.8f)).usingConvertsTo(net.minecraft.world.item.Items.BOWL));
	public static final Item OWL_SPAWN_EGG = register("owl_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(ModEntities.OWL));
	public static final Item BLACK_GROUSE_SPAWN_EGG = register("black_grouse_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(ModEntities.BLACK_GROUSE));
	public static final Item DRAGONFLY_SPAWN_EGG = register("dragonfly_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(ModEntities.DRAGONFLY));

	private static FoodProperties food(int nutrition, float saturation) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
	}

	static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Ids.of(name));
		Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(props.setId(key)));
		CREATIVE.add(item);
		return item;
	}

	static void init() {}
}
