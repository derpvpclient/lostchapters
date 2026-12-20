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
		item(t, RING_OF_STRENGTH, "Ring der Stärke", "Ring: +1 Angriffsschaden");
		item(t, RING_OF_HASTE, "Ring der Eile", "Ring: 8 % schneller laufen");
		item(t, RING_OF_FORTUNE, "Ring des Glücks", "Ring: +1 Glück, etwas bessere Beute");
		item(t, RING_OF_THE_MINER, "Ring des Bergmanns", "Ring: 10 % schneller abbauen");
		item(t, RING_OF_REACH, "Ring der Reichweite", "Ring: Blöcke 1 Feld weiter erreichen");
		item(t, AMULET_OF_LIFE, "Amulett des Lebens", "Amulett: +1 Herz");
		item(t, AMULET_OF_THE_DEEP, "Amulett der Tiefe", "Amulett: länger Luft unter Wasser, schneller schwimmen");
		item(t, AMULET_OF_EMBERS, "Amulett der Glut", "Amulett: Feuer brennt nur halb so lange");
		item(t, FENCERS_AMULET, "Amulett des Fechters", "Amulett: 8 % schneller zuschlagen");
		item(t, FEATHER_BELT, "Federgürtel", "Gürtel: halber Fallschaden");
		item(t, GIANTS_BELT, "Gürtel des Riesen", "Gürtel: +2 Rüstung, weniger Rückstoß");
		item(t, CLIMBERS_BELT, "Gürtel des Bergsteigers", "Gürtel: ganze Blöcke hochlaufen ohne Springen");
		item(t, TALISMAN_OF_HEALING, "Talisman der Heilung", "Talisman: heilt alle 8 Sekunden ein halbes Herz");
		item(t, TALISMAN_OF_CLOUDS, "Wolkentalisman", "Talisman: in der Luft noch einmal springen");
		item(t, TALISMAN_OF_SHADOWS, "Schattentalisman", "Talisman: schneller schleichen");
		item(t, DUNGEON_KEY, "Dungeonschlüssel", "Öffnet den Tresor ganz unten in einer Versunkenen Feste.");
	}

	public static void english(TranslationBuilder t) {
		t.add("itemGroup.lostchapters.dungeons", "Lost Chapters: Dungeons and Artifacts");
		t.add("container.lostchapters.artifacts", "Artifacts");
		t.add("key.lostchapters.artifacts", "Open Artifacts");
		item(t, RING_OF_STRENGTH, "Ring of Strength", "Ring: +1 attack damage");
		item(t, RING_OF_HASTE, "Ring of Haste", "Ring: walk 8% faster");
		item(t, RING_OF_FORTUNE, "Ring of Fortune", "Ring: +1 luck, slightly better loot");
		item(t, RING_OF_THE_MINER, "Ring of the Miner", "Ring: mine 10% faster");
		item(t, RING_OF_REACH, "Ring of Reach", "Ring: reach blocks 1 further");
		item(t, AMULET_OF_LIFE, "Amulet of Life", "Amulet: +1 heart");
		item(t, AMULET_OF_THE_DEEP, "Amulet of the Deep", "Amulet: hold breath longer, swim faster");
		item(t, AMULET_OF_EMBERS, "Amulet of Embers", "Amulet: fire burns only half as long");
		item(t, FENCERS_AMULET, "Fencer's Amulet", "Amulet: attack 8% faster");
		item(t, FEATHER_BELT, "Feather Belt", "Belt: half fall damage");
		item(t, GIANTS_BELT, "Giant's Belt", "Belt: +2 armor, less knockback");
		item(t, CLIMBERS_BELT, "Climber's Belt", "Belt: walk up full blocks without jumping");
		item(t, TALISMAN_OF_HEALING, "Talisman of Healing", "Talisman: heals half a heart every 8 seconds");
		item(t, TALISMAN_OF_CLOUDS, "Cloud Talisman", "Talisman: jump once more in mid-air");
		item(t, TALISMAN_OF_SHADOWS, "Shadow Talisman", "Talisman: sneak faster");
		item(t, DUNGEON_KEY, "Dungeon Key", "Opens the vault at the bottom of a Sunken Keep.");
	}

	private static void item(TranslationBuilder t, Item item, String name, String desc) {
		t.add(item, name);
		t.add(item.getDescriptionId() + ".desc", desc);
	}
}
