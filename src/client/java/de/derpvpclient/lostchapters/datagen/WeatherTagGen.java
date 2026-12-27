package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.weather.WeatherBlocks.*;

import net.minecraft.tags.BlockTags;

/** Vanilla-Tags für die Blöcke des Wetter-Updates. Die eigenen Tags schreibt tools/weather-data.js. */
public final class WeatherTagGen {
	private WeatherTagGen() {}

	public static void blocks(CoastTagGen.BlockTagger b) {
		// Gras unter Neuschnee sieht verschneit aus.
		b.tag(BlockTags.SNOW, FRESH_SNOW);
		b.tag(BlockTags.MINEABLE_WITH_SHOVEL, FRESH_SNOW);
		b.tag(BlockTags.MINEABLE_WITH_AXE, ANTLERS);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, HAIL_BLOCK);
	}
}
