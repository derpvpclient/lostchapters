package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.marble.Marble.*;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;

/** Modelle, Beute, Rezepte, Tags und Namen des Marmors. */
public final class MarbleGen {
	private MarbleGen() {}

	public static class Models extends FabricModelProvider {
		public Models(FabricPackOutput output) {
			super(output);
		}

		@Override
		public void generateBlockStateModels(BlockModelGenerators gen) {
			FAMILIES.forEach(f -> gen.family(f.getBaseBlock()).generateFor(f));
			gen.createTrivialCube(RAW_MARBLE);
			gen.woodProvider(MARBLE_PILLAR).logWithHorizontal(MARBLE_PILLAR);
		}

		@Override
		public void generateItemModels(ItemModelGenerators gen) {}

		@Override
		public String getName() {
			return "Lost Chapters Marmor: Modelle";
		}
	}

	public static class Loot extends FabricBlockLootSubProvider {
		public Loot(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		public void generate() {
			for (Block b : ALL) {
				if (SLABS.contains(b)) add(b, createSlabItemTable(b));
				else dropSelf(b);
			}
		}

		@Override
		public String getName() {
			return "Lost Chapters Marmor: Blockbeute";
		}
	}

	public static class Recipes extends FabricRecipeProvider {
		public Recipes(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
			super(output, registries);
		}

		@Override
		protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
			return new RecipeProvider(recipes, advancements) {
				@Override
				public void buildRecipes() {
					FAMILIES.forEach(f -> generateRecipes(f, FeatureFlags.VANILLA_SET));
					shaped(RecipeCategory.BUILDING_BLOCKS, MARBLE, 4).define('#', RAW_MARBLE).pattern("##").pattern("##").unlockedBy("has_raw_marble", has(RAW_MARBLE)).save(output);
					shaped(RecipeCategory.BUILDING_BLOCKS, POLISHED_MARBLE, 4).define('#', MARBLE).pattern("##").pattern("##").unlockedBy("has_marble", has(MARBLE)).save(output);
					shaped(RecipeCategory.BUILDING_BLOCKS, MARBLE_BRICKS, 4).define('#', POLISHED_MARBLE).pattern("##").pattern("##").unlockedBy("has_polished_marble", has(POLISHED_MARBLE)).save(output);
					shaped(RecipeCategory.BUILDING_BLOCKS, MARBLE_PILLAR, 2).define('#', POLISHED_MARBLE).pattern("#").pattern("#").unlockedBy("has_polished_marble", has(POLISHED_MARBLE)).save(output);
					// Wie im Steinbruch: aus dem rohen Block lässt sich jede Form direkt sägen, ohne Ofen.
					cut(RAW_MARBLE, MARBLE);
					for (Block from : new Block[] {RAW_MARBLE, MARBLE}) cut(from, MARBLE_STAIRS, MARBLE_SLAB, MARBLE_WALL, POLISHED_MARBLE);
					for (Block from : new Block[] {RAW_MARBLE, MARBLE, POLISHED_MARBLE})
						cut(from, CHISELED_MARBLE, MARBLE_PILLAR, POLISHED_MARBLE_STAIRS, POLISHED_MARBLE_SLAB, POLISHED_MARBLE_WALL, MARBLE_BRICKS);
					for (Block from : new Block[] {RAW_MARBLE, MARBLE, POLISHED_MARBLE, MARBLE_BRICKS})
						cut(from, CRACKED_MARBLE_BRICKS, MARBLE_BRICK_STAIRS, MARBLE_BRICK_SLAB, MARBLE_BRICK_WALL);
				}

				private void cut(Block from, Block... to) {
					for (Block b : to) stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, b, from, SLABS.contains(b) ? 2 : 1);
				}
			};
		}

		@Override
		public String getName() {
			return "Lost Chapters Marmor: Rezepte";
		}
	}

	static void blockTags(CoastTagGen.BlockTagger b, CoastTagGen.SharedTagger s) {
		s.tag(BlockItemTags.STAIRS, MARBLE_STAIRS, POLISHED_MARBLE_STAIRS, MARBLE_BRICK_STAIRS);
		s.tag(BlockItemTags.SLABS, SLABS.toArray(Block[]::new));
		s.tag(BlockItemTags.WALLS, MARBLE_WALL, POLISHED_MARBLE_WALL, MARBLE_BRICK_WALL);
		b.tag(BlockTags.MINEABLE_WITH_PICKAXE, ALL.toArray(Block[]::new));
		// Höhlen und Erze behandeln ihn wie Granit.
		b.tag(BlockTags.BASE_STONE_OVERWORLD, RAW_MARBLE);
		b.tag(BlockTags.STONE_ORE_REPLACEABLES, RAW_MARBLE);
	}

	static void german(TranslationBuilder t) {
		names(t, "Roher Marmor", "Marmor", "Marmortreppe", "Marmorstufe", "Marmormauer", "Gemeißelter Marmor", "Marmorsäule", "Polierter Marmor", "Polierte Marmortreppe",
			"Polierte Marmorstufe", "Polierte Marmormauer", "Marmorziegel", "Rissige Marmorziegel", "Marmorziegeltreppe", "Marmorziegelstufe", "Marmorziegelmauer");
	}

	static void english(TranslationBuilder t) {
		names(t, "Raw Marble", "Marble", "Marble Stairs", "Marble Slab", "Marble Wall", "Chiseled Marble", "Marble Pillar", "Polished Marble", "Polished Marble Stairs",
			"Polished Marble Slab", "Polished Marble Wall", "Marble Bricks", "Cracked Marble Bricks", "Marble Brick Stairs", "Marble Brick Slab", "Marble Brick Wall");
	}

	/** Reihenfolge wie in Marble.ALL. */
	private static void names(TranslationBuilder t, String... names) {
		for (int i = 0; i < ALL.size(); i++) t.add(ALL.get(i), names[i]);
	}
}
