package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.coast.CoastBlocks;
import de.derpvpclient.lostchapters.coast.CoastItems;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Blockbeute von Kapitel 2. */
public class CoastLootGen extends FabricBlockLootSubProvider {
	public CoastLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (CoastBlocks.WoodSet w : new CoastBlocks.WoodSet[] {CoastBlocks.DRIFTWOOD, CoastBlocks.TAMARISK}) {
			for (Block b : new Block[] {w.log, w.wood, w.strippedLog, w.strippedWood, w.planks, w.stairs, w.fence, w.fenceGate, w.trapdoor,
				w.pressurePlate, w.button, w.sign, w.hangingSign}) dropSelf(b);
			add(w.slab, createSlabItemTable(w.slab));
			add(w.door, createDoorTable(w.door));
		}
		for (Block b : new Block[] {CoastBlocks.TAMARISK_SAPLING, CoastBlocks.CHALK, CoastBlocks.CHALK_STAIRS, CoastBlocks.CHALK_WALL, CoastBlocks.CHALK_BRICKS,
			CoastBlocks.CHALK_BRICK_STAIRS, CoastBlocks.CHALK_BRICK_WALL, CoastBlocks.CHISELED_CHALK_BRICKS, CoastBlocks.TIDAL_MUD,
			CoastBlocks.REED_THATCH, CoastBlocks.REED_THATCH_STAIRS, CoastBlocks.SAMPHIRE, CoastBlocks.SEA_LAVENDER, CoastBlocks.BEACH_GRASS, CoastBlocks.GHOST_LANTERN, CoastBlocks.FISH_TRAP, CoastBlocks.BEACH_CHAIR}) {
			dropSelf(b);
		}
		for (Block b : new Block[] {CoastBlocks.CHALK_SLAB, CoastBlocks.CHALK_BRICK_SLAB, CoastBlocks.REED_THATCH_SLAB}) add(b, createSlabItemTable(b));
		add(CoastBlocks.TAMARISK_LEAVES, b -> createLeavesDrops(b, CoastBlocks.TAMARISK_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
		dropPottedContents(CoastBlocks.POTTED_TAMARISK_SAPLING);
		ore(CoastBlocks.FLINT_NODULE, Items.FLINT, 1, 2);
		// Muschelschill wie Kies: manchmal eine ganze Muschel.
		add(CoastBlocks.SHELL_GRIT, b -> createSilkTouchDispatchTable(b, applyExplosionCondition(b, LootItem.lootTableItem(de.derpvpclient.lostchapters.coast.CoastItems.SEASHELL)
			.when(net.minecraft.world.level.storage.loot.predicates.BonusLevelTableCondition.bonusLevelFlatChance(this.enchantments.getOrThrow(Enchantments.FORTUNE), 0.15F, 0.25F, 0.4F, 1.0F))
			.otherwise(LootItem.lootTableItem(b)))));
	}

	private void ore(Block block, Item drop, int min, int max) {
		var fortune = this.enchantments.getOrThrow(Enchantments.FORTUNE);
		add(block, b -> createSilkTouchDispatchTable(b, (LootPoolEntryContainer.Builder<?>) applyExplosionDecay(b,
			LootItem.lootTableItem(drop).apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max))).apply(ApplyBonusCount.addOreBonusCount(fortune)))));
	}

	@Override
	public String getName() {
		return "Lost Chapters Küste: Blockbeute";
	}
}
