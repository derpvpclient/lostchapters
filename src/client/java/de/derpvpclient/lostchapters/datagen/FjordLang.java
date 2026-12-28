package de.derpvpclient.lostchapters.datagen;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des Fjord-Updates: je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class FjordLang {
	private FjordLang() {}

	private static final String[][] TEXTS = {
		{"itemGroup.lostchapters.fjord", "Lost Chapters: Fjord", "Lost Chapters: Fjord"},
		{"biome.lostchapters.fjord", "Fjord", "Fjord"},
		{"block.lostchapters.troll_moss", "Trollmoos", "Troll Moss"},
		{"block.lostchapters.rune_stone", "Runenstein", "Rune Stone"},
		{"item.lostchapters.longship", "Langboot", "Longship"},
		{"item.lostchapters.troll_statue", "Trollstatue", "Troll Statue"},
		{"item.lostchapters.raw_reindeer", "Rohes Rentierfleisch", "Raw Reindeer"},
		{"item.lostchapters.cooked_reindeer", "Gebratenes Rentierfleisch", "Cooked Reindeer"},
		{"item.lostchapters.raw_orca", "Rohes Orcafleisch", "Raw Orca"},
		{"item.lostchapters.cooked_orca", "Gebratenes Orcafleisch", "Cooked Orca"},
		{"item.lostchapters.reindeer_spawn_egg", "Rentier-Spawn-Ei", "Reindeer Spawn Egg"},
		{"item.lostchapters.orca_spawn_egg", "Orca-Spawn-Ei", "Orca Spawn Egg"},
		{"item.lostchapters.troll_spawn_egg", "Troll-Spawn-Ei", "Troll Spawn Egg"},
		{"entity.lostchapters.reindeer", "Rentier", "Reindeer"},
		{"entity.lostchapters.orca", "Orca", "Orca"},
		{"entity.lostchapters.troll", "Troll", "Troll"},
		{"entity.lostchapters.troll_statue", "Trollstatue", "Troll Statue"},
		{"entity.lostchapters.longship", "Langboot", "Longship"},
		{"subtitles.lostchapters.entity.reindeer.ambient", "Rentier grunzt", "Reindeer grunts"},
		{"subtitles.lostchapters.entity.reindeer.angry", "Rentier röhrt", "Reindeer bellows"},
		{"subtitles.lostchapters.entity.reindeer.hurt", "Rentier nimmt Schaden", "Reindeer hurts"},
		{"subtitles.lostchapters.entity.reindeer.death", "Rentier stirbt", "Reindeer dies"},
		{"subtitles.lostchapters.entity.orca.ambient", "Orca ruft", "Orca calls"},
		{"subtitles.lostchapters.entity.orca.blow", "Orca bläst", "Orca blows"},
		{"subtitles.lostchapters.entity.orca.splash", "Orca platscht", "Orca splashes"},
		{"subtitles.lostchapters.entity.orca.hurt", "Orca nimmt Schaden", "Orca hurts"},
		{"subtitles.lostchapters.entity.orca.death", "Orca stirbt", "Orca dies"},
		{"subtitles.lostchapters.entity.troll.snore", "Troll schnarcht", "Troll snores"},
		{"subtitles.lostchapters.entity.troll.crunch", "Steine knirschen", "Stones crunch"},
		{"subtitles.lostchapters.entity.troll.ambient", "Troll brummt", "Troll growls"},
		{"subtitles.lostchapters.entity.troll.windup", "Troll holt aus", "Troll winds up"},
		{"subtitles.lostchapters.entity.troll.slam", "Troll schlägt zu", "Troll slams"},
		{"subtitles.lostchapters.entity.troll.harden", "Troll versteinert", "Troll turns to stone"},
		{"subtitles.lostchapters.entity.troll.hurt", "Troll nimmt Schaden", "Troll hurts"},
		{"subtitles.lostchapters.entity.troll.death", "Troll zerfällt", "Troll crumbles"},
		{"subtitles.lostchapters.block.rune_stone.glow", "Runen glühen auf", "Runes light up"},
		{"subtitles.lostchapters.block.rune_stone.fade", "Runen erlöschen", "Runes fade"},
		{"subtitles.lostchapters.entity.longship.row", "Ruder ziehen durchs Wasser", "Oars pull through water"},
		{"subtitles.lostchapters.entity.longship.creak", "Langboot knarrt", "Longship creaks"},
		{"advancements.lostchapters.fjord.root.title", "Fjordschritt", "I Can't Af-Fjord This"},
		{"advancements.lostchapters.fjord.root.description", "Finde einen Fjord", "Find a fjord"},
		{"advancements.lostchapters.fjord.runes.title", "Runen lügen nicht", "Runes Don't Lie"},
		{"advancements.lostchapters.fjord.runes.description", "Sieh einen Runenstein glühen, weil ein Troll wach ist", "See a rune stone glow because a troll is awake"},
		{"advancements.lostchapters.fjord.statue.title", "Wie versteinert", "Petrified"},
		{"advancements.lostchapters.fjord.statue.description", "Erlebe, wie ein Troll im Sonnenlicht zu Stein wird", "Witness a troll turning to stone in the sunlight"},
		{"advancements.lostchapters.fjord.moved_statue.title", "Trollig fürs Wohnzimmer", "Rock Solid Decor"},
		{"advancements.lostchapters.fjord.moved_statue.description", "Baue eine Trollstatue ab", "Mine a troll statue"},
		{"advancements.lostchapters.fjord.troll.title", "Ein Stein weniger", "Between a Rock and a Hard Place"},
		{"advancements.lostchapters.fjord.troll.description", "Besiege einen Troll, bevor es die Sonne tut", "Defeat a troll before the sun does"},
		{"advancements.lostchapters.fjord.sleigh_ride.title", "Schnee von heute", "Dashing Through the Snow"},
		{"advancements.lostchapters.fjord.sleigh_ride.description", "Reite auf einem Rentier 100 Blöcke weit durch Schnee", "Ride a reindeer through 100 blocks of snow"},
		{"advancements.lostchapters.fjord.red_nose.title", "Immer der Nase nach", "Follow Your Nose"},
		{"advancements.lostchapters.fjord.red_nose.description", "Gib einem Rentier den Namen des berühmtesten Rentiers der Welt", "Give a reindeer the name of the most famous reindeer of all"},
		{"advancements.lostchapters.fjord.set_sail.title", "Alle an die Ruder", "All Hands on Deck"},
		{"advancements.lostchapters.fjord.set_sail.description", "Steuere ein Langboot", "Steer a longship"},
		{"advancements.lostchapters.fjord.escort.title", "Geleitschutz", "Whale of a Time"},
		{"advancements.lostchapters.fjord.escort.description", "Fahre Boot, während Orcas neben dir herschwimmen", "Travel by boat with orcas swimming alongside"},
		{"advancements.lostchapters.fjord.full_ship.title", "Volles Boot", "We're Gonna Need a Bigger Boat"},
		{"advancements.lostchapters.fjord.full_ship.description", "Besetze alle sechs Plätze eines Langboots", "Fill all six seats of a longship"},
	};

	public static void german(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[1]);
	}

	public static void english(TranslationBuilder t) {
		for (String[] s : TEXTS) t.add(s[0], s[2]);
	}
}
