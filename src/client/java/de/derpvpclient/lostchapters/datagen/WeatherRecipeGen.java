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
import net.minecraft.world.item.crafting.Recipe;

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
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Wetter: Rezepte";
	}
}
