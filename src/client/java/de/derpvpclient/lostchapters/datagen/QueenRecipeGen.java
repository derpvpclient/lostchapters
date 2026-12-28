package de.derpvpclient.lostchapters.datagen;


import de.derpvpclient.lostchapters.silkwood.SilkItems;
import de.derpvpclient.lostchapters.silkwood.queen.QueenBlocks;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

/** Rezepte des End-Updates (Königin). */
public class QueenRecipeGen extends FabricRecipeProvider {
	public QueenRecipeGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	protected RecipeProvider createRecipeProvider(HolderLookup.Provider registries, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
		return new RecipeProvider(recipes, advancements) {
			@Override
			public void buildRecipes() {
				// Kokonlaterne: Mondseide rings um eine Fackel gesponnen.
				shaped(RecipeCategory.DECORATIONS, QueenBlocks.COCOON_LANTERN).define('S', SilkItems.MOON_SILK).define('F', Items.TORCH)
					.pattern(" S ").pattern("SFS").pattern(" S ").unlockedBy("has_moon_silk", has(SilkItems.MOON_SILK)).save(output);
			}
		};
	}

	@Override
	public String getName() {
		return "Lost Chapters End, Königin: Rezepte";
	}
}
