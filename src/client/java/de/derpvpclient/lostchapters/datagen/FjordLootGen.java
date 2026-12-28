package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.fjord.FjordBlocks.*;
import de.derpvpclient.lostchapters.fjord.block.RuneStoneBlock;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Blockbeute des Fjord-Updates. */
public class FjordLootGen extends FabricBlockLootSubProvider {
	public FjordLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		dropSelf(TROLL_MOSS);
		add(RUNE_STONE, block -> createSinglePropConditionTable(block, RuneStoneBlock.HALF, DoubleBlockHalf.LOWER));
	}

	@Override
	public String getName() {
		return "Lost Chapters Fjord: Blockbeute";
	}
}
