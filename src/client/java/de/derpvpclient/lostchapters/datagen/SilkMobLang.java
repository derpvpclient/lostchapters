package de.derpvpclient.lostchapters.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des End-Updates (Wesen): je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class SilkMobLang {
	private SilkMobLang() {}

	private static final String[][] TEXTS = {
		// Wesen
		{"entity.lostchapters.silkworm", "Seidenraupe", "Silkworm"},
		{"item.lostchapters.silkworm_spawn_egg", "Seidenraupen-Spawn-Ei", "Silkworm Spawn Egg"},
		{"entity.lostchapters.moon_moth", "Mondfalter", "Moon Moth"},
		{"item.lostchapters.moon_moth_spawn_egg", "Mondfalter-Spawn-Ei", "Moon Moth Spawn Egg"},
		{"entity.lostchapters.ball_beetle", "Kugelkäfer", "Ball Beetle"},
		{"item.lostchapters.ball_beetle_spawn_egg", "Kugelkäfer-Spawn-Ei", "Ball Beetle Spawn Egg"},
		{"entity.lostchapters.light_eater", "Lichtfresser", "Light Eater"},
		{"item.lostchapters.light_eater_spawn_egg", "Lichtfresser-Spawn-Ei", "Light Eater Spawn Egg"},
		{"entity.lostchapters.silk_spinner", "Fadenspinner", "Silk Spinner"},
		{"item.lostchapters.silk_spinner_spawn_egg", "Fadenspinner-Spawn-Ei", "Silk Spinner Spawn Egg"},
		{"entity.lostchapters.empty_husk", "Leere Hülle", "Empty Husk"},
		{"item.lostchapters.empty_husk_spawn_egg", "Leere-Hülle-Spawn-Ei", "Empty Husk Spawn Egg"},
		{"entity.lostchapters.shrouded_enderman", "Verhüllter Enderman", "Shrouded Enderman"},
		{"item.lostchapters.shrouded_enderman_spawn_egg", "Verhüllter-Enderman-Spawn-Ei", "Shrouded Enderman Spawn Egg"},
		// Items
		{"item.lostchapters.raw_silkworm", "Rohe Seidenraupe", "Raw Silkworm"},
		{"item.lostchapters.cooked_silkworm", "Gebratene Seidenraupe", "Cooked Silkworm"},
		{"item.lostchapters.raw_moth", "Roher Mondfalter", "Raw Moon Moth"},
		{"item.lostchapters.cooked_moth", "Gebratener Mondfalter", "Cooked Moon Moth"},
		{"item.lostchapters.raw_beetle", "Roher Käfer", "Raw Beetle"},
		{"item.lostchapters.cooked_beetle", "Gebratener Käfer", "Cooked Beetle"},
		{"item.lostchapters.wing_dust", "Flügelstaub", "Wing Dust"},
		{"item.lostchapters.dark_dust", "Finsterstaub", "Dark Dust"},
		{"item.lostchapters.wing_case", "Flügeldecke", "Wing Case"},
		{"block.lostchapters.drained_lamp", "Erloschene Lampe", "Drained Lamp"},
		{"tag.block.lostchapters.undrainable_lights", "Vor Lichtfressern sicher", "Safe from Light Eaters"},
		{"tag.item.lostchapters.silkworm_food", "Seidenraupenfutter", "Silkworm Food"},
		{"tag.item.lostchapters.moon_moth_food", "Mondfalterfutter", "Moon Moth Food"},
		{"tag.item.lostchapters.ball_beetle_food", "Kugelkäferfutter", "Ball Beetle Food"},
		// Untertitel
		{"subtitles.lostchapters.entity.silkworm.ambient", "Seidenraupe fiept", "Silkworm squeaks"},
		{"subtitles.lostchapters.entity.silkworm.eat", "Seidenraupe knabbert", "Silkworm munches"},
		{"subtitles.lostchapters.entity.silkworm.spin", "Seidenraupe spinnt", "Silkworm spins"},
		{"subtitles.lostchapters.entity.silkworm.hatch", "Mondfalter schlüpft", "Moon moth hatches"},
		{"subtitles.lostchapters.entity.silkworm.hurt", "Seidenraupe nimmt Schaden", "Silkworm hurts"},
		{"subtitles.lostchapters.entity.silkworm.death", "Seidenraupe stirbt", "Silkworm dies"},
		{"subtitles.lostchapters.entity.moon_moth.flutter", "Mondfalter flattert", "Moon moth flutters"},
		{"subtitles.lostchapters.entity.moon_moth.hurt", "Mondfalter nimmt Schaden", "Moon moth hurts"},
		{"subtitles.lostchapters.entity.moon_moth.death", "Mondfalter stirbt", "Moon moth dies"},
		{"subtitles.lostchapters.entity.ball_beetle.ambient", "Kugelkäfer zirpt", "Ball beetle chirps"},
		{"subtitles.lostchapters.entity.ball_beetle.roll", "Kugel rollt", "Ball rolls"},
		{"subtitles.lostchapters.entity.ball_beetle.ball_break", "Kugel zerbricht", "Ball breaks"},
		{"subtitles.lostchapters.entity.ball_beetle.hurt", "Kugelkäfer nimmt Schaden", "Ball beetle hurts"},
		{"subtitles.lostchapters.entity.ball_beetle.death", "Kugelkäfer stirbt", "Ball beetle dies"},
		{"subtitles.lostchapters.entity.light_eater.ambient", "Lichtfresser grummelt", "Light eater grumbles"},
		{"subtitles.lostchapters.entity.light_eater.drain", "Lichtfresser saugt Licht", "Light eater drains light"},
		{"subtitles.lostchapters.entity.light_eater.bite", "Lichtfresser schnappt zu", "Light eater bites"},
		{"subtitles.lostchapters.entity.light_eater.hurt", "Lichtfresser nimmt Schaden", "Light eater hurts"},
		{"subtitles.lostchapters.entity.light_eater.death", "Lichtfresser stirbt", "Light eater dies"},
		{"subtitles.lostchapters.entity.silk_spinner.ambient", "Fadenspinner klickt", "Silk spinner clicks"},
		{"subtitles.lostchapters.entity.silk_spinner.drop", "Faden sirrt", "Thread whirs"},
		{"subtitles.lostchapters.entity.silk_spinner.thread_cut", "Faden reißt", "Thread snaps"},
		{"subtitles.lostchapters.entity.silk_spinner.hurt", "Fadenspinner nimmt Schaden", "Silk spinner hurts"},
		{"subtitles.lostchapters.entity.silk_spinner.death", "Fadenspinner stirbt", "Silk spinner dies"},
		{"subtitles.lostchapters.entity.empty_husk.ambient", "Leere Hülle klappert", "Empty husk rattles"},
		{"subtitles.lostchapters.entity.empty_husk.block", "Schild wehrt ab", "Shield deflects"},
		{"subtitles.lostchapters.entity.empty_husk.open", "Leere Hülle holt aus", "Empty husk winds up"},
		{"subtitles.lostchapters.entity.empty_husk.stab", "Lanze stößt zu", "Lance thrusts"},
		{"subtitles.lostchapters.entity.empty_husk.hurt", "Leere Hülle nimmt Schaden", "Empty husk hurts"},
		{"subtitles.lostchapters.entity.empty_husk.death", "Leere Hülle zerfällt", "Empty husk falls apart"},
		{"subtitles.lostchapters.entity.shrouded_enderman.listen", "Verhüllter Enderman lauscht", "Shrouded enderman listens"},
		{"subtitles.lostchapters.block.drained_lamp.return", "Licht kehrt zurück", "Light returns"},
	};

	public static void german(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[1]);
	}

	public static void english(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[2]);
	}
}
