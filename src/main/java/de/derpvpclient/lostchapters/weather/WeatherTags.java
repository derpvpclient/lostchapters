package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** Tags des Wetter-Updates. Die Dateien schreibt tools/weather-data.js. */
public final class WeatherTags {
	private WeatherTags() {}

	/** Biome mit eigenem Wetter: hier wirken die Fronten nicht. */
	public static final TagKey<Biome> OWN_WEATHER = biome("own_weather");
	/** Trockene Biome mit genug Sand für einen Sandsturm. */
	public static final TagKey<Biome> SANDSTORMS = biome("sandstorms");
	/** Hier kommen im Morgennebel Hirsche aus dem Wald. */
	public static final TagKey<Biome> DEER_MEADOWS = biome("deer_meadows");
	public static final TagKey<Biome> TREE_FROGS = biome("tree_frogs");
	/** Fester, natürlicher Boden, auf dem Pfützen stehen bleiben. */
	public static final TagKey<Block> PUDDLE_GROUND = TagKey.create(Registries.BLOCK, Ids.of("puddle_ground"));
	public static final TagKey<Item> UMBRELLAS = item("umbrellas");
	public static final TagKey<Item> DEER_FOOD = item("deer_food");
	public static final TagKey<Item> TREE_FROG_FOOD = item("tree_frog_food");

	private static TagKey<Biome> biome(String name) {
		return TagKey.create(Registries.BIOME, Ids.of(name));
	}

	private static TagKey<Item> item(String name) {
		return TagKey.create(Registries.ITEM, Ids.of(name));
	}
}
