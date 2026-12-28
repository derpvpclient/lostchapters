package de.derpvpclient.lostchapters.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des Heiße-Quellen-Updates: je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class SpringLang {
	private SpringLang() {}

	private static final String[][] TEXTS = {
		{"itemGroup.lostchapters.springs", "Lost Chapters: Heiße Quellen", "Lost Chapters: Hot Springs"},
		{"biome.lostchapters.hot_springs", "Heiße Quellen", "Hot Springs"},
		{"effect.lostchapters.warmth", "Wohlig warm", "Cozy Warmth"},
		{"block.lostchapters.spring_stone", "Quellstein", "Spring Stone"},
		{"block.lostchapters.hot_spring_water", "Heißes Quellwasser", "Hot Spring Water"},
		{"block.lostchapters.stone_lantern", "Steinlaterne", "Stone Lantern"},
		{"block.lostchapters.lantern_glow", "Laternenschein", "Lantern Glow"},
		{"block.lostchapters.white_paper_lantern", "Weiße Papierlaterne", "White Paper Lantern"},
		{"block.lostchapters.orange_paper_lantern", "Orangefarbene Papierlaterne", "Orange Paper Lantern"},
		{"block.lostchapters.magenta_paper_lantern", "Magentafarbene Papierlaterne", "Magenta Paper Lantern"},
		{"block.lostchapters.light_blue_paper_lantern", "Hellblaue Papierlaterne", "Light Blue Paper Lantern"},
		{"block.lostchapters.yellow_paper_lantern", "Gelbe Papierlaterne", "Yellow Paper Lantern"},
		{"block.lostchapters.lime_paper_lantern", "Hellgrüne Papierlaterne", "Lime Paper Lantern"},
		{"block.lostchapters.pink_paper_lantern", "Rosafarbene Papierlaterne", "Pink Paper Lantern"},
		{"block.lostchapters.gray_paper_lantern", "Graue Papierlaterne", "Gray Paper Lantern"},
		{"block.lostchapters.light_gray_paper_lantern", "Hellgraue Papierlaterne", "Light Gray Paper Lantern"},
		{"block.lostchapters.cyan_paper_lantern", "Türkise Papierlaterne", "Cyan Paper Lantern"},
		{"block.lostchapters.purple_paper_lantern", "Violette Papierlaterne", "Purple Paper Lantern"},
		{"block.lostchapters.blue_paper_lantern", "Blaue Papierlaterne", "Blue Paper Lantern"},
		{"block.lostchapters.brown_paper_lantern", "Braune Papierlaterne", "Brown Paper Lantern"},
		{"block.lostchapters.green_paper_lantern", "Grüne Papierlaterne", "Green Paper Lantern"},
		{"block.lostchapters.red_paper_lantern", "Rote Papierlaterne", "Red Paper Lantern"},
		{"block.lostchapters.black_paper_lantern", "Schwarze Papierlaterne", "Black Paper Lantern"},
		{"tag.item.lostchapters.paper_lanterns", "Papierlaternen", "Paper Lanterns"},
		{"item.lostchapters.raw_tanuki", "Rohes Marderhundfleisch", "Raw Tanuki"},
		{"item.lostchapters.cooked_tanuki", "Gebratenes Marderhundfleisch", "Cooked Tanuki"},
		{"item.lostchapters.tanuki_spawn_egg", "Marderhund-Spawn-Ei", "Tanuki Spawn Egg"},
		{"entity.lostchapters.tanuki", "Marderhund", "Tanuki"},
		{"entity.lostchapters.floating_lantern", "Schwebende Laterne", "Floating Lantern"},
		{"subtitles.lostchapters.block.hot_spring_water.ambient", "Quelle blubbert", "Hot spring bubbles"},
		{"subtitles.lostchapters.block.paper_lantern.light", "Papierlaterne wird angezündet", "Paper Lantern lights"},
		{"subtitles.lostchapters.entity.floating_lantern.rise", "Laterne steigt auf", "Lantern rises"},
		{"subtitles.lostchapters.entity.floating_lantern.fade", "Laterne erlischt", "Lantern fades"},
		{"subtitles.lostchapters.entity.tanuki.ambient", "Marderhund brummelt", "Tanuki mumbles"},
		{"subtitles.lostchapters.entity.tanuki.relax", "Marderhund seufzt wohlig", "Tanuki sighs happily"},
		{"subtitles.lostchapters.entity.tanuki.hurt", "Marderhund nimmt Schaden", "Tanuki hurts"},
		{"subtitles.lostchapters.entity.tanuki.death", "Marderhund stirbt", "Tanuki dies"},
		{"advancements.lostchapters.springs.root.title", "Dampf ablassen", "Let Off Some Steam"},
		{"advancements.lostchapters.springs.root.description", "Finde das Tal der heißen Quellen", "Find the valley of the hot springs"},
		{"advancements.lostchapters.springs.good_as_new.title", "Wie neugeboren", "Good as New"},
		{"advancements.lostchapters.springs.good_as_new.description", "Bade in einer heißen Quelle, bis du wieder ganz gesund bist", "Bathe in a hot spring until you are fully healed"},
		{"advancements.lostchapters.springs.leaf_hat.title", "Blatt vor dem Kopf", "Turn Over a New Leaf"},
		{"advancements.lostchapters.springs.leaf_hat.description", "Setze einem Marderhund Laub auf den Kopf", "Put leaves on a tanuki's head"},
		{"advancements.lostchapters.springs.bath_company.title", "Badegesellschaft", "Bath Buddies"},
		{"advancements.lostchapters.springs.bath_company.description", "Bade neben einem Marderhund, der ein Blatt auf dem Kopf trägt", "Bathe next to a tanuki wearing a leaf"},
		{"advancements.lostchapters.springs.rain_dance.title", "Tanz im Regen", "Dancing in the Rain"},
		{"advancements.lostchapters.springs.rain_dance.description", "Sieh zu, wie Kraniche im Regen tanzen", "Watch cranes dance in the rain"},
		{"advancements.lostchapters.springs.lift_off.title", "Mir geht ein Licht auf", "Lighten Up"},
		{"advancements.lostchapters.springs.lift_off.description", "Lass eine Papierlaterne aufsteigen", "Send up a paper lantern"},
		{"advancements.lostchapters.springs.tied_down.title", "Bleib doch noch", "Stay a While"},
		{"advancements.lostchapters.springs.tied_down.description", "Binde eine schwebende Laterne an einen Zaun", "Tie a floating lantern to a fence"},
		{"advancements.lostchapters.springs.festival.title", "Lichterfest", "Festival of Lights"},
		{"advancements.lostchapters.springs.festival.description", "Lass Papierlaternen in allen 16 Farben aufsteigen", "Send up paper lanterns in all 16 colors"},
	};

	public static void german(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[1]);
	}

	public static void english(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[2]);
	}
}
