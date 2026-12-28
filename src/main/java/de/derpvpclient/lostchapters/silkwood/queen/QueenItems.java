package de.derpvpclient.lostchapters.silkwood.queen;

import de.derpvpclient.lostchapters.silkwood.SilkItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;

/** Beute der Königin. Die Mondbrosche steht bei den anderen Artefakten in Dungeons. */
public final class QueenItems {
	private QueenItems() {}

	public static final Item WING_FAN = SilkItems.register("wing_fan", WingFanItem::new,
		new Item.Properties().sword(ToolMaterial.DIAMOND, 3.0F, -2.6F).repairable(SilkItems.MOON_SILK).rarity(Rarity.EPIC));

	static void init() {
		WingFanItem.init();
	}
}
