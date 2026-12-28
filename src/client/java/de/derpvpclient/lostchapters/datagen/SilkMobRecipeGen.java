package de.derpvpclient.lostchapters.datagen;


import static de.derpvpclient.lostchapters.silkwood.entity.SilkMobs.*;

import de.derpvpclient.lostchapters.silkwood.SilkBlocks;
import de.derpvpclient.lostchapters.silkwood.SilkItems;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.ItemLike;

/** Rezepte des End-Updates (Wesen). */
public class SilkMobRecipeGen extends FabricRecipeProvider {
	public SilkMobRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				shaped(RecipeCategory.BUILDING_BLOCKS, SilkBlocks.CHITIN_TILES, 4).define('P', SilkItems.BEETLE_PLATE).pattern("PP").pattern("PP").unlockedBy("has_beetle_plate", has(SilkItems.BEETLE_PLATE)).save(output);
				shaped(RecipeCategory.BUILDING_BLOCKS, Items.TINTED_GLASS, 4).define('G', Items.GLASS).define('D', DARK_DUST)
					.pattern(" G ").pattern("GDG").pattern(" G ").unlockedBy("has_dark_dust", has(DARK_DUST)).save(output, "lostchapters:tinted_glass_from_dark_dust");
				shapeless(RecipeCategory.MISC, Items.DYE.pick(DyeColor.BLACK)).requires(DARK_DUST).group("black_dye").unlockedBy("has_dark_dust", has(DARK_DUST)).save(output, "lostchapters:black_dye_from_dark_dust");
				for (ItemLike[] pair : new ItemLike[][] {{RAW_SILKWORM, COOKED_SILKWORM}, {RAW_MOTH, COOKED_MOTH}, {RAW_BEETLE, COOKED_BEETLE}}) {
					simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters End, Wesen: Rezepte";
	}
}
