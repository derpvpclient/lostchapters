package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.ModBlocks.*;

import de.derpvpclient.lostchapters.ModFamilies;
import de.derpvpclient.lostchapters.ModItems;
import de.derpvpclient.lostchapters.ModTags;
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
import net.minecraft.world.item.crafting.Recipe;

public class RecipeGen extends FabricRecipeProvider {
	public RecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				ModFamilies.ALL.forEach(f -> generateRecipes(f, FeatureFlags.VANILLA_SET));
				planksFromLog(ALDER_PLANKS, ModTags.ALDER_LOGS_ITEM, 4);
				woodFromLogs(ALDER_WOOD, ALDER_LOG);
				woodFromLogs(STRIPPED_ALDER_WOOD, STRIPPED_ALDER_LOG);

				smeltingResultFromBase(DRIED_PEAT, PEAT);
				smeltingResultFromBase(ModItems.PEAT_BRICK, DRIED_PEAT);
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, PEAT_BRICKS, ModItems.PEAT_BRICK);
				shapeless(RecipeCategory.BUILDING_BLOCKS, MOSSY_PEAT_BRICKS).requires(PEAT_BRICKS).requires(SPHAGNUM_MOSS)
					.unlockedBy("has_sphagnum_moss", has(SPHAGNUM_MOSS)).save(output());
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, BOG_SOIL, SPHAGNUM_MOSS);
				twoByTwoPacker(RecipeCategory.BUILDING_BLOCKS, AMBER_BLOCK, ModItems.BOG_AMBER);
				shaped(RecipeCategory.DECORATIONS, AMBER_LANTERN).define('#', Items.IRON_NUGGET).define('X', ModItems.BOG_AMBER)
					.pattern("###").pattern("#X#").pattern("###").unlockedBy("has_bog_amber", has(ModItems.BOG_AMBER)).save(output());
				shaped(RecipeCategory.BUILDING_BLOCKS, BEAVER_DAM, 2).define('S', Items.STICK).define('M', Items.MUD)
					.pattern("SM").pattern("MS").unlockedBy("has_mud", has(Items.MUD)).save(output());
				shapeless(RecipeCategory.FOOD, ModItems.CRANBERRY_PIE).requires(ModItems.CRANBERRIES, 3).requires(Items.SUGAR).requires(Items.EGG)
					.unlockedBy("has_cranberries", has(ModItems.CRANBERRIES)).save(output());
			}

			private net.minecraft.data.recipes.RecipeOutput output() {
				return this.output;
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Rezepte";
	}
}
