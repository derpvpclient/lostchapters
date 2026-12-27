package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.storm.StormBlocks.*;

import de.derpvpclient.lostchapters.storm.StormFamilies;
import de.derpvpclient.lostchapters.storm.StormItems;
import de.derpvpclient.lostchapters.storm.StormTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.ItemLike;

/** Rezepte des Gewitter-Updates. */
public class StormRecipeGen extends FabricRecipeProvider {
	public StormRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				StormFamilies.ALL.forEach(f -> generateRecipes(f, FeatureFlags.VANILLA_SET));
				planksFromLog(PINE.planks, StormTags.LIGHTNING_PINE_LOGS_ITEM, 4);
				woodFromLogs(PINE.wood, PINE.log);
				woodFromLogs(PINE.strippedWood, PINE.strippedLog);
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, SCHIST_BRICKS, SCHIST);
				for (ItemLike r : new ItemLike[] {SCHIST_BRICKS, SCHIST_BRICK_STAIRS, SCHIST_BRICK_WALL, CHISELED_SCHIST_BRICKS})
					stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, r, SCHIST);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, SCHIST_BRICK_SLAB, SCHIST, 2);
				// Sturmlampe: Funkenkern in einer Fassung aus Kupfer.
				shaped(RecipeCategory.REDSTONE, STORM_LAMP).define('C', Items.COPPER_INGOT).define('F', StormItems.SPARK_CORE)
					.pattern(" C ").pattern("CFC").pattern(" C ").unlockedBy("has_spark_core", has(StormItems.SPARK_CORE)).save(output);
				// Donnertrommel: Fell oben, Kupferband, Holz darunter.
				shaped(RecipeCategory.DECORATIONS, THUNDER_DRUM).define('L', Items.LEATHER).define('C', Items.COPPER_INGOT).define('P', PINE.planks)
					.pattern("LLL").pattern("CPC").pattern("PPP").unlockedBy("has_planks", has(PINE.planks)).save(output);
				Item[] dyes = {Items.DYE.blue(), Items.DYE.yellow(), Items.DYE.red(), Items.DYE.green()};
				for (int i = 0; i < 4; i++) {
					shaped(RecipeCategory.DECORATIONS, SHRINE_DRUMS[i]).define('S', SCHIST_BRICKS).define('L', Items.LEATHER).define('C', Items.COPPER_INGOT).define('D', dyes[i])
						.pattern("SCS").pattern("CLC").pattern("SDS").unlockedBy("has_schist_bricks", has(SCHIST_BRICKS)).save(output);
				}
				for (ItemLike[] pair : new ItemLike[][] {{StormItems.RAW_BISON, StormItems.COOKED_BISON}, {StormItems.RAW_MARMOT, StormItems.COOKED_MARMOT}}) {
					simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Gewitter: Rezepte";
	}
}
