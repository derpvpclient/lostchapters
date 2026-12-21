package de.derpvpclient.lostchapters.volcano;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Tags der Vulkaninseln. */
public final class VolcanoTags {
	private VolcanoTags() {}

	/** Böden, auf denen Inselpflanzen wachsen. */
	public static final TagKey<Block> VOLCANO_PLANTABLE = TagKey.create(Registries.BLOCK, Ids.of("volcano_plantable"));
	public static final TagKey<Block> EMBER_LOGS = TagKey.create(Registries.BLOCK, Ids.of("ember_logs"));
	public static final TagKey<Item> EMBER_LOGS_ITEM = TagKey.create(Registries.ITEM, Ids.of("ember_logs"));
	public static final TagKey<Item> FLAMINGO_FOOD = TagKey.create(Registries.ITEM, Ids.of("flamingo_food"));
	public static final TagKey<Item> LAVA_CRAB_FOOD = TagKey.create(Registries.ITEM, Ids.of("lava_crab_food"));
	public static final TagKey<Item> MONITOR_FOOD = TagKey.create(Registries.ITEM, Ids.of("monitor_food"));
	public static final TagKey<Biome> IS_VOLCANIC = TagKey.create(Registries.BIOME, Ids.of("is_volcanic"));
}
