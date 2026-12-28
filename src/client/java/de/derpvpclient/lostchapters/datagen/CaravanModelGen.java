package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.caravan.CaravanBlocks.*;
import static de.derpvpclient.lostchapters.caravan.CaravanItems.*;

import de.derpvpclient.lostchapters.caravan.CaravanFamilies;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** Modelle und Blockzustände des Karawanen-Updates. Besondere Modelle (Krug, Kanal, Rad, Glocke, Segel) schreibt tools/caravan-models.py. */
public class CaravanModelGen extends FabricModelProvider {
	public CaravanModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.woodProvider(DATE_PALM.log).logWithHorizontal(DATE_PALM.log).wood(DATE_PALM.wood);
		gen.woodProvider(DATE_PALM.strippedLog).logWithHorizontal(DATE_PALM.strippedLog).wood(DATE_PALM.strippedWood);
		CaravanFamilies.ALL.forEach(f -> gen.family(f.getBaseBlock()).generateFor(f));
		gen.createShelf(DATE_PALM_SHELF, DATE_PALM.strippedLog);
		gen.createTrivialBlock(DATE_PALM_LEAVES, TexturedModel.LEAVES);
		gen.createPlantWithDefaultItem(DATE_PALM_SAPLING, POTTED_DATE_PALM_SAPLING, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createTrivialCube(WIND_LATTICE);
		gen.createTrivialCube(SHAGGY_WOOL);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : CREATIVE) if (item instanceof SpawnEggItem) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		for (Item item : new Item[] {DATES, RAW_GIANT_HAUNCH, COOKED_GIANT_HAUNCH, RAW_OSTRICH, COOKED_OSTRICH, RAW_JERBOA, COOKED_JERBOA, FRIED_OSTRICH_EGG, SCORPION_STINGER, SCORPION_TAIL, SLUICE_CRANK, SAND_SAILER})
			gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Karawane: Modelle";
	}
}
