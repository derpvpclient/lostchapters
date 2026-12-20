package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.coast.CoastBlocks;
import de.derpvpclient.lostchapters.coast.CoastFamilies;
import de.derpvpclient.lostchapters.coast.CoastItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.resources.Identifier;

/** Modelle und Blockzustände von Kapitel 2. */
public class CoastModelGen extends FabricModelProvider {
	public CoastModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		for (CoastBlocks.WoodSet w : new CoastBlocks.WoodSet[] {CoastBlocks.DRIFTWOOD, CoastBlocks.TAMARISK}) {
			gen.woodProvider(w.log).logWithHorizontal(w.log).wood(w.wood);
			gen.woodProvider(w.strippedLog).logWithHorizontal(w.strippedLog).wood(w.strippedWood);
		}
		CoastFamilies.ALL.forEach(f -> gen.family(f.getBaseBlock()).generateFor(f));
		gen.createTrivialBlock(CoastBlocks.TAMARISK_LEAVES, TexturedModel.LEAVES);
		gen.createPlantWithDefaultItem(CoastBlocks.TAMARISK_SAPLING, CoastBlocks.POTTED_TAMARISK_SAPLING, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createTrivialCube(CoastBlocks.FLINT_NODULE);
		gen.createTrivialCube(CoastBlocks.SHELL_GRIT);
		gen.createTrivialCube(CoastBlocks.SALT_ORE);
		gen.createLantern(CoastBlocks.GHOST_LANTERN);
		// Reuse und Strandkorb haben handgebaute Modelle (resources/assets/lostchapters/models/block).
		Identifier trap = net.minecraft.client.data.models.model.ModelLocationUtils.getModelLocation(CoastBlocks.FISH_TRAP);
		gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(CoastBlocks.FISH_TRAP).with(BlockModelGenerators.createBooleanModelDispatch(
			de.derpvpclient.lostchapters.coast.FishTrapBlock.FULL, BlockModelGenerators.plainVariant(trap.withSuffix("_full")), BlockModelGenerators.plainVariant(trap))));
		gen.registerSimpleItemModel(CoastBlocks.FISH_TRAP, trap);
		Identifier chair = net.minecraft.client.data.models.model.ModelLocationUtils.getModelLocation(CoastBlocks.BEACH_CHAIR);
		gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(CoastBlocks.BEACH_CHAIR, BlockModelGenerators.plainVariant(chair)).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING));
		gen.registerSimpleItemModel(CoastBlocks.BEACH_CHAIR, chair);
		// Pökelfass: Deckel zu, wenn leer; offen mit Lake, wenn gefüllt.
		Identifier barrelEmpty = ModelTemplates.CUBE_BOTTOM_TOP.create(CoastBlocks.BRINE_BARREL, new TextureMapping()
			.put(TextureSlot.TOP, TextureMapping.getBlockTexture(CoastBlocks.BRINE_BARREL, "_top")).put(TextureSlot.SIDE, TextureMapping.getBlockTexture(CoastBlocks.BRINE_BARREL, "_side"))
			.put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(CoastBlocks.BRINE_BARREL, "_bottom")), gen.modelOutput);
		Identifier barrelFull = ModelTemplates.CUBE_BOTTOM_TOP.createWithSuffix(CoastBlocks.BRINE_BARREL, "_brine", new TextureMapping()
			.put(TextureSlot.TOP, TextureMapping.getBlockTexture(CoastBlocks.BRINE_BARREL, "_top_brine")).put(TextureSlot.SIDE, TextureMapping.getBlockTexture(CoastBlocks.BRINE_BARREL, "_side"))
			.put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(CoastBlocks.BRINE_BARREL, "_bottom")), gen.modelOutput);
		gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(CoastBlocks.BRINE_BARREL).with(PropertyDispatch.initial(de.derpvpclient.lostchapters.coast.BrineBarrelBlock.BRINE)
			.generate(b -> BlockModelGenerators.plainVariant(b == 0 ? barrelEmpty : barrelFull))));
		gen.createTrivialCube(CoastBlocks.DEEPSLATE_SALT_ORE);
		gen.createTrivialCube(CoastBlocks.SALT_BLOCK);
		gen.createTrivialBlock(CoastBlocks.TIDAL_MUD, TexturedModel.createDefault(
			b -> new TextureMapping().put(TextureSlot.TOP, TextureMapping.getBlockTexture(b))
				.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(b, "_side"))
				.put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(b)),
			ModelTemplates.CUBE_BOTTOM_TOP));
		gen.createCrossBlock(CoastBlocks.SAMPHIRE, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createCrossBlockWithDefaultItem(CoastBlocks.SEA_LAVENDER, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createCrossBlockWithDefaultItem(CoastBlocks.BEACH_GRASS, BlockModelGenerators.PlantType.NOT_TINTED);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (var item : new net.minecraft.world.item.Item[] {CoastItems.SALT, CoastItems.RAW_HERRING, CoastItems.COOKED_HERRING, CoastItems.RAW_GOOSE,
			CoastItems.ROAST_GOOSE, CoastItems.RAW_WADER, CoastItems.COOKED_WADER, CoastItems.GOOSE_DOWN, CoastItems.SALTED_HERRING, CoastItems.FISH_ROLL, CoastItems.LABSKAUS, CoastItems.FESTIVE_GOOSE, CoastItems.RAW_CRAB, CoastItems.COOKED_CRAB, CoastItems.CRAB_SOUP, CoastItems.SEASHELL, CoastItems.GULL_FEATHER,
			CoastItems.GULL_SPAWN_EGG, CoastItems.STORM_HORN, CoastItems.STORM_WARDEN_SPAWN_EGG, CoastItems.HERMIT_CRAB_SPAWN_EGG, CoastItems.LANTERN_MAN_SPAWN_EGG, CoastItems.SEAL_SPAWN_EGG,
			CoastItems.OYSTERCATCHER_SPAWN_EGG, CoastItems.BRENT_GOOSE_SPAWN_EGG, CoastItems.JELLY, CoastItems.RAW_EEL, CoastItems.SMOKED_EEL,
			CoastItems.FIRE_JELLYFISH_BUCKET, CoastItems.SEAHORSE_BUCKET, CoastItems.FIRE_JELLYFISH_SPAWN_EGG, CoastItems.TIDAL_EEL_SPAWN_EGG, CoastItems.SEAHORSE_SPAWN_EGG}) {
			gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		}
		gen.generateFlatItem(CoastBlocks.SAMPHIRE_ITEM, ModelTemplates.FLAT_ITEM);
		gen.generateFlatItem(CoastItems.STORM_ANCHOR, ModelTemplates.FLAT_HANDHELD_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters Küste: Modelle";
	}
}
