package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.silkwood.SilkBlocks.*;

import de.derpvpclient.lostchapters.silkwood.SilkFamilies;
import de.derpvpclient.lostchapters.silkwood.SilkItems;
import de.derpvpclient.lostchapters.silkwood.SilkTags;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

/** Rezepte des End-Updates (Welt). */
public class SilkWorldRecipeGen extends FabricRecipeProvider {
	public SilkWorldRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				SilkFamilies.ALL.forEach(f -> generateRecipes(f, FeatureFlags.VANILLA_SET));
				planksFromLog(MOONWOOD.planks, SilkTags.MOONWOOD_LOGS_ITEM, 4);
				woodFromLogs(MOONWOOD.wood, MOONWOOD.log);
				woodFromLogs(MOONWOOD.strippedWood, MOONWOOD.strippedLog);
				shelf(MOONWOOD_SHELF, MOONWOOD.strippedLog);
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, SILK_BLOCK, SilkItems.MOON_SILK);
				shapeless(RecipeCategory.MISC, SilkItems.MOON_SILK, 4).requires(SILK_BLOCK).unlockedBy("has_silk_block", has(SILK_BLOCK)).save(output, "lostchapters:moon_silk_from_block");
				shapeless(RecipeCategory.DECORATIONS, SILK_STRANDS, 3).requires(SilkItems.MOON_SILK).unlockedBy("has_moon_silk", has(SilkItems.MOON_SILK)).save(output);
				// Seidenseil: drei Stränge untereinander, sieht im Raster schon aus wie ein Seil.
				shaped(RecipeCategory.TRANSPORTATION, SILK_ROPE).define('S', SilkItems.MOON_SILK).pattern("S").pattern("S").pattern("S")
					.unlockedBy("has_moon_silk", has(SilkItems.MOON_SILK)).save(output);
				shaped(RecipeCategory.BUILDING_BLOCKS, CHITIN_TILES, 8).define('P', SilkItems.BEETLE_PLATE).define('E', Blocks.END_STONE_BRICKS)
					.pattern("EEE").pattern("EPE").pattern("EEE").unlockedBy("has_beetle_plate", has(SilkItems.BEETLE_PLATE)).save(output);
				for (ItemLike r : new ItemLike[] {CHITIN_TILE_STAIRS, CHITIN_TILE_WALL, CHISELED_CHITIN_TILES}) stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, r, CHITIN_TILES);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CHITIN_TILE_SLAB, CHITIN_TILES, 2);
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters End, Welt: Rezepte";
	}
}
