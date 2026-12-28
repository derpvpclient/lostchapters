package de.derpvpclient.lostchapters.deadsea;

import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.ToolMaterial;

/** Items des Nether-Updates ohne eigenen Block. */
public final class DeadSeaItems {
	private DeadSeaItems() {}

	public static final Item REEFWOOD_DOOR = register("reefwood_door", p -> new DoubleHighBlockItem(DeadSeaBlocks.REEFWOOD.door, p.useBlockDescriptionPrefix()), new Item.Properties());
	public static final Item REEFWOOD_SIGN = register("reefwood_sign",
		p -> new StandingAndWallBlockItem(DeadSeaBlocks.REEFWOOD.sign, DeadSeaBlocks.REEFWOOD.wallSign, Direction.DOWN, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());
	public static final Item REEFWOOD_HANGING_SIGN = register("reefwood_hanging_sign",
		p -> new HangingSignItem(DeadSeaBlocks.REEFWOOD.hangingSign, DeadSeaBlocks.REEFWOOD.wallHangingSign, p.useBlockDescriptionPrefix()), new Item.Properties().stacksTo(16).signText());

	public static final Item BRINE_BUCKET = register("brine_bucket", p -> new BucketItem(DeadSeaBlocks.BRINE_FLUID, p),
		new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1).dispensed(DispenseBehaviorIds.FILLED_BUCKET));
	/** Salz: Baustoff und zugleich die Salzspur, wenn man es streut. */
	public static final Item SALT = register("salt", p -> new BlockItem(DeadSeaBlocks.SALT_TRAIL, p), new Item.Properties());
	/** Salzherz: weckt den Leviathan im versteinerten Herzen des großen Gerippes. */
	public static final Item SALT_HEART = register("salt_heart", Item::new, new Item.Properties().stacksTo(16).fireResistant().rarity(Rarity.UNCOMMON));
	/** Muränenzahn: gibt gute Pfeilspitzen und flickt die Knochenharpune. */
	public static final Item MORAY_TOOTH = register("moray_tooth", Item::new, new Item.Properties());

	public static final Item RAW_RAY = food("raw_ray", 2, 0.3F);
	public static final Item COOKED_RAY = food("cooked_ray", 7, 0.8F);
	public static final Item RAW_AMMONITE = food("raw_ammonite", 2, 0.2F);
	public static final Item COOKED_AMMONITE = food("cooked_ammonite", 6, 0.7F);

	/** Knochenharpune: Beute des Leviathans. 8 Schaden, 1,1 Angriffstempo, geflickt mit Muränenzähnen. */
	public static final Item BONE_HARPOON = register("bone_harpoon", BoneHarpoonItem::new,
		new Item.Properties().sword(ToolMaterial.DIAMOND, 4.0F, -2.9F).repairable(MORAY_TOOTH).fireResistant().rarity(Rarity.EPIC));

	private static Item food(String name, int nutrition, float saturation) {
		return register(name, Item::new, new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build()));
	}

	public static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(DeadSeaBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
