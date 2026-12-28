package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.roots.RootBlocks.*;

import de.derpvpclient.lostchapters.roots.RootItems;
import de.derpvpclient.lostchapters.roots.block.GlowTuberBlock;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Blockbeute des Wurzelhöhlen-Updates. */
public class RootLootGen extends FabricBlockLootSubProvider {
	public RootLootGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		super(output, registries);
	}

	@Override
	public void generate() {
		for (Block b : new Block[] {ROOT.log, ROOT.wood, ROOT.strippedLog, ROOT.strippedWood, ROOT.planks, ROOT.stairs, ROOT.fence, ROOT.fenceGate, ROOT.trapdoor, ROOT.pressurePlate, ROOT.button,
			ROOT.sign, ROOT.hangingSign, ROOTWOOD_SHELF, GLOWING_ROOT, ROOT_STRAND, BEETLE_JAR}) dropSelf(b);
		add(ROOT.slab, this::createSlabItemTable);
		add(ROOT.door, this::createDoorTable);
		// Statt des Humus manchmal ein Engerling, wie Feuerstein aus Kies: Hinlegen und Abbauen lohnt sich nicht endlos.
		add(HUMUS, b -> createSilkTouchDispatchTable(b, applyExplosionCondition(b, LootItem.lootTableItem(RootItems.GRUB).when(LootItemRandomChanceCondition.randomChance(0.15F)).otherwise(LootItem.lootTableItem(b)))));
		add(MOLEHILL, b -> createSilkTouchDispatchTable(b, applyExplosionCondition(b, LootItem.lootTableItem(RootItems.GRUB).when(LootItemRandomChanceCondition.randomChance(0.4F)).otherwise(LootItem.lootTableItem(Items.DIRT)))));
		// Ausgewachsen bringt die Knolle zwei bis drei neue.
		add(GLOW_TUBER, b -> LootTable.lootTable().withPool(applyExplosionCondition(b, LootPool.lootPool().add(LootItem.lootTableItem(b)
			.apply(SetItemCountFunction.setCount(ContextIntProviders.between(2, 3)).when(MatchBlock.blockMatches(this.blocks, b, StatePropertiesPredicate.Builder.properties().hasProperty(GlowTuberBlock.AGE, 2))))))));
	}

	@Override
	public String getName() {
		return "Lost Chapters Wurzelhöhlen: Blockbeute";
	}
}
