package de.derpvpclient.lostchapters.crow;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;

/** Biom und Tags des Krähenfelder-Updates. */
public final class CrowTags {
	private CrowTags() {}

	public static final ResourceKey<Biome> CROW_FIELDS = ResourceKey.create(Registries.BIOME, Ids.of("crow_fields"));
	/** Damit werden Krähen zahm und vermehren sich. */
	public static final TagKey<Item> CROW_FOOD = item("crow_food");
	/** Dafür fliegt eine zahme Krähe sofort los und sucht etwas. */
	public static final TagKey<Item> CROW_TREATS = item("crow_treats");
	/** Glitzerndes, das wilde Krähen vom Boden stehlen. */
	public static final TagKey<Item> CROW_SHINIES = item("crow_shinies");

	private static TagKey<Item> item(String name) {
		return TagKey.create(Registries.ITEM, Ids.of(name));
	}
}
