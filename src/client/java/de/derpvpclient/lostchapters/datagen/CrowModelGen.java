package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.crow.CrowItems.*;

import de.derpvpclient.lostchapters.crow.CrowBlocks;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;

/** Strohdach und Item-Modelle des Krähenfelder-Updates. Die übrigen Modelle, auch den Strohhut, schreibt tools/crow-models.py. */
public class CrowModelGen extends FabricModelProvider {
	public CrowModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.family(CrowBlocks.STRAW_THATCH).generateFor(CrowBlocks.THATCH);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : new Item[] {SCARECROW, RAW_CROW, COOKED_CROW, CROW_SPAWN_EGG, STRAWMAN_SPAWN_EGG, CrowBlocks.BAMBOO_WIND_CHIME.asItem(), CrowBlocks.COPPER_WIND_CHIME.asItem(), CrowBlocks.AMETHYST_WIND_CHIME.asItem()}) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Krähenfelder: Modelle";
	}
}
