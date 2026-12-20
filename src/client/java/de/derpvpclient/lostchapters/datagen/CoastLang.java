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
		t.add("block.lostchapters.tidal_mud.desc", "Grauer Schlick aus dem Watt. Man läuft darauf etwas langsamer.");
		t.add("block.lostchapters.samphire.desc", "Salzige Küstenpflanze. Kann man roh essen.");
		t.add("block.lostchapters.flint_nodule.desc", "Steckt in der Kreide und gibt Feuerstein.");
		t.add("item.lostchapters.salt.desc", "Aus Salzerz. Bald zum Pökeln und Würzen.");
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
		t.add("block.lostchapters.tidal_mud.desc", "Grey mud from the tidal flats. Slows you down a little.");
		t.add("block.lostchapters.samphire.desc", "Salty coastal plant. Can be eaten raw.");
		t.add("block.lostchapters.flint_nodule.desc", "Hidden in chalk. Drops flint.");
		t.add("item.lostchapters.salt.desc", "From salt ore. Soon for curing and seasoning.");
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
