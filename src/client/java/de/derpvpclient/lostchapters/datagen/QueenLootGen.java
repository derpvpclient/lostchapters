package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.silkwood.queen.QueenBlocks;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;

/** Blockbeute des End-Updates (Königin). Ringlaterne und Mondsockel gehören zur Arena und lassen nichts fallen. */
public class QueenLootGen extends FabricBlockLootSubProvider {
	public QueenLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		dropSelf(QueenBlocks.COCOON_LANTERN);
	}

	@Override
	public String getName() {
		return "Lost Chapters End, Königin: Blockbeute";
	}
}
