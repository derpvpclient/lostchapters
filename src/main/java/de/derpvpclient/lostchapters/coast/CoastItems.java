package de.derpvpclient.lostchapters.coast;

import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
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

	/** Salz: aus Salzerz, pökelt später Fisch und taut Eis. */
	public static final Item SALT = register("salt", Item::new, new Item.Properties());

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
