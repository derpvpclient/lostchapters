package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.coast.CoastBlocks.*;

import de.derpvpclient.lostchapters.coast.CoastFamilies;
import de.derpvpclient.lostchapters.coast.CoastItems;
import de.derpvpclient.lostchapters.coast.CoastTags;
import java.util.List;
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
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;

/** Rezepte von Kapitel 2. */
public class CoastRecipeGen extends FabricRecipeProvider {
	public CoastRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				CoastFamilies.ALL.forEach(f -> generateRecipes(f, FeatureFlags.VANILLA_SET));
				planksFromLog(DRIFTWOOD.planks, CoastTags.DRIFTWOOD_LOGS_ITEM, 4);
				planksFromLog(TAMARISK.planks, CoastTags.TAMARISK_LOGS_ITEM, 4);
				for (WoodSet w : new WoodSet[] {DRIFTWOOD, TAMARISK}) {
					woodFromLogs(w.wood, w.log);
					woodFromLogs(w.strippedWood, w.strippedLog);
				}
				for (ItemLike r : new ItemLike[] {CHALK_STAIRS, CHALK_WALL, CHALK_BRICKS, CHALK_BRICK_STAIRS, CHALK_BRICK_WALL, CHISELED_CHALK_BRICKS})
					stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, r, CHALK);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CHALK_SLAB, CHALK, 2);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, CHALK_BRICK_SLAB, CHALK, 2);
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, REED_THATCH, BEACH_GRASS);
				nineBlockStorageRecipes(RecipeCategory.MISC, CoastItems.SALT, RecipeCategory.BUILDING_BLOCKS, SALT_BLOCK);
				oreSmelting(List.of(SALT_ORE, DEEPSLATE_SALT_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, CoastItems.SALT, 0.2f, 200, "salt");
				for (var pair : new net.minecraft.world.item.Item[][] {{CoastItems.RAW_HERRING, CoastItems.COOKED_HERRING}, {CoastItems.RAW_GOOSE, CoastItems.ROAST_GOOSE},
					{CoastItems.RAW_WADER, CoastItems.COOKED_WADER}, {CoastItems.RAW_CRAB, CoastItems.COOKED_CRAB}, {CoastItems.RAW_EEL, CoastItems.SMOKED_EEL}}) {
					simpleCookingRecipe("smelting", net.minecraft.world.item.crafting.SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", net.minecraft.world.item.crafting.SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", net.minecraft.world.item.crafting.CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
				shapeless(RecipeCategory.FOOD, CoastItems.SALTED_HERRING).requires(CoastItems.RAW_HERRING).requires(CoastItems.SALT)
					.unlockedBy("has_salt", has(CoastItems.SALT)).save(output);
				shapeless(RecipeCategory.FOOD, CoastItems.FISH_ROLL).requires(Items.BREAD).requires(CoastItems.COOKED_HERRING)
					.unlockedBy("has_cooked_herring", has(CoastItems.COOKED_HERRING)).save(output);
				shapeless(RecipeCategory.FOOD, CoastItems.LABSKAUS).requires(CoastItems.SALTED_HERRING).requires(Items.BAKED_POTATO).requires(Items.BEETROOT)
					.requires(Items.BOWL).unlockedBy("has_salted_herring", has(CoastItems.SALTED_HERRING)).save(output);
				shapeless(RecipeCategory.FOOD, CoastItems.FESTIVE_GOOSE).requires(CoastItems.ROAST_GOOSE).requires(de.derpvpclient.lostchapters.ModItems.CRANBERRIES)
					.requires(Items.BAKED_POTATO).requires(CoastItems.SALT).unlockedBy("has_roast_goose", has(CoastItems.ROAST_GOOSE)).save(output);
				shapeless(RecipeCategory.FOOD, CoastItems.CRAB_SOUP).requires(CoastItems.COOKED_CRAB).requires(CoastItems.COOKED_CRAB).requires(Items.KELP)
					.requires(Items.BOWL).unlockedBy("has_cooked_crab", has(CoastItems.COOKED_CRAB)).save(output);
				// Sachen aus Treibholz.
				shaped(RecipeCategory.MISC, FISH_TRAP).define('S', Items.STICK).define('T', Items.STRING).define('P', DRIFTWOOD.planks)
					.pattern("STS").pattern("S S").pattern("PPP").unlockedBy("has_driftwood_planks", has(DRIFTWOOD.planks)).save(output);
				shaped(RecipeCategory.MISC, BRINE_BARREL).define('P', DRIFTWOOD.planks).define('S', DRIFTWOOD.slab).define('X', CoastItems.SALT)
					.pattern("PSP").pattern("PXP").pattern("PSP").unlockedBy("has_salt", has(CoastItems.SALT)).save(output);
				shaped(RecipeCategory.DECORATIONS, BEACH_CHAIR).define('R', REED_THATCH).define('W', net.minecraft.tags.ItemTags.WOOL).define('P', DRIFTWOOD.planks)
					.pattern("RRR").pattern("RWR").pattern("PPP").unlockedBy("has_reed_thatch", has(REED_THATCH)).save(output);
				// Quallenschleim ist Schleim.
				shapeless(RecipeCategory.MISC, Items.SLIME_BALL).requires(CoastItems.JELLY).requires(CoastItems.JELLY).unlockedBy("has_jelly", has(CoastItems.JELLY))
					.save(this.output, "lostchapters:slime_ball_from_jelly");
				// Muschelschalen zermahlen: Knochenmehl. Möwenfedern sind Federn.
				shapeless(RecipeCategory.MISC, Items.BONE_MEAL, 3).requires(CoastItems.SEASHELL).unlockedBy("has_seashell", has(CoastItems.SEASHELL))
					.save(this.output, "lostchapters:bone_meal_from_seashell");
				shapeless(RecipeCategory.MISC, Items.FEATHER).requires(CoastItems.GULL_FEATHER).unlockedBy("has_gull_feather", has(CoastItems.GULL_FEATHER))
					.save(this.output, "lostchapters:feather_from_gull_feather");
				shapeless(RecipeCategory.MISC, Items.DYE.purple()).requires(SEA_LAVENDER).group("purple_dye")
					.unlockedBy("has_sea_lavender", has(SEA_LAVENDER)).save(this.output, "lostchapters:purple_dye_from_sea_lavender");
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Küste: Rezepte";
	}
}
