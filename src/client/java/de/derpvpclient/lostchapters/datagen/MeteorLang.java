package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.meteor.Meteors.*;

import de.derpvpclient.lostchapters.meteor.MeteorBlocks;
import de.derpvpclient.lostchapters.meteor.MeteorItems;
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
		t.add(PURPLE_METEORITE, "Lila Meteorit");
		t.add(PURPLE_STAR_METEORITE, "Lila Meteorit mit Sternensplittern");
		t.add(PURPLE_STAR_SHARD, "Lila Sternensplitter");
		t.add(PURPLE_STAR_LAMP, "Lila Sternenlampe");
		t.add(MeteorItems.STAR_ARROW, "Sternenpfeil");
		t.add(MeteorItems.STAR_ARROW_ENTITY, "Sternenpfeil");
		t.add(MeteorItems.STAR_COMPASS, "Sternenkompass");
		t.add("trim_material.lostchapters.star", "Sternensplitter-Material");
		t.add("trim_material.lostchapters.purple_star", "Lila-Sternensplitter-Material");
		t.add(MeteorItems.STAR_GLOW, "Sternenlicht");
		t.add(MeteorBlocks.BLUE.polished, "Polierter Meteorit");
		t.add(MeteorBlocks.PURPLE.polished, "Lila polierter Meteorit");
		t.add(MeteorBlocks.BLUE.bricks, "Meteoritenziegel");
		t.add(MeteorBlocks.PURPLE.bricks, "Lila Meteoritenziegel");
		t.add(MeteorBlocks.BLUE.stairs, "Meteoritenziegeltreppe");
		t.add(MeteorBlocks.PURPLE.stairs, "Lila Meteoritenziegeltreppe");
		t.add(MeteorBlocks.BLUE.slab, "Meteoritenziegelstufe");
		t.add(MeteorBlocks.PURPLE.slab, "Lila Meteoritenziegelstufe");
		t.add(MeteorBlocks.BLUE.wall, "Meteoritenziegelmauer");
		t.add(MeteorBlocks.PURPLE.wall, "Lila Meteoritenziegelmauer");
		t.add(MeteorBlocks.BLUE.chiseled, "Gemeißelte Meteoritenziegel");
		t.add(MeteorBlocks.PURPLE.chiseled, "Lila gemeißelte Meteoritenziegel");
		t.add(MeteorBlocks.BLUE.tile, "Sternenfliese");
		t.add(MeteorBlocks.PURPLE.tile, "Lila Sternenfliese");
		t.add(MeteorBlocks.BLUE.sky, "Nachthimmel-Block");
		t.add(MeteorBlocks.PURPLE.sky, "Lila Nachthimmel-Block");
		t.add(MeteorBlocks.BLUE.glass, "Sternenglas");
		t.add(MeteorBlocks.PURPLE.glass, "Lila Sternenglas");
		t.add(MeteorBlocks.BLUE.hangingStar, "Hängender Stern");
		t.add(MeteorBlocks.PURPLE.hangingStar, "Lila hängender Stern");
		t.add(MeteorBlocks.NEBULA, "Sternennebel");
		t.add(MeteorBlocks.NEBULA_STONE, "Polierter Nebelstein");
		t.add(MeteorBlocks.NEBULA_STAIRS, "Polierte Nebelsteintreppe");
		t.add(MeteorBlocks.NEBULA_SLAB, "Polierte Nebelsteinstufe");
		t.add(MeteorBlocks.NEBULA_WALL, "Polierte Nebelsteinmauer");
		t.add("commands.lostchapters.meteorshower.purple", "Ein lila Meteor stürzt in der Nähe ab");
		t.add("commands.lostchapters.meteorshower.no_spot", "Hier ist kein freier Platz für einen Einschlag");
		t.add("advancements.lostchapters.purple_star_shard.title", "Seltener Besuch");
		t.add("advancements.lostchapters.purple_star_shard.description", "Hole dir einen lila Sternensplitter aus einem lila Meteoriten");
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
		t.add(PURPLE_METEORITE, "Purple Meteorite");
		t.add(PURPLE_STAR_METEORITE, "Purple Star Shard Meteorite");
		t.add(PURPLE_STAR_SHARD, "Purple Star Shard");
		t.add(PURPLE_STAR_LAMP, "Purple Star Lamp");
		t.add(MeteorItems.STAR_ARROW, "Star Arrow");
		t.add(MeteorItems.STAR_ARROW_ENTITY, "Star Arrow");
		t.add(MeteorItems.STAR_COMPASS, "Star Compass");
		t.add("trim_material.lostchapters.star", "Star Shard Material");
		t.add("trim_material.lostchapters.purple_star", "Purple Star Shard Material");
		t.add(MeteorItems.STAR_GLOW, "Star Glow");
		t.add(MeteorBlocks.BLUE.polished, "Polished Meteorite");
		t.add(MeteorBlocks.PURPLE.polished, "Purple Polished Meteorite");
		t.add(MeteorBlocks.BLUE.bricks, "Meteorite Bricks");
		t.add(MeteorBlocks.PURPLE.bricks, "Purple Meteorite Bricks");
		t.add(MeteorBlocks.BLUE.stairs, "Meteorite Brick Stairs");
		t.add(MeteorBlocks.PURPLE.stairs, "Purple Meteorite Brick Stairs");
		t.add(MeteorBlocks.BLUE.slab, "Meteorite Brick Slab");
		t.add(MeteorBlocks.PURPLE.slab, "Purple Meteorite Brick Slab");
		t.add(MeteorBlocks.BLUE.wall, "Meteorite Brick Wall");
		t.add(MeteorBlocks.PURPLE.wall, "Purple Meteorite Brick Wall");
		t.add(MeteorBlocks.BLUE.chiseled, "Chiseled Meteorite Bricks");
		t.add(MeteorBlocks.PURPLE.chiseled, "Purple Chiseled Meteorite Bricks");
		t.add(MeteorBlocks.BLUE.tile, "Star Tile");
		t.add(MeteorBlocks.PURPLE.tile, "Purple Star Tile");
		t.add(MeteorBlocks.BLUE.sky, "Night Sky Block");
		t.add(MeteorBlocks.PURPLE.sky, "Purple Night Sky Block");
		t.add(MeteorBlocks.BLUE.glass, "Star Glass");
		t.add(MeteorBlocks.PURPLE.glass, "Purple Star Glass");
		t.add(MeteorBlocks.BLUE.hangingStar, "Hanging Star");
		t.add(MeteorBlocks.PURPLE.hangingStar, "Purple Hanging Star");
		t.add(MeteorBlocks.NEBULA, "Star Nebula");
		t.add(MeteorBlocks.NEBULA_STONE, "Polished Nebula Stone");
		t.add(MeteorBlocks.NEBULA_STAIRS, "Polished Nebula Stone Stairs");
		t.add(MeteorBlocks.NEBULA_SLAB, "Polished Nebula Stone Slab");
		t.add(MeteorBlocks.NEBULA_WALL, "Polished Nebula Stone Wall");
		t.add("commands.lostchapters.meteorshower.purple", "A purple meteor is crashing nearby");
		t.add("commands.lostchapters.meteorshower.no_spot", "There is no open space for an impact here");
		t.add("advancements.lostchapters.purple_star_shard.title", "Rare Visitor");
		t.add("advancements.lostchapters.purple_star_shard.description", "Get a Purple Star Shard from a purple meteorite");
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
