package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.storm.StormBlocks.*;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;

/** Blockbeute des Gewitter-Updates. */
public class StormLootGen extends FabricBlockLootSubProvider {
	public StormLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (Block b : new Block[] {PINE.log, PINE.wood, PINE.strippedLog, PINE.strippedWood, PINE.planks, PINE.stairs, PINE.fence, PINE.fenceGate, PINE.trapdoor,
			PINE.pressurePlate, PINE.button, PINE.sign, PINE.hangingSign, SPLIT_PINE_LOG, PINE_SAPLING, SCHIST, SCHIST_BRICKS, SCHIST_BRICK_STAIRS, SCHIST_BRICK_WALL,
			CHISELED_SCHIST_BRICKS, LIGHTNING_GLASS, STORM_LAMP, SPARK_WOOL, THUNDER_DRUM}) dropSelf(b);
		for (Block b : SHRINE_DRUMS) dropSelf(b);
		add(PINE.slab, createSlabItemTable(PINE.slab));
		add(SCHIST_BRICK_SLAB, createSlabItemTable(SCHIST_BRICK_SLAB));
		add(PINE.door, createDoorTable(PINE.door));
		add(PINE_LEAVES, b -> createLeavesDrops(b, PINE_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
		dropPottedContents(POTTED_PINE_SAPLING);
	}

	@Override
	public String getName() {
		return "Lost Chapters Gewitter: Blockbeute";
	}
}
