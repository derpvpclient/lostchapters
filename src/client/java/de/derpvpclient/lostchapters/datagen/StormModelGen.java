package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.storm.StormBlocks.*;

import de.derpvpclient.lostchapters.storm.StormFamilies;
import de.derpvpclient.lostchapters.storm.StormItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.world.item.Item;

/** Modelle und Blockzustände des Gewitter-Updates. Besondere Modelle (Trommeln, Lampe, Risse) schreibt tools/storm-models.py. */
public class StormModelGen extends FabricModelProvider {
	public StormModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.woodProvider(PINE.log).logWithHorizontal(PINE.log).wood(PINE.wood);
		gen.woodProvider(PINE.strippedLog).logWithHorizontal(PINE.strippedLog).wood(PINE.strippedWood);
		StormFamilies.ALL.forEach(f -> gen.family(f.getBaseBlock()).generateFor(f));
		gen.createTrivialBlock(PINE_LEAVES, TexturedModel.LEAVES);
		gen.createPlantWithDefaultItem(PINE_SAPLING, POTTED_PINE_SAPLING, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createTrivialCube(SCHIST);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : CREATIVE) if (item instanceof net.minecraft.world.item.SpawnEggItem) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		for (Item item : new Item[] {StormItems.SPARK_CORE, StormItems.RAW_BISON, StormItems.COOKED_BISON, StormItems.RAW_MARMOT, StormItems.COOKED_MARMOT})
			gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Gewitter: Modelle";
	}
}
