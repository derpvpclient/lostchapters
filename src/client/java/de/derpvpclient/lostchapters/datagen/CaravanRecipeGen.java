package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.caravan.CaravanBlocks.*;
import static de.derpvpclient.lostchapters.caravan.CaravanItems.*;

import de.derpvpclient.lostchapters.caravan.CaravanFamilies;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;

/** Rezepte des Karawanen-Updates. */
public class CaravanRecipeGen extends FabricRecipeProvider {
	public CaravanRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				CaravanFamilies.ALL.forEach(f -> generateRecipes(f, FeatureFlags.VANILLA_SET));
				planksFromLog(DATE_PALM.planks, CaravanTags.DATE_PALM_LOGS_ITEM, 4);
				woodFromLogs(DATE_PALM.wood, DATE_PALM.log);
				woodFromLogs(DATE_PALM.strippedWood, DATE_PALM.strippedLog);
				shelf(DATE_PALM_SHELF, DATE_PALM.strippedLog);
				shaped(RecipeCategory.BUILDING_BLOCKS, TURQUOISE_TILES, 8).define('S', Blocks.SMOOTH_SANDSTONE).define('D', Items.DYE.pick(DyeColor.CYAN))
					.pattern("SSS").pattern("SDS").pattern("SSS").unlockedBy("has_smooth_sandstone", has(Blocks.SMOOTH_SANDSTONE)).save(output);
				for (ItemLike r : new ItemLike[] {TURQUOISE_TILE_STAIRS, TURQUOISE_TILE_WALL, ORNATE_TURQUOISE_TILES}) stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, r, TURQUOISE_TILES);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, TURQUOISE_TILE_SLAB, TURQUOISE_TILES, 2);
				shaped(RecipeCategory.BUILDING_BLOCKS, WIND_LATTICE, 6).define('C', Blocks.CUT_SANDSTONE).define('S', Items.STICK)
					.pattern("CSC").pattern("S S").pattern("CSC").unlockedBy("has_cut_sandstone", has(Blocks.CUT_SANDSTONE)).save(output);
				shaped(RecipeCategory.DECORATIONS, CLAY_JAR, 2).define('B', Items.BRICK).pattern("B B").pattern("B B").pattern("BBB").unlockedBy("has_brick", has(Items.BRICK)).save(output);
				shaped(RecipeCategory.BUILDING_BLOCKS, CANAL_TILE, 5).define('S', Blocks.SANDSTONE).pattern("S S").pattern("SSS").unlockedBy("has_sandstone", has(Blocks.SANDSTONE)).save(output);
				carpet(SHAGGY_CARPET, SHAGGY_WOOL);
				shaped(RecipeCategory.DECORATIONS, CARAVAN_BELL).define('P', DATE_PALM.planks).define('W', SHAGGY_WOOL).define('G', Items.GOLD_BLOCK)
					.pattern("PPP").pattern("WGW").pattern("P P").unlockedBy("has_shaggy_wool", has(SHAGGY_WOOL)).save(output);
				SUN_SAILS.forEach((color, sail) -> shaped(RecipeCategory.DECORATIONS, sail, 3).define('C', Items.WOOL.pick(color)).define('W', Items.WOOL.pick(DyeColor.WHITE)).define('S', Items.STICK)
					.pattern("CWC").pattern("S S").group("sun_sail").unlockedBy("has_wool", has(Items.WOOL.pick(color))).save(output));
				shaped(RecipeCategory.TRANSPORTATION, SAND_SAILER).define('S', CaravanTags.SUN_SAILS_ITEM).define('L', CaravanTags.DATE_PALM_LOGS_ITEM).define('P', DATE_PALM.planks)
					.pattern("LS ").pattern("LS ").pattern("PPP").unlockedBy("has_date_palm_planks", has(DATE_PALM.planks)).save(output);
				shaped(RecipeCategory.COMBAT, STINGER_WHIP).define('N', SCORPION_STINGER).define('T', SCORPION_TAIL).define('S', Items.STICK)
					.pattern("  N").pattern(" T ").pattern("S  ").unlockedBy("has_scorpion_tail", has(SCORPION_TAIL)).save(output);
				for (ItemLike[] pair : new ItemLike[][] {{RAW_GIANT_HAUNCH, COOKED_GIANT_HAUNCH}, {RAW_OSTRICH, COOKED_OSTRICH}, {RAW_JERBOA, COOKED_JERBOA}, {OSTRICH_EGG, FRIED_OSTRICH_EGG}}) {
					simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Karawane: Rezepte";
	}
}
