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
	/** Futter der Küstentiere (Daten in tools/coast-worldgen.js). */
	public static final TagKey<Item> SEAL_FOOD = TagKey.create(Registries.ITEM, Ids.of("seal_food"));
	public static final TagKey<Item> GOOSE_FOOD = TagKey.create(Registries.ITEM, Ids.of("goose_food"));
	public static final TagKey<Item> OYSTERCATCHER_FOOD = TagKey.create(Registries.ITEM, Ids.of("oystercatcher_food"));
	public static final TagKey<Item> GULL_FOOD = TagKey.create(Registries.ITEM, Ids.of("gull_food"));
	public static final TagKey<Item> CRAB_FOOD = TagKey.create(Registries.ITEM, Ids.of("crab_food"));
	public static final TagKey<Biome> IS_COAST = TagKey.create(Registries.BIOME, Ids.of("is_coast"));
}
