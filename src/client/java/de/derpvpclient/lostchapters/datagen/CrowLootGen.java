package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.crow.CrowBlocks.*;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

/** Blockbeute des Krähenfelder-Updates. */
public class CrowLootGen extends FabricBlockLootSubProvider {
	public CrowLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		dropSelf(STRAW_THATCH);
		dropSelf(STRAW_THATCH_STAIRS);
		add(STRAW_THATCH_SLAB, this::createSlabItemTable);
		dropSelf(CROW_NEST);
		dropSelf(BAMBOO_WIND_CHIME);
		dropSelf(COPPER_WIND_CHIME);
		dropSelf(AMETHYST_WIND_CHIME);
		// Mit der Schere das Kraut selbst, sonst manchmal Weizen und öfter Körner.
		add(WILD_GRAIN, b -> createShearsDispatchTable(b, applyExplosionCondition(b, LootItem.lootTableItem(Items.WHEAT)).when(LootItemRandomChanceCondition.randomChance(0.08F))
			.otherwise(LootItem.lootTableItem(Items.WHEAT_SEEDS).when(LootItemRandomChanceCondition.randomChance(0.2F)))));
	}

	@Override
	public String getName() {
		return "Lost Chapters Krähenfelder: Blockbeute";
	}
}
