package de.derpvpclient.lostchapters.springs;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Biom und Tags des Heiße-Quellen-Updates. */
public final class SpringTags {
	private SpringTags() {}

	public static final ResourceKey<Biome> HOT_SPRINGS = ResourceKey.create(Registries.BIOME, Ids.of("hot_springs"));
	public static final TagKey<Block> PAPER_LANTERNS = TagKey.create(Registries.BLOCK, Ids.of("paper_lanterns"));
	public static final TagKey<Item> PAPER_LANTERNS_ITEM = TagKey.create(Registries.ITEM, Ids.of("paper_lanterns"));
	/** Damit lassen sich Marderhunde locken und vermehren. */
	public static final TagKey<Item> TANUKI_FOOD = TagKey.create(Registries.ITEM, Ids.of("tanuki_food"));
	/** Damit zündet man Papierlaternen an. */
	public static final TagKey<Item> LANTERN_LIGHTERS = TagKey.create(Registries.ITEM, Ids.of("paper_lantern_lighters"));
}
