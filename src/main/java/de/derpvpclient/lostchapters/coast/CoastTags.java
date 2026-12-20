package de.derpvpclient.lostchapters.coast;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Tags von Kapitel 2. */
public final class CoastTags {
	private CoastTags() {}

	/** Böden, auf denen Küstenpflanzen wachsen. */
	public static final TagKey<Block> COAST_PLANTABLE = TagKey.create(Registries.BLOCK, Ids.of("coast_plantable"));
	public static final TagKey<Block> DRIFTWOOD_LOGS = TagKey.create(Registries.BLOCK, Ids.of("driftwood_logs"));
	public static final TagKey<Item> DRIFTWOOD_LOGS_ITEM = TagKey.create(Registries.ITEM, Ids.of("driftwood_logs"));
	public static final TagKey<Block> TAMARISK_LOGS = TagKey.create(Registries.BLOCK, Ids.of("tamarisk_logs"));
	public static final TagKey<Item> TAMARISK_LOGS_ITEM = TagKey.create(Registries.ITEM, Ids.of("tamarisk_logs"));
	public static final TagKey<Biome> IS_COAST = TagKey.create(Registries.BIOME, Ids.of("is_coast"));
}
