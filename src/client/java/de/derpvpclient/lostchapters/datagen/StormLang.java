package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.storm.StormBlocks.*;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des Gewitter-Updates: je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class StormLang {
	private StormLang() {}

	private static final String[][] TEXTS = {
		{"itemGroup.lostchapters.storm", "Lost Chapters: Das Gewitterhochland", "Lost Chapters: The Storm Highlands"},
		{"biome.lostchapters.storm_highlands", "Gewitterhochland", "Storm Highlands"},
		{"biome.lostchapters.lightning_forest", "Blitzwald", "Lightning Forest"},
		// Blöcke
		{"block.lostchapters.split_lightning_pine_log", "Gespaltener Blitzkiefernstamm", "Split Lightning Pine Log"},
		{"block.lostchapters.lightning_pine_leaves", "Blitzkiefernnadeln", "Lightning Pine Needles"},
		{"block.lostchapters.lightning_pine_sapling", "Blitzkiefernsetzling", "Lightning Pine Sapling"},
		{"block.lostchapters.potted_lightning_pine_sapling", "Blitzkiefernsetzling im Topf", "Potted Lightning Pine Sapling"},
		{"block.lostchapters.schist", "Schiefer", "Schist"},
		{"block.lostchapters.schist_bricks", "Schieferziegel", "Schist Bricks"},
		{"block.lostchapters.schist_brick_stairs", "Schieferziegeltreppe", "Schist Brick Stairs"},
		{"block.lostchapters.schist_brick_slab", "Schieferziegelstufe", "Schist Brick Slab"},
		{"block.lostchapters.schist_brick_wall", "Schieferziegelmauer", "Schist Brick Wall"},
		{"block.lostchapters.chiseled_schist_bricks", "Gemeißelte Schieferziegel", "Chiseled Schist Bricks"},
		{"block.lostchapters.lightning_glass", "Blitzglas", "Lightning Glass"},
		{"block.lostchapters.lightning_glass.desc", "Entsteht, wo der Blitz in Sand einschlägt. Leuchtet bei Gewitter.", "Forms where lightning strikes sand. Glows during thunderstorms."},
		{"block.lostchapters.storm_lamp", "Sturmlampe", "Storm Lamp"},
		{"block.lostchapters.storm_lamp.desc", "Leuchtet heller, je näher ein Gewitter ist.", "Shines brighter the closer a thunderstorm is."},
		{"block.lostchapters.spark_wool", "Funkenwolle", "Spark Wool"},
		{"block.lostchapters.spark_wool.desc", "Gibt einen kurzen Redstone-Impuls, wenn jemand darüberläuft.", "Emits a short redstone pulse when walked on."},
		{"block.lostchapters.thunder_drum", "Donnertrommel", "Thunder Drum"},
		{"block.lostchapters.thunder_drum.desc", "Mit einem Funkenkern laden. Der nächste Blitz weckt den Donnergott.", "Charge it with a Spark Core. The next lightning bolt wakes the Thunder God."},
		{"block.lostchapters.shrine_drum_blue", "Blaue Schreintrommel", "Blue Shrine Drum"},
		{"block.lostchapters.shrine_drum_yellow", "Gelbe Schreintrommel", "Yellow Shrine Drum"},
		{"block.lostchapters.shrine_drum_red", "Rote Schreintrommel", "Red Shrine Drum"},
		{"block.lostchapters.shrine_drum_green", "Grüne Schreintrommel", "Green Shrine Drum"},
		// Items
		{"item.lostchapters.spark_core", "Funkenkern", "Spark Core"},
		{"item.lostchapters.raw_bison", "Rohes Bisonfleisch", "Raw Bison"},
		{"item.lostchapters.cooked_bison", "Bisonbraten", "Cooked Bison"},
		{"item.lostchapters.raw_marmot", "Rohes Murmeltierfleisch", "Raw Marmot"},
		{"item.lostchapters.cooked_marmot", "Gebratenes Murmeltierfleisch", "Cooked Marmot"},
		// Untertitel
		{"subtitles.lostchapters.block.lightning.crackle", "Luft knistert", "Air crackles"},
		{"subtitles.lostchapters.ambient.storm.wind", "Wind frischt auf", "Wind picks up"},
		{"subtitles.lostchapters.entity.thunder_god.drum_blue", "Tiefe Trommel dröhnt", "Deep drum booms"},
		{"subtitles.lostchapters.entity.thunder_god.drum_yellow", "Helle Trommel schlägt", "Bright drum beats"},
		{"subtitles.lostchapters.entity.thunder_god.drum_red", "Harte Trommel schlägt", "Hard drum beats"},
		{"subtitles.lostchapters.entity.thunder_god.drum_green", "Hohle Trommel schlägt", "Hollow drum beats"},
	};

	public static void german(TranslationBuilder t) {
		VolcanoLang.wood(t, PINE, true, "Blitzkiefern", "Blitzkiefernstamm", "Blitzkiefernholz");
		for (String[] s : TEXTS) t.add(s[0], s[1]);
	}

	public static void english(TranslationBuilder t) {
		VolcanoLang.wood(t, PINE, false, "Lightning Pine", "Lightning Pine Log", "Lightning Pine Wood");
		for (String[] s : TEXTS) t.add(s[0], s[2]);
	}
}
