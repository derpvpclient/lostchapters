package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.roots.RootBlocks.*;
import static de.derpvpclient.lostchapters.roots.RootItems.*;

import de.derpvpclient.lostchapters.roots.RootFamilies;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;

/** Holzsatz, Humus und Item-Modelle des Wurzelhöhlen-Updates. Die übrigen Modelle schreibt tools/roots-models.py. */
public class RootModelGen extends FabricModelProvider {
	public RootModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.woodProvider(ROOT.log).logWithHorizontal(ROOT.log).wood(ROOT.wood);
		gen.woodProvider(ROOT.strippedLog).logWithHorizontal(ROOT.strippedLog).wood(ROOT.strippedWood);
		gen.family(ROOT.planks).generateFor(RootFamilies.ROOTWOOD);
		gen.createShelf(ROOTWOOD_SHELF, ROOT.strippedLog);
		gen.createTrivialCube(HUMUS);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : new Item[] {GRUB, COOKED_GRUB, RAW_MOLE, COOKED_MOLE, MOLE_SPAWN_EGG, EMBER_BEETLE_SPAWN_EGG, ROOT_SPIDER_SPAWN_EGG}) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Wurzelhöhlen: Modelle";
	}
}
