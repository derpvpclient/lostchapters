package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.crow.CrowBlocks.*;
import static de.derpvpclient.lostchapters.crow.CrowItems.*;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.ItemLike;

/** Rezepte des Krähenfelder-Updates. */
public class CrowRecipeGen extends FabricRecipeProvider {
	public CrowRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				shaped(RecipeCategory.DECORATIONS, SCARECROW).define('H', Items.HAY_BLOCK).define('W', Items.WHEAT).define('S', Items.STICK)
					.pattern(" W ").pattern("SHS").pattern(" S ").unlockedBy("has_wheat", has(Items.WHEAT)).save(output);
				shaped(RecipeCategory.COMBAT, STRAW_HAT).define('W', Items.WHEAT).define('S', Items.STRING)
					.pattern(" W ").pattern("WSW").unlockedBy("has_wheat", has(Items.WHEAT)).save(output);
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, STRAW_THATCH, Items.WHEAT);
				generateRecipes(THATCH, net.minecraft.world.flag.FeatureFlagSet.of(net.minecraft.world.flag.FeatureFlags.VANILLA));
				chime(BAMBOO_WIND_CHIME, Items.BAMBOO);
				chime(COPPER_WIND_CHIME, Items.COPPER_INGOT);
				chime(AMETHYST_WIND_CHIME, Items.AMETHYST_SHARD);
				for (ItemLike[] pair : new ItemLike[][] {{RAW_CROW, COOKED_CROW}}) {
					simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
			}

			/** Oben Schnur und Holz, darunter hängen drei Klangteile. */
			private void chime(ItemLike result, ItemLike part) {
				shaped(RecipeCategory.DECORATIONS, result).define('F', Items.STRING).define('B', ItemTags.WOODEN_SLABS).define('P', part)
					.pattern(" F ").pattern(" B ").pattern("PPP").unlockedBy("has_part", has(part)).save(output);
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Krähenfelder: Rezepte";
	}
}
