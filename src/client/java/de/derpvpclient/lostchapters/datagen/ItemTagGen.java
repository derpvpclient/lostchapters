package de.derpvpclient.lostchapters.datagen;

import net.minecraft.core.registries.BuiltInRegistries;
import de.derpvpclient.lostchapters.ModItems;
import de.derpvpclient.lostchapters.ModTags;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.ItemTags;

public class ItemTagGen extends FabricTagsProvider.ItemTagsProvider {
	public ItemTagGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries, FabricTagsProvider.BlockTagsProvider blocks) {
		super(output, registries, blocks);
	}

	@Override
	protected void addTags(HolderLookup.Provider registries) {
		copy(ModTags.ALDER_LOGS, ModTags.ALDER_LOGS_ITEM);
		for (var id : new net.minecraft.tags.BlockItemTagId[] {BlockItemTags.LOGS_THAT_BURN, BlockItemTags.PLANKS, BlockItemTags.WOODEN_STAIRS,
			BlockItemTags.WOODEN_SLABS, BlockItemTags.WOODEN_FENCES, BlockItemTags.FENCE_GATES, BlockItemTags.WOODEN_DOORS, BlockItemTags.WOODEN_TRAPDOORS,
			BlockItemTags.WOODEN_PRESSURE_PLATES, BlockItemTags.WOODEN_BUTTONS, BlockItemTags.SIGNS, BlockItemTags.HANGING_SIGNS, BlockItemTags.LEAVES,
			BlockItemTags.SAPLINGS, BlockItemTags.JUNGLE_LOGS, BlockItemTags.STAIRS, BlockItemTags.SLABS, BlockItemTags.WALLS, BlockItemTags.DIRT, BlockItemTags.SAND,
			BlockItemTags.SMELTS_TO_GLASS}) {
			copy(id);
		}
		CoastTagGen.items(this::copy);
		VolcanoTagGen.items(this::copy);
		StormTagGen.items(this::copy);
		DeadSeaTagGen.items(this::copy);
		SilkWorldTagGen.items(this::copy);
		CaravanTagGen.items(this::copy);
		RootTagGen.items(this::copy);
		SpringTagGen.items(this::copy);
		for (var id : BetaTagGen.COPIED) copy(id);
		var cobble = BuiltInRegistries.ITEM.getResourceKey(de.derpvpclient.lostchapters.beta.BetaSetup.COBBLESTONE.asItem()).orElseThrow();
		builder(ItemTags.STONE_CRAFTING_MATERIALS).add(cobble);
		builder(ItemTags.STONE_TOOL_MATERIALS).add(cobble);
		builder(ItemTags.ARROWS).add(BuiltInRegistries.ITEM.getResourceKey(de.derpvpclient.lostchapters.meteor.MeteorItems.STAR_ARROW).orElseThrow());
		builder(ItemTags.TRIM_MATERIALS).add(BuiltInRegistries.ITEM.getResourceKey(de.derpvpclient.lostchapters.meteor.Meteors.STAR_SHARD).orElseThrow(),
			BuiltInRegistries.ITEM.getResourceKey(de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_SHARD).orElseThrow());
		builder(ModTags.PREVENTS_SINKING).add(BuiltInRegistries.ITEM.getResourceKey(de.derpvpclient.lostchapters.ModItems.BOG_BOOTS).orElseThrow());
	}
}
