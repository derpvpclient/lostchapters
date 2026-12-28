package de.derpvpclient.lostchapters.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des Biberfluss-Updates: je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class BeaverLang {
	private BeaverLang() {}

	private static final String[][] TEXTS = {
		{"itemGroup.lostchapters.beaver", "Lost Chapters: Biberfluss", "Lost Chapters: Beaver River"},
		{"biome.lostchapters.beaver_river", "Biberfluss", "Beaver River"},
		{"block.lostchapters.gnawed_oak_log", "Angenagter Eichenstamm", "Gnawed Oak Log"},
		{"block.lostchapters.gnawed_birch_log", "Angenagter Birkenstamm", "Gnawed Birch Log"},
		{"block.lostchapters.gnawed_spruce_log", "Angenagter Fichtenstamm", "Gnawed Spruce Log"},
		{"block.lostchapters.gnawed_alder_log", "Angenagter Erlenstamm", "Gnawed Alder Log"},
		{"block.lostchapters.reeds", "Schilf", "Reeds"},
		{"block.lostchapters.mussel_bed", "Muschelbank", "Mussel Bed"},
		{"block.lostchapters.rapids", "Stromschnelle", "Rapids"},
		{"block.lostchapters.pond_water", "Stauwasser", "Pond Water"},
		{"item.lostchapters.raw_mussel", "Rohe Flussmuschel", "Raw Mussel"},
		{"item.lostchapters.cooked_mussel", "Gebratene Flussmuschel", "Cooked Mussel"},
		{"item.lostchapters.raw_otter", "Rohes Otterfleisch", "Raw Otter"},
		{"item.lostchapters.cooked_otter", "Gebratenes Otterfleisch", "Cooked Otter"},
		{"item.lostchapters.log_raft", "Floß", "Log Raft"},
		{"item.lostchapters.otter_spawn_egg", "Otter-Spawn-Ei", "Otter Spawn Egg"},
		{"entity.lostchapters.otter", "Otter", "Otter"},
		{"entity.lostchapters.log_raft", "Floß", "Log Raft"},
		{"entity.lostchapters.log_chest_raft", "Floß mit Truhe", "Log Raft with Chest"},
		{"entity.lostchapters.beaver.no_place", "Hier findet der Biber keinen Platz zum Bauen. Er braucht schmales Wasser.", "The beaver finds no place to build here. It needs narrow water."},
		{"entity.lostchapters.beaver.dam_more", "Der Biber baut hier einen Damm. Er braucht noch %s Stämme.", "The beaver is building a dam here. It needs %s more logs."},
		{"entity.lostchapters.beaver.dam", "Der Biber hat genug Holz für seinen Damm.", "The beaver has enough wood for its dam."},
		{"entity.lostchapters.beaver.lodge_more", "Der Biber baut eine Burg im Teich. Er braucht noch %s Stämme.", "The beaver is building a lodge in the pond. It needs %s more logs."},
		{"entity.lostchapters.beaver.lodge", "Der Biber hat genug Holz für seine Burg.", "The beaver has enough wood for its lodge."},
		{"subtitles.lostchapters.entity.beaver.ambient", "Biber brummelt", "Beaver mumbles"},
		{"subtitles.lostchapters.entity.beaver.hurt", "Biber nimmt Schaden", "Beaver hurts"},
		{"subtitles.lostchapters.entity.beaver.death", "Biber stirbt", "Beaver dies"},
		{"subtitles.lostchapters.entity.beaver.gnaw", "Biber nagt", "Beaver gnaws"},
		{"subtitles.lostchapters.entity.beaver.build", "Biber baut", "Beaver builds"},
		{"subtitles.lostchapters.entity.beaver.tail_slap", "Biber klatscht aufs Wasser", "Beaver slaps the water"},
		{"subtitles.lostchapters.entity.otter.ambient", "Otter pfeift", "Otter chirps"},
		{"subtitles.lostchapters.entity.otter.hurt", "Otter nimmt Schaden", "Otter hurts"},
		{"subtitles.lostchapters.entity.otter.death", "Otter stirbt", "Otter dies"},
		{"subtitles.lostchapters.entity.otter.crack", "Otter knackt Muschel", "Otter cracks a mussel"},
		{"subtitles.lostchapters.block.rapids.ambient", "Stromschnelle rauscht", "Rapids rush"},
		{"subtitles.lostchapters.block.beaver_dam.rise", "Wasser steigt", "Water rises"},
		{"subtitles.lostchapters.block.beaver_dam.drain", "Damm bricht", "Dam breaks"},
		{"advancements.lostchapters.beaver.root.title", "Alles im Fluss", "Go with the Flow"},
		{"advancements.lostchapters.beaver.root.description", "Finde einen Biberfluss", "Find a Beaver River"},
		{"advancements.lostchapters.beaver.master_builder.title", "Dammbaumeister", "Dam Good Work"},
		{"advancements.lostchapters.beaver.master_builder.description", "Bring einem Biber Stämme, bis sein Damm steht", "Bring logs to a beaver until its dam stands"},
		{"advancements.lostchapters.beaver.own_home.title", "Meine Burg ist mein Zuhause", "Home, Sweet Lodge"},
		{"advancements.lostchapters.beaver.own_home.description", "Gib dem Biber am fertigen Damm weitere Stämme für eine Burg", "Give the beaver more logs at its finished dam for a lodge"},
		{"advancements.lostchapters.beaver.fishy_friendship.title", "Fischige Freundschaft", "Fishy Friendship"},
		{"advancements.lostchapters.beaver.fishy_friendship.description", "Gib einem Otter Fisch und nimm sein Geschenk an", "Give an otter fish and accept its gift"},
		{"advancements.lostchapters.beaver.wild_water.title", "Wildwasser", "White Water"},
		{"advancements.lostchapters.beaver.wild_water.description", "Fahre auf einem Floß 60 Blöcke durch Stromschnellen", "Ride a raft through 60 blocks of rapids"},
		{"advancements.lostchapters.beaver.all_aboard.title", "Alle an Bord", "All Aboard"},
		{"advancements.lostchapters.beaver.all_aboard.description", "Nimm einen Biber oder Otter auf dem Floß mit", "Take a beaver or an otter along on a raft"},
	};

	public static void german(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[1]);
	}

	public static void english(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[2]);
	}
}
