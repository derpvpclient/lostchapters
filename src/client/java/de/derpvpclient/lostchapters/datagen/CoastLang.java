package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.coast.CoastBlocks.*;

import de.derpvpclient.lostchapters.coast.CoastItems;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;
import net.minecraft.world.level.block.Block;

/** Namen von Kapitel 2. Wird aus LangGen (Deutsch und Englisch) mit je einer Zeile aufgerufen. */
public final class CoastLang {
	private CoastLang() {}

	public static void german(TranslationBuilder t) {
		t.add("itemGroup.lostchapters.coast", "Lost Chapters: Die Küste");
		wood(t, DRIFTWOOD, true, "Treibholz", "Treibholzstamm", "Treibholz");
		wood(t, TAMARISK, true, "Tamariskenholz", "Tamariskenstamm", "Tamariskenholz");
		t.add(TAMARISK_LEAVES, "Tamariskenlaub");
		t.add(TAMARISK_SAPLING, "Tamariskensetzling");
		t.add(POTTED_TAMARISK_SAPLING, "Tamariskensetzling im Topf");
		t.add(CHALK, "Kreide");
		t.add(CHALK_STAIRS, "Kreidetreppe");
		t.add(CHALK_SLAB, "Kreidestufe");
		t.add(CHALK_WALL, "Kreidemauer");
		t.add(CHALK_BRICKS, "Kreideziegel");
		t.add(CHALK_BRICK_STAIRS, "Kreideziegeltreppe");
		t.add(CHALK_BRICK_SLAB, "Kreideziegelstufe");
		t.add(CHALK_BRICK_WALL, "Kreideziegelmauer");
		t.add(CHISELED_CHALK_BRICKS, "Gemeißelte Kreideziegel");
		t.add(FLINT_NODULE, "Feuersteinknolle");
		t.add(TIDAL_MUD, "Wattboden");
		t.add(SHELL_GRIT, "Muschelschill");
		t.add(REED_THATCH, "Reet");
		t.add(REED_THATCH_STAIRS, "Reetdachtreppe");
		t.add(REED_THATCH_SLAB, "Reetdachstufe");
		t.add(SALT_ORE, "Salzerz");
		t.add(DEEPSLATE_SALT_ORE, "Tiefenschiefer-Salzerz");
		t.add(SALT_BLOCK, "Salzblock");
		t.add(SAMPHIRE, "Queller");
		t.add(SEA_LAVENDER, "Strandflieder");
		t.add(BEACH_GRASS, "Strandhafer");
		t.add(CoastItems.SALT, "Salz");
		t.add(CoastItems.RAW_HERRING, "Roher Hering");
		t.add(CoastItems.COOKED_HERRING, "Gebratener Hering");
		t.add(CoastItems.RAW_GOOSE, "Rohe Gans");
		t.add(CoastItems.ROAST_GOOSE, "Gänsebraten");
		t.add(CoastItems.RAW_WADER, "Rohes Watvogelfleisch");
		t.add(CoastItems.COOKED_WADER, "Gebratenes Watvogelfleisch");
		t.add(CoastItems.GOOSE_DOWN, "Gänsedaune");
		t.add(CoastItems.SALTED_HERRING, "Salzhering");
		t.add(CoastItems.FISH_ROLL, "Fischbrötchen");
		t.add(CoastItems.LABSKAUS, "Labskaus");
		t.add(CoastItems.FESTIVE_GOOSE, "Festtagsgans");
		t.add("item.lostchapters.salted_herring.desc", "Hering mit Salz. Sättigt lange.");
		t.add("item.lostchapters.labskaus.desc", "Salzhering, Ofenkartoffel und Rote Bete. Seemannsessen.");
		t.add("item.lostchapters.festive_goose.desc", "Gänsebraten mit Moosbeeren. Das stärkste Essen im Spiel.");
		t.add(CoastItems.SEAL_SPAWN_EGG, "Seehund-Spawn-Ei");
		t.add(CoastItems.OYSTERCATCHER_SPAWN_EGG, "Austernfischer-Spawn-Ei");
		t.add(CoastItems.BRENT_GOOSE_SPAWN_EGG, "Ringelgans-Spawn-Ei");
		t.add("entity.lostchapters.seal", "Seehund");
		t.add("entity.lostchapters.gull", "Möwe");
		t.add("entity.lostchapters.hermit_crab", "Einsiedlerkrebs");
		t.add("entity.lostchapters.lantern_man", "Laternenmann");
		t.add(CoastItems.RAW_CRAB, "Rohes Krebsfleisch");
		t.add(CoastItems.COOKED_CRAB, "Gekochtes Krebsfleisch");
		t.add(CoastItems.CRAB_SOUP, "Krebssuppe");
		t.add(CoastItems.SEASHELL, "Muschelschale");
		t.add(CoastItems.GULL_FEATHER, "Möwenfeder");
		t.add(CoastItems.GULL_SPAWN_EGG, "Möwen-Spawn-Ei");
		t.add(CoastItems.HERMIT_CRAB_SPAWN_EGG, "Einsiedlerkrebs-Spawn-Ei");
		t.add(CoastItems.LANTERN_MAN_SPAWN_EGG, "Laternenmann-Spawn-Ei");
		t.add(de.derpvpclient.lostchapters.coast.CoastBlocks.GHOST_LANTERN, "Geisterlaterne");
		t.add("block.lostchapters.ghost_lantern.desc", "Die Laterne des Laternenmanns. Brennt kalt und ewig.");
		t.add("item.lostchapters.seashell.desc", "Lässt sich zu Knochenmehl zermahlen.");
		t.add("entity.lostchapters.oystercatcher", "Austernfischer");
		t.add("entity.lostchapters.brent_goose", "Ringelgans");
		t.add("item.lostchapters.goose_down.desc", "Ringelgänse verlieren sie ab und zu. Für ein weiches Bett.");
		t.add("item.lostchapters.raw_herring.desc", "Füttere einen Seehund damit, dann bringt er Treibgut.");
		t.add("block.lostchapters.tidal_mud.desc", "Grauer Schlick aus dem Watt. Man läuft darauf etwas langsamer.");
		t.add("block.lostchapters.samphire.desc", "Salzige Küstenpflanze. Kann man roh essen.");
		t.add("block.lostchapters.flint_nodule.desc", "Steckt in der Kreide und gibt Feuerstein.");
		t.add("item.lostchapters.salt.desc", "Aus Salzerz. Zum Pökeln und Würzen.");
		t.add("biome.lostchapters.tidal_flats", "Wattenmeer");
		t.add("biome.lostchapters.salt_marsh", "Salzwiese");
		t.add("biome.lostchapters.chalk_cliffs", "Kreideklippen");
		t.add("lostchapters.tide.ebb", "Ebbe: Das Wasser läuft ab");
		t.add("lostchapters.tide.flood", "Flut: Das Wasser kommt zurück");
	}

	public static void english(TranslationBuilder t) {
		t.add("itemGroup.lostchapters.coast", "Lost Chapters: The Coast");
		wood(t, DRIFTWOOD, false, "Driftwood", "Driftwood Log", "Driftwood Block");
		wood(t, TAMARISK, false, "Tamarisk", "Tamarisk Log", "Tamarisk Wood");
		t.add(TAMARISK_LEAVES, "Tamarisk Leaves");
		t.add(TAMARISK_SAPLING, "Tamarisk Sapling");
		t.add(POTTED_TAMARISK_SAPLING, "Potted Tamarisk Sapling");
		t.add(CHALK, "Chalk");
		t.add(CHALK_STAIRS, "Chalk Stairs");
		t.add(CHALK_SLAB, "Chalk Slab");
		t.add(CHALK_WALL, "Chalk Wall");
		t.add(CHALK_BRICKS, "Chalk Bricks");
		t.add(CHALK_BRICK_STAIRS, "Chalk Brick Stairs");
		t.add(CHALK_BRICK_SLAB, "Chalk Brick Slab");
		t.add(CHALK_BRICK_WALL, "Chalk Brick Wall");
		t.add(CHISELED_CHALK_BRICKS, "Chiseled Chalk Bricks");
		t.add(FLINT_NODULE, "Flint Nodule");
		t.add(TIDAL_MUD, "Tidal Mud");
		t.add(SHELL_GRIT, "Shell Grit");
		t.add(REED_THATCH, "Reed Thatch");
		t.add(REED_THATCH_STAIRS, "Reed Thatch Stairs");
		t.add(REED_THATCH_SLAB, "Reed Thatch Slab");
		t.add(SALT_ORE, "Salt Ore");
		t.add(DEEPSLATE_SALT_ORE, "Deepslate Salt Ore");
		t.add(SALT_BLOCK, "Block of Salt");
		t.add(SAMPHIRE, "Samphire");
		t.add(SEA_LAVENDER, "Sea Lavender");
		t.add(BEACH_GRASS, "Beach Grass");
		t.add(CoastItems.SALT, "Salt");
		t.add(CoastItems.RAW_HERRING, "Raw Herring");
		t.add(CoastItems.COOKED_HERRING, "Cooked Herring");
		t.add(CoastItems.RAW_GOOSE, "Raw Goose");
		t.add(CoastItems.ROAST_GOOSE, "Roast Goose");
		t.add(CoastItems.RAW_WADER, "Raw Wader");
		t.add(CoastItems.COOKED_WADER, "Cooked Wader");
		t.add(CoastItems.GOOSE_DOWN, "Goose Down");
		t.add(CoastItems.SALTED_HERRING, "Salted Herring");
		t.add(CoastItems.FISH_ROLL, "Fish Roll");
		t.add(CoastItems.LABSKAUS, "Labskaus");
		t.add(CoastItems.FESTIVE_GOOSE, "Festive Goose");
		t.add("item.lostchapters.salted_herring.desc", "Herring with salt. Keeps you full for long.");
		t.add("item.lostchapters.labskaus.desc", "Salted herring, baked potato and beetroot. A sailor\u0027s meal.");
		t.add("item.lostchapters.festive_goose.desc", "Roast goose with cranberries. The strongest food in the game.");
		t.add(CoastItems.SEAL_SPAWN_EGG, "Seal Spawn Egg");
		t.add(CoastItems.OYSTERCATCHER_SPAWN_EGG, "Oystercatcher Spawn Egg");
		t.add(CoastItems.BRENT_GOOSE_SPAWN_EGG, "Brent Goose Spawn Egg");
		t.add("entity.lostchapters.seal", "Seal");
		t.add("entity.lostchapters.gull", "Gull");
		t.add("entity.lostchapters.hermit_crab", "Hermit Crab");
		t.add("entity.lostchapters.lantern_man", "Lantern Man");
		t.add(CoastItems.RAW_CRAB, "Raw Crab");
		t.add(CoastItems.COOKED_CRAB, "Cooked Crab");
		t.add(CoastItems.CRAB_SOUP, "Crab Soup");
		t.add(CoastItems.SEASHELL, "Seashell");
		t.add(CoastItems.GULL_FEATHER, "Gull Feather");
		t.add(CoastItems.GULL_SPAWN_EGG, "Gull Spawn Egg");
		t.add(CoastItems.HERMIT_CRAB_SPAWN_EGG, "Hermit Crab Spawn Egg");
		t.add(CoastItems.LANTERN_MAN_SPAWN_EGG, "Lantern Man Spawn Egg");
		t.add(de.derpvpclient.lostchapters.coast.CoastBlocks.GHOST_LANTERN, "Ghost Lantern");
		t.add("block.lostchapters.ghost_lantern.desc", "The Lantern Man\u0027s lantern. Burns cold and forever.");
		t.add("item.lostchapters.seashell.desc", "Can be ground into bone meal.");
		t.add("entity.lostchapters.oystercatcher", "Oystercatcher");
		t.add("entity.lostchapters.brent_goose", "Brent Goose");
		t.add("item.lostchapters.goose_down.desc", "Brent geese drop it now and then. For a soft bed.");
		t.add("item.lostchapters.raw_herring.desc", "Feed a seal and it brings you flotsam.");
		t.add("block.lostchapters.tidal_mud.desc", "Grey mud from the tidal flats. Slows you down a little.");
		t.add("block.lostchapters.samphire.desc", "Salty coastal plant. Can be eaten raw.");
		t.add("block.lostchapters.flint_nodule.desc", "Hidden in chalk. Drops flint.");
		t.add("item.lostchapters.salt.desc", "From salt ore. For curing and seasoning.");
		t.add("biome.lostchapters.tidal_flats", "Tidal Flats");
		t.add("biome.lostchapters.salt_marsh", "Salt Marsh");
		t.add("biome.lostchapters.chalk_cliffs", "Chalk Cliffs");
		t.add("lostchapters.tide.ebb", "Low tide: the water is going out");
		t.add("lostchapters.tide.flood", "High tide: the water is coming back");
	}

	/** Holznamen: deutsch als Zusammensetzung ("Treibholzbretter"), englisch getrennt. */
	private static void wood(TranslationBuilder t, WoodSet w, boolean de, String p, String log, String n) {
		String base = p;
		t.add(w.log, log);
		t.add(w.wood, n);
		t.add(w.strippedLog, de ? "Entrindeter " + log : "Stripped " + log);
		t.add(w.strippedWood, de ? "Entrindetes " + n : "Stripped " + n);
		t.add(w.planks, de ? p + "bretter" : base + " Planks");
		t.add(w.stairs, de ? p + "treppe" : base + " Stairs");
		t.add(w.slab, de ? p + "stufe" : base + " Slab");
		t.add(w.fence, de ? p + "zaun" : base + " Fence");
		t.add(w.fenceGate, de ? p + "zauntor" : base + " Fence Gate");
		t.add(w.door, de ? p + "tür" : base + " Door");
		t.add(w.trapdoor, de ? p + "falltür" : base + " Trapdoor");
		t.add(w.pressurePlate, de ? p + "druckplatte" : base + " Pressure Plate");
		t.add(w.button, de ? p + "knopf" : base + " Button");
		t.add(w.sign, de ? p + "schild" : base + " Sign");
		t.add(w.hangingSign, de ? p + "hängeschild" : base + " Hanging Sign");
	}

}
