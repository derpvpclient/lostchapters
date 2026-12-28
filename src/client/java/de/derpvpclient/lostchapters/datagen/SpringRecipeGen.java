package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.springs.SpringBlocks.*;
import static de.derpvpclient.lostchapters.springs.SpringItems.*;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.springs.SpringTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;

/** Rezepte des Heiße-Quellen-Updates. */
public class SpringRecipeGen extends FabricRecipeProvider {
	public SpringRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				shaped(RecipeCategory.DECORATIONS, PAPER_LANTERNS.get(DyeColor.WHITE), 4).define('P', Items.PAPER).define('B', Items.BAMBOO).define('T', Items.TORCH)
					.pattern("PBP").pattern("PTP").pattern("PBP").group("paper_lantern").unlockedBy("has_paper", has(Items.PAPER)).save(output);
				PAPER_LANTERNS.forEach((color, lantern) -> shapeless(RecipeCategory.DECORATIONS, lantern).requires(SpringTags.PAPER_LANTERNS_ITEM).requires(Items.DYE.pick(color))
					.group("dyed_paper_lantern").unlockedBy("has_paper_lantern", has(SpringTags.PAPER_LANTERNS_ITEM)).save(output, ResourceKey.create(Registries.RECIPE, Ids.of("dye_" + color.getSerializedName() + "_paper_lantern"))));
				shaped(RecipeCategory.DECORATIONS, STONE_LANTERN).define('S', Items.STONE_BRICK_SLAB).define('T', Items.TORCH).define('W', Items.STONE_BRICK_WALL)
					.pattern("S").pattern("T").pattern("W").unlockedBy("has_stone_bricks", has(Items.STONE_BRICKS)).save(output);
				simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, RAW_TANUKI, COOKED_TANUKI, 0.35f);
				simpleCookingRecipe("smoking", SmokingRecipe::new, 100, RAW_TANUKI, COOKED_TANUKI, 0.35f);
				simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, RAW_TANUKI, COOKED_TANUKI, 0.35f);
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Heiße Quellen: Rezepte";
	}
}
