package de.derpvpclient.lostchapters.roots;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Biom und Tags des Wurzelhöhlen-Updates. */
public final class RootTags {
	private RootTags() {}

	public static final ResourceKey<Biome> ROOT_CAVES = ResourceKey.create(Registries.BIOME, Ids.of("root_caves"));
	public static final TagKey<Block> ROOTWOOD_LOGS = block("rootwood_logs");
	public static final TagKey<Item> ROOTWOOD_LOGS_ITEM = item("rootwood_logs");
	/** Darauf wachsen Leuchtknollen weiter. */
	public static final TagKey<Block> TUBER_GROUND = block("glow_tuber_ground");
	/** Durch diese Blöcke gräbt sich der Maulwurf. */
	public static final TagKey<Block> MOLE_DIGGABLE = block("mole_diggable");
	/** Weiche Erde, in die er eintauchen kann. */
	public static final TagKey<Block> MOLE_EARTH = block("mole_earth");
	/** Danach sucht er. */
	public static final TagKey<Block> MOLE_ORES = block("mole_ores");
	/** Dafür sucht er Erz. */
	public static final TagKey<Item> MOLE_TREATS = item("mole_treats");
	/** Damit vermehren sich Maulwürfe. */
	public static final TagKey<Item> MOLE_FOOD = item("mole_food");

	private static TagKey<Block> block(String name) {
		return TagKey.create(Registries.BLOCK, Ids.of(name));
	}

	private static TagKey<Item> item(String name) {
		return TagKey.create(Registries.ITEM, Ids.of(name));
	}
}
