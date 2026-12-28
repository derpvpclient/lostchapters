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
				var shard = de.derpvpclient.lostchapters.meteor.Meteors.STAR_SHARD;
				shaped(RecipeCategory.DECORATIONS, de.derpvpclient.lostchapters.meteor.Meteors.STAR_LAMP).define('S', shard).define('G', Items.GLASS)
					.pattern(" S ").pattern("SGS").pattern(" S ").unlockedBy("has_star_shard", has(shard)).save(output());
				var purpleShard = de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_SHARD;
				shaped(RecipeCategory.DECORATIONS, de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_LAMP).define('S', purpleShard).define('G', Items.GLASS)
					.pattern(" S ").pattern("SGS").pattern(" S ").unlockedBy("has_purple_star_shard", has(purpleShard)).save(output());
				var anyShard = net.minecraft.world.item.crafting.Ingredient.of(shard, purpleShard);
				shaped(RecipeCategory.COMBAT, de.derpvpclient.lostchapters.meteor.MeteorItems.STAR_ARROW, 8).define('S', anyShard).define('A', Items.ARROW).pattern("AAA").pattern("ASA").pattern("AAA").unlockedBy("has_shard", has(shard)).unlockedBy("has_purple_shard", has(purpleShard)).save(output());
				shaped(RecipeCategory.TOOLS, de.derpvpclient.lostchapters.meteor.MeteorItems.STAR_COMPASS).define('S', anyShard).define('C', Items.COMPASS).pattern(" S ").pattern("SCS").pattern(" S ").unlockedBy("has_shard", has(shard)).unlockedBy("has_purple_shard", has(purpleShard)).save(output());
				for (var c : de.derpvpclient.lostchapters.meteor.MeteorBlocks.ALL) {
					generateRecipes(c.family, FeatureFlags.VANILLA_SET);
					shaped(RecipeCategory.BUILDING_BLOCKS, c.polished, 4).define('#', c.raw).pattern("##").pattern("##").unlockedBy("has_meteorite", has(c.raw)).save(output());
					shaped(RecipeCategory.BUILDING_BLOCKS, c.bricks, 4).define('#', c.polished).pattern("##").pattern("##").unlockedBy("has_meteorite", has(c.raw)).save(output());
					for (var from : new net.minecraft.world.level.block.Block[] {c.raw, c.polished, c.bricks}) {
						if (from == c.raw) stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, c.polished, from);
						if (from != c.bricks) stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, c.bricks, from);
						for (var to : new net.minecraft.world.level.block.Block[] {c.stairs, c.wall, c.chiseled}) stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, to, from);
						stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, c.slab, from, 2);
					}
					shaped(RecipeCategory.BUILDING_BLOCKS, c.tile, 4).define('S', c.shard).define('#', c.polished).pattern(" # ").pattern("#S#").pattern(" # ").unlockedBy("has_shard", has(c.shard)).save(output());
					shaped(RecipeCategory.BUILDING_BLOCKS, c.sky, 4).define('S', c.shard).define('#', c.polished).pattern("S#").pattern("#S").unlockedBy("has_shard", has(c.shard)).save(output());
					shaped(RecipeCategory.BUILDING_BLOCKS, c.glass, 8).define('S', c.shard).define('#', Items.GLASS).pattern("###").pattern("#S#").pattern("###").unlockedBy("has_shard", has(c.shard)).save(output());
					shaped(RecipeCategory.DECORATIONS, c.hangingStar).define('S', c.shard).define('F', Items.STRING).pattern("F").pattern("S").unlockedBy("has_shard", has(c.shard)).save(output());
				}
				var blue = de.derpvpclient.lostchapters.meteor.MeteorBlocks.BLUE;
				var purple = de.derpvpclient.lostchapters.meteor.MeteorBlocks.PURPLE;
				var nebulaStone = de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_STONE;
				generateRecipes(de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_FAMILY, FeatureFlags.VANILLA_SET);
				shaped(RecipeCategory.BUILDING_BLOCKS, nebulaStone, 8).define('S', purpleShard).define('#', net.minecraft.world.item.crafting.Ingredient.of(blue.polished, purple.polished))
					.pattern("###").pattern("#S#").pattern("###").unlockedBy("has_purple_star_shard", has(purpleShard)).save(output());
				shaped(RecipeCategory.BUILDING_BLOCKS, de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA, 4).define('L', purpleShard).define('S', shard).define('#', nebulaStone)
					.pattern("S#").pattern("#L").unlockedBy("has_nebula_stone", has(nebulaStone)).save(output());
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_STAIRS, nebulaStone);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_WALL, nebulaStone);
				stonecutterResultFromBase(RecipeCategory.BUILDING_BLOCKS, de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_SLAB, nebulaStone, 2);
				shaped(RecipeCategory.BUILDING_BLOCKS, BEAVER_DAM, 2).define('S', Items.STICK).define('M', Items.MUD)
					.pattern("SM").pattern("MS").unlockedBy("has_mud", has(Items.MUD)).save(output());
				for (var pair : new net.minecraft.world.item.Item[][] {{ModItems.RAW_CRANE, ModItems.COOKED_CRANE}, {ModItems.RAW_BEAVER, ModItems.COOKED_BEAVER}, {ModItems.RAW_GROUSE, ModItems.COOKED_GROUSE}}) {
					simpleCookingRecipe("smelting", net.minecraft.world.item.crafting.SmeltingRecipe::new, 200, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("smoking", net.minecraft.world.item.crafting.SmokingRecipe::new, 100, pair[0], pair[1], 0.35f);
					simpleCookingRecipe("campfire_cooking", net.minecraft.world.item.crafting.CampfireCookingRecipe::new, 600, pair[0], pair[1], 0.35f);
				}
				shapeless(RecipeCategory.FOOD, ModItems.BOG_STEW).requires(ModItems.COOKED_BEAVER).requires(Items.BROWN_MUSHROOM).requires(ModItems.CRANBERRIES).requires(Items.BOWL)
					.unlockedBy("has_cooked_beaver", has(ModItems.COOKED_BEAVER)).save(output());
				shapeless(RecipeCategory.FOOD, ModItems.GROUSE_WITH_MUSHROOMS).requires(ModItems.COOKED_GROUSE).requires(Items.BROWN_MUSHROOM).requires(Items.RED_MUSHROOM).requires(Items.BOWL)
					.unlockedBy("has_cooked_grouse", has(ModItems.COOKED_GROUSE)).save(output());
				shapeless(RecipeCategory.FOOD, ModItems.CRANE_WITH_CRANBERRY_SAUCE).requires(ModItems.COOKED_CRANE).requires(ModItems.CRANBERRIES, 2).requires(Items.SUGAR)
					.unlockedBy("has_cooked_crane", has(ModItems.COOKED_CRANE)).save(output());
				shaped(RecipeCategory.COMBAT, ModItems.BOG_BOOTS).define('P', ModItems.BEAVER_PELT).define('S', SPHAGNUM_MOSS)
					.pattern("P P").pattern("PSP").unlockedBy("has_beaver_pelt", has(ModItems.BEAVER_PELT)).save(output());
				shaped(RecipeCategory.COMBAT, Items.ARROW, 6).define('F', ModItems.CRANE_FEATHER).define('S', Items.STICK).define('X', Items.FLINT)
					.pattern("X").pattern("S").pattern("F").unlockedBy("has_crane_feather", has(ModItems.CRANE_FEATHER)).save(output(), "lostchapters:arrows_from_crane_feather");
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
