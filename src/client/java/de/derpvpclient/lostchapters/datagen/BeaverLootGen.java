package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.beaver.BeaverBlocks.*;

import de.derpvpclient.lostchapters.beaver.BeaverItems;
import de.derpvpclient.lostchapters.beaver.block.MusselBedBlock;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Blockbeute des Biberfluss-Updates. */
public class BeaverLootGen extends FabricBlockLootSubProvider {
	public BeaverLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		GNAWING.values().forEach(this::dropSelf);
		add(REEDS, b -> createSinglePropConditionTable(b, DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
		add(MUSSEL_BED, b -> LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(BeaverItems.RAW_MUSSEL)
			.apply(List.of(2, 3, 4), n -> SetItemCountFunction.setCount(ContextIntProviders.exactly(n))
				.when(MatchBlock.blockMatches(this.blocks, b, StatePropertiesPredicate.Builder.properties().hasProperty(MusselBedBlock.MUSSELS, n)))))));
	}

	@Override
	public String getName() {
		return "Lost Chapters Biberfluss: Blockbeute";
	}
}
