package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks.*;

import de.derpvpclient.lostchapters.deadsea.DeadSeaItems;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Blockbeute des Nether-Updates. */
public class DeadSeaLootGen extends FabricBlockLootSubProvider {
	public DeadSeaLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (Block b : new Block[] {REEFWOOD.log, REEFWOOD.wood, REEFWOOD.strippedLog, REEFWOOD.strippedWood, REEFWOOD.planks, REEFWOOD.stairs, REEFWOOD.fence, REEFWOOD.fenceGate,
			REEFWOOD.trapdoor, REEFWOOD.pressurePlate, REEFWOOD.button, REEFWOOD.sign, REEFWOOD.hangingSign, REEFWOOD_SHELF, REEF_ROCK, REEF_POLYPS, REEF_SPROUT, SALT_CRUST, SALT_BLOCK,
			SALT_STAIRS, SALT_WALL, SALT_BRICKS, SALT_BRICK_STAIRS, SALT_BRICK_WALL, CHISELED_SALT_BRICKS, SALT_CRYSTAL_BLOCK, SALT_LAMP, AMMONITE_SHELL}) dropSelf(b);
		for (Block b : new Block[] {REEFWOOD.slab, SALT_SLAB, SALT_BRICK_SLAB}) add(b, createSlabItemTable(b));
		add(REEFWOOD.door, createDoorTable(REEFWOOD.door));
		add(SALT_CRYSTAL, b -> createSilkTouchDispatchTable(b, (LootPoolEntryContainer.Builder<?>) applyExplosionDecay(b, LootItem.lootTableItem(DeadSeaItems.SALT)
			.apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3)))
			.apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE))))));
		// Schon abgenutztes Salz ist verloren.
		add(SALT_TRAIL, createSingleItemTable(DeadSeaItems.SALT));
		dropPottedContents(POTTED_REEF_SPROUT);
	}

	@Override
	public String getName() {
		return "Lost Chapters Nether: Blockbeute";
	}
}
