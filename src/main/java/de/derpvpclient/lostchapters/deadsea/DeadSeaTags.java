package de.derpvpclient.lostchapters.deadsea;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Tags des Nether-Updates. */
public final class DeadSeaTags {
	private DeadSeaTags() {}

	public static final TagKey<Biome> IS_DEAD_SEA = TagKey.create(Registries.BIOME, Ids.of("is_dead_sea"));
	public static final TagKey<Block> REEFWOOD_LOGS = TagKey.create(Registries.BLOCK, Ids.of("reefwood_logs"));
	public static final TagKey<Item> REEFWOOD_LOGS_ITEM = TagKey.create(Registries.ITEM, Ids.of("reefwood_logs"));
	/** Natürlicher Boden des toten Meers: hier wachsen Riffe, hier spawnen die Tiere, und nur hier bricht der Boden im Bosskampf ein. */
	public static final TagKey<Block> SEABED = TagKey.create(Registries.BLOCK, Ids.of("dead_sea_bed"));
	public static final TagKey<Item> SALT_RAY_FOOD = TagKey.create(Registries.ITEM, Ids.of("salt_ray_food"));
	public static final TagKey<Item> AMMONITE_FOOD = TagKey.create(Registries.ITEM, Ids.of("ammonite_food"));
}
