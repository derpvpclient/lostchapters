package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.dungeon.Dungeons.*;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;
import net.minecraft.world.item.Item;

/**
 * Namen für Dungeons, Artefakte und Verzauberungen. Wird aus LangGen (Deutsch und Englisch) aufgerufen.
 * Artefakte haben drei Texte: Name, Wirkung (.desc, mehrere Zeilen mit \n, blau wie Vanilla-Werte) und eine kurze Sage (.lore, kursiv).
 */
public final class DungeonLang {
	private DungeonLang() {}

	public static void german(TranslationBuilder t) {
		t.add("itemGroup.lostchapters.dungeons", "Lost Chapters: Artefakte");
		t.add(de.derpvpclient.lostchapters.dungeon.Crypt.CRYPT_KNIGHT, "Hohler König");
		t.add(de.derpvpclient.lostchapters.dungeon.Crypt.CRYPT_KNIGHT_SPAWN_EGG, "Spawn-Ei: Hohler König");
		t.add(de.derpvpclient.lostchapters.dungeon.Crypt.KNIGHT_GREATSWORD, "Zackenkrone");
		t.add(de.derpvpclient.lostchapters.dungeon.Crypt.KNIGHT_GREATSWORD.getDescriptionId() + ".desc", "Rechtsklick: Ansturm. Du preschst nach vorn und schleuderst alle im Weg zur Seite.");
		t.add("lostchapters.crypt_knight.rage", "Der Hohle König ruft seine Wachen!");
		t.add("container.lostchapters.artifacts", "Artefakte");
		t.add("key.lostchapters.artifacts", "Inventar mit Artefakten");
		t.add("artifact.lostchapters.worn.amulet", "Als Amulett getragen:");
		t.add("artifact.lostchapters.worn.ring", "Als Ring getragen:");
		t.add("artifact.lostchapters.worn.belt", "Als Gürtel getragen:");
		t.add("artifact.lostchapters.worn.charm", "Als Talisman getragen:");
		t.add("artifact.lostchapters.boss", "Nur von Bossen");
		t.add("artifact.lostchapters.hint", "Rechtsklick oder Shift-Klick zum Anlegen");
		art(t, RING_OF_STRENGTH, "Ring der Stärke", "+1 Angriffsschaden", "Geschmiedet für einen Ritter, der nie verlor.");
		art(t, RING_OF_HASTE, "Ring der Eile", "+8 % Lauftempo", "Der Bote trug ihn. Er kam immer zu früh.");
		art(t, RING_OF_FORTUNE, "Ring des Glücks", "+1 Glück", "Ein vierblättriges Kleeblatt, in Gold gefasst.");
		art(t, RING_OF_THE_MINER, "Ring des Bergmanns", "+10 % Abbautempo", "Riecht noch nach Erz und Lampenöl.");
		art(t, DRUM_RING, "Trommelring", "Landung aus mindestens 3 Blöcken Höhe stößt Gegner weg", "Wer hart landet, spricht laut.");
		art(t, BRINE_RING, "Laugenring", "Löscht dich, sobald du aus dem Feuer bist", "Er ist immer ein wenig nass.");
		art(t, RING_OF_REACH, "Ring der Reichweite", "+1 Block Reichweite", "Der Arm reicht weiter, als das Auge glaubt.");
		art(t, AMULET_OF_LIFE, "Amulett des Lebens", "+1 Herz", "Es schlägt leise, wenn man genau hinhört.");
		art(t, AMULET_OF_THE_DEEP, "Amulett der Tiefe", "Länger Luft unter Wasser\nSchneller schwimmen", "Aus einer Perle vom Grund der See.");
		art(t, AMULET_OF_EMBERS, "Amulett der Glut", "Feuer brennt halb so lange", "Warm, auch im tiefsten Winter.");
		art(t, FENCERS_AMULET, "Amulett des Fechters", "+8 % Angriffstempo", "Erst parieren, dann treffen.");
		art(t, FEATHER_BELT, "Federgürtel", "Halber Fallschaden", "Leicht wie eine Gänsedaune.");
		art(t, GIANTS_BELT, "Gürtel des Riesen", "+2 Rüstung\n+20 % Rückstoßfestigkeit", "Er passt jedem. Wie, weiß keiner.");
		art(t, CLIMBERS_BELT, "Gürtel des Bergsteigers", "Ganze Blöcke hochlaufen", "Mit Seil und Haken für jeden Hang.");
		art(t, TALISMAN_OF_HEALING, "Talisman der Heilung", "Heilt ein halbes Herz alle 8 Sekunden", "Moorkräuter, in Stein gebannt.");
		art(t, TALISMAN_OF_CLOUDS, "Wolkentalisman", "Doppelsprung: in der Luft noch einmal springen", "Ein Stück Himmel, das nicht fallen will.");
		art(t, TALISMAN_OF_SHADOWS, "Schattentalisman", "+20 % Schleichtempo", "Der Mond sieht dich nicht.");
		t.add(ENDLESS_STEAK, "Unendliches Steak");
		t.add(ENDLESS_STEAK.getDescriptionId() + ".desc", "Wird nie aufgegessen");
		t.add(ENDLESS_GOLDEN_CARROT, "Unendliche goldene Karotte");
		t.add(ENDLESS_GOLDEN_CARROT.getDescriptionId() + ".desc", "Wird nie aufgegessen");
		t.add("advancements.lostchapters.endless_food.title", "Nachschlag gefällig?");
		t.add("advancements.lostchapters.endless_food.description", "Iss von einem Essen, das nie weniger wird");
		t.add(DUNGEON_KEY, "Dungeonschlüssel");
		t.add(DUNGEON_KEY.getDescriptionId() + ".desc", "Öffnet den Tresor in dem Dungeon, aus dem er stammt.");
		t.add("item.lostchapters.dungeon_key.cistern", "Zisternenschlüssel");
		t.add("item.lostchapters.dungeon_key.frost", "Frostschlüssel");
		t.add("item.lostchapters.dungeon_key.forge", "Glutschlüssel");
		t.add("advancements.lostchapters.dungeon.ruined_watchtower.title", "Wer hält hier Wache?");
		t.add("advancements.lostchapters.dungeon.ruined_watchtower.description", "Betritt einen Verfallenen Wachturm");
		t.add("advancements.lostchapters.dungeon.flooded_cistern.title", "Nasse Füße garantiert");
		t.add("advancements.lostchapters.dungeon.flooded_cistern.description", "Steige in eine Überflutete Zisterne hinab");
		t.add("advancements.lostchapters.dungeon.frost_crypt.title", "Eiskalt erwischt");
		t.add("advancements.lostchapters.dungeon.frost_crypt.description", "Betritt eine Frostgruft");
		t.add("advancements.lostchapters.dungeon.ember_forge.title", "Heißes Eisen");
		t.add("advancements.lostchapters.dungeon.ember_forge.description", "Finde eine Glutschmiede");
		t.add("advancements.lostchapters.dungeon.all_floors.title", "Vom Keller bis zum Dach");
		t.add("advancements.lostchapters.dungeon.all_floors.description", "Betritt alle fünf Dungeons mit Stockwerken");
		t.add("item.lostchapters.dungeon_key.deep", "Verliesschlüssel");
		t.add("advancements.lostchapters.dungeon.deep_dungeon.title", "Immer weiter hinab");
		t.add("advancements.lostchapters.dungeon.deep_dungeon.description", "Betritt ein Tiefes Verlies");
		t.add("enchantment.lostchapters.vampirism", "Vampirismus");
		t.add("enchantment.lostchapters.thunderstrike", "Donnerschlag");
		t.add("enchantment.lostchapters.wisdom", "Weisheit");
		t.add("enchantment.lostchapters.vitality", "Lebenskraft");
	}

	public static void english(TranslationBuilder t) {
		t.add("itemGroup.lostchapters.dungeons", "Lost Chapters: Artifacts");
		t.add(de.derpvpclient.lostchapters.dungeon.Crypt.CRYPT_KNIGHT, "Hollow King");
		t.add(de.derpvpclient.lostchapters.dungeon.Crypt.CRYPT_KNIGHT_SPAWN_EGG, "Hollow King Spawn Egg");
		t.add(de.derpvpclient.lostchapters.dungeon.Crypt.KNIGHT_GREATSWORD, "Jagged Crown");
		t.add(de.derpvpclient.lostchapters.dungeon.Crypt.KNIGHT_GREATSWORD.getDescriptionId() + ".desc", "Right-click: charge. You rush forward and fling everyone in your way aside.");
		t.add("lostchapters.crypt_knight.rage", "The Hollow King calls his guards!");
		t.add("container.lostchapters.artifacts", "Artifacts");
		t.add("key.lostchapters.artifacts", "Inventory with Artifacts");
		t.add("artifact.lostchapters.worn.amulet", "When worn as amulet:");
		t.add("artifact.lostchapters.worn.ring", "When worn as ring:");
		t.add("artifact.lostchapters.worn.belt", "When worn as belt:");
		t.add("artifact.lostchapters.worn.charm", "When worn as talisman:");
		t.add("artifact.lostchapters.boss", "Only from bosses");
		t.add("artifact.lostchapters.hint", "Right-click or shift-click to wear");
		art(t, RING_OF_STRENGTH, "Ring of Strength", "+1 Attack Damage", "Forged for a knight who never lost.");
		art(t, RING_OF_HASTE, "Ring of Haste", "+8% Speed", "The messenger wore it. He was always early.");
		art(t, RING_OF_FORTUNE, "Ring of Fortune", "+1 Luck", "A four-leaf clover set in gold.");
		art(t, RING_OF_THE_MINER, "Ring of the Miner", "+10% Mining Speed", "Still smells of ore and lamp oil.");
		art(t, DRUM_RING, "Drum Ring", "Landing from at least 3 blocks pushes enemies away", "Land hard, speak loud.");
		art(t, BRINE_RING, "Brine Ring", "Puts you out the moment you leave the fire", "It is always a little wet.");
		art(t, RING_OF_REACH, "Ring of Reach", "+1 Block Reach", "The arm reaches further than the eye believes.");
		art(t, AMULET_OF_LIFE, "Amulet of Life", "+1 Heart", "It beats softly, if you listen closely.");
		art(t, AMULET_OF_THE_DEEP, "Amulet of the Deep", "Longer breath underwater\nFaster swimming", "Made from a pearl off the seabed.");
		art(t, AMULET_OF_EMBERS, "Amulet of Embers", "Fire burns half as long", "Warm, even in the deepest winter.");
		art(t, FENCERS_AMULET, "Fencer's Amulet", "+8% Attack Speed", "Parry first, then strike.");
		art(t, FEATHER_BELT, "Feather Belt", "Half fall damage", "Light as goose down.");
		art(t, GIANTS_BELT, "Giant's Belt", "+2 Armor\n+20% Knockback Resistance", "It fits everyone. Nobody knows how.");
		art(t, CLIMBERS_BELT, "Climber's Belt", "Walk up full blocks", "With rope and hook for every slope.");
		art(t, TALISMAN_OF_HEALING, "Talisman of Healing", "Heals half a heart every 8 seconds", "Bog herbs, bound in stone.");
		art(t, TALISMAN_OF_CLOUDS, "Cloud Talisman", "Double jump: jump again in mid-air", "A piece of sky that refuses to fall.");
		art(t, TALISMAN_OF_SHADOWS, "Shadow Talisman", "+20% Sneaking Speed", "The moon does not see you.");
		t.add(ENDLESS_STEAK, "Endless Steak");
		t.add(ENDLESS_STEAK.getDescriptionId() + ".desc", "Never gets eaten up");
		t.add(ENDLESS_GOLDEN_CARROT, "Endless Golden Carrot");
		t.add(ENDLESS_GOLDEN_CARROT.getDescriptionId() + ".desc", "Never gets eaten up");
		t.add("advancements.lostchapters.endless_food.title", "Second Helping?");
		t.add("advancements.lostchapters.endless_food.description", "Eat from a food that never runs out");
		t.add(DUNGEON_KEY, "Dungeon Key");
		t.add(DUNGEON_KEY.getDescriptionId() + ".desc", "Opens the vault in the dungeon it came from.");
		t.add("item.lostchapters.dungeon_key.cistern", "Cistern Key");
		t.add("item.lostchapters.dungeon_key.frost", "Frost Key");
		t.add("item.lostchapters.dungeon_key.forge", "Ember Key");
		t.add("advancements.lostchapters.dungeon.ruined_watchtower.title", "Who Goes There?");
		t.add("advancements.lostchapters.dungeon.ruined_watchtower.description", "Enter a Ruined Watchtower");
		t.add("advancements.lostchapters.dungeon.flooded_cistern.title", "Wet Feet Guaranteed");
		t.add("advancements.lostchapters.dungeon.flooded_cistern.description", "Climb down into a Flooded Cistern");
		t.add("advancements.lostchapters.dungeon.frost_crypt.title", "Caught Cold");
		t.add("advancements.lostchapters.dungeon.frost_crypt.description", "Enter a Frost Crypt");
		t.add("advancements.lostchapters.dungeon.ember_forge.title", "Strike While It's Hot");
		t.add("advancements.lostchapters.dungeon.ember_forge.description", "Find an Ember Forge");
		t.add("advancements.lostchapters.dungeon.all_floors.title", "From Cellar to Roof");
		t.add("advancements.lostchapters.dungeon.all_floors.description", "Enter all five multi-floor dungeons");
		t.add("item.lostchapters.dungeon_key.deep", "Deep Dungeon Key");
		t.add("advancements.lostchapters.dungeon.deep_dungeon.title", "Down and Down We Go");
		t.add("advancements.lostchapters.dungeon.deep_dungeon.description", "Enter a Deep Dungeon");
		t.add("enchantment.lostchapters.vampirism", "Vampirism");
		t.add("enchantment.lostchapters.thunderstrike", "Thunderstrike");
		t.add("enchantment.lostchapters.wisdom", "Wisdom");
		t.add("enchantment.lostchapters.vitality", "Vitality");
	}

	private static void art(TranslationBuilder t, Item item, String name, String effect, String lore) {
		t.add(item, name);
		t.add(item.getDescriptionId() + ".effect", effect);
		t.add(item.getDescriptionId() + ".lore", lore);
	}
}
