package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.silkwood.entity.SilkMobs.*;

import de.derpvpclient.lostchapters.silkwood.SilkBlocks;
import de.derpvpclient.lostchapters.silkwood.SilkItems;
import de.derpvpclient.lostchapters.silkwood.entity.SilkMobs;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Blocks;

/** Modelle und Blockzustände des End-Updates (Wesen). */
public class SilkMobModelGen extends FabricModelProvider {
	public SilkMobModelGen(FabricPackOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators gen) {
		// Das Aussehen kommt aus SilkMobLampRenderer, hier zählen nur die Bruchpartikel.
		gen.createParticleOnlyBlock(SilkMobs.DRAINED_LAMP, Blocks.REDSTONE_LAMP);
	}

	@Override
	public void generateItemModels(ItemModelGenerators gen) {
		for (Item item : SilkBlocks.CREATIVE) if (item instanceof SpawnEggItem) gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
		for (Item item : new Item[] {RAW_SILKWORM, COOKED_SILKWORM, RAW_MOTH, COOKED_MOTH, RAW_BEETLE, COOKED_BEETLE, WING_DUST, DARK_DUST, WING_CASE, SilkItems.BEETLE_PLATE})
			gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM);
	}

	@Override
	public String getName() {
		return "Lost Chapters End, Wesen: Modelle";
	}
}
