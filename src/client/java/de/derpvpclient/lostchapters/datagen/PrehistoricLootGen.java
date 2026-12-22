package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.*;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;

/** Blockbeute des Urzeittals. Teer und Bernsteinerz stehen noch in VolcanoLootGen. */
public class PrehistoricLootGen extends FabricBlockLootSubProvider {
	public PrehistoricLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (Block b : new Block[] {FERN_TRUNK, SCALE_LOG, FERN_SPROUT, SCALE_SAPLING, BRACHIOSAURUS_EGG, TRICERATOPS_EGG, RAPTOR_EGG}) dropSelf(b);
		add(FERN_FROND, b -> createLeavesDrops(b, FERN_SPROUT, NORMAL_LEAVES_SAPLING_CHANCES));
		add(SCALE_LEAVES, b -> createLeavesDrops(b, SCALE_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
		add(HORSETAIL, createDoublePlantShearsDrop(HORSETAIL));
	}

	@Override
	public String getName() {
		return "Lost Chapters Urzeittal: Blockbeute";
	}
}
