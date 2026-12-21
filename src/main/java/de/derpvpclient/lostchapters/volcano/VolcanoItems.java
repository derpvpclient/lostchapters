package de.derpvpclient.lostchapters.volcano;

import net.minecraft.core.Direction;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;

/** Items der Vulkaninseln ohne eigenen Block. */
public final class VolcanoItems {
	private VolcanoItems() {}

	public static final Item SULFUR = VolcanoBlocks.registerItem("sulfur", Item::new, new Item.Properties());
	/** Glutharz: fällt beim Entrinden vom Glutbaum ab. Daraus werden Glutfackeln. */
	public static final Item EMBER_RESIN = VolcanoBlocks.registerItem("ember_resin", Item::new, new Item.Properties());

	public static final Item EMBER_DOOR = VolcanoBlocks.registerItem("ember_door", p -> new DoubleHighBlockItem(VolcanoBlocks.EMBER.door, p.useBlockDescriptionPrefix()), new Item.Properties());
	public static final Item EMBER_SIGN = VolcanoBlocks.registerItem("ember_sign",
		p -> new StandingAndWallBlockItem(VolcanoBlocks.EMBER.sign, VolcanoBlocks.EMBER.wallSign, Direction.DOWN, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());
	public static final Item EMBER_HANGING_SIGN = VolcanoBlocks.registerItem("ember_hanging_sign",
		p -> new HangingSignItem(VolcanoBlocks.EMBER.hangingSign, VolcanoBlocks.EMBER.wallHangingSign, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());

	// Essen der Inseln: rohes Fleisch wird gebraten.
	public static final Item RAW_FLAMINGO = VolcanoBlocks.registerItem("raw_flamingo", Item::new, new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).build()));
	public static final Item COOKED_FLAMINGO = VolcanoBlocks.registerItem("cooked_flamingo", Item::new, new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(6).saturationModifier(0.6f).build()));
	public static final Item RAW_MONITOR = VolcanoBlocks.registerItem("raw_monitor", Item::new, new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(3).saturationModifier(0.3f).build()));
	public static final Item MONITOR_STEAK = VolcanoBlocks.registerItem("monitor_steak", Item::new, new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(8).saturationModifier(0.8f).build()));
	/** Die Schere des Lavakrebses ist schon gar, wenn sie abfällt. */
	public static final Item LAVA_CRAB_CLAW = VolcanoBlocks.registerItem("lava_crab_claw", Item::new, new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.6f).build()));

	public static final Item FLAMINGO_SPAWN_EGG = VolcanoBlocks.registerItem("flamingo_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(VolcanoEntities.FLAMINGO));
	public static final Item LAVA_CRAB_SPAWN_EGG = VolcanoBlocks.registerItem("lava_crab_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(VolcanoEntities.LAVA_CRAB));
	public static final Item MONITOR_SPAWN_EGG = VolcanoBlocks.registerItem("monitor_lizard_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(VolcanoEntities.MONITOR));

	public static final Item CRATER_LORD_SPAWN_EGG = VolcanoBlocks.registerItem("crater_lord_spawn_egg", net.minecraft.world.item.SpawnEggItem::new, new Item.Properties().spawns(VolcanoEntities.CRATER_LORD));
	public static final Item MAGMA_HAMMER = VolcanoBlocks.registerItem("magma_hammer", MagmaHammerItem::new,
		new Item.Properties().sword(net.minecraft.world.item.ToolMaterial.DIAMOND, 6.0F, -3.2F).fireResistant().rarity(net.minecraft.world.item.Rarity.EPIC));
	static void init() {}
}
