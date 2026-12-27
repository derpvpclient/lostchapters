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
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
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
				shaped(RecipeCategory.DECORATIONS, WeatherBlocks.VANES.getFirst()).define('F', Items.FEATHER).define('C', Items.COPPER_INGOT).pattern("FCC").pattern(" C ").pattern(" C ")
					.unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT)).save(output);
				for (int i = 0; i < 4; i++) shapeless(RecipeCategory.DECORATIONS, WeatherBlocks.WAXED_VANES.get(i)).requires(WeatherBlocks.VANES.get(i)).requires(Items.HONEYCOMB).group("waxed_weather_vane")
					.unlockedBy("has_weather_vane", has(WeatherBlocks.VANES.get(i))).save(output);
				shaped(RecipeCategory.REDSTONE, WeatherBlocks.WEATHER_GLASS).define('S', ItemTags.WOODEN_SLABS).define('G', Items.GLASS).define('L', Items.LADDER).define('W', Items.WATER_BUCKET)
					.pattern("SSS").pattern("GLG").pattern("SWS").unlockedBy("has_tree_frog", has(WeatherItems.TREE_FROG_BOTTLE)).save(output);
				shaped(RecipeCategory.DECORATIONS, WeatherBlocks.WINDMILL_SAILS).define('W', ItemTags.WOOL).define('S', Items.STICK).define('L', ItemTags.LOGS).pattern("WSW").pattern("SLS").pattern("WSW")
					.unlockedBy("has_wool", has(ItemTags.WOOL)).save(output);
				WeatherItems.UMBRELLAS.forEach((color, item) -> shaped(RecipeCategory.TOOLS, item).define('W', Items.WOOL.pick(color)).define('S', Items.STICK).pattern("WWW").pattern(" S ").pattern(" S ")
					.group("umbrella").unlockedBy("has_wool", has(ItemTags.WOOL)).save(output));
				rocket(WeatherItems.RAIN_ROCKET, DefaultCustomIngredients.components(Ingredient.of(Items.POTION), b -> b.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER))));
				rocket(WeatherItems.COLD_ROCKET, Ingredient.of(Items.SNOW_BLOCK));
				rocket(WeatherItems.STORM_ROCKET, Ingredient.of(WeatherItems.HAILSTONE));
				rocket(WeatherItems.CLEAR_ROCKET, Ingredient.of(Items.SPONGE));
				for (ItemLike[] pair : new ItemLike[][] {{WeatherItems.RAW_VENISON, WeatherItems.COOKED_VENISON}, {WeatherItems.RAW_FROG_LEGS, WeatherItems.COOKED_FROG_LEGS}}) {
					simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
			}

			private void rocket(Item rocket, Ingredient filling) {
				shapeless(RecipeCategory.MISC, rocket).requires(filling).requires(Items.PAPER).requires(Items.GUNPOWDER).requires(Items.STICK).group("cloud_rocket")
					.unlockedBy("has_gunpowder", has(Items.GUNPOWDER)).save(output);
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
