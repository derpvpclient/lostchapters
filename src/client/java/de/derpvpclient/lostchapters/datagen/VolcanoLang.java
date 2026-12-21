package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.volcano.VolcanoBlocks.*;

import de.derpvpclient.lostchapters.volcano.VolcanoItems;
import de.derpvpclient.lostchapters.volcano.VolcanoEntities;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Namen der Vulkaninseln. Wird aus LangGen (Deutsch und Englisch) mit je einer Zeile aufgerufen. */
public final class VolcanoLang {
	private VolcanoLang() {}

	public static void german(TranslationBuilder t) {
		t.add("itemGroup.lostchapters.volcano", "Lost Chapters: Die Vulkaninseln");
		wood(t, true, "Glutholz", "Glutbaumstamm", "Glutholz");
		t.add(EMBER_LEAVES, "Glutbaumlaub");
		t.add(EMBER_SAPLING, "Glutbaumsetzling");
		t.add(POTTED_EMBER_SAPLING, "Glutbaumsetzling im Topf");
		t.add(VOLCANIC_ASH, "Vulkanasche");
		t.add(BLACK_SAND, "Schwarzer Sand");
		t.add(PUMICE, "Bims");
		t.add(BASALT_BRICKS, "Basaltziegel");
		t.add(BASALT_BRICK_STAIRS, "Basaltziegeltreppe");
		t.add(BASALT_BRICK_SLAB, "Basaltziegelstufe");
		t.add(BASALT_BRICK_WALL, "Basaltziegelmauer");
		t.add(CHISELED_BASALT_BRICKS, "Gemeißelte Basaltziegel");
		t.add(SULFUR_ORE, "Schwefelerz");
		t.add(BASALT_SULFUR_ORE, "Basalt-Schwefelerz");
		t.add(SULFUR_BLOCK, "Schwefelblock");
		t.add(OBSIDIAN_GLASS, "Obsidianglas");
		t.add(FIRE_LILY, "Feuerlilie");
		t.add(POTTED_FIRE_LILY, "Feuerlilie im Topf");
		t.add(STEAM_FERN, "Dampffarn");
		t.add(EMBER_TORCH, "Glutfackel");
		t.add(VolcanoItems.SULFUR, "Schwefel");
		t.add(VolcanoItems.EMBER_RESIN, "Glutharz");
		t.add(VolcanoItems.RAW_FLAMINGO, "Rohes Flamingofleisch");
		t.add(VolcanoItems.COOKED_FLAMINGO, "Gebratener Flamingo");
		t.add(VolcanoItems.RAW_MONITOR, "Rohes Waranfleisch");
		t.add(VolcanoItems.MONITOR_STEAK, "Waransteak");
		t.add(VolcanoItems.LAVA_CRAB_CLAW, "Lavakrebsschere");
		t.add(VolcanoItems.FLAMINGO_SPAWN_EGG, "Flamingo-Spawn-Ei");
		t.add(VolcanoItems.LAVA_CRAB_SPAWN_EGG, "Lavakrebs-Spawn-Ei");
		t.add(VolcanoItems.MONITOR_SPAWN_EGG, "Vulkanwaran-Spawn-Ei");
		t.add(de.derpvpclient.lostchapters.volcano.VolcanoEntities.FLAMINGO, "Flamingo");
		t.add(de.derpvpclient.lostchapters.volcano.VolcanoEntities.LAVA_CRAB, "Lavakrebs");
		t.add(de.derpvpclient.lostchapters.volcano.VolcanoEntities.MONITOR, "Vulkanwaran");
		t.add(de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters.CHARRED_ZOMBIE, "Verkohlter Zombie");
		t.add("item.lostchapters.charred_zombie_spawn_egg", "Verkohlter Zombie-Spawn-Ei");
		t.add(de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters.EMBER_SKELETON, "Glutgerippe");
		t.add("item.lostchapters.ember_skeleton_spawn_egg", "Glutgerippe-Spawn-Ei");
		t.add(de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters.MAGMA_CREEPER, "Magmakriecher");
		t.add("item.lostchapters.magma_creeper_spawn_egg", "Magmakriecher-Spawn-Ei");
		t.add(de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters.LAVA_SPIDER, "Lavaspinne");
		t.add("item.lostchapters.lava_spider_spawn_egg", "Lavaspinne-Spawn-Ei");
		t.add("entity.lostchapters.charred_explorer", "Verkohlter Forscher");
		t.add(VolcanoEntities.CRATER_LORD, "Kraterfürst");
		t.add(VolcanoItems.CRATER_LORD_SPAWN_EGG, "Spawn-Ei: Kraterfürst");
		t.add(VolcanoItems.MAGMA_HAMMER, "Magmahammer");
		t.add("item.lostchapters.magma_hammer.desc", "Setzt Getroffene in Brand. Rechtsklick: Glut-Druckwelle.");
		t.add("lostchapters.crater_lord.rage", "Der Kraterfürst brodelt vor Wut!");
		t.add("biome.lostchapters.ash_fields", "Aschefelder");
		t.add("biome.lostchapters.basalt_coast", "Basaltküste");
		t.add("biome.lostchapters.steam_jungle", "Dampfdschungel");
	}

	public static void english(TranslationBuilder t) {
		t.add("itemGroup.lostchapters.volcano", "Lost Chapters: The Volcanic Islands");
		wood(t, false, "Ember", "Ember Log", "Ember Wood");
		t.add(EMBER_LEAVES, "Ember Leaves");
		t.add(EMBER_SAPLING, "Ember Sapling");
		t.add(POTTED_EMBER_SAPLING, "Potted Ember Sapling");
		t.add(VOLCANIC_ASH, "Volcanic Ash");
		t.add(BLACK_SAND, "Black Sand");
		t.add(PUMICE, "Pumice");
		t.add(BASALT_BRICKS, "Basalt Bricks");
		t.add(BASALT_BRICK_STAIRS, "Basalt Brick Stairs");
		t.add(BASALT_BRICK_SLAB, "Basalt Brick Slab");
		t.add(BASALT_BRICK_WALL, "Basalt Brick Wall");
		t.add(CHISELED_BASALT_BRICKS, "Chiseled Basalt Bricks");
		t.add(SULFUR_ORE, "Sulfur Ore");
		t.add(BASALT_SULFUR_ORE, "Basalt Sulfur Ore");
		t.add(SULFUR_BLOCK, "Block of Sulfur");
		t.add(OBSIDIAN_GLASS, "Obsidian Glass");
		t.add(FIRE_LILY, "Fire Lily");
		t.add(POTTED_FIRE_LILY, "Potted Fire Lily");
		t.add(STEAM_FERN, "Steam Fern");
		t.add(EMBER_TORCH, "Ember Torch");
		t.add(VolcanoItems.SULFUR, "Sulfur");
		t.add(VolcanoItems.EMBER_RESIN, "Ember Resin");
		t.add(VolcanoItems.RAW_FLAMINGO, "Raw Flamingo");
		t.add(VolcanoItems.COOKED_FLAMINGO, "Cooked Flamingo");
		t.add(VolcanoItems.RAW_MONITOR, "Raw Monitor Meat");
		t.add(VolcanoItems.MONITOR_STEAK, "Monitor Steak");
		t.add(VolcanoItems.LAVA_CRAB_CLAW, "Lava Crab Claw");
		t.add(VolcanoItems.FLAMINGO_SPAWN_EGG, "Flamingo Spawn Egg");
		t.add(VolcanoItems.LAVA_CRAB_SPAWN_EGG, "Lava Crab Spawn Egg");
		t.add(VolcanoItems.MONITOR_SPAWN_EGG, "Volcano Monitor Spawn Egg");
		t.add(de.derpvpclient.lostchapters.volcano.VolcanoEntities.FLAMINGO, "Flamingo");
		t.add(de.derpvpclient.lostchapters.volcano.VolcanoEntities.LAVA_CRAB, "Lava Crab");
		t.add(de.derpvpclient.lostchapters.volcano.VolcanoEntities.MONITOR, "Volcano Monitor");
		t.add(de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters.CHARRED_ZOMBIE, "Charred Zombie");
		t.add("item.lostchapters.charred_zombie_spawn_egg", "Charred Zombie Spawn Egg");
		t.add(de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters.EMBER_SKELETON, "Ember Skeleton");
		t.add("item.lostchapters.ember_skeleton_spawn_egg", "Ember Skeleton Spawn Egg");
		t.add(de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters.MAGMA_CREEPER, "Magma Creeper");
		t.add("item.lostchapters.magma_creeper_spawn_egg", "Magma Creeper Spawn Egg");
		t.add(de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters.LAVA_SPIDER, "Lava Spider");
		t.add("item.lostchapters.lava_spider_spawn_egg", "Lava Spider Spawn Egg");
		t.add("entity.lostchapters.charred_explorer", "Charred Explorer");
		t.add(VolcanoEntities.CRATER_LORD, "Crater Lord");
		t.add(VolcanoItems.CRATER_LORD_SPAWN_EGG, "Crater Lord Spawn Egg");
		t.add(VolcanoItems.MAGMA_HAMMER, "Magma Hammer");
		t.add("item.lostchapters.magma_hammer.desc", "Sets targets on fire. Right-click: ember shockwave.");
		t.add("lostchapters.crater_lord.rage", "The Crater Lord seethes with rage!");
		t.add("biome.lostchapters.ash_fields", "Ash Fields");
		t.add("biome.lostchapters.basalt_coast", "Basalt Coast");
		t.add("biome.lostchapters.steam_jungle", "Steam Jungle");
	}

	private static void wood(TranslationBuilder t, boolean de, String p, String log, String n) {
		t.add(EMBER.log, log);
		t.add(EMBER.wood, n);
		t.add(EMBER.strippedLog, de ? "Entrindeter " + log : "Stripped " + log);
		t.add(EMBER.strippedWood, de ? "Entrindetes " + n : "Stripped " + n);
		t.add(EMBER.planks, de ? p + "bretter" : p + " Planks");
		t.add(EMBER.stairs, de ? p + "treppe" : p + " Stairs");
		t.add(EMBER.slab, de ? p + "stufe" : p + " Slab");
		t.add(EMBER.fence, de ? p + "zaun" : p + " Fence");
		t.add(EMBER.fenceGate, de ? p + "zauntor" : p + " Fence Gate");
		t.add(EMBER.door, de ? p + "tür" : p + " Door");
		t.add(EMBER.trapdoor, de ? p + "falltür" : p + " Trapdoor");
		t.add(EMBER.pressurePlate, de ? p + "druckplatte" : p + " Pressure Plate");
		t.add(EMBER.button, de ? p + "knopf" : p + " Button");
		t.add(EMBER.sign, de ? p + "schild" : p + " Sign");
		t.add(EMBER.hangingSign, de ? p + "hängeschild" : p + " Hanging Sign");
	}
}
