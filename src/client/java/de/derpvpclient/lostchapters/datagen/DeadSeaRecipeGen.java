package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks.*;

import de.derpvpclient.lostchapters.deadsea.DeadSeaFamilies;
import de.derpvpclient.lostchapters.deadsea.DeadSeaItems;
import de.derpvpclient.lostchapters.deadsea.DeadSeaTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.ItemLike;

/** Rezepte des Nether-Updates. */
public class DeadSeaRecipeGen extends FabricRecipeProvider {
	public DeadSeaRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				DeadSeaFamilies.ALL.forEach(f -> generateRecipes(f, FeatureFlags.VANILLA_SET));
				planksFromLog(REEFWOOD.planks, DeadSeaTags.REEFWOOD_LOGS_ITEM, 4);
				woodFromLogs(REEFWOOD.wood, REEFWOOD.log);
				woodFromLogs(REEFWOOD.strippedWood, REEFWOOD.strippedLog);
				shelf(REEFWOOD_SHELF, REEFWOOD.strippedLog);
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, SALT_BLOCK, DeadSeaItems.SALT);
				shapeless(RecipeCategory.MISC, DeadSeaItems.SALT, 4).requires(SALT_CRUST).unlockedBy("has_salt_crust", has(SALT_CRUST)).save(output, "lostchapters:salt_from_crust");
				shapeless(RecipeCategory.MISC, DeadSeaItems.SALT, 4).requires(SALT_BLOCK).unlockedBy("has_salt_block", has(SALT_BLOCK)).save(output, "lostchapters:salt_from_block");
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, SALT_BRICKS, SALT_BLOCK);
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, SALT_CRYSTAL_BLOCK, SALT_CRYSTAL);
				for (ItemLike r : new ItemLike[] {SALT_STAIRS, SALT_WALL, SALT_BRICKS, SALT_BRICK_STAIRS, SALT_BRICK_WALL, CHISELED_SALT_BRICKS})
					stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, r, SALT_BLOCK);
				for (ItemLike r : new ItemLike[] {SALT_SLAB, SALT_BRICK_SLAB}) stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, r, SALT_BLOCK, 2);
				for (ItemLike r : new ItemLike[] {SALT_BRICK_STAIRS, SALT_BRICK_WALL, CHISELED_SALT_BRICKS}) stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, r, SALT_BRICKS);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, SALT_BRICK_SLAB, SALT_BRICKS, 2);
				// Salzlampe: Kristall ringsum, Fackel innen, Riffholz als Fuß.
				shaped(RecipeCategory.DECORATIONS, SALT_LAMP).define('K', SALT_CRYSTAL).define('F', Items.TORCH).define('P', REEFWOOD.planks)
					.pattern(" K ").pattern("KFK").pattern(" P ").unlockedBy("has_salt_crystal", has(SALT_CRYSTAL)).save(output);
				// Muränenzahn: aus einem Zahn werden mehr Pfeile als aus Feuerstein.
				shaped(RecipeCategory.COMBAT, Items.ARROW, 8).define('Z', DeadSeaItems.MORAY_TOOTH).define('S', Items.STICK).define('F', Items.FEATHER)
					.pattern("Z").pattern("S").pattern("F").unlockedBy("has_moray_tooth", has(DeadSeaItems.MORAY_TOOTH)).save(output, "lostchapters:arrow_from_moray_tooth");
				for (ItemLike[] pair : new ItemLike[][] {{DeadSeaItems.RAW_RAY, DeadSeaItems.COOKED_RAY}, {DeadSeaItems.RAW_AMMONITE, DeadSeaItems.COOKED_AMMONITE}}) {
					simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Nether: Rezepte";
	}
}
