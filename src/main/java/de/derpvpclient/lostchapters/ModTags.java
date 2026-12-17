package de.derpvpclient.lostchapters;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public final class ModTags {
	private ModTags() {}

	/** Schuhe mit diesem Tag lassen einen nicht im Schwingrasen versinken. */
	public static final TagKey<Item> PREVENTS_SINKING = TagKey.create(Registries.ITEM, Ids.of("prevents_sinking"));
	public static final TagKey<Item> ALDER_LOGS_ITEM = TagKey.create(Registries.ITEM, Ids.of("alder_logs"));
	public static final TagKey<Block> ALDER_LOGS = TagKey.create(Registries.BLOCK, Ids.of("alder_logs"));
	/** Böden, auf denen Moorpflanzen wachsen. */
	public static final TagKey<Block> BOG_PLANTABLE = TagKey.create(Registries.BLOCK, Ids.of("bog_plantable"));
	public static final TagKey<Biome> IS_MOOR = TagKey.create(Registries.BIOME, Ids.of("is_moor"));
}
