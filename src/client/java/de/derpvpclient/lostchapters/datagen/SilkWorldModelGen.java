package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.silkwood.SilkBlocks.*;

import de.derpvpclient.lostchapters.silkwood.SilkFamilies;
import de.derpvpclient.lostchapters.silkwood.SilkItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;

/** Modelle und Blockzustände des End-Updates (Welt). Besondere Modelle (Kokon, Fäden, Seil, Mondblüte) schreibt tools/silkwood-models.py. */
public class SilkWorldModelGen extends FabricModelProvider {
	public SilkWorldModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.woodProvider(MOONWOOD.log).logWithHorizontal(MOONWOOD.log).wood(MOONWOOD.wood);
		gen.woodProvider(MOONWOOD.strippedLog).logWithHorizontal(MOONWOOD.strippedLog).wood(MOONWOOD.strippedWood);
		SilkFamilies.ALL.forEach(f -> gen.family(f.getBaseBlock()).generateFor(f));
		gen.createShelf(MOONWOOD_SHELF, MOONWOOD.strippedLog);
		gen.createTrivialBlock(MOON_LEAVES, TexturedModel.LEAVES);
		gen.createPlantWithDefaultItem(MOON_SAPLING, POTTED_MOON_SAPLING, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createTrivialCube(SILK_BLOCK);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		gen.generateFlatItem(SilkItems.MOON_SILK, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters End, Welt: Modelle";
	}
}
