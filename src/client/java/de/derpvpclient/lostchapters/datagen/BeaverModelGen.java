package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.beaver.BeaverItems.*;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;

/** Item-Modelle des Biberfluss-Updates. Alle Blockmodelle schreibt tools/beaver-models.py. */
public class BeaverModelGen extends FabricModelProvider {
	public BeaverModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : new Item[] {RAW_MUSSEL, COOKED_MUSSEL, RAW_OTTER, COOKED_OTTER, LOG_RAFT, OTTER_SPAWN_EGG}) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Biberfluss: Modelle";
	}
}
