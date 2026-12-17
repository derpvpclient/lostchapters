package de.derpvpclient.lostchapters;

import java.util.List;
import net.minecraft.data.BlockFamily;

/** Blockfamilien (Treppe, Stufe, Mauer ...). Daraus entstehen Modelle und Rezepte automatisch. */
public final class ModFamilies {
	private ModFamilies() {}

	public static final BlockFamily ALDER = new BlockFamily.Builder(ModBlocks.ALDER_PLANKS)
		.log(ModBlocks.ALDER_LOG).strippedLog(ModBlocks.STRIPPED_ALDER_LOG)
		.button(ModBlocks.ALDER_BUTTON).fence(ModBlocks.ALDER_FENCE).fenceGate(ModBlocks.ALDER_FENCE_GATE)
		.hangingSign(ModBlocks.ALDER_HANGING_SIGN, ModBlocks.ALDER_WALL_HANGING_SIGN)
		.pressurePlate(ModBlocks.ALDER_PRESSURE_PLATE).sign(ModBlocks.ALDER_SIGN, ModBlocks.ALDER_WALL_SIGN)
		.slab(ModBlocks.ALDER_SLAB).stairs(ModBlocks.ALDER_STAIRS).door(ModBlocks.ALDER_DOOR).trapdoor(ModBlocks.ALDER_TRAPDOOR)
		.recipeGroupPrefix("wooden").recipeUnlockedBy("has_planks").getFamily();

	public static final BlockFamily PEAT_BRICKS = new BlockFamily.Builder(ModBlocks.PEAT_BRICKS)
		.stairs(ModBlocks.PEAT_BRICK_STAIRS).slab(ModBlocks.PEAT_BRICK_SLAB).wall(ModBlocks.PEAT_BRICK_WALL)
		.chiseled(ModBlocks.CHISELED_PEAT_BRICKS).cracked(ModBlocks.CRACKED_PEAT_BRICKS).getFamily();

	public static final BlockFamily MOSSY_PEAT_BRICKS = new BlockFamily.Builder(ModBlocks.MOSSY_PEAT_BRICKS)
		.stairs(ModBlocks.MOSSY_PEAT_BRICK_STAIRS).slab(ModBlocks.MOSSY_PEAT_BRICK_SLAB).wall(ModBlocks.MOSSY_PEAT_BRICK_WALL).getFamily();

	public static final List<BlockFamily> ALL = List.of(ALDER, PEAT_BRICKS, MOSSY_PEAT_BRICKS);
}
