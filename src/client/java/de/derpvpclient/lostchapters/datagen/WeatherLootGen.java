package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;

/** Blockbeute des Wetter-Updates. */
public class WeatherLootGen extends FabricBlockLootSubProvider {
	public WeatherLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		dropSelf(WeatherBlocks.HAIL_BLOCK);
		dropSelf(WeatherBlocks.ANTLERS);
		dropSelf(WeatherBlocks.WEATHER_GLASS);
		dropSelf(WeatherBlocks.WINDMILL_SAILS);
		WeatherBlocks.VANES.forEach(this::dropSelf);
		WeatherBlocks.WAXED_VANES.forEach(this::dropSelf);
		// Neuschnee gibt mit der Schaufel einen Schneeball, egal wie hoch er liegt.
		dropOther(WeatherBlocks.FRESH_SNOW, Items.SNOWBALL);
	}

	@Override
	public String getName() {
		return "Lost Chapters Wetter: Blockbeute";
	}
}
