package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.ModBlocks;
import de.derpvpclient.lostchapters.ModFamilies;
import de.derpvpclient.lostchapters.ModItems;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TexturedModel;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class ModelGen extends FabricModelProvider {
	public ModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		gen.woodProvider(ModBlocks.ALDER_LOG).logWithHorizontal(ModBlocks.ALDER_LOG).wood(ModBlocks.ALDER_WOOD);
		gen.woodProvider(ModBlocks.STRIPPED_ALDER_LOG).logWithHorizontal(ModBlocks.STRIPPED_ALDER_LOG).wood(ModBlocks.STRIPPED_ALDER_WOOD);
		gen.woodProvider(ModBlocks.BEAVER_DAM).log(ModBlocks.BEAVER_DAM);
		ModFamilies.ALL.forEach(f -> gen.family(f.getBaseBlock()).generateFor(f));
		gen.createTrivialBlock(ModBlocks.ALDER_LEAVES, TexturedModel.LEAVES);
		gen.createPlantWithDefaultItem(ModBlocks.ALDER_SAPLING, ModBlocks.POTTED_ALDER_SAPLING, BlockModelGenerators.PlantType.NOT_TINTED);

		gen.createTrivialCube(ModBlocks.PEAT);
		gen.createTrivialCube(ModBlocks.DRIED_PEAT);
		gen.createTrivialCube(ModBlocks.SPHAGNUM_MOSS);
		gen.createTrivialCube(ModBlocks.WET_SPHAGNUM_MOSS);
		gen.createTrivialCube(ModBlocks.BOG_IRON_ORE);
		gen.createTrivialBlock(ModBlocks.BOG_ALTAR, net.minecraft.client.data.models.model.TexturedModel.CUBE_BOTTOM_TOP);
		gen.createTrivialCube(ModBlocks.AMBER_BLOCK);
		gen.createTrivialCube(de.derpvpclient.lostchapters.meteor.Meteors.STAR_LAMP);
		gen.createTrivialCube(de.derpvpclient.lostchapters.meteor.Meteors.IRON_METEORITE);
		gen.createTrivialCube(de.derpvpclient.lostchapters.meteor.Meteors.STAR_METEORITE);
		gen.createTrivialCube(de.derpvpclient.lostchapters.meteor.Meteors.SCORCHED_EARTH);
		gen.createTrivialCube(de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_METEORITE);
		gen.createTrivialCube(de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_LAMP);
		// Meteorit: heiß mit glühenden Rissen, abgekühlt dunkel.
		for (var meteorite : new net.minecraft.world.level.block.Block[] {de.derpvpclient.lostchapters.meteor.Meteors.METEORITE, de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_METEORITE}) {
			var cold = BlockModelGenerators.plainVariant(TexturedModel.CUBE.create(meteorite, gen.modelOutput));
			var hot = BlockModelGenerators.plainVariant(gen.createSuffixedVariant(meteorite, "_hot", ModelTemplates.CUBE_ALL, TextureMapping::cube));
			gen.blockStateOutput.accept(net.minecraft.client.data.models.blockstates.MultiVariantGenerator.dispatch(meteorite)
				.with(BlockModelGenerators.createBooleanModelDispatch(de.derpvpclient.lostchapters.meteor.MeteoriteBlock.HOT, hot, cold)));
		}
		gen.createAirLikeBlock(de.derpvpclient.lostchapters.meteor.MeteorItems.STAR_GLOW, de.derpvpclient.lostchapters.meteor.Meteors.STAR_SHARD);
		for (var c : de.derpvpclient.lostchapters.meteor.MeteorBlocks.ALL) {
			gen.family(c.bricks).generateFor(c.family);
			for (var b : new net.minecraft.world.level.block.Block[] {c.polished, c.sky, c.glass}) gen.createTrivialCube(b);
			var off = BlockModelGenerators.plainVariant(TexturedModel.CUBE.create(c.tile, gen.modelOutput));
			var on = BlockModelGenerators.plainVariant(gen.createSuffixedVariant(c.tile, "_lit", ModelTemplates.CUBE_ALL, TextureMapping::cube));
			gen.blockStateOutput.accept(net.minecraft.client.data.models.blockstates.MultiVariantGenerator.dispatch(c.tile)
				.with(BlockModelGenerators.createBooleanModelDispatch(de.derpvpclient.lostchapters.meteor.StarTileBlock.LIT, on, off)));
			gen.createCrossBlockWithDefaultItem(c.hangingStar, BlockModelGenerators.PlantType.NOT_TINTED);
		}
		gen.family(de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_STONE).generateFor(de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_FAMILY);
		nebula(gen, de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA);
		gen.createBrushableBlock(ModBlocks.SUSPICIOUS_PEAT);
		gen.createLantern(ModBlocks.AMBER_LANTERN);
		gen.createTrivialBlock(ModBlocks.BOG_SOIL, TexturedModel.createDefault(
			b -> new TextureMapping().put(TextureSlot.TOP, TextureMapping.getBlockTexture(b, "_top"))
				.put(TextureSlot.SIDE, TextureMapping.getBlockTexture(b, "_side"))
				.put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(de.derpvpclient.lostchapters.ModBlocks.PEAT)),
			ModelTemplates.CUBE_BOTTOM_TOP));

		gen.createCrossBlockWithDefaultItem(ModBlocks.COTTON_GRASS, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createCrossBlockWithDefaultItem(ModBlocks.SUNDEW, BlockModelGenerators.PlantType.NOT_TINTED);
		gen.createCrossBlock(ModBlocks.CRANBERRY_BUSH, BlockModelGenerators.PlantType.NOT_TINTED, BlockStateProperties.AGE_3, 0, 1, 2, 3);
	}

	/** Je Position im 4x4x4-Würfel ein Modell, dessen sechs Seiten den passenden Ausschnitt zeigen. */
	private static void nebula(BlockModelGenerators gen, net.minecraft.world.level.block.Block block) {
		int last = de.derpvpclient.lostchapters.meteor.NebulaBlock.SIZE - 1;
		gen.blockStateOutput.accept(net.minecraft.client.data.models.blockstates.MultiVariantGenerator.dispatch(block).with(
			net.minecraft.client.data.models.blockstates.PropertyDispatch.initial(de.derpvpclient.lostchapters.meteor.NebulaBlock.X, de.derpvpclient.lostchapters.meteor.NebulaBlock.Y,
				de.derpvpclient.lostchapters.meteor.NebulaBlock.Z).generate((x, y, z) -> {
					java.util.function.BiFunction<Integer, Integer, net.minecraft.client.resources.model.sprite.Material> part = (col, row) -> TextureMapping.getBlockTexture(block, "_" + col + "_" + row);
					var textures = new TextureMapping().put(TextureSlot.PARTICLE, part.apply(x, last - y))
						.put(TextureSlot.SOUTH, part.apply(x, last - y)).put(TextureSlot.NORTH, part.apply(last - x, last - y))
						.put(TextureSlot.WEST, part.apply(z, last - y)).put(TextureSlot.EAST, part.apply(last - z, last - y))
						.put(TextureSlot.UP, part.apply(x, z)).put(TextureSlot.DOWN, part.apply(x, last - z));
					return BlockModelGenerators.plainVariant(ModelTemplates.CUBE.createWithSuffix(block, "_" + x + "_" + y + "_" + z, textures, gen.modelOutput));
				})));
		// In der Hand der Ausschnitt mit dem hellen Kern.
		gen.registerSimpleItemModel(block, net.minecraft.client.data.models.model.ModelLocationUtils.getModelLocation(block, "_2_2_2"));
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (var item : de.derpvpclient.lostchapters.dungeon.Dungeons.CREATIVE) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		gen.generateFlatItem(de.derpvpclient.lostchapters.dungeon.Crypt.CRYPT_KNIGHT_SPAWN_EGG, ModelTemplates.FLAT_ITEM);
		gen.generateFlatItem(de.derpvpclient.lostchapters.meteor.Meteors.STAR_SHARD, ModelTemplates.FLAT_ITEM);
		gen.generateFlatItem(de.derpvpclient.lostchapters.meteor.MeteorItems.STAR_ARROW, ModelTemplates.FLAT_ITEM);
		gen.itemModelOutput.accept(de.derpvpclient.lostchapters.meteor.MeteorItems.STAR_COMPASS, net.minecraft.client.data.models.model.ItemModelUtils.rangeSelect(new net.minecraft.client.renderer.item.properties.numeric.CompassAngle(true,
			net.minecraft.client.renderer.item.properties.numeric.CompassAngleState.CompassTarget.LODESTONE), 32.0F, gen.createCompassModels(de.derpvpclient.lostchapters.meteor.MeteorItems.STAR_COMPASS)));
		gen.generateFlatItem(de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_SHARD, ModelTemplates.FLAT_ITEM);
		gen.generateFlatItem(ModItems.PEAT_BRICK, ModelTemplates.FLAT_ITEM);
		gen.generateFlatItem(ModItems.BOG_AMBER, ModelTemplates.FLAT_ITEM);
		gen.generateFlatItem(ModItems.CRANBERRY_PIE, ModelTemplates.FLAT_ITEM);
		for (var item : new net.minecraft.world.item.Item[] {ModItems.ALDER_BARK, ModItems.CRANE_FEATHER, ModItems.BEAVER_PELT, ModItems.RAW_CRANE, ModItems.COOKED_CRANE,
			ModItems.RAW_BEAVER, ModItems.COOKED_BEAVER, ModItems.CRANE_WITH_CRANBERRY_SAUCE, ModItems.BOG_STEW, ModItems.CRANE_SPAWN_EGG, ModItems.BEAVER_SPAWN_EGG, ModItems.WISP_EMBER, ModItems.WISP_SPAWN_EGG,
			ModItems.BRONZE_FIBULA, ModItems.SCHRAT_ROOT, ModItems.BOG_BOOTS, ModItems.BOG_BODY_SPAWN_EGG, ModItems.BOG_SCHRAT_SPAWN_EGG,
			ModItems.HEART_OF_THE_BOG, ModItems.BOG_WARDEN_SPAWN_EGG, ModItems.RAW_GROUSE, ModItems.COOKED_GROUSE, ModItems.GROUSE_WITH_MUSHROOMS, ModItems.OWL_SPAWN_EGG, ModItems.BLACK_GROUSE_SPAWN_EGG, ModItems.DRAGONFLY_SPAWN_EGG}) {
			gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		}
	}
}
