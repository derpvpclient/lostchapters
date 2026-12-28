package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.fjord.FjordItems.*;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;

/** Einfache Modelle des Fjord-Updates. Runenstein und Trollmoos schreibt tools/fjord-models.py. */
public class FjordModelGen extends FabricModelProvider {
	public FjordModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : new Item[] {RAW_REINDEER, COOKED_REINDEER, RAW_ORCA, COOKED_ORCA, LONGSHIP, TROLL_STATUE, REINDEER_SPAWN_EGG, ORCA_SPAWN_EGG, TROLL_SPAWN_EGG}) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Fjord: Modelle";
	}
}
