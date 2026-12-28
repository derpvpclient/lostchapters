package de.derpvpclient.lostchapters.beaver;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Biom und Tags des Biberfluss-Updates. */
public final class BeaverTags {
	private BeaverTags() {}

	public static final ResourceKey<Biome> BEAVER_RIVER = ResourceKey.create(Registries.BIOME, Ids.of("beaver_river"));
	/** Boden für Schilf. */
	public static final TagKey<Block> REED_GROUND = TagKey.create(Registries.BLOCK, Ids.of("reed_ground"));
	/** Damit vermehren sich Otter. Mit Fisch gehen sie dagegen auf Schatzsuche. */
	public static final TagKey<Item> OTTER_FOOD = TagKey.create(Registries.ITEM, Ids.of("otter_food"));
}
