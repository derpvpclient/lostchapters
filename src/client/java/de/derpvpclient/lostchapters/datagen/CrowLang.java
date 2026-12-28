package de.derpvpclient.lostchapters.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des Krähenfelder-Updates: je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class CrowLang {
	private CrowLang() {}

	private static final String[][] TEXTS = {
		{"itemGroup.lostchapters.crow", "Lost Chapters: Krähenfelder", "Lost Chapters: Crow Fields"},
		{"biome.lostchapters.crow_fields", "Krähenfelder", "Crow Fields"},
		{"block.lostchapters.wild_grain", "Wildkorn", "Wild Grain"},
		{"block.lostchapters.straw_thatch", "Strohdach", "Straw Thatch"},
		{"block.lostchapters.straw_thatch_stairs", "Strohdachtreppe", "Straw Thatch Stairs"},
		{"block.lostchapters.straw_thatch_slab", "Strohdachstufe", "Straw Thatch Slab"},
		{"block.lostchapters.crow_nest", "Krähennest", "Crow Nest"},
		{"block.lostchapters.bamboo_wind_chime", "Bambuswindspiel", "Bamboo Wind Chime"},
		{"block.lostchapters.copper_wind_chime", "Kupferwindspiel", "Copper Wind Chime"},
		{"block.lostchapters.amethyst_wind_chime", "Amethystwindspiel", "Amethyst Wind Chime"},
		{"item.lostchapters.scarecrow", "Vogelscheuche", "Scarecrow"},
		{"item.lostchapters.straw_hat", "Strohhut", "Straw Hat"},
		{"item.lostchapters.raw_crow", "Rohe Krähe", "Raw Crow"},
		{"item.lostchapters.cooked_crow", "Gebratene Krähe", "Cooked Crow"},
		{"item.lostchapters.crow_spawn_egg", "Krähen-Spawn-Ei", "Crow Spawn Egg"},
		{"item.lostchapters.strawman_spawn_egg", "Strohmann-Spawn-Ei", "Strawman Spawn Egg"},
		{"entity.lostchapters.crow", "Krähe", "Crow"},
		{"entity.lostchapters.scarecrow", "Vogelscheuche", "Scarecrow"},
		{"entity.lostchapters.strawman", "Strohmann", "Strawman"},
		{"subtitles.lostchapters.entity.crow.ambient", "Krähe krächzt", "Crow caws"},
		{"subtitles.lostchapters.entity.crow.hurt", "Krähe nimmt Schaden", "Crow hurts"},
		{"subtitles.lostchapters.entity.crow.death", "Krähe stirbt", "Crow dies"},
		{"subtitles.lostchapters.entity.crow.alarm", "Krähe warnt", "Crow sounds the alarm"},
		{"subtitles.lostchapters.entity.crow.flap", "Krähe flattert", "Crow flaps"},
		{"subtitles.lostchapters.entity.crow.peck", "Krähe pickt", "Crow pecks"},
		{"subtitles.lostchapters.entity.scarecrow.place", "Vogelscheuche aufgestellt", "Scarecrow placed"},
		{"subtitles.lostchapters.entity.scarecrow.hit", "Vogelscheuche getroffen", "Scarecrow hit"},
		{"subtitles.lostchapters.entity.scarecrow.break", "Vogelscheuche zerfällt", "Scarecrow breaks"},
		{"subtitles.lostchapters.entity.strawman.rustle", "Stroh raschelt", "Straw rustles"},
		{"subtitles.lostchapters.entity.strawman.wake", "Strohmann erwacht", "Strawman awakens"},
		{"subtitles.lostchapters.entity.strawman.freeze", "Strohmann erstarrt", "Strawman freezes"},
		{"subtitles.lostchapters.entity.strawman.attack", "Strohmann schlägt zu", "Strawman attacks"},
		{"subtitles.lostchapters.entity.strawman.hurt", "Strohmann nimmt Schaden", "Strawman hurts"},
		{"subtitles.lostchapters.entity.strawman.death", "Strohmann stirbt", "Strawman dies"},
		{"subtitles.lostchapters.block.bamboo_wind_chime.ring", "Windspiel klappert", "Wind chime clatters"},
		{"subtitles.lostchapters.block.copper_wind_chime.ring", "Windspiel klingt", "Wind chime rings"},
		{"subtitles.lostchapters.block.amethyst_wind_chime.ring", "Windspiel klirrt", "Wind chime tinkles"},
		{"advancements.lostchapters.crow.root.title", "Das Gelbe vom Feld", "Against the Grain"},
		{"advancements.lostchapters.crow.root.description", "Finde die Krähenfelder", "Find the Crow Fields"},
		{"advancements.lostchapters.crow.dress_up.title", "Kleider machen Scheuchen", "Dressed to Scare"},
		{"advancements.lostchapters.crow.dress_up.description", "Zieh einer Vogelscheuche etwas an, damit die Krähen dein Feld meiden", "Dress a scarecrow so the crows leave your field alone"},
		{"advancements.lostchapters.crow.strawman.title", "Leeres Stroh gedroschen", "The Last Straw"},
		{"advancements.lostchapters.crow.strawman.description", "Besiege einen Strohmann", "Defeat a Strawman"},
		{"advancements.lostchapters.crow.nest_egg.title", "Diebisches Vergnügen", "Nest Egg"},
		{"advancements.lostchapters.crow.nest_egg.description", "Hol dir das Diebesgut aus einem Krähennest", "Take the stolen goods from a crow nest"},
		{"advancements.lostchapters.crow.tame_crow.title", "Schräger Vogel", "Something to Crow About"},
		{"advancements.lostchapters.crow.tame_crow.description", "Zähme eine Krähe mit Körnern", "Tame a crow with seeds"},
		{"advancements.lostchapters.crow.crow_gift.title", "Ein Vögelchen hat mir etwas gebracht", "A Little Bird Brought Me"},
		{"advancements.lostchapters.crow.crow_gift.description", "Nimm ein Fundstück von deiner Krähe an", "Receive a find from your crow"},
		{"advancements.lostchapters.crow.crow_on_hat.title", "Einen Vogel haben", "Feather in Your Cap"},
		{"advancements.lostchapters.crow.crow_on_hat.description", "Setz dir deine Krähe auf den Strohhut", "Let your crow sit on your straw hat"},
	};

	public static void german(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[1]);
	}

	public static void english(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[2]);
	}
}
