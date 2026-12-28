package de.derpvpclient.lostchapters.storm;

import static de.derpvpclient.lostchapters.storm.StormBlocks.*;

import java.util.List;
import net.minecraft.data.BlockFamily;

/** Blockfamilien des Gewitter-Updates. Daraus entstehen Modelle und Rezepte automatisch. */
public final class StormFamilies {
	private StormFamilies() {}

	public static final BlockFamily PINE_WOOD = new BlockFamily.Builder(PINE.planks).log(PINE.log).strippedLog(PINE.strippedLog)
		.button(PINE.button).fence(PINE.fence).fenceGate(PINE.fenceGate).hangingSign(PINE.hangingSign, PINE.wallHangingSign).pressurePlate(PINE.pressurePlate)
		.sign(PINE.sign, PINE.wallSign).slab(PINE.slab).stairs(PINE.stairs).door(PINE.door).trapdoor(PINE.trapdoor)
		.recipeGroupPrefix("wooden").recipeUnlockedBy("has_planks").getFamily();
	public static final BlockFamily SCHIST_BRICK = new BlockFamily.Builder(SCHIST_BRICKS).stairs(SCHIST_BRICK_STAIRS)
		.slab(SCHIST_BRICK_SLAB).wall(SCHIST_BRICK_WALL).chiseled(CHISELED_SCHIST_BRICKS).getFamily();

	public static final List<BlockFamily> ALL = List.of(PINE_WOOD, SCHIST_BRICK);
}
