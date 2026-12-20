package de.derpvpclient.lostchapters.coast;

import java.util.List;
import net.minecraft.data.BlockFamily;

/** Blockfamilien von Kapitel 2. Daraus entstehen Modelle und Rezepte automatisch. */
public final class CoastFamilies {
	private CoastFamilies() {}

	public static final BlockFamily DRIFTWOOD = wood(CoastBlocks.DRIFTWOOD);
	public static final BlockFamily TAMARISK = wood(CoastBlocks.TAMARISK);
	public static final BlockFamily CHALK = new BlockFamily.Builder(CoastBlocks.CHALK)
		.stairs(CoastBlocks.CHALK_STAIRS).slab(CoastBlocks.CHALK_SLAB).wall(CoastBlocks.CHALK_WALL).polished(CoastBlocks.CHALK_BRICKS).getFamily();
	public static final BlockFamily CHALK_BRICKS = new BlockFamily.Builder(CoastBlocks.CHALK_BRICKS)
		.stairs(CoastBlocks.CHALK_BRICK_STAIRS).slab(CoastBlocks.CHALK_BRICK_SLAB).wall(CoastBlocks.CHALK_BRICK_WALL).chiseled(CoastBlocks.CHISELED_CHALK_BRICKS).getFamily();
	public static final BlockFamily REED_THATCH = new BlockFamily.Builder(CoastBlocks.REED_THATCH)
		.stairs(CoastBlocks.REED_THATCH_STAIRS).slab(CoastBlocks.REED_THATCH_SLAB).getFamily();

	public static final List<BlockFamily> ALL = List.of(DRIFTWOOD, TAMARISK, CHALK, CHALK_BRICKS, REED_THATCH);

	private static BlockFamily wood(CoastBlocks.WoodSet w) {
		return new BlockFamily.Builder(w.planks).log(w.log).strippedLog(w.strippedLog)
			.button(w.button).fence(w.fence).fenceGate(w.fenceGate).hangingSign(w.hangingSign, w.wallHangingSign)
			.pressurePlate(w.pressurePlate).sign(w.sign, w.wallSign).slab(w.slab).stairs(w.stairs).door(w.door).trapdoor(w.trapdoor)
			.recipeGroupPrefix("wooden").recipeUnlockedBy("has_planks").getFamily();
	}
}
