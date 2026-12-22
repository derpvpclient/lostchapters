package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.volcano.VolcanoBlocks.*;

import de.derpvpclient.lostchapters.volcano.VolcanoFamilies;
import de.derpvpclient.lostchapters.volcano.VolcanoItems;
import de.derpvpclient.lostchapters.volcano.VolcanoTags;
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

/** Rezepte der Vulkaninseln. */
public class VolcanoRecipeGen extends FabricRecipeProvider {
	public VolcanoRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				VolcanoFamilies.ALL.forEach(f -> generateRecipes(f, FeatureFlags.VANILLA_SET));
				planksFromLog(EMBER.planks, VolcanoTags.EMBER_LOGS_ITEM, 4);
				woodFromLogs(EMBER.wood, EMBER.log);
				woodFromLogs(EMBER.strippedWood, EMBER.strippedLog);
				// Basaltziegel aus geschliffenem Basalt, wie Steinziegel aus Stein.
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, BASALT_BRICKS, Items.POLISHED_BASALT);
				for (ItemLike r : new ItemLike[] {BASALT_BRICKS, BASALT_BRICK_STAIRS, BASALT_BRICK_WALL, CHISELED_BASALT_BRICKS})
					stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, r, Items.POLISHED_BASALT);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, BASALT_BRICK_SLAB, Items.POLISHED_BASALT, 2);
				nineBlockStorageRecipes(RecipeCategory.MISC, VolcanoItems.SULFUR, RecipeCategory.BUILDING_BLOCKS, SULFUR_BLOCK);
				oreSmelting(List.of(SULFUR_ORE, BASALT_SULFUR_ORE), RecipeCategory.MISC, CookingBookCategory.MISC, VolcanoItems.SULFUR, 0.2f, 200, "sulfur");
				// Schießpulver aus Schwefel und Holzkohle.
				shapeless(RecipeCategory.MISC, Items.GUNPOWDER, 2).requires(VolcanoItems.SULFUR).requires(VolcanoItems.SULFUR).requires(Items.CHARCOAL)
					.unlockedBy("has_sulfur", has(VolcanoItems.SULFUR)).save(this.output, "lostchapters:gunpowder_from_sulfur");
				// Glutfackel: Glutharz statt Kohle.
				shaped(RecipeCategory.DECORATIONS, EMBER_TORCH_ITEM, 4).define('#', Items.STICK).define('X', VolcanoItems.EMBER_RESIN)
					.pattern("X").pattern("#").unlockedBy("has_ember_resin", has(VolcanoItems.EMBER_RESIN)).save(output);
				// Obsidianglas: Obsidian mit Glas umgeben.
				shaped(RecipeCategory.BUILDING_BLOCKS, OBSIDIAN_GLASS, 4).define('G', Items.GLASS).define('O', Items.OBSIDIAN)
					.pattern(" G ").pattern("GOG").pattern(" G ").unlockedBy("has_obsidian", has(Items.OBSIDIAN)).save(output);
				// Inselküche: Fleisch braten.
				for (ItemLike[] pair : new ItemLike[][] {{VolcanoItems.RAW_FLAMINGO, VolcanoItems.COOKED_FLAMINGO}, {VolcanoItems.RAW_MONITOR, VolcanoItems.MONITOR_STEAK}}) {
					simpleCookingRecipe("smelting", net.minecraft.world.item.crafting.SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", net.minecraft.world.item.crafting.SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", net.minecraft.world.item.crafting.CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
				// Farbstoffe aus den Blumen der Mod.
				shapeless(RecipeCategory.MISC, Items.DYE.red()).requires(de.derpvpclient.lostchapters.ModBlocks.SUNDEW).group("red_dye")
					.unlockedBy("has_sundew", has(de.derpvpclient.lostchapters.ModBlocks.SUNDEW)).save(this.output, "lostchapters:red_dye_from_sundew");
				// Wollgras: aus den Samenhaaren lässt sich ein Faden drehen.
				shapeless(RecipeCategory.MISC, Items.STRING).requires(de.derpvpclient.lostchapters.ModBlocks.COTTON_GRASS, 3)
					.unlockedBy("has_cotton_grass", has(de.derpvpclient.lostchapters.ModBlocks.COTTON_GRASS)).save(this.output, "lostchapters:string_from_cotton_grass");
				shapeless(RecipeCategory.MISC, Items.DYE.white()).requires(de.derpvpclient.lostchapters.ModBlocks.COTTON_GRASS).group("white_dye")
					.unlockedBy("has_cotton_grass", has(de.derpvpclient.lostchapters.ModBlocks.COTTON_GRASS)).save(this.output, "lostchapters:white_dye_from_cotton_grass");
				shapeless(RecipeCategory.MISC, Items.DYE.lightBlue()).requires(de.derpvpclient.lostchapters.shroom.ShroomSetup.GLOWSHROOM).group("light_blue_dye")
					.unlockedBy("has_glowshroom", has(de.derpvpclient.lostchapters.shroom.ShroomSetup.GLOWSHROOM)).save(this.output, "lostchapters:light_blue_dye_from_glowshroom");
				shapeless(RecipeCategory.MISC, Items.DYE.orange()).requires(FIRE_LILY).group("orange_dye")
					.unlockedBy("has_fire_lily", has(FIRE_LILY)).save(this.output, "lostchapters:orange_dye_from_fire_lily");
				var raw = de.derpvpclient.lostchapters.shroom.ShroomMobs.RAW_PUFFBALL;
				var cooked = de.derpvpclient.lostchapters.shroom.ShroomMobs.COOKED_PUFFBALL;
				simpleCookingRecipe("smelting", net.minecraft.world.item.crafting.SmeltingRecipe::new, 200, raw, cooked, 0.35f);
				simpleCookingRecipe("smoking", net.minecraft.world.item.crafting.SmokingRecipe::new, 100, raw, cooked, 0.35f);
				simpleCookingRecipe("campfire_cooking", net.minecraft.world.item.crafting.CampfireCookingRecipe::new, 600, raw, cooked, 0.35f);
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Vulkaninseln: Rezepte";
	}
}
