package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.roots.RootBlocks.*;
import static de.derpvpclient.lostchapters.roots.RootItems.*;

import de.derpvpclient.lostchapters.roots.RootFamilies;
import de.derpvpclient.lostchapters.roots.RootTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.ItemLike;

/** Rezepte des Wurzelhöhlen-Updates. */
public class RootRecipeGen extends FabricRecipeProvider {
	public RootRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				generateRecipes(RootFamilies.ROOTWOOD, FeatureFlags.VANILLA_SET);
				planksFromLog(ROOT.planks, RootTags.ROOTWOOD_LOGS_ITEM, 4);
				woodFromLogs(ROOT.wood, ROOT.log);
				woodFromLogs(ROOT.strippedWood, ROOT.strippedLog);
				shelf(ROOTWOOD_SHELF, ROOT.strippedLog);
				shapeless(RecipeCategory.BUILDING_BLOCKS, GLOWING_ROOT).requires(ROOT.log).requires(GLOW_TUBER).unlockedBy("has_glow_tuber", has(GLOW_TUBER)).save(output);
				for (ItemLike[] pair : new ItemLike[][] {{GRUB, COOKED_GRUB}, {RAW_MOLE, COOKED_MOLE}}) {
					simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Wurzelhöhlen: Rezepte";
	}
}
