package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks.*;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

/** Texte des Nether-Updates: je Zeile Schlüssel, Deutsch, Englisch. Wird aus LangGen aufgerufen. */
public final class DeadSeaLang {
	private DeadSeaLang() {}

	private static final String[][] TEXTS = {
		{"itemGroup.lostchapters.dead_sea", "Lost Chapters: Das tote Meer", "Lost Chapters: The Dead Sea"},
		{"biome.lostchapters.salt_sea", "Salzmeer", "Salt Sea"},
		{"biome.lostchapters.bone_reef", "Knochenriff", "Bone Reef"},
		// Blöcke
		{"block.lostchapters.salt_crust", "Salzkruste", "Salt Crust"},
		{"block.lostchapters.salt_block", "Salzblock", "Block of Salt"},
		{"block.lostchapters.salt_stairs", "Salztreppe", "Salt Stairs"},
		{"block.lostchapters.salt_slab", "Salzstufe", "Salt Slab"},
		{"block.lostchapters.salt_wall", "Salzmauer", "Salt Wall"},
		{"block.lostchapters.salt_bricks", "Salzziegel", "Salt Bricks"},
		{"block.lostchapters.salt_brick_stairs", "Salzziegeltreppe", "Salt Brick Stairs"},
		{"block.lostchapters.salt_brick_slab", "Salzziegelstufe", "Salt Brick Slab"},
		{"block.lostchapters.salt_brick_wall", "Salzziegelmauer", "Salt Brick Wall"},
		{"block.lostchapters.chiseled_salt_bricks", "Gemeißelte Salzziegel", "Chiseled Salt Bricks"},
		{"block.lostchapters.salt_crystal_block", "Salzkristallblock", "Block of Salt Crystal"},
		{"block.lostchapters.salt_crystal", "Salzkristall", "Salt Crystal"},
		{"block.lostchapters.salt_lamp", "Salzlampe", "Salt Lamp"},
		{"block.lostchapters.salt_trail", "Salzspur", "Salt Trail"},
		{"block.lostchapters.reef_rock", "Riffgestein", "Reef Rock"},
		{"block.lostchapters.reefwood_shelf", "Riffholzregal", "Reefwood Shelf"},
		{"block.lostchapters.reef_polyps", "Riffpolypen", "Reef Polyps"},
		{"block.lostchapters.reef_sprout", "Riffholztrieb", "Reefwood Sprout"},
		{"block.lostchapters.potted_reef_sprout", "Riffholztrieb im Topf", "Potted Reefwood Sprout"},
		{"block.lostchapters.ammonite_shell", "Ammonitenhaus", "Ammonite Shell"},
		{"block.lostchapters.petrified_heart", "Versteinertes Herz", "Petrified Heart"},
		{"block.lostchapters.petrified_heart.desc", "Ein Salzherz bringt es wieder zum Schlagen.", "A Salt Heart sets it beating again."},
		{"block.lostchapters.brine", "Lauge", "Brine"},
		// Items
		{"item.lostchapters.brine_bucket", "Laugeneimer", "Brine Bucket"},
		{"item.lostchapters.brine_bucket.desc", "Verdampft nicht im Nether.", "Does not evaporate in the Nether."},
		{"item.lostchapters.salt", "Salz", "Salt"},
		{"item.lostchapters.salt.desc", "Auf den Boden gestreut hält es Untote auf.", "Sprinkled on the ground, it keeps the undead away."},
		{"item.lostchapters.salt_heart", "Salzherz", "Salt Heart"},
		{"item.lostchapters.salt_heart.desc", "Gehört in das versteinerte Herz des großen Gerippes.", "Belongs in the petrified heart of the Great Carcass."},
		{"item.lostchapters.moray_tooth", "Muränenzahn", "Moray Tooth"},
		{"item.lostchapters.moray_tooth.desc", "Ergibt gute Pfeile und flickt die Knochenharpune.", "Makes fine arrows and mends the Bone Harpoon."},
		{"item.lostchapters.raw_ray", "Rohes Rochenfleisch", "Raw Ray"},
		{"item.lostchapters.cooked_ray", "Gebratenes Rochenfleisch", "Cooked Ray"},
		{"item.lostchapters.raw_ammonite", "Rohes Ammonitenfleisch", "Raw Ammonite"},
		{"item.lostchapters.cooked_ammonite", "Gebratenes Ammonitenfleisch", "Cooked Ammonite"},
		{"item.lostchapters.bone_harpoon", "Knochenharpune", "Bone Harpoon"},
		{"item.lostchapters.bone_harpoon.desc", "Zieht kleine Gegner zu dir und dich zu großen.", "Pulls small foes to you, and you to big ones."},
		{"item.lostchapters.brine_ring", "Laugenring", "Brine Ring"},
		{"item.lostchapters.brine_ring.desc", "Löscht dich, sobald du aus dem Feuer bist.", "Puts you out the moment you leave the fire."},
		// Wesen
		{"entity.lostchapters.salt_ray", "Salzrochen", "Salt Ray"},
		{"item.lostchapters.salt_ray_spawn_egg", "Salzrochen-Spawn-Ei", "Salt Ray Spawn Egg"},
		{"entity.lostchapters.ammonite", "Ammonit", "Ammonite"},
		{"item.lostchapters.ammonite_spawn_egg", "Ammonit-Spawn-Ei", "Ammonite Spawn Egg"},
		{"entity.lostchapters.saltling", "Salzling", "Saltling"},
		{"item.lostchapters.saltling_spawn_egg", "Salzling-Spawn-Ei", "Saltling Spawn Egg"},
		{"entity.lostchapters.pickled_piglin", "Gepökelter Piglin", "Pickled Piglin"},
		{"item.lostchapters.pickled_piglin_spawn_egg", "Gepökelter-Piglin-Spawn-Ei", "Pickled Piglin Spawn Egg"},
		{"entity.lostchapters.reef_moray", "Riffmuräne", "Reef Moray"},
		{"item.lostchapters.reef_moray_spawn_egg", "Riffmuränen-Spawn-Ei", "Reef Moray Spawn Egg"},
		{"entity.lostchapters.fishbone_skeleton", "Grätenskelett", "Fishbone Skeleton"},
		{"item.lostchapters.fishbone_skeleton_spawn_egg", "Grätenskelett-Spawn-Ei", "Fishbone Skeleton Spawn Egg"},
		{"entity.lostchapters.leviathan", "Leviathan", "Leviathan"},
		{"item.lostchapters.leviathan_spawn_egg", "Leviathan-Spawn-Ei", "Leviathan Spawn Egg"},
		{"entity.lostchapters.thrown_harpoon", "Knochenharpune", "Bone Harpoon"},
		{"entity.lostchapters.fishbone_arrow", "Grätenpfeil", "Fishbone Arrow"},
		{"entity.lostchapters.salt_hazard", "Salzkristall", "Salt Crystal"},
		// Errungenschaften
		{"advancements.lostchapters.dead_sea.root.title", "Ebbe", "Low Tide"},
		{"advancements.lostchapters.dead_sea.root.description", "Finde das Salzmeer oder das Knochenriff im Nether", "Find the Salt Sea or the Bone Reef in the Nether"},
		{"advancements.lostchapters.dead_sea.squeaky_clean.title", "Na sauber", "Squeaky Clean"},
		{"advancements.lostchapters.dead_sea.squeaky_clean.description", "Lösche dich im Nether mit Lauge", "Put yourself out with brine in the Nether"},
		{"advancements.lostchapters.dead_sea.well_cured.title", "Gut abgehangen", "Well Cured"},
		{"advancements.lostchapters.dead_sea.well_cured.description", "Wecke einen gepökelten Piglin", "Wake a pickled piglin"},
		{"advancements.lostchapters.dead_sea.ray_taxi.title", "Rochen-Taxi", "Ray Sharing"},
		{"advancements.lostchapters.dead_sea.ray_taxi.description", "Reite auf einem Salzrochen über Lava", "Ride a salt ray across lava"},
		{"advancements.lostchapters.dead_sea.pinch_of_salt.title", "Eine Prise zu viel", "A Pinch Too Much"},
		{"advancements.lostchapters.dead_sea.pinch_of_salt.description", "Halte zehn Untote mit Salzspuren auf", "Stop ten undead with salt trails"},
		{"advancements.lostchapters.dead_sea.big_catch.title", "Großer Fang", "The Big Catch"},
		{"advancements.lostchapters.dead_sea.big_catch.description", "Setze ein Salzherz in das große Gerippe und besiege den Leviathan", "Place a Salt Heart in the Great Carcass and defeat the Leviathan"},
	};

	public static void german(TranslationBuilder t) {
		VolcanoLang.wood(t, REEFWOOD, true, "Riffholz", "Riffholzstamm", "Riffholz");
		for (String[] s : TEXTS) t.add(s[0], s[1]);
	}

	public static void english(TranslationBuilder t) {
		VolcanoLang.wood(t, REEFWOOD, false, "Reefwood", "Reefwood Log", "Reefwood");
		for (String[] s : TEXTS) t.add(s[0], s[2]);
	}
}
