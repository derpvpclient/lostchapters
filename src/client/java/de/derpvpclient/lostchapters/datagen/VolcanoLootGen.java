package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.volcano.VolcanoBlocks.*;

import de.derpvpclient.lostchapters.volcano.VolcanoItems;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Blockbeute der Vulkaninseln. */
public class VolcanoLootGen extends FabricBlockLootSubProvider {
	public VolcanoLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (Block b : new Block[] {EMBER.log, EMBER.wood, EMBER.strippedLog, EMBER.strippedWood, EMBER.planks, EMBER.stairs, EMBER.fence, EMBER.fenceGate,
			EMBER.trapdoor, EMBER.pressurePlate, EMBER.button, EMBER.sign, EMBER.hangingSign, EMBER_SAPLING, VOLCANIC_ASH, BLACK_SAND, PUMICE,
			BASALT_BRICKS, BASALT_BRICK_STAIRS, BASALT_BRICK_WALL, CHISELED_BASALT_BRICKS, SULFUR_BLOCK, FIRE_LILY, EMBER_TORCH}) {
			dropSelf(b);
		}
		add(EMBER.slab, createSlabItemTable(EMBER.slab));
		add(BASALT_BRICK_SLAB, createSlabItemTable(BASALT_BRICK_SLAB));
		add(EMBER.door, createDoorTable(EMBER.door));
		add(EMBER_LEAVES, b -> createLeavesDrops(b, EMBER_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
		add(STEAM_FERN, createShearsOnlyDrop(STEAM_FERN));
		dropWhenSilkTouch(OBSIDIAN_GLASS);
		dropPottedContents(POTTED_EMBER_SAPLING);
		dropPottedContents(POTTED_FIRE_LILY);
		dropSelf(de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.TAR);
		add(de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.AMBER_ORE, b -> createOreDrop(b, de.derpvpclient.lostchapters.ModItems.BOG_AMBER));
		add(de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.FERN_FROND, b -> createShearsOnlyDrop(b));
		dropSelf(de.derpvpclient.lostchapters.shroom.ShroomSetup.GLOWSHROOM);
		dropPottedContents(de.derpvpclient.lostchapters.shroom.ShroomSetup.POTTED_GLOWSHROOM);
		add(de.derpvpclient.lostchapters.shroom.ShroomSetup.GLOWCAP_BLOCK, b -> createMushroomBlockDrop(b, de.derpvpclient.lostchapters.shroom.ShroomSetup.GLOWSHROOM));
		ore(SULFUR_ORE, VolcanoItems.SULFUR, 1, 3);
		ore(BASALT_SULFUR_ORE, VolcanoItems.SULFUR, 2, 4);
	}

	private void ore(Block block, Item drop, int min, int max) {
		var fortune = this.enchantments.getOrThrow(Enchantments.FORTUNE);
		add(block, b -> createSilkTouchDispatchTable(b, (LootPoolEntryContainer.Builder<?>) applyExplosionDecay(b,
			LootItem.lootTableItem(drop).apply(SetItemCountFunction.setCount(ContextIntProviders.between(min, max))).apply(ApplyBonusCount.addOreBonusCount(fortune)))));
	}

	@Override
	public String getName() {
		return "Lost Chapters Vulkaninseln: Blockbeute";
	}
}
