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

	static void init() {}
}
