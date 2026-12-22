package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.*;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Namen des Urzeittals. Wird aus LangGen (Deutsch und Englisch) mit je einer Zeile aufgerufen. */
public final class PrehistoricLang {
	private PrehistoricLang() {}

	public static void german(TranslationBuilder t) {
		t.add(FERN_TRUNK, "Baumfarnstamm");
		t.add(SCALE_LOG, "Schuppenbaumstamm");
		t.add(SCALE_LEAVES, "Schuppenbaumlaub");
		t.add(FERN_SPROUT, "Farnspross");
		t.add(SCALE_SAPLING, "Schuppenbaumsetzling");
		t.add(HORSETAIL, "Schachtelhalm");
		animal(t, "brachiosaurus", "Brachiosaurus", "Brachiosaurus-Spawn-Ei", "Brachiosaurus-Ei");
		animal(t, "triceratops", "Triceratops", "Triceratops-Spawn-Ei", "Triceratops-Ei");
		animal(t, "raptor", "Raptor", "Raptor-Spawn-Ei", "Raptor-Ei");
		animal(t, "giant_millipede", "Riesentausendfüßer", "Riesentausendfüßer-Spawn-Ei", null);
		t.add("item.lostchapters.meganeura_spawn_egg", "Riesenlibellen-Spawn-Ei");
		t.add(RAW_DINOSAUR_MEAT, "Rohe Saurierkeule");
		t.add(COOKED_DINOSAUR_MEAT, "Gebratene Saurierkeule");
		t.add(RAW_BUG_LEG, "Rohes Krabbelbein");
		t.add(COOKED_BUG_LEG, "Gebratenes Krabbelbein");
		sounds(t, "brachiosaurus", "Brachiosaurus singt", "Brachiosaurus nimmt Schaden", "Brachiosaurus stirbt");
		sounds(t, "triceratops", "Triceratops schnaubt", "Triceratops nimmt Schaden", "Triceratops stirbt");
		sounds(t, "raptor", "Raptor gurrt", "Raptor nimmt Schaden", "Raptor stirbt");
		sounds(t, "giant_millipede", "Riesentausendfüßer raschelt", "Riesentausendfüßer nimmt Schaden", "Riesentausendfüßer stirbt");
		t.add("subtitles.lostchapters.entity.brachiosaurus.warn", "Brachiosaurus bäumt sich auf");
		t.add("subtitles.lostchapters.entity.triceratops.warn", "Triceratops scharrt");
		t.add("subtitles.lostchapters.entity.raptor.warn", "Raptor faucht");
		t.add("subtitles.lostchapters.entity.raptor.attack", "Raptor setzt zum Sprung an");
		advancement(t, "egg_thief", "Frühstück für zwanzig", "Nimm ein Saurier-Ei an dich");
		advancement(t, "dont_turn_around", "Dreh dich nicht um", "Besiege einen Raptor");
		advancement(t, "taken_by_the_horns", "Auf die Hörner genommen", "Lass dich von einem Triceratops umrennen");
		advancement(t, "stone_age_barbecue", "Grillen wie in der Steinzeit", "Iss eine gebratene Saurierkeule");
	}

	public static void english(TranslationBuilder t) {
		t.add(FERN_TRUNK, "Tree Fern Trunk");
		t.add(SCALE_LOG, "Scale Tree Log");
		t.add(SCALE_LEAVES, "Scale Tree Leaves");
		t.add(FERN_SPROUT, "Fern Sprout");
		t.add(SCALE_SAPLING, "Scale Tree Sapling");
		t.add(HORSETAIL, "Horsetail");
		animal(t, "brachiosaurus", "Brachiosaurus", "Brachiosaurus Spawn Egg", "Brachiosaurus Egg");
		animal(t, "triceratops", "Triceratops", "Triceratops Spawn Egg", "Triceratops Egg");
		animal(t, "raptor", "Raptor", "Raptor Spawn Egg", "Raptor Egg");
		animal(t, "giant_millipede", "Giant Millipede", "Giant Millipede Spawn Egg", null);
		t.add("item.lostchapters.meganeura_spawn_egg", "Giant Dragonfly Spawn Egg");
		t.add(RAW_DINOSAUR_MEAT, "Raw Dinosaur Haunch");
		t.add(COOKED_DINOSAUR_MEAT, "Cooked Dinosaur Haunch");
		t.add(RAW_BUG_LEG, "Raw Bug Leg");
		t.add(COOKED_BUG_LEG, "Cooked Bug Leg");
		sounds(t, "brachiosaurus", "Brachiosaurus sings", "Brachiosaurus hurts", "Brachiosaurus dies");
		sounds(t, "triceratops", "Triceratops snorts", "Triceratops hurts", "Triceratops dies");
		sounds(t, "raptor", "Raptor coos", "Raptor hurts", "Raptor dies");
		sounds(t, "giant_millipede", "Giant Millipede rustles", "Giant Millipede hurts", "Giant Millipede dies");
		t.add("subtitles.lostchapters.entity.brachiosaurus.warn", "Brachiosaurus rears up");
		t.add("subtitles.lostchapters.entity.triceratops.warn", "Triceratops scrapes the ground");
		t.add("subtitles.lostchapters.entity.raptor.warn", "Raptor hisses");
		t.add("subtitles.lostchapters.entity.raptor.attack", "Raptor prepares to pounce");
		advancement(t, "egg_thief", "Breakfast for Twenty", "Get hold of a dinosaur egg");
		advancement(t, "dont_turn_around", "Don't Turn Around", "Defeat a raptor");
		advancement(t, "taken_by_the_horns", "Taken by the Horns", "Get run over by a triceratops");
		advancement(t, "stone_age_barbecue", "Stone Age Barbecue", "Eat a cooked dinosaur haunch");
	}

	private static void animal(TranslationBuilder t, String id, String name, String spawnEgg, String egg) {
		t.add("entity.lostchapters." + id, name);
		t.add("item.lostchapters." + id + "_spawn_egg", spawnEgg);
		if (egg != null) t.add("block.lostchapters." + id + "_egg", egg);
	}

	private static void sounds(TranslationBuilder t, String id, String ambient, String hurt, String death) {
		t.add("subtitles.lostchapters.entity." + id + ".ambient", ambient);
		t.add("subtitles.lostchapters.entity." + id + ".hurt", hurt);
		t.add("subtitles.lostchapters.entity." + id + ".death", death);
	}

	private static void advancement(TranslationBuilder t, String id, String title, String description) {
		t.add("advancements.lostchapters." + id + ".title", title);
		t.add("advancements.lostchapters." + id + ".description", description);
	}
}
