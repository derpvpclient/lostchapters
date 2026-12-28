package de.derpvpclient.lostchapters.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des End-Updates (Königin): je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class QueenLang {
	private QueenLang() {}

	private static final String[][] TEXTS = {
		{"block.lostchapters.cocoon_lantern", "Kokonlaterne", "Cocoon Lantern"},
		{"block.lostchapters.cocoon_lantern.desc", "Lockt Monster an. Und noch etwas Größeres.", "Lures monsters. And something bigger."},
		{"block.lostchapters.ring_lantern", "Ringlaterne", "Ring Lantern"},
		{"block.lostchapters.moon_dais", "Mondsockel", "Moon Dais"},
		{"block.lostchapters.moon_dais.desc", "Hier fehlt eine Kokonlaterne.", "A cocoon lantern is missing here."},
		{"block.lostchapters.moon_dais.peaceful", "Die Nacht bleibt friedlich", "The night stays peaceful"},
		{"item.lostchapters.wing_fan", "Flügelfächer", "Wing Fan"},
		{"item.lostchapters.wing_fan.desc", "Trifft alle vor dir. Rechtsklick: Windstoß. Nach unten hebt er dich hoch, im Gleitflug gibt er Schub.", "Hits everyone in front of you. Right-click: gust. Aim down to launch yourself, use it while gliding for a boost."},
		{"item.lostchapters.moon_brooch", "Mondbrosche", "Moon Brooch"},
		{"item.lostchapters.moon_brooch.desc", "Im Dunkeln bemerken dich Monster erst aus der Nähe.", "In the dark, monsters only notice you up close."},
		{"entity.lostchapters.night_queen", "Königin der Nacht", "Queen of the Night"},
		{"item.lostchapters.night_queen_spawn_egg", "Königin-der-Nacht-Spawn-Ei", "Queen of the Night Spawn Egg"},
		{"entity.lostchapters.night_moth", "Nachtfalter", "Night Moth"},
		{"item.lostchapters.night_moth_spawn_egg", "Nachtfalter-Spawn-Ei", "Night Moth Spawn Egg"},
		{"entity.lostchapters.silk_thread", "Seidenfaden", "Silk Thread"},
		// Untertitel
		{"subtitles.lostchapters.entity.night_queen.ambient", "Königin der Nacht singt", "Queen of the Night sings"},
		{"subtitles.lostchapters.entity.night_queen.flap", "Große Flügel schlagen", "Great wings beat"},
		{"subtitles.lostchapters.entity.night_queen.screech", "Königin der Nacht kreischt", "Queen of the Night screeches"},
		{"subtitles.lostchapters.entity.night_queen.dive", "Königin der Nacht stürzt herab", "Queen of the Night dives"},
		{"subtitles.lostchapters.entity.night_queen.crash", "Glas klirrt", "Glass crashes"},
		{"subtitles.lostchapters.entity.night_queen.dust", "Flügelstaub rieselt", "Wing dust trickles"},
		{"subtitles.lostchapters.entity.night_queen.gaze", "Flügelaugen öffnen sich", "Wing eyes open"},
		{"subtitles.lostchapters.entity.night_queen.weave", "Seide spannt sich", "Silk tightens"},
		{"subtitles.lostchapters.entity.night_queen.gust", "Wind heult auf", "Wind howls"},
		{"subtitles.lostchapters.entity.night_queen.hurt", "Königin der Nacht nimmt Schaden", "Queen of the Night hurts"},
		{"subtitles.lostchapters.entity.night_queen.death", "Königin der Nacht stirbt", "Queen of the Night dies"},
		{"subtitles.lostchapters.entity.night_moth.flutter", "Nachtfalter flattert", "Night moth flutters"},
		{"subtitles.lostchapters.entity.night_moth.hurt", "Nachtfalter nimmt Schaden", "Night moth hurts"},
		{"subtitles.lostchapters.entity.night_moth.death", "Nachtfalter stirbt", "Night moth dies"},
		{"subtitles.lostchapters.entity.silk_thread.snap", "Seidenfaden reißt", "Silk thread snaps"},
		{"subtitles.lostchapters.block.ring_lantern.light", "Ringlaterne leuchtet auf", "Ring lantern lights up"},
		{"subtitles.lostchapters.block.ring_lantern.fade", "Ringlaterne erlischt", "Ring lantern goes out"},
		{"subtitles.lostchapters.block.moon_dais.call", "Mondsockel klingt", "Moon dais resonates"},
		{"subtitles.lostchapters.item.wing_fan.gust", "Fächer weht", "Fan blows"},
		{"subtitles.lostchapters.item.wing_fan.sweep", "Fächer rauscht", "Fan swishes"},
	};

	public static void german(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[1]);
	}

	public static void english(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[2]);
	}
}
