package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.volcano.VolcanoBlocks.*;

import de.derpvpclient.lostchapters.volcano.VolcanoFamilies;
import de.derpvpclient.lostchapters.volcano.VolcanoItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TexturedModel;

/** Modelle und Blockzustände der Vulkaninseln. */
public class VolcanoModelGen extends FabricModelProvider {
	public VolcanoModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.woodProvider(EMBER.log).logWithHorizontal(EMBER.log).wood(EMBER.wood);
		gen.woodProvider(EMBER.strippedLog).logWithHorizontal(EMBER.strippedLog).wood(EMBER.strippedWood);
		VolcanoFamilies.ALL.forEach(f -> gen.family(f.getBaseBlock()).generateFor(f));
		gen.createTrivialBlock(EMBER_LEAVES, TexturedModel.LEAVES);
		gen.createPlantWithDefaultItem(EMBER_SAPLING, POTTED_EMBER_SAPLING, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createPlantWithDefaultItem(FIRE_LILY, POTTED_FIRE_LILY, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createPlantWithDefaultItem(de.derpvpclient.lostchapters.shroom.ShroomSetup.GLOWSHROOM, de.derpvpclient.lostchapters.shroom.ShroomSetup.POTTED_GLOWSHROOM, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createMushroomBlock(de.derpvpclient.lostchapters.shroom.ShroomSetup.GLOWCAP_BLOCK);
		gen.createTrivialCube(de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.TAR);
		gen.createTrivialCube(de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.AMBER_ORE);
		gen.createTrivialBlock(de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.FERN_FROND, TexturedModel.LEAVES);
		gen.createCrossBlockWithDefaultItem(STEAM_FERN, BlockModelGenerators.PlantType.NOT_TINTED);
		for (var b : new net.minecraft.world.level.block.Block[] {VOLCANIC_ASH, BLACK_SAND, PUMICE, SULFUR_ORE, BASALT_SULFUR_ORE, SULFUR_BLOCK}) gen.createTrivialCube(b);
		gen.createTrivialBlock(OBSIDIAN_GLASS, TexturedModel.CUBE);
		gen.createNormalTorch(EMBER_TORCH, EMBER_WALL_TORCH);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		gen.generateFlatItem(VolcanoItems.SULFUR, ModelTemplates.FLAT_ITEM);
		for (var item : new net.minecraft.world.item.Item[] {VolcanoItems.EMBER_RESIN, VolcanoItems.RAW_FLAMINGO, VolcanoItems.COOKED_FLAMINGO, VolcanoItems.RAW_MONITOR,
			VolcanoItems.MONITOR_STEAK, VolcanoItems.LAVA_CRAB_CLAW, VolcanoItems.FLAMINGO_SPAWN_EGG,
			VolcanoItems.LAVA_CRAB_SPAWN_EGG, VolcanoItems.MONITOR_SPAWN_EGG, VolcanoItems.CRATER_LORD_SPAWN_EGG, de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.MEGANEURA_SPAWN_EGG}) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		gen.generateFlatItem(VolcanoItems.MAGMA_HAMMER, ModelTemplates.FLAT_HANDHELD_ITEM);
		for (String m : new String[] {"charred_zombie", "ember_skeleton", "magma_creeper", "lava_spider"})
			gen.generateFlatItem(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(de.derpvpclient.lostchapters.Ids.of(m + "_spawn_egg")), ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Vulkaninseln: Modelle";
	}
}
