package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import de.derpvpclient.lostchapters.weather.WeatherItems;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.ItemLike;

/** Rezepte des Wetter-Updates. */
public class WeatherRecipeGen extends FabricRecipeProvider {
	public WeatherRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				shaped(RecipeCategory.BUILDING_BLOCKS, WeatherBlocks.HAIL_BLOCK).define('H', WeatherItems.HAILSTONE).pattern("HH").pattern("HH")
					.unlockedBy("has_hailstone", has(WeatherItems.HAILSTONE)).save(output);
				shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 3).requires(WeatherItems.ANTLERS).unlockedBy("has_antlers", has(WeatherItems.ANTLERS)).save(output, recipe("bone_meal_from_antlers"));
				for (ItemLike[] pair : new ItemLike[][] {{WeatherItems.RAW_VENISON, WeatherItems.COOKED_VENISON}, {WeatherItems.RAW_FROG_LEGS, WeatherItems.COOKED_FROG_LEGS}}) {
					simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
			}
		};
	}

	private static ResourceKey<Recipe<?>> recipe(String name) {
		return ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, de.derpvpclient.lostchapters.Ids.of(name));
	}

	@Override
	public String getName() {
		return "Lost Chapters Wetter: Rezepte";
	}
}
