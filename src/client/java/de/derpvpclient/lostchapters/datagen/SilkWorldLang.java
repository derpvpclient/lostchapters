package de.derpvpclient.lostchapters.datagen;

import de.derpvpclient.lostchapters.silkwood.SilkBlocks;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des End-Updates (Welt): je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class SilkWorldLang {
	private SilkWorldLang() {}

	private static final String[][] TEXTS = {
		{"itemGroup.lostchapters.silkwood", "Lost Chapters: Der Seidenwald", "Lost Chapters: The Silkwood"},
		{"biome.lostchapters.silkwood", "Seidenwald", "Silkwood"},
		{"biome.lostchapters.moth_meadow", "Falterwiese", "Moth Meadow"},
		{"block.lostchapters.moon_turf", "Mondrasen", "Moon Turf"},
		{"block.lostchapters.moonwood_shelf", "Mondholzregal", "Moonwood Shelf"},
		{"block.lostchapters.moon_leaves", "Mondlaub", "Moon Leaves"},
		{"block.lostchapters.moon_sapling", "Mondbaumsetzling", "Moon Sapling"},
		{"block.lostchapters.potted_moon_sapling", "Mondbaumsetzling im Topf", "Potted Moon Sapling"},
		{"block.lostchapters.moon_grass", "Mondgras", "Moon Grass"},
		{"block.lostchapters.moonbloom", "Mondblüte", "Moonbloom"},
		{"block.lostchapters.potted_moonbloom", "Mondblüte im Topf", "Potted Moonbloom"},
		{"block.lostchapters.silk_strands", "Seidenfäden", "Silk Strands"},
		{"block.lostchapters.silk_cocoon", "Seidenkokon", "Silk Cocoon"},
		{"block.lostchapters.silk_block", "Seidenblock", "Block of Silk"},
		{"block.lostchapters.silk_rope", "Seidenseil", "Silk Rope"},
		{"block.lostchapters.silk_rope.desc", "Rollt sich unter einem Block von selbst ab.", "Unrolls by itself beneath a block."},
		{"block.lostchapters.beetle_ball", "Käferkugel", "Beetle Ball"},
		{"block.lostchapters.chitin_tiles", "Panzerkacheln", "Chitin Tiles"},
		{"block.lostchapters.chitin_tile_stairs", "Panzerkacheltreppe", "Chitin Tile Stairs"},
		{"block.lostchapters.chitin_tile_slab", "Panzerkachelstufe", "Chitin Tile Slab"},
		{"block.lostchapters.chitin_tile_wall", "Panzerkachelmauer", "Chitin Tile Wall"},
		{"block.lostchapters.chiseled_chitin_tiles", "Gemeißelte Panzerkacheln", "Chiseled Chitin Tiles"},
		{"item.lostchapters.moon_silk", "Mondseide", "Moon Silk"},
	};

	public static void german(TranslationBuilder t) {
		VolcanoLang.wood(t, SilkBlocks.MOONWOOD, true, "Mondholz", "Mondholzstamm", "Mondholz");
		for (String[] s : TEXTS) t.add(s[0], s[1]);
	}

	public static void english(TranslationBuilder t) {
		VolcanoLang.wood(t, SilkBlocks.MOONWOOD, false, "Moonwood", "Moonwood Log", "Moonwood");
		for (String[] s : TEXTS) t.add(s[0], s[2]);
	}
}
