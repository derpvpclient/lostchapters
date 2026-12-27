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
		// Wesen
		{"entity.lostchapters.storm_bison", "Gewitterbison", "Storm Bison"},
		{"item.lostchapters.storm_bison_spawn_egg", "Gewitterbison-Spawn-Ei", "Storm Bison Spawn Egg"},
		{"entity.lostchapters.marmot", "Murmeltier", "Marmot"},
		{"item.lostchapters.marmot_spawn_egg", "Murmeltier-Spawn-Ei", "Marmot Spawn Egg"},
		{"entity.lostchapters.ball_lightning", "Kugelblitz", "Ball Lightning"},
		{"item.lostchapters.ball_lightning_spawn_egg", "Kugelblitz-Spawn-Ei", "Ball Lightning Spawn Egg"},
		{"entity.lostchapters.temple_guard", "Tempelwache", "Temple Guard"},
		{"item.lostchapters.temple_guard_spawn_egg", "Tempelwache-Spawn-Ei", "Temple Guard Spawn Egg"},
		{"entity.lostchapters.storm_researcher", "Sturmforscher", "Storm Researcher"},
		{"item.lostchapters.storm_researcher_spawn_egg", "Sturmforscher-Spawn-Ei", "Storm Researcher Spawn Egg"},
		{"entity.lostchapters.storm_zombie", "Sturmzombie", "Storm Zombie"},
		{"item.lostchapters.storm_zombie_spawn_egg", "Sturmzombie-Spawn-Ei", "Storm Zombie Spawn Egg"},
		{"entity.lostchapters.storm_skeleton", "Sturmskelett", "Storm Skeleton"},
		{"item.lostchapters.storm_skeleton_spawn_egg", "Sturmskelett-Spawn-Ei", "Storm Skeleton Spawn Egg"},
		{"entity.lostchapters.storm_creeper", "Sturmcreeper", "Storm Creeper"},
		{"item.lostchapters.storm_creeper_spawn_egg", "Sturmcreeper-Spawn-Ei", "Storm Creeper Spawn Egg"},
		{"entity.lostchapters.storm_spider", "Sturmspinne", "Storm Spider"},
		{"item.lostchapters.storm_spider_spawn_egg", "Sturmspinne-Spawn-Ei", "Storm Spider Spawn Egg"},
		{"entity.lostchapters.thunder_god", "Donnergott", "Thunder God"},
		{"item.lostchapters.thunder_god_spawn_egg", "Donnergott-Spawn-Ei", "Thunder God Spawn Egg"},
		{"item.lostchapters.thunder_wedge", "Donnerkeil", "Thunder Wedge"},
		{"item.lostchapters.thunder_wedge.desc", "Rechtsklick: werfen. Noch einmal: zurückholen, ein Blitz trifft alle Gegner auf der Linie.", "Right-click to throw. Again to recall: lightning hits every enemy along the line."},
		{"entity.lostchapters.thrown_wedge", "Donnerkeil", "Thunder Wedge"},
		// Untertitel
		{"subtitles.lostchapters.block.lightning.crackle", "Luft knistert", "Air crackles"},
		{"subtitles.lostchapters.ambient.storm.wind", "Wind frischt auf", "Wind picks up"},
		{"subtitles.lostchapters.entity.thunder_god.drum_blue", "Tiefe Trommel dröhnt", "Deep drum booms"},
		{"subtitles.lostchapters.entity.thunder_god.drum_yellow", "Helle Trommel schlägt", "Bright drum beats"},
		{"subtitles.lostchapters.entity.thunder_god.drum_red", "Harte Trommel schlägt", "Hard drum beats"},
		{"subtitles.lostchapters.entity.thunder_god.drum_green", "Hohle Trommel schlägt", "Hollow drum beats"},
		{"subtitles.lostchapters.entity.storm_bison.ambient", "Bison grummelt", "Bison rumbles"},
		{"subtitles.lostchapters.entity.storm_bison.hurt", "Bison nimmt Schaden", "Bison hurts"},
		{"subtitles.lostchapters.entity.storm_bison.death", "Bison stirbt", "Bison dies"},
		{"subtitles.lostchapters.entity.marmot.ambient", "Murmeltier keckert", "Marmot chatters"},
		{"subtitles.lostchapters.entity.marmot.whistle", "Murmeltier pfeift", "Marmot whistles"},
		{"subtitles.lostchapters.entity.marmot.dig", "Murmeltier gräbt", "Marmot digs"},
		{"subtitles.lostchapters.entity.marmot.hurt", "Murmeltier nimmt Schaden", "Marmot hurts"},
		{"subtitles.lostchapters.entity.marmot.death", "Murmeltier stirbt", "Marmot dies"},
		{"subtitles.lostchapters.entity.ball_lightning.hum", "Kugelblitz summt", "Ball lightning hums"},
		{"subtitles.lostchapters.entity.ball_lightning.pop", "Kugelblitz verpufft", "Ball lightning pops"},
		{"subtitles.lostchapters.entity.temple_guard.step", "Stein schabt", "Stone grinds"},
		{"subtitles.lostchapters.entity.temple_guard.hurt", "Tempelwache nimmt Schaden", "Temple Guard hurts"},
		{"subtitles.lostchapters.entity.temple_guard.death", "Tempelwache zerfällt", "Temple Guard crumbles"},
		{"subtitles.lostchapters.entity.thunder_god.thunder", "Donner kracht", "Thunder crashes"},
		{"subtitles.lostchapters.entity.thunder_god.drum_break", "Trommel zerbricht", "Drum shatters"},
		{"subtitles.lostchapters.entity.thunder_god.step", "Donnergott stampft", "Thunder God stomps"},
		{"subtitles.lostchapters.entity.thunder_god.hurt", "Donnergott nimmt Schaden", "Thunder God hurts"},
		{"subtitles.lostchapters.entity.thunder_god.death", "Donnergott verhallt", "Thunder God fades away"},
		{"subtitles.lostchapters.entity.thunder_god.ambient", "Donnergott grollt", "Thunder God rumbles"},
		{"subtitles.lostchapters.item.thunder_wedge.throw", "Donnerkeil fliegt", "Thunder Wedge flies"},
		{"subtitles.lostchapters.item.thunder_wedge.recall", "Donnerkeil kehrt zurück", "Thunder Wedge returns"},
		// Errungenschaften und Bauwerke
		{"lostchapters.weather_hut.sign", "Wetterhütte", "Weather Hut"},
		{"advancements.lostchapters.storm.root.title", "Dicke Luft", "Thick Air"},
		{"advancements.lostchapters.storm.root.description", "Finde das Gewitterhochland oder den Blitzwald", "Find the Storm Highlands or a Lightning Forest"},
		{"advancements.lostchapters.storm.marmot_warning.title", "Pfeif drauf", "Whistle-Blower"},
		{"advancements.lostchapters.storm.marmot_warning.description", "Höre den Warnpfiff eines Murmeltiers, bevor der Blitz einschlägt", "Hear a marmot whistle its warning before lightning strikes"},
		{"advancements.lostchapters.storm.well_grounded.title", "Gut abgeleitet", "Well Grounded"},
		{"advancements.lostchapters.storm.well_grounded.description", "Sieh zu, wie ein Kugelblitz an einem Blitzableiter verpufft", "Watch ball lightning fizzle out on a lightning rod"},
		{"advancements.lostchapters.storm.glass_clear.title", "Glasklar", "Crystal Clear"},
		{"advancements.lostchapters.storm.glass_clear.description", "Nimm Blitzglas auf, das der Blitz aus Sand geschmolzen hat", "Pick up lightning glass, melted from sand by lightning"},
		{"advancements.lostchapters.storm.out_of_beat.title", "Aus dem Takt", "Off the Beat"},
		{"advancements.lostchapters.storm.out_of_beat.description", "Zerbrich dem Donnergott eine Trommel", "Break one of the Thunder God's drums"},
		{"advancements.lostchapters.storm.thunder_god.title", "Donnerwetter!", "Thunderstruck!"},
		{"advancements.lostchapters.storm.thunder_god.description", "Lade die Donnertrommel im Gipfeltempel mit einem Funkenkern und besiege den Donnergott", "Charge the thunder drum in the Summit Temple with a spark core and defeat the Thunder God"},
		{"advancements.lostchapters.storm.all_in_line.title", "Alle auf einer Linie", "All in a Line"},
		{"advancements.lostchapters.storm.all_in_line.description", "Triff fünf Gegner auf einmal, wenn du den Donnerkeil zurückrufst", "Hit five enemies at once when recalling the Thunder Wedge"},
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
