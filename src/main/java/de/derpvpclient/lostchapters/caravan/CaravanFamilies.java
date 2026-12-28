package de.derpvpclient.lostchapters.caravan;

import static de.derpvpclient.lostchapters.caravan.CaravanBlocks.*;

import java.util.List;
import net.minecraft.data.BlockFamily;

/** Blockfamilien des Karawanen-Updates. Daraus entstehen Modelle und Rezepte automatisch. */
public final class CaravanFamilies {
	private CaravanFamilies() {}

	public static final BlockFamily PALM = new BlockFamily.Builder(DATE_PALM.planks).log(DATE_PALM.log).strippedLog(DATE_PALM.strippedLog)
		.button(DATE_PALM.button).fence(DATE_PALM.fence).fenceGate(DATE_PALM.fenceGate).hangingSign(DATE_PALM.hangingSign, DATE_PALM.wallHangingSign)
		.pressurePlate(DATE_PALM.pressurePlate).sign(DATE_PALM.sign, DATE_PALM.wallSign).slab(DATE_PALM.slab).stairs(DATE_PALM.stairs)
		.door(DATE_PALM.door).trapdoor(DATE_PALM.trapdoor).recipeGroupPrefix("wooden").recipeUnlockedBy("has_planks").getFamily();
	public static final BlockFamily TILES = new BlockFamily.Builder(TURQUOISE_TILES).stairs(TURQUOISE_TILE_STAIRS).slab(TURQUOISE_TILE_SLAB)
		.wall(TURQUOISE_TILE_WALL).chiseled(ORNATE_TURQUOISE_TILES).getFamily();

	public static final List<BlockFamily> ALL = List.of(PALM, TILES);
}
