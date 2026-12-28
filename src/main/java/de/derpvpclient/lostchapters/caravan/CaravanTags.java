package de.derpvpclient.lostchapters.caravan;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Biome, Bauwerke und Tags des Karawanen-Updates. */
public final class CaravanTags {
	private CaravanTags() {}

	public static final ResourceKey<Biome> DUNE_SEA = biome("dune_sea");
	public static final ResourceKey<Biome> PALM_OASIS = biome("palm_oasis");
	public static final ResourceKey<Biome> PAINTED_GORGE = biome("painted_gorge");
	/** Alles, wo Karawanen ziehen und Oasen liegen: die drei Landschaften und die normale Wüste. */
	public static final TagKey<Biome> CARAVAN_LAND = TagKey.create(Registries.BIOME, Ids.of("caravan_land"));

	public static final ResourceKey<Structure> OASIS = ResourceKey.create(Registries.STRUCTURE, Ids.of("palm_oasis"));
	public static final ResourceKey<Structure> CITY = ResourceKey.create(Registries.STRUCTURE, Ids.of("sunken_city"));
	/** Orte, an denen die Karawane hält. */
	public static final TagKey<Structure> STATIONS = TagKey.create(Registries.STRUCTURE, Ids.of("caravan_stations"));

	public static final TagKey<Block> DATE_PALM_LOGS = TagKey.create(Registries.BLOCK, Ids.of("date_palm_logs"));
	public static final TagKey<Item> DATE_PALM_LOGS_ITEM = TagKey.create(Registries.ITEM, Ids.of("date_palm_logs"));
	/** Boden, auf dem Wüstentiere stehen und Setzlinge wachsen. */
	public static final TagKey<Block> DUNE_GROUND = TagKey.create(Registries.BLOCK, Ids.of("dune_ground"));
	/** Datteln: Futter für Lastriesen, Strauße und Springmäuse. */
	public static final TagKey<Item> DESERT_ANIMAL_FOOD = TagKey.create(Registries.ITEM, Ids.of("desert_animal_food"));
	public static final TagKey<Block> SUN_SAILS = TagKey.create(Registries.BLOCK, Ids.of("sun_sails"));
	public static final TagKey<Item> SUN_SAILS_ITEM = TagKey.create(Registries.ITEM, Ids.of("sun_sails"));

	private static ResourceKey<Biome> biome(String name) {
		return ResourceKey.create(Registries.BIOME, Ids.of(name));
	}
}
