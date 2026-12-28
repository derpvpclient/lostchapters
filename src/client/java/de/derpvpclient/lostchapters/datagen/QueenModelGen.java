package de.derpvpclient.lostchapters.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;

/** Modelle und Blockzustände des End-Updates (Königin). */
public class QueenModelGen extends FabricModelProvider {
	public QueenModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
	}

	@Override
	public String getName() {
		return "Lost Chapters End, Königin: Modelle";
	}
}
