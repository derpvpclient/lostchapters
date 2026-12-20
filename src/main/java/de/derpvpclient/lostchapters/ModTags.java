package de.derpvpclient.lostchapters;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

public final class ModTags {
	private ModTags() {}

	/** Schuhe mit diesem Tag lassen einen nicht im Moorboden versinken. */
	public static final TagKey<Item> PREVENTS_SINKING = TagKey.create(Registries.ITEM, Ids.of("prevents_sinking"));
	public static final TagKey<Item> ALDER_LOGS_ITEM = TagKey.create(Registries.ITEM, Ids.of("alder_logs"));
	public static final TagKey<Block> ALDER_LOGS = TagKey.create(Registries.BLOCK, Ids.of("alder_logs"));
	/** Böden, auf denen Moorpflanzen wachsen. */
	public static final TagKey<Block> BOG_PLANTABLE = TagKey.create(Registries.BLOCK, Ids.of("bog_plantable"));
	/** Damit lockt und züchtet man Kraniche. */
	public static final TagKey<Item> CRANE_FOOD = TagKey.create(Registries.ITEM, Ids.of("crane_food"));
	public static final TagKey<Item> OWL_FOOD = TagKey.create(Registries.ITEM, Ids.of("owl_food"));
	public static final TagKey<Item> GROUSE_FOOD = TagKey.create(Registries.ITEM, Ids.of("grouse_food"));
	/** Damit lockt und züchtet man Biber. */
	public static final TagKey<Item> BEAVER_FOOD = TagKey.create(Registries.ITEM, Ids.of("beaver_food"));
	/** Wohin das Irrlicht aus der Flasche führt. Kapitel 1 nimmt später die Hünengräber dazu. */
	public static final TagKey<net.minecraft.world.level.levelgen.structure.Structure> WISP_TREASURE = TagKey.create(Registries.STRUCTURE, Ids.of("wisp_treasure"));
	public static final TagKey<Biome> IS_MOOR = TagKey.create(Registries.BIOME, Ids.of("is_moor"));
}
