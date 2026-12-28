package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.caravan.CaravanBlocks.*;

import de.derpvpclient.lostchapters.caravan.CaravanItems;
import de.derpvpclient.lostchapters.caravan.block.DateClusterBlock;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Blockbeute des Karawanen-Updates. */
public class CaravanLootGen extends FabricBlockLootSubProvider {
	public CaravanLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (Block b : new Block[] {DATE_PALM.log, DATE_PALM.wood, DATE_PALM.strippedLog, DATE_PALM.strippedWood, DATE_PALM.planks, DATE_PALM.stairs, DATE_PALM.fence, DATE_PALM.fenceGate,
			DATE_PALM.trapdoor, DATE_PALM.pressurePlate, DATE_PALM.button, DATE_PALM.sign, DATE_PALM.hangingSign, DATE_PALM_SHELF, DATE_PALM_SAPLING, TURQUOISE_TILES, TURQUOISE_TILE_STAIRS,
			TURQUOISE_TILE_WALL, ORNATE_TURQUOISE_TILES, WIND_LATTICE, CLAY_JAR, CANAL_TILE, CARAVAN_BELL, SHAGGY_WOOL, SHAGGY_CARPET, OSTRICH_EGG}) dropSelf(b);
		SUN_SAILS.values().forEach(this::dropSelf);
		for (Block b : new Block[] {DATE_PALM.slab, TURQUOISE_TILE_SLAB}) add(b, createSlabItemTable(b));
		add(DATE_PALM.door, createDoorTable(DATE_PALM.door));
		add(DATE_PALM_LEAVES, b -> createLeavesDrops(b, DATE_PALM_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
		add(PETROGLYPH, b -> createSingleItemTableWithSilkTouch(b, Blocks.RED_SANDSTONE));
		dropOther(CITY_SAND, Blocks.SAND);
		add(DATE_CLUSTER, b -> LootTable.lootTable().withPool(LootPool.lootPool()
			.when(MatchBlock.blockMatches(this.blocks, b, StatePropertiesPredicate.Builder.properties().hasProperty(DateClusterBlock.AGE, 2)))
			.add(LootItem.lootTableItem(CaravanItems.DATES).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 3))))));
		dropPottedContents(POTTED_DATE_PALM_SAPLING);
	}

	@Override
	public String getName() {
		return "Lost Chapters Karawane: Blockbeute";
	}
}
