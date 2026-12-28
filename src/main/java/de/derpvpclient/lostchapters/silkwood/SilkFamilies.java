package de.derpvpclient.lostchapters.silkwood;

import static de.derpvpclient.lostchapters.silkwood.SilkBlocks.*;

import java.util.List;
import net.minecraft.data.BlockFamily;

/** Blockfamilien des End-Updates. Daraus entstehen Modelle und Rezepte automatisch. */
public final class SilkFamilies {
	private SilkFamilies() {}

	public static final BlockFamily MOONWOOD_WOOD = new BlockFamily.Builder(MOONWOOD.planks).log(MOONWOOD.log).strippedLog(MOONWOOD.strippedLog)
		.button(MOONWOOD.button).fence(MOONWOOD.fence).fenceGate(MOONWOOD.fenceGate).hangingSign(MOONWOOD.hangingSign, MOONWOOD.wallHangingSign)
		.pressurePlate(MOONWOOD.pressurePlate).sign(MOONWOOD.sign, MOONWOOD.wallSign).slab(MOONWOOD.slab).stairs(MOONWOOD.stairs)
		.door(MOONWOOD.door).trapdoor(MOONWOOD.trapdoor).recipeGroupPrefix("wooden").recipeUnlockedBy("has_planks").getFamily();
	public static final BlockFamily CHITIN = new BlockFamily.Builder(CHITIN_TILES).stairs(CHITIN_TILE_STAIRS).slab(CHITIN_TILE_SLAB)
		.wall(CHITIN_TILE_WALL).chiseled(CHISELED_CHITIN_TILES).getFamily();

	public static final List<BlockFamily> ALL = List.of(MOONWOOD_WOOD, CHITIN);
}
