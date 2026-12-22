package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.beta.BetaSetup.*;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;
import net.minecraft.world.level.block.Block;

/** Namen der Blöcke im Beta-Land. Wird aus LangGen (Deutsch und Englisch) mit je einer Zeile aufgerufen. */
public final class BetaLang {
	private BetaLang() {}

	private static final Block[] BLOCKS = {GRASS_BLOCK, DIRT, STONE, COBBLESTONE, MOSSY_COBBLESTONE, SAND, GRAVEL, CLAY, COAL_ORE, IRON_ORE, GOLD_ORE, REDSTONE_ORE,
		DIAMOND_ORE, LAPIS_ORE, OAK_LOG, OAK_PLANKS, OAK_LEAVES, OAK_SAPLING, SHORT_GRASS, DANDELION, SUGAR_CANE, PUMPKIN, BROWN_MUSHROOM, RED_MUSHROOM, ROSE};

	public static void german(TranslationBuilder t) {
		add(t, "Beta-Grasblock", "Beta-Erde", "Beta-Stein", "Beta-Bruchstein", "Bemooster Beta-Bruchstein", "Beta-Sand", "Beta-Kies", "Beta-Ton", "Beta-Steinkohle",
			"Beta-Eisenerz", "Beta-Golderz", "Beta-Redstone-Erz", "Beta-Diamanterz", "Beta-Lapislazulierz", "Beta-Eichenstamm", "Beta-Eichenholzbretter", "Beta-Eichenlaub",
			"Beta-Eichensetzling", "Beta-Gras", "Beta-Löwenzahn", "Beta-Zuckerrohr", "Beta-Kürbis", "Brauner Beta-Pilz", "Roter Beta-Pilz", "Rose");
	}

	public static void english(TranslationBuilder t) {
		add(t, "Beta Grass Block", "Beta Dirt", "Beta Stone", "Beta Cobblestone", "Mossy Beta Cobblestone", "Beta Sand", "Beta Gravel", "Beta Clay", "Beta Coal Ore",
			"Beta Iron Ore", "Beta Gold Ore", "Beta Redstone Ore", "Beta Diamond Ore", "Beta Lapis Lazuli Ore", "Beta Oak Log", "Beta Oak Planks", "Beta Oak Leaves",
			"Beta Oak Sapling", "Beta Grass", "Beta Dandelion", "Beta Sugar Cane", "Beta Pumpkin", "Brown Beta Mushroom", "Red Beta Mushroom", "Rose");
	}

	private static void add(TranslationBuilder t, String... names) {
		for (int i = 0; i < BLOCKS.length; i++) t.add(BLOCKS[i], names[i]);
	}
}
