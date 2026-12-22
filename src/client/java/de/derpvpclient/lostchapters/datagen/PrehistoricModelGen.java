package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.*;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;

/** Modelle des Urzeittals. Die Eier haben eine eigene Form und kommen aus tools/prehistoric-worldgen.js. */
public class PrehistoricModelGen extends FabricModelProvider {
	public PrehistoricModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.woodProvider(FERN_TRUNK).logWithHorizontal(FERN_TRUNK);
		gen.woodProvider(SCALE_LOG).logWithHorizontal(SCALE_LOG);
		gen.createTrivialBlock(SCALE_LEAVES, TexturedModel.LEAVES);
		gen.createCrossBlockWithDefaultItem(FERN_SPROUT, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createCrossBlockWithDefaultItem(SCALE_SAPLING, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createDoublePlantWithDefaultItem(HORSETAIL, BlockModelGenerators.PlantType.NOT_TINTED);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		FOOD.forEach(i -> gen.generateFlatItem(i, ModelTemplates.FLAT_ITEM));
		SPAWN_EGGS.forEach(i -> gen.generateFlatItem(i, ModelTemplates.FLAT_ITEM));
	}

	@Override
	public String getName() {
		return "Lost Chapters Urzeittal: Modelle";
	}
}
