package de.derpvpclient.lostchapters.coast;

import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Items von Kapitel 2. Ein neues Item = eine Zeile hier, dazu Textur und Name. */
public final class CoastItems {
	private CoastItems() {}

	public static final Item DRIFTWOOD_DOOR = door(CoastBlocks.DRIFTWOOD);
	public static final Item DRIFTWOOD_SIGN = sign(CoastBlocks.DRIFTWOOD);
	public static final Item DRIFTWOOD_HANGING_SIGN = hangingSign(CoastBlocks.DRIFTWOOD);
	public static final Item TAMARISK_DOOR = door(CoastBlocks.TAMARISK);
	public static final Item TAMARISK_SIGN = sign(CoastBlocks.TAMARISK);
	public static final Item TAMARISK_HANGING_SIGN = hangingSign(CoastBlocks.TAMARISK);


	// Tiere und Essen. Werte an Vanilla ausgerichtet: Hering wie Kabeljau, Gans zwischen Hähnchen und Steak, Watvogel wie Kaninchen.
	public static final Item RAW_HERRING = register("raw_herring", Item::new, new Item.Properties().food(food(2, 0.1f)));
	public static final Item COOKED_HERRING = register("cooked_herring", Item::new, new Item.Properties().food(food(5, 0.6f)));
	public static final Item RAW_GOOSE = register("raw_goose", Item::new, new Item.Properties().food(food(3, 0.3f)));
	public static final Item ROAST_GOOSE = register("roast_goose", Item::new, new Item.Properties().food(food(7, 0.77f)));
	public static final Item RAW_WADER = register("raw_wader", Item::new, new Item.Properties().food(food(2, 0.3f)));
	public static final Item COOKED_WADER = register("cooked_wader", Item::new, new Item.Properties().food(food(5, 0.6f)));
	public static final Item GOOSE_DOWN = register("goose_down", Item::new, new Item.Properties());
	// Küche: aus rohen Zutaten werden Gerichte. Die aufwendigen schlagen Vanilla-Spitzenessen, brauchen aber Küste, Feld und Moor.
	public static final Item RAW_CRAB = register("raw_crab", Item::new, new Item.Properties().food(food(1, 0.3f)));
	public static final Item COOKED_CRAB = register("cooked_crab", Item::new, new Item.Properties().food(food(3, 0.6f)));
	public static final Item SEASHELL = register("seashell", Item::new, new Item.Properties());
	public static final Item GULL_FEATHER = register("gull_feather", Item::new, new Item.Properties());
	public static final Item GULL_SPAWN_EGG = register("gull_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.GULL));
	public static final Item HERMIT_CRAB_SPAWN_EGG = register("hermit_crab_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.HERMIT_CRAB));
	public static final Item LANTERN_MAN_SPAWN_EGG = register("lantern_man_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.LANTERN_MAN));
	public static final Item STORM_HORN = register("storm_horn", StormHornItem::new, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC));
	/** Sturmanker: Beute vom Sturmwächter. Schwer, langsam und hart. */
	public static final Item STORM_ANCHOR = register("storm_anchor", StormAnchorItem::new,
		new Item.Properties().sword(net.minecraft.world.item.ToolMaterial.DIAMOND, 5.0F, -3.1F).rarity(net.minecraft.world.item.Rarity.EPIC));
	public static final Item STORM_WARDEN_SPAWN_EGG = register("storm_warden_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.STORM_WARDEN));
	// Aus den Prielen.
	public static final Item JELLY = register("jelly", Item::new, new Item.Properties());
	public static final Item RAW_EEL = register("raw_eel", Item::new, new Item.Properties().food(food(2, 0.2f)));
	/** Gebratener Aal: sättigt fast wie Steak. */
	public static final Item SMOKED_EEL = register("smoked_eel", Item::new, new Item.Properties().food(food(7, 0.75f)));
	public static final Item FIRE_JELLYFISH_BUCKET = bucket("fire_jellyfish_bucket", CoastEntities.FIRE_JELLYFISH);
	public static final Item SEAHORSE_BUCKET = bucket("seahorse_bucket", CoastEntities.SEAHORSE);
	public static final Item RAW_PLAICE = register("raw_plaice", Item::new, new Item.Properties().food(food(2, 0.1f)));
	public static final Item COOKED_PLAICE = register("cooked_plaice", Item::new, new Item.Properties().food(food(6, 0.6f)));
	public static final Item RAW_PIKE = register("raw_pike", Item::new, new Item.Properties().food(food(2, 0.1f)));
	public static final Item COOKED_PIKE = register("cooked_pike", Item::new, new Item.Properties().food(food(6, 0.8f)));
	public static final Item RAW_CARP = register("raw_carp", Item::new, new Item.Properties().food(food(2, 0.1f)));
	public static final Item COOKED_CARP = register("cooked_carp", Item::new, new Item.Properties().food(food(5, 0.6f)));
	public static final Item PIKE_BUCKET = bucket("pike_bucket", CoastEntities.PIKE);
	public static final Item CARP_BUCKET = bucket("carp_bucket", CoastEntities.CARP);
	public static final Item PIKE_SPAWN_EGG = register("pike_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.PIKE));
	public static final Item CARP_SPAWN_EGG = register("carp_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.CARP));
	public static final Item HERRING_BUCKET = bucket("herring_bucket", CoastEntities.HERRING);
	public static final Item PLAICE_BUCKET = bucket("plaice_bucket", CoastEntities.PLAICE);
	public static final Item HERRING_SPAWN_EGG = register("herring_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.HERRING));
	public static final Item PLAICE_SPAWN_EGG = register("plaice_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.PLAICE));
	public static final Item FIRE_JELLYFISH_SPAWN_EGG = register("fire_jellyfish_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.FIRE_JELLYFISH));
	public static final Item TIDAL_EEL_SPAWN_EGG = register("tidal_eel_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.TIDAL_EEL));
	public static final Item SEAHORSE_SPAWN_EGG = register("seahorse_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.SEAHORSE));
	public static final Item SEAL_SPAWN_EGG = register("seal_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.SEAL));
	public static final Item OYSTERCATCHER_SPAWN_EGG = register("oystercatcher_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.OYSTERCATCHER));
	public static final Item BRENT_GOOSE_SPAWN_EGG = register("brent_goose_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(CoastEntities.BRENT_GOOSE));

	private static FoodProperties food(int nutrition, float saturation) {
		return new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build();
	}

	private static Item bucket(String name, net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type) {
		return register(name, p -> new net.minecraft.world.item.MobBucketItem(type, net.minecraft.world.level.material.Fluids.WATER, net.minecraft.sounds.SoundEvents.BUCKET_EMPTY_FISH, p),
			new Item.Properties().stacksTo(1).component(net.minecraft.core.component.DataComponents.BUCKET_ENTITY_DATA, net.minecraft.world.item.component.CustomData.EMPTY));
	}

	private static Item door(CoastBlocks.WoodSet w) {
		return register(w.name + "_door", p -> new DoubleHighBlockItem(w.door, p.useBlockDescriptionPrefix()),
			new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));
	}

	private static Item sign(CoastBlocks.WoodSet w) {
		return register(w.name + "_sign", p -> new StandingAndWallBlockItem(w.sign, w.wallSign, Direction.DOWN, p.useBlockDescriptionPrefix()),
			new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE).stacksTo(16).signText());
	}

	private static Item hangingSign(CoastBlocks.WoodSet w) {
		return register(w.name + "_hanging_sign", p -> new HangingSignItem(w.hangingSign, w.wallHangingSign, p.useBlockDescriptionPrefix()),
			new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_HANGING_SIGNS).stacksTo(16).signText());
	}

	static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return CoastBlocks.registerItem(name, factory, props);
	}

	static void init() {}
}
