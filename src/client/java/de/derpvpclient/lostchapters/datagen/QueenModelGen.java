package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.silkwood.SilkBlocks;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

/** Modelle und Blockzustände des End-Updates (Königin). Laternen, Sockel und Fächer schreibt tools/silkwood-queen-models.py. */
public class QueenModelGen extends FabricModelProvider {
	public QueenModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : SilkBlocks.CREATIVE) if (item instanceof SpawnEggItem && item.getDescriptionId().contains("night_")) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters End, Königin: Modelle";
	}
}
