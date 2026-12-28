package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.ModBlocks;
import de.derpvpclient.lostchapters.ModItems;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public class BlockLootGen extends FabricBlockLootSubProvider {
	public BlockLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (Block b : new Block[] {
			ModBlocks.ALDER_LOG, ModBlocks.ALDER_WOOD, ModBlocks.STRIPPED_ALDER_LOG, ModBlocks.STRIPPED_ALDER_WOOD, ModBlocks.ALDER_PLANKS,
			ModBlocks.ALDER_STAIRS, ModBlocks.ALDER_FENCE, ModBlocks.ALDER_FENCE_GATE, ModBlocks.ALDER_TRAPDOOR, ModBlocks.ALDER_PRESSURE_PLATE,
			ModBlocks.ALDER_BUTTON, ModBlocks.ALDER_SIGN, ModBlocks.ALDER_HANGING_SIGN, ModBlocks.ALDER_SAPLING,
			ModBlocks.PEAT, ModBlocks.DRIED_PEAT, ModBlocks.PEAT_BRICKS, ModBlocks.PEAT_BRICK_STAIRS, ModBlocks.PEAT_BRICK_WALL,
			ModBlocks.CRACKED_PEAT_BRICKS, ModBlocks.CHISELED_PEAT_BRICKS, ModBlocks.MOSSY_PEAT_BRICKS, ModBlocks.MOSSY_PEAT_BRICK_STAIRS,
			ModBlocks.MOSSY_PEAT_BRICK_WALL, ModBlocks.BOG_SOIL, ModBlocks.SPHAGNUM_MOSS, ModBlocks.WET_SPHAGNUM_MOSS, ModBlocks.SUNDEW,
			ModBlocks.AMBER_BLOCK, ModBlocks.AMBER_LANTERN, ModBlocks.BEAVER_DAM, ModBlocks.BOG_ALTAR}) {
			dropSelf(b);
		}
		for (Block b : new Block[] {ModBlocks.ALDER_SLAB, ModBlocks.PEAT_BRICK_SLAB, ModBlocks.MOSSY_PEAT_BRICK_SLAB}) add(b, createSlabItemTable(b));
		add(ModBlocks.ALDER_DOOR, createDoorTable(ModBlocks.ALDER_DOOR));
		add(ModBlocks.ALDER_LEAVES, b -> createLeavesDrops(b, ModBlocks.ALDER_SAPLING, NORMAL_LEAVES_SAPLING_CHANCES));
		dropPottedContents(ModBlocks.POTTED_ALDER_SAPLING);
		add(ModBlocks.CRANBERRY_BUSH, createSingleItemTable(ModItems.CRANBERRIES));
		var fortune = this.enchantments.getOrThrow(Enchantments.FORTUNE);
		add(ModBlocks.BOG_IRON_ORE, b -> createSilkTouchDispatchTable(b, (LootPoolEntryContainer.Builder<?>) applyExplosionDecay(b,
			LootItem.lootTableItem(Items.IRON_NUGGET).apply(SetItemCountFunction.setCount(ContextIntProviders.between(3, 7))).apply(ApplyBonusCount.addOreBonusCount(fortune)))));
		dropSelf(de.derpvpclient.lostchapters.meteor.Meteors.STAR_LAMP);
		dropSelf(de.derpvpclient.lostchapters.meteor.Meteors.METEORITE);
		dropSelf(de.derpvpclient.lostchapters.meteor.Meteors.SCORCHED_EARTH);
		add(de.derpvpclient.lostchapters.meteor.Meteors.STAR_METEORITE, b -> createSilkTouchDispatchTable(b, (LootPoolEntryContainer.Builder<?>) applyExplosionDecay(b,
			LootItem.lootTableItem(de.derpvpclient.lostchapters.meteor.Meteors.STAR_SHARD).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 3))).apply(ApplyBonusCount.addOreBonusCount(fortune)))));
		add(de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_METEORITE, b -> createSilkTouchDispatchTable(b, (LootPoolEntryContainer.Builder<?>) applyExplosionDecay(b,
			LootItem.lootTableItem(de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_SHARD).apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 3))).apply(ApplyBonusCount.addOreBonusCount(fortune)))));
		dropSelf(de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_METEORITE);
		dropSelf(de.derpvpclient.lostchapters.meteor.Meteors.PURPLE_STAR_LAMP);
		add(de.derpvpclient.lostchapters.meteor.Meteors.IRON_METEORITE, b -> createSilkTouchDispatchTable(b, (LootPoolEntryContainer.Builder<?>) applyExplosionDecay(b,
			LootItem.lootTableItem(Items.RAW_IRON).apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3))).apply(ApplyBonusCount.addOreBonusCount(fortune)))));
		for (var c : de.derpvpclient.lostchapters.meteor.MeteorBlocks.ALL) {
			for (Block b : c.stone()) if (b != c.slab) dropSelf(b);
			add(c.slab, createSlabItemTable(c.slab));
			dropWhenSilkTouch(c.glass);
			dropSelf(c.hangingStar);
		}
		for (Block b : de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_ALL) if (b != de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_SLAB) dropSelf(b);
		add(de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_SLAB, createSlabItemTable(de.derpvpclient.lostchapters.meteor.MeteorBlocks.NEBULA_SLAB));
		// Wollgras fällt immer als Pflanze ab, daraus wird weißer Farbstoff.
		dropSelf(ModBlocks.COTTON_GRASS);
	}
}
