package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.shroom.ShroomMobs.*;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Namen der Pilzwesen. Wird aus LangGen (Deutsch und Englisch) aufgerufen. */
public final class ShroomLang {
	private ShroomLang() {}

	public static void german(TranslationBuilder t) {
		t.add(MUSHLING, "Pilzling");
		t.add("entity.lostchapters.mushling.cook", "Pilzkoch");
		t.add("entity.lostchapters.mushling.gardener", "Pilzgärtner");
		t.add("entity.lostchapters.mushling.lamplighter", "Lichtsammler");
		t.add("entity.lostchapters.mushling.brewer", "Sporenbrauer");
		t.add("entity.lostchapters.mushling.weaver", "Myzelweber");
		t.add(PUFFROLLER, "Rollbovist");
		t.add(MOREL_LURKER, "Morchelschreck");
		t.add(VEILCAP, "Schleierling");
		t.add(SPORE_POUCH_PROJECTILE, "Sporenbeutel");
		t.add(MUSHLING_SPAWN_EGG, "Pilzling-Spawn-Ei");
		t.add(PUFFROLLER_SPAWN_EGG, "Rollbovist-Spawn-Ei");
		t.add(MOREL_LURKER_SPAWN_EGG, "Morchelschreck-Spawn-Ei");
		t.add(VEILCAP_SPAWN_EGG, "Schleierling-Spawn-Ei");
		t.add(RAW_PUFFBALL, "Rohe Bovistscheibe");
		t.add(COOKED_PUFFBALL, "Gebratene Bovistscheibe");
		t.add(SPORE_POUCH, "Sporenbeutel");
		adv(t, "mushling_trade", "Hut ab!", "Handle mit einem Pilzling");
		adv(t, "morel_surprise", "Wer zuletzt springt", "Besiege einen Morchelschreck");
		adv(t, "inedible", "Nicht zum Verzehr geeignet", "Besiege Rollbovist, Morchelschreck und Schleierling");
		sub(t, "mushling.ambient", "Pilzling murmelt");
		sub(t, "mushling.yes", "Pilzling stimmt zu");
		sub(t, "mushling.no", "Pilzling lehnt ab");
		sub(t, "mushling.hide", "Pilzling duckt sich");
		sub(t, "mushling.hurt", "Pilzling nimmt Schaden");
		sub(t, "mushling.death", "Pilzling stirbt");
		sub(t, "puffroller.ambient", "Rollbovist schnauft");
		sub(t, "puffroller.windup", "Rollbovist holt Schwung");
		sub(t, "puffroller.roll", "Rollbovist rollt los");
		sub(t, "puffroller.crash", "Rollbovist prallt ab");
		sub(t, "puffroller.hurt", "Rollbovist nimmt Schaden");
		sub(t, "puffroller.death", "Rollbovist verpufft");
		sub(t, "morel_lurker.ambient", "Morchelschreck knarzt");
		sub(t, "morel_lurker.tremble", "Etwas raschelt im Boden");
		sub(t, "morel_lurker.emerge", "Morchelschreck bricht hervor");
		sub(t, "morel_lurker.hurt", "Morchelschreck nimmt Schaden");
		sub(t, "morel_lurker.death", "Morchelschreck stirbt");
		sub(t, "veilcap.ambient", "Schleierling summt");
		sub(t, "veilcap.close", "Schleierling zieht sich zusammen");
		sub(t, "veilcap.puff", "Sporen regnen herab");
		sub(t, "veilcap.hurt", "Schleierling nimmt Schaden");
		sub(t, "veilcap.death", "Schleierling stirbt");
	}

	public static void english(TranslationBuilder t) {
		t.add(MUSHLING, "Mushling");
		t.add("entity.lostchapters.mushling.cook", "Mushling Cook");
		t.add("entity.lostchapters.mushling.gardener", "Mushling Gardener");
		t.add("entity.lostchapters.mushling.lamplighter", "Lamplighter");
		t.add("entity.lostchapters.mushling.brewer", "Spore Brewer");
		t.add("entity.lostchapters.mushling.weaver", "Mycelium Weaver");
		t.add(PUFFROLLER, "Puffroller");
		t.add(MOREL_LURKER, "Morel Lurker");
		t.add(VEILCAP, "Veilcap");
		t.add(SPORE_POUCH_PROJECTILE, "Spore Pouch");
		t.add(MUSHLING_SPAWN_EGG, "Mushling Spawn Egg");
		t.add(PUFFROLLER_SPAWN_EGG, "Puffroller Spawn Egg");
		t.add(MOREL_LURKER_SPAWN_EGG, "Morel Lurker Spawn Egg");
		t.add(VEILCAP_SPAWN_EGG, "Veilcap Spawn Egg");
		t.add(RAW_PUFFBALL, "Raw Puffball Slice");
		t.add(COOKED_PUFFBALL, "Cooked Puffball Slice");
		t.add(SPORE_POUCH, "Spore Pouch");
		adv(t, "mushling_trade", "Hats Off!", "Trade with a Mushling");
		adv(t, "morel_surprise", "The Morel of the Story", "Defeat a Morel Lurker");
		adv(t, "inedible", "Not for Consumption", "Defeat a Puffroller, a Morel Lurker and a Veilcap");
		sub(t, "mushling.ambient", "Mushling mumbles");
		sub(t, "mushling.yes", "Mushling agrees");
		sub(t, "mushling.no", "Mushling disagrees");
		sub(t, "mushling.hide", "Mushling ducks");
		sub(t, "mushling.hurt", "Mushling hurts");
		sub(t, "mushling.death", "Mushling dies");
		sub(t, "puffroller.ambient", "Puffroller wheezes");
		sub(t, "puffroller.windup", "Puffroller winds up");
		sub(t, "puffroller.roll", "Puffroller rolls");
		sub(t, "puffroller.crash", "Puffroller bounces off");
		sub(t, "puffroller.hurt", "Puffroller hurts");
		sub(t, "puffroller.death", "Puffroller bursts");
		sub(t, "morel_lurker.ambient", "Morel Lurker creaks");
		sub(t, "morel_lurker.tremble", "Something rustles in the ground");
		sub(t, "morel_lurker.emerge", "Morel Lurker emerges");
		sub(t, "morel_lurker.hurt", "Morel Lurker hurts");
		sub(t, "morel_lurker.death", "Morel Lurker dies");
		sub(t, "veilcap.ambient", "Veilcap hums");
		sub(t, "veilcap.close", "Veilcap contracts");
		sub(t, "veilcap.puff", "Spores rain down");
		sub(t, "veilcap.hurt", "Veilcap hurts");
		sub(t, "veilcap.death", "Veilcap dies");
	}

	private static void adv(TranslationBuilder t, String key, String title, String desc) {
		t.add("advancements.lostchapters.shroom." + key + ".title", title);
		t.add("advancements.lostchapters.shroom." + key + ".description", desc);
	}

	private static void sub(TranslationBuilder t, String sound, String text) {
		t.add("subtitles.lostchapters.entity." + sound, text);
	}
}
