package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.beaver.BeaverItems.*;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.beaver.BeaverBlocks;
import de.derpvpclient.lostchapters.coast.CoastBlocks;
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
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.ItemLike;

/** Rezepte des Biberfluss-Updates. */
public class BeaverRecipeGen extends FabricRecipeProvider {
	public BeaverRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				shaped(RecipeCategory.TRANSPORTATION, LOG_RAFT).define('L', ItemTags.LOGS_THAT_BURN).define('S', Items.STRING)
					.pattern("SLS").pattern("LLL").unlockedBy("has_logs", has(ItemTags.LOGS_THAT_BURN)).save(output);
				shaped(RecipeCategory.BUILDING_BLOCKS, CoastBlocks.REED_THATCH).define('#', BeaverBlocks.REEDS).pattern("##").pattern("##")
					.unlockedBy("has_reeds", has(BeaverBlocks.REEDS)).save(output, ResourceKey.create(Registries.RECIPE, Ids.of("reed_thatch_from_reeds")));
				for (ItemLike[] pair : new ItemLike[][] {{RAW_MUSSEL, COOKED_MUSSEL}, {RAW_OTTER, COOKED_OTTER}}) {
					simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Biberfluss: Rezepte";
	}
}
