package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import de.derpvpclient.lostchapters.weather.WeatherItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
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
			WeatherItems.TREE_FROG_BOTTLE, WeatherItems.ANTLERS,
			WeatherItems.RAIN_ROCKET, WeatherItems.COLD_ROCKET, WeatherItems.STORM_ROCKET, WeatherItems.CLEAR_ROCKET, WeatherBlocks.WINDMILL_SAILS.asItem()}) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		WeatherItems.UMBRELLAS.values().forEach(item -> umbrella(gen, item));
		for (int i = 0; i < 4; i++) {
			gen.generateFlatItem(WeatherBlocks.VANES.get(i).asItem(), ModelTemplates.FLAT_ITEM);
			gen.itemModelOutput.copy(WeatherBlocks.VANES.get(i).asItem(), WeatherBlocks.WAXED_VANES.get(i).asItem());
		}
	}

	/** Flaches Bild im Inventar, in der Hand das aufgespannte Modell aus tools/weather-models.py. */
	private static void umbrella(ItemModelGenerators gen, Item item) {
		gen.itemModelOutput.accept(item, ItemModelGenerators.createFlatModelDispatch(ItemModelUtils.plainModel(gen.createFlatItemModel(item, ModelTemplates.FLAT_ITEM)),
			ItemModelUtils.plainModel(ModelLocationUtils.getModelLocation(item, "_in_hand"))));
	}

	@Override
	public String getName() {
		return "Lost Chapters Wetter: Modelle";
	}
}
