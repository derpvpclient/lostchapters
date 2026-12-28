package de.derpvpclient.lostchapters.roots;

import static de.derpvpclient.lostchapters.roots.RootBlocks.ROOT;

import net.minecraft.data.BlockFamily;

/** Blockfamilie Wurzelholz. Daraus entstehen Modelle und Rezepte automatisch. */
public final class RootFamilies {
	private RootFamilies() {}

	public static final BlockFamily ROOTWOOD = new BlockFamily.Builder(ROOT.planks).log(ROOT.log).strippedLog(ROOT.strippedLog)
		.button(ROOT.button).fence(ROOT.fence).fenceGate(ROOT.fenceGate).hangingSign(ROOT.hangingSign, ROOT.wallHangingSign)
		.pressurePlate(ROOT.pressurePlate).sign(ROOT.sign, ROOT.wallSign).slab(ROOT.slab).stairs(ROOT.stairs)
		.door(ROOT.door).trapdoor(ROOT.trapdoor).recipeGroupPrefix("wooden").recipeUnlockedBy("has_planks").getFamily();
}
