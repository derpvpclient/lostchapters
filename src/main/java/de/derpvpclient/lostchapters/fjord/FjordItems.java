package de.derpvpclient.lostchapters.fjord;

import com.mojang.serialization.Codec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.fjord.entity.FjordEntities;
import de.derpvpclient.lostchapters.fjord.entity.TrollStatue;
import de.derpvpclient.lostchapters.fjord.item.TrollStatueItem;
import de.derpvpclient.lostchapters.volcano.VolcanoBlocks;
import java.util.function.Function;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** Items des Fjord-Updates ohne eigenen Block. */
public final class FjordItems {
	private FjordItems() {}

	/** Haltung einer Trollstatue, siehe TrollStatue. */
	public static final DataComponentType<Integer> STATUE_POSE = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Ids.of("troll_statue_pose"),
		DataComponentType.<Integer>builder().persistent(Codec.intRange(0, TrollStatue.POSES - 1)).networkSynchronized(ByteBufCodecs.VAR_INT).build());

	public static final Item LONGSHIP = register("longship", BoatItem::new, new Item.Properties().stacksTo(1).spawns(FjordEntities.LONGSHIP).dispensed(DispenseBehaviorIds.BOAT));
	public static final Item TROLL_STATUE = register("troll_statue", TrollStatueItem::new, new Item.Properties().stacksTo(16).component(STATUE_POSE, 0));
	public static final Item RAW_REINDEER = register("raw_reindeer", Item::new, food(3, 0.3F));
	public static final Item COOKED_REINDEER = register("cooked_reindeer", Item::new, food(8, 0.8F));
	public static final Item RAW_ORCA = register("raw_orca", Item::new, food(2, 0.2F));
	public static final Item COOKED_ORCA = register("cooked_orca", Item::new, food(6, 0.8F));
	public static final Item REINDEER_SPAWN_EGG = register("reindeer_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(FjordEntities.REINDEER));
	public static final Item ORCA_SPAWN_EGG = register("orca_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(FjordEntities.ORCA));
	public static final Item TROLL_SPAWN_EGG = register("troll_spawn_egg", SpawnEggItem::new, new Item.Properties().spawns(FjordEntities.TROLL));

	private static Item.Properties food(int nutrition, float saturation) {
		return new Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build());
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		return VolcanoBlocks.registerItem(FjordBlocks.CREATIVE, name, factory, props);
	}

	static void init() {}
}
