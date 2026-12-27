package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import de.derpvpclient.lostchapters.weather.WeatherItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;

/** Einfache Modelle des Wetter-Updates. Alle besonderen Formen schreibt tools/weather-models.py. */
public class WeatherModelGen extends FabricModelProvider {
	public WeatherModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.createTrivialCube(WeatherBlocks.HAIL_BLOCK);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : WeatherBlocks.CREATIVE) if (item instanceof net.minecraft.world.item.SpawnEggItem) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		for (Item item : new Item[] {WeatherItems.HAILSTONE, WeatherItems.RAW_VENISON, WeatherItems.COOKED_VENISON, WeatherItems.RAW_FROG_LEGS, WeatherItems.COOKED_FROG_LEGS,
			WeatherItems.TREE_FROG_BOTTLE, WeatherItems.ANTLERS}) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Wetter: Modelle";
	}
}
