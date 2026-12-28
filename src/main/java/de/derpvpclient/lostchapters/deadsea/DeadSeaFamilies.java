package de.derpvpclient.lostchapters.deadsea;

import static de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks.*;

import java.util.List;
import net.minecraft.data.BlockFamily;

/** Blockfamilien des Nether-Updates. Daraus entstehen Modelle und Rezepte automatisch. */
public final class DeadSeaFamilies {
	private DeadSeaFamilies() {}

	public static final BlockFamily REEFWOOD_WOOD = new BlockFamily.Builder(REEFWOOD.planks).log(REEFWOOD.log).strippedLog(REEFWOOD.strippedLog)
		.button(REEFWOOD.button).fence(REEFWOOD.fence).fenceGate(REEFWOOD.fenceGate).hangingSign(REEFWOOD.hangingSign, REEFWOOD.wallHangingSign)
		.pressurePlate(REEFWOOD.pressurePlate).sign(REEFWOOD.sign, REEFWOOD.wallSign).slab(REEFWOOD.slab).stairs(REEFWOOD.stairs)
		.door(REEFWOOD.door).trapdoor(REEFWOOD.trapdoor).recipeGroupPrefix("wooden").recipeUnlockedBy("has_planks").getFamily();
	public static final BlockFamily SALT = new BlockFamily.Builder(SALT_BLOCK).stairs(SALT_STAIRS).slab(SALT_SLAB).wall(SALT_WALL).getFamily();
	public static final BlockFamily SALT_BRICK = new BlockFamily.Builder(SALT_BRICKS).stairs(SALT_BRICK_STAIRS).slab(SALT_BRICK_SLAB)
		.wall(SALT_BRICK_WALL).chiseled(CHISELED_SALT_BRICKS).getFamily();

	public static final List<BlockFamily> ALL = List.of(REEFWOOD_WOOD, SALT, SALT_BRICK);
}
