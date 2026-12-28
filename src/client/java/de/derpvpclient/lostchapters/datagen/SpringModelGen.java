package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.springs.SpringItems.*;

import de.derpvpclient.lostchapters.springs.SpringBlocks;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;

/** Einfache Modelle des Heiße-Quellen-Updates. Laternen und Wasser schreibt tools/springs-models.py. */
public class SpringModelGen extends FabricModelProvider {
	public SpringModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.createTrivialCube(SpringBlocks.SPRING_STONE);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : new Item[] {RAW_TANUKI, COOKED_TANUKI, TANUKI_SPAWN_EGG}) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Heiße Quellen: Modelle";
	}
}
