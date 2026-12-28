package de.derpvpclient.lostchapters.storm;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Tags des Gewitter-Updates. */
public final class StormTags {
	private StormTags() {}

	/** Biome, in denen das örtliche Gewitter aufzieht. */
	public static final TagKey<Biome> IS_STORMY = TagKey.create(Registries.BIOME, Ids.of("is_stormy"));
	public static final TagKey<Block> LIGHTNING_PINE_LOGS = TagKey.create(Registries.BLOCK, Ids.of("lightning_pine_logs"));
	public static final TagKey<Item> LIGHTNING_PINE_LOGS_ITEM = TagKey.create(Registries.ITEM, Ids.of("lightning_pine_logs"));
	public static final TagKey<Item> BISON_FOOD = TagKey.create(Registries.ITEM, Ids.of("bison_food"));
	public static final TagKey<Item> MARMOT_FOOD = TagKey.create(Registries.ITEM, Ids.of("marmot_food"));
	/** Rüstung aus Metall lockt Kugelblitze an. */
	public static final TagKey<Item> METAL_ARMOR = TagKey.create(Registries.ITEM, Ids.of("metal_armor"));
}
