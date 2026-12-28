package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks.*;

import de.derpvpclient.lostchapters.deadsea.DeadSeaFamilies;
import de.derpvpclient.lostchapters.deadsea.DeadSeaItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;

/** Modelle und Blockzustände des Nether-Updates. Besondere Modelle (Lampe, Salzspur, Ammonit, Harpune) schreibt tools/deadsea-models.py. */
public class DeadSeaModelGen extends FabricModelProvider {
	public DeadSeaModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.woodProvider(REEFWOOD.log).logWithHorizontal(REEFWOOD.log).wood(REEFWOOD.wood);
		gen.woodProvider(REEFWOOD.strippedLog).logWithHorizontal(REEFWOOD.strippedLog).wood(REEFWOOD.strippedWood);
		DeadSeaFamilies.ALL.forEach(f -> gen.family(f.getBaseBlock()).generateFor(f));
		gen.createShelf(REEFWOOD_SHELF, REEFWOOD.strippedLog);
		gen.createPlantWithDefaultItem(REEF_SPROUT, POTTED_REEF_SPROUT, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createCrystalCluster(SALT_CRYSTAL);
		gen.createTrivialCube(SALT_CRUST);
		gen.createTrivialCube(SALT_CRYSTAL_BLOCK);
		gen.createTrivialCube(REEF_ROCK);
		gen.createTrivialCube(REEF_POLYPS);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : CREATIVE) if (item instanceof net.minecraft.world.item.SpawnEggItem) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		for (Item item : new Item[] {SALT_CRYSTAL.asItem(), DeadSeaItems.SALT, DeadSeaItems.BRINE_BUCKET, DeadSeaItems.SALT_HEART, DeadSeaItems.MORAY_TOOTH, DeadSeaItems.RAW_RAY,
			DeadSeaItems.COOKED_RAY, DeadSeaItems.RAW_AMMONITE, DeadSeaItems.COOKED_AMMONITE}) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Nether: Modelle";
	}
}
