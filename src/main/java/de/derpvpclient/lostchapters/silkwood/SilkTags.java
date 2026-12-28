package de.derpvpclient.lostchapters.silkwood;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Biome und Tags des End-Updates. */
public final class SilkTags {
	private SilkTags() {}

	public static final ResourceKey<Biome> SILKWOOD = ResourceKey.create(Registries.BIOME, Ids.of("silkwood"));
	public static final ResourceKey<Biome> MOTH_MEADOW = ResourceKey.create(Registries.BIOME, Ids.of("moth_meadow"));
	public static final TagKey<Biome> IS_SILKWOOD = TagKey.create(Registries.BIOME, Ids.of("is_silkwood"));
	/** Mondrasen und Endstein: hier wachsen die Pflanzen, hier spawnen die Tiere. */
	public static final TagKey<Block> SILK_GROUND = TagKey.create(Registries.BLOCK, Ids.of("silk_ground"));
	public static final TagKey<Block> MOONWOOD_LOGS = TagKey.create(Registries.BLOCK, Ids.of("moonwood_logs"));
	public static final TagKey<Item> MOONWOOD_LOGS_ITEM = TagKey.create(Registries.ITEM, Ids.of("moonwood_logs"));
	/** Futter der Seidenraupe: Laub aller Art. */
	public static final TagKey<Item> SILKWORM_FOOD = TagKey.create(Registries.ITEM, Ids.of("silkworm_food"));
}
