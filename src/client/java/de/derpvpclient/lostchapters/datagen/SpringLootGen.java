package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.springs.SpringBlocks.*;

import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;

/** Blockbeute des Heiße-Quellen-Updates. */
public class SpringLootGen extends FabricBlockLootSubProvider {
	public SpringLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		dropSelf(SPRING_STONE);
		dropSelf(STONE_LANTERN);
		PAPER_LANTERNS.values().forEach(this::dropSelf);
	}

	@Override
	public String getName() {
		return "Lost Chapters Heiße Quellen: Blockbeute";
	}
}
