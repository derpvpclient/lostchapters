package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.dungeon.Dungeons.*;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;
import net.minecraft.world.item.Item;

/** Namen für Dungeons und Artefakte. Wird aus LangGen (Deutsch und Englisch) aufgerufen. */
public final class DungeonLang {
	private DungeonLang() {}

	public static void german(TranslationBuilder t) {
		t.add("itemGroup.lostchapters.dungeons", "Lost Chapters: Dungeons und Artefakte");
		t.add("container.lostchapters.artifacts", "Artefakte");
		t.add("key.lostchapters.artifacts", "Artefakte öffnen");
		item(t, RING_OF_STRENGTH, "Ring der Stärke", "Ring: +2 Angriffsschaden");
		item(t, RING_OF_HASTE, "Ring der Eile", "Ring: 15 % schneller laufen");
		item(t, RING_OF_FORTUNE, "Ring des Glücks", "Ring: +2 Glück, bessere Beute in Truhen");
		item(t, AMULET_OF_LIFE, "Amulett des Lebens", "Amulett: +2 Herzen");
		item(t, AMULET_OF_THE_DEEP, "Amulett der Tiefe", "Amulett: Unterwasseratmung");
		item(t, AMULET_OF_EMBERS, "Amulett der Glut", "Amulett: Feuerresistenz");
		item(t, FEATHER_BELT, "Federgürtel", "Gürtel: kein Fallschaden");
		item(t, GIANTS_BELT, "Gürtel des Riesen", "Gürtel: +4 Rüstung, weniger Rückstoß");
		item(t, TALISMAN_OF_HEALING, "Talisman der Heilung", "Talisman: Regeneration");
		item(t, DUNGEON_KEY, "Dungeonschlüssel", "Öffnet den Tresor ganz unten in einer Versunkenen Feste.");
	}

	public static void english(TranslationBuilder t) {
		t.add("itemGroup.lostchapters.dungeons", "Lost Chapters: Dungeons and Artifacts");
		t.add("container.lostchapters.artifacts", "Artifacts");
		t.add("key.lostchapters.artifacts", "Open Artifacts");
		item(t, RING_OF_STRENGTH, "Ring of Strength", "Ring: +2 attack damage");
		item(t, RING_OF_HASTE, "Ring of Haste", "Ring: walk 15% faster");
		item(t, RING_OF_FORTUNE, "Ring of Fortune", "Ring: +2 luck, better chest loot");
		item(t, AMULET_OF_LIFE, "Amulet of Life", "Amulet: +2 hearts");
		item(t, AMULET_OF_THE_DEEP, "Amulet of the Deep", "Amulet: water breathing");
		item(t, AMULET_OF_EMBERS, "Amulet of Embers", "Amulet: fire resistance");
		item(t, FEATHER_BELT, "Feather Belt", "Belt: no fall damage");
		item(t, GIANTS_BELT, "Giant's Belt", "Belt: +4 armor, less knockback");
		item(t, TALISMAN_OF_HEALING, "Talisman of Healing", "Talisman: regeneration");
		item(t, DUNGEON_KEY, "Dungeon Key", "Opens the vault at the bottom of a Sunken Keep.");
	}

	private static void item(TranslationBuilder t, Item item, String name, String desc) {
		t.add(item, name);
		t.add(item.getDescriptionId() + ".desc", desc);
	}
}
