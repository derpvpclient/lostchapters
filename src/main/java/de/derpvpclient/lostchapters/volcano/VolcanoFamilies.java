package de.derpvpclient.lostchapters.volcano;

import java.util.List;
import net.minecraft.data.BlockFamily;

/** Blockfamilien der Vulkaninseln. Daraus entstehen Modelle und Rezepte automatisch. */
public final class VolcanoFamilies {
	private VolcanoFamilies() {}

	public static final BlockFamily EMBER = new BlockFamily.Builder(VolcanoBlocks.EMBER.planks).log(VolcanoBlocks.EMBER.log).strippedLog(VolcanoBlocks.EMBER.strippedLog)
		.button(VolcanoBlocks.EMBER.button).fence(VolcanoBlocks.EMBER.fence).fenceGate(VolcanoBlocks.EMBER.fenceGate)
		.hangingSign(VolcanoBlocks.EMBER.hangingSign, VolcanoBlocks.EMBER.wallHangingSign).pressurePlate(VolcanoBlocks.EMBER.pressurePlate)
		.sign(VolcanoBlocks.EMBER.sign, VolcanoBlocks.EMBER.wallSign).slab(VolcanoBlocks.EMBER.slab).stairs(VolcanoBlocks.EMBER.stairs)
		.door(VolcanoBlocks.EMBER.door).trapdoor(VolcanoBlocks.EMBER.trapdoor).recipeGroupPrefix("wooden").recipeUnlockedBy("has_planks").getFamily();
	public static final BlockFamily BASALT_BRICKS = new BlockFamily.Builder(VolcanoBlocks.BASALT_BRICKS).stairs(VolcanoBlocks.BASALT_BRICK_STAIRS)
		.slab(VolcanoBlocks.BASALT_BRICK_SLAB).wall(VolcanoBlocks.BASALT_BRICK_WALL).chiseled(VolcanoBlocks.CHISELED_BASALT_BRICKS).getFamily();

	public static final List<BlockFamily> ALL = List.of(EMBER, BASALT_BRICKS);
}
