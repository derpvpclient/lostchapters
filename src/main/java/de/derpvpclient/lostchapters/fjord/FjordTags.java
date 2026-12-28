package de.derpvpclient.lostchapters.fjord;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;

/** Biom und Tags des Fjord-Updates. */
public final class FjordTags {
	private FjordTags() {}

	public static final ResourceKey<Biome> FJORD = ResourceKey.create(Registries.BIOME, Ids.of("fjord"));
	/** Damit lassen sich Rentiere locken, zähmen und vermehren. */
	public static final TagKey<Item> REINDEER_FOOD = TagKey.create(Registries.ITEM, Ids.of("reindeer_food"));
}
