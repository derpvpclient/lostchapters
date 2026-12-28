package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.silkwood.SilkBlocks.*;

import de.derpvpclient.lostchapters.silkwood.SilkItems;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Blockbeute des End-Updates (Welt). */
public class SilkWorldLootGen extends FabricBlockLootSubProvider {
	public SilkWorldLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (Block b : new Block[] {MOONWOOD.log, MOONWOOD.wood, MOONWOOD.strippedLog, MOONWOOD.strippedWood, MOONWOOD.planks, MOONWOOD.stairs, MOONWOOD.fence, MOONWOOD.fenceGate,
			MOONWOOD.trapdoor, MOONWOOD.pressurePlate, MOONWOOD.button, MOONWOOD.sign, MOONWOOD.hangingSign, MOONWOOD_SHELF, MOON_SAPLING, MOONBLOOM, SILK_ROPE, SILK_BLOCK,
			CHITIN_TILES, CHITIN_TILE_STAIRS, CHITIN_TILE_WALL, CHISELED_CHITIN_TILES}) dropSelf(b);
		for (Block b : new Block[] {MOONWOOD.slab, CHITIN_TILE_SLAB}) add(b, createSlabItemTable(b));
		add(MOONWOOD.door, createDoorTable(MOONWOOD.door));
		add(MOON_TURF, b -> createSingleItemTableWithSilkTouch(b, Blocks.END_STONE));
		add(MOON_LEAVES, b -> createLeavesDrops(b, MOON_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
		add(MOON_GRASS, b -> createShearsOnlyDrop(b));
		add(SILK_STRANDS, b -> createShearsOrSilkTouchOnlyDrop(b));
		add(COCOON, b -> createSilkTouchDispatchTable(b, (LootPoolEntryContainer.Builder<?>) applyExplosionDecay(b, LootItem.lootTableItem(SilkItems.MOON_SILK)
			.apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3)))
			.apply(ApplyBonusCount.addUniformBonusCount(this.enchantments.getOrThrow(Enchantments.FORTUNE))))));
		// Die Käfer sammeln, was glänzt: in jeder achten Kugel steckt eine Enderperle.
		add(BEETLE_BALL, b -> createSingleItemTableWithSilkTouch(b, Blocks.END_STONE).withPool(LootPool.lootPool().when(this.doesNotHaveSilkTouch())
			.when(LootItemRandomChanceCondition.randomChance(0.12f)).add(LootItem.lootTableItem(Items.ENDER_PEARL))));
		dropPottedContents(POTTED_MOON_SAPLING);
		dropPottedContents(POTTED_MOONBLOOM);
	}

	@Override
	public String getName() {
		return "Lost Chapters End, Welt: Blockbeute";
	}
}
