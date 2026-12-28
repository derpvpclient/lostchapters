package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.fjord.FjordBlocks.*;
import static de.derpvpclient.lostchapters.fjord.FjordItems.*;
import de.derpvpclient.lostchapters.Ids;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;

/** Rezepte des Fjord-Updates. */
public class FjordRecipeGen extends FabricRecipeProvider {
	public FjordRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				shaped(RecipeCategory.DECORATIONS, RUNE_STONE).define('S', Items.STONE).define('L', Items.LAPIS_LAZULI)
					.pattern(" S ").pattern("SLS").pattern("SSS").unlockedBy("has_lapis", has(Items.LAPIS_LAZULI)).save(output);
				shaped(RecipeCategory.TRANSPORTATION, LONGSHIP).define('W', ItemTags.WOOL).define('L', ItemTags.LOGS).define('B', ItemTags.BOATS).define('P', ItemTags.PLANKS)
					.pattern("WWW").pattern("BLB").pattern("PPP").unlockedBy("has_boat", has(ItemTags.BOATS)).save(output);
				shapeless(RecipeCategory.BUILDING_BLOCKS, Items.MOSSY_COBBLESTONE).requires(Items.COBBLESTONE).requires(TROLL_MOSS).group("mossy_cobblestone").unlockedBy("has_troll_moss", has(TROLL_MOSS)).save(output, key("mossy_cobblestone_from_troll_moss"));
				shapeless(RecipeCategory.BUILDING_BLOCKS, Items.MOSSY_STONE_BRICKS).requires(Items.STONE_BRICKS).requires(TROLL_MOSS).group("mossy_stone_bricks").unlockedBy("has_troll_moss", has(TROLL_MOSS)).save(output, key("mossy_stone_bricks_from_troll_moss"));
				this.cook(RAW_REINDEER, COOKED_REINDEER);
				this.cook(RAW_ORCA, COOKED_ORCA);
			}

			private ResourceKey<Recipe<?>> key(String name) {
				return ResourceKey.create(Registries.RECIPE, Ids.of(name));
			}

			private void cook(Item raw, Item cooked) {
				simpleCookingRecipe("smelting", SmeltingRecipe::new, 200, raw, cooked, 0.35f);
				simpleCookingRecipe("smoking", SmokingRecipe::new, 100, raw, cooked, 0.35f);
				simpleCookingRecipe("campfire_cooking", CampfireCookingRecipe::new, 600, raw, cooked, 0.35f);
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters Fjord: Rezepte";
	}
}
