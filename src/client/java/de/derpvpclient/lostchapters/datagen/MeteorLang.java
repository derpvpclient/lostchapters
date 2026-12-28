package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.meteor.Meteors.*;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte zum Meteorschauer. Wird aus LangGen (Deutsch und Englisch) aufgerufen. */
public final class MeteorLang {
	private MeteorLang() {}

	public static void german(TranslationBuilder t) {
		t.add(METEOR, "Sternschnuppe");
		t.add(METEORITE, "Meteorit");
		t.add(IRON_METEORITE, "Eisenmeteorit");
		t.add(STAR_METEORITE, "Meteorit mit Sternensplittern");
		t.add(SCORCHED_EARTH, "Verbrannte Erde");
		t.add(STAR_SHARD, "Sternensplitter");
		t.add(STAR_LAMP, "Sternenlampe");
		t.add("subtitles.lostchapters.event.meteor_shower.start", "Sternschnuppen funkeln");
		t.add("subtitles.lostchapters.event.meteor.fall", "Meteorit pfeift heran");
		t.add("subtitles.lostchapters.event.meteor.impact", "Meteorit schlägt ein");
		t.add("commands.lostchapters.meteorshower.start", "Der Meteorschauer beginnt");
		t.add("advancements.lostchapters.make_a_wish.title", "Wünsch dir was");
		t.add("advancements.lostchapters.make_a_wish.description", "Beobachte einen Meteorschauer durch ein Fernrohr");
		t.add("advancements.lostchapters.star_shard.title", "Vom Himmel gefallen");
		t.add("advancements.lostchapters.star_shard.description", "Hole dir einen Sternensplitter aus einem Meteoriten");
	}

	public static void english(TranslationBuilder t) {
		t.add(METEOR, "Shooting Star");
		t.add(METEORITE, "Meteorite");
		t.add(IRON_METEORITE, "Iron Meteorite");
		t.add(STAR_METEORITE, "Star Shard Meteorite");
		t.add(SCORCHED_EARTH, "Scorched Earth");
		t.add(STAR_SHARD, "Star Shard");
		t.add(STAR_LAMP, "Star Lamp");
		t.add("subtitles.lostchapters.event.meteor_shower.start", "Shooting stars shimmer");
		t.add("subtitles.lostchapters.event.meteor.fall", "Meteorite whistles down");
		t.add("subtitles.lostchapters.event.meteor.impact", "Meteorite crashes");
		t.add("commands.lostchapters.meteorshower.start", "The meteor shower begins");
		t.add("advancements.lostchapters.make_a_wish.title", "Make a Wish");
		t.add("advancements.lostchapters.make_a_wish.description", "Watch a meteor shower through a spyglass");
		t.add("advancements.lostchapters.star_shard.title", "Fallen from the Sky");
		t.add("advancements.lostchapters.star_shard.description", "Get a Star Shard from a meteorite");
	}
}
