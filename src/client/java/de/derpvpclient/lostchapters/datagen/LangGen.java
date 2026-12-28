package de.derpvpclient.lostchapters.datagen;

import static de.derpvpclient.lostchapters.ModBlocks.*;

import de.derpvpclient.lostchapters.ModItems;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

/** Alle Namen auf Deutsch und Englisch. Ein neuer Block oder ein neues Item braucht hier je eine Zeile. */
public final class LangGen {
	private LangGen() {}

	public static class German extends FabricLanguageProvider {
		public German(FabricPackOutput out, CompletableFuture<HolderLookup.Provider> reg) {
			this(out, "de_de", reg);
		}

		protected German(FabricPackOutput out, String code, CompletableFuture<HolderLookup.Provider> reg) {
			super(out, code, reg);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider reg, TranslationBuilder t) {
			t.add("itemGroup.lostchapters.moor", "Lost Chapters: Das Moor");
			CoastLang.german(t);
			VolcanoLang.german(t);
			BetaLang.german(t);
			PrehistoricLang.german(t);
			DungeonLang.german(t);
			MeteorLang.german(t);
			MonsterLang.german(t);
			ShroomLang.german(t);
			StormLang.german(t);
			WeatherLang.german(t);
			DeadSeaLang.german(t);
			SilkWorldLang.german(t);
			SilkMobLang.german(t);
			CaravanLang.german(t);
			BeaverLang.german(t);
			CrowLang.german(t);
			RootLang.german(t);
			SpringLang.german(t);
			FjordLang.german(t);
			QueenLang.german(t);
			MarbleGen.german(t);
			t.add("modmenu.summaryTranslation.lostchapters", "Neue Gegenden für Minecraft, gebaut wie echte Updates.");
			t.add("modmenu.descriptionTranslation.lostchapters", "Neue Gegenden für Minecraft, gebaut wie echte Updates. Jedes Update bringt eine eigene Gegend mit Blöcken, Tieren, Essen und Geheimnissen.\n\n\u00a72\u2766 \u00a7fDas Moor\n\u00a7a\u2714 \u00a7fIrrlichtmoor mit Bernsteintümpeln und Wurzelwald\u00a77, zwei neue Biome\n\u00a76\u2726 \u00a7fIrrlichter, Kraniche und Biber\u00a77, dazu der Moorwächter\n\u00a7e\u2668 \u00a7fErlenholz, Torf und Bernstein\u00a77, Moosbeeren und Moorgerichte\n\u00a7b\u2604 \u00a7fHünengräber und ein vergessenes Moorkloster\n\n\u00a73\u2693 \u00a7fDie Küste\n\u00a7a\u2714 \u00a7fSalzwiese, Watt und Kreideklippen\u00a77, mit echten Gezeiten\n\u00a76\u2726 \u00a7fSeehunde, Möwen und Krebse\u00a77, dazu der Wrackkrebs\n\n\u00a78Weitere Updates folgen.");
			t.add("lostchapters.update.message", "v%s auf Modrinth und CurseForge");
			t.add("lostchapters.update.message.curseforge", "v%s auf CurseForge und Modrinth");
			t.add(ALDER_LOG, "Erlenstamm");
			t.add(ALDER_WOOD, "Erlenholz");
			t.add(STRIPPED_ALDER_LOG, "Entrindeter Erlenstamm");
			t.add(STRIPPED_ALDER_WOOD, "Entrindetes Erlenholz");
			t.add(ALDER_PLANKS, "Erlenholzbretter");
			t.add(ALDER_STAIRS, "Erlenholztreppe");
			t.add(ALDER_SLAB, "Erlenholzstufe");
			t.add(ALDER_FENCE, "Erlenholzzaun");
			t.add(ALDER_FENCE_GATE, "Erlenholzzauntor");
			t.add(ALDER_DOOR, "Erlenholztür");
			t.add(ALDER_TRAPDOOR, "Erlenholzfalltür");
			t.add(ALDER_PRESSURE_PLATE, "Erlenholzdruckplatte");
			t.add(ALDER_BUTTON, "Erlenholzknopf");
			t.add(ALDER_SIGN, "Erlenholzschild");
			t.add(ALDER_HANGING_SIGN, "Erlenholzhängeschild");
			t.add(ALDER_LEAVES, "Erlenlaub");
			t.add(ALDER_SAPLING, "Erlensetzling");
			t.add(POTTED_ALDER_SAPLING, "Eingetopfter Erlensetzling");
			t.add(PEAT, "Torf");
			t.add(DRIED_PEAT, "Getrockneter Torf");
			t.add(PEAT_BRICKS, "Torfziegel");
			t.add(PEAT_BRICK_STAIRS, "Torfziegeltreppe");
			t.add(PEAT_BRICK_SLAB, "Torfziegelstufe");
			t.add(PEAT_BRICK_WALL, "Torfziegelmauer");
			t.add(CRACKED_PEAT_BRICKS, "Rissige Torfziegel");
			t.add(CHISELED_PEAT_BRICKS, "Gemeißelte Torfziegel");
			t.add(MOSSY_PEAT_BRICKS, "Bemooste Torfziegel");
			t.add(MOSSY_PEAT_BRICK_STAIRS, "Bemooste Torfziegeltreppe");
			t.add(MOSSY_PEAT_BRICK_SLAB, "Bemooste Torfziegelstufe");
			t.add(MOSSY_PEAT_BRICK_WALL, "Bemooste Torfziegelmauer");
			t.add(SUSPICIOUS_PEAT, "Seltsamer Torf");
			t.add(BOG_SOIL, "Moorboden");
			t.add(BOG_ALTAR, "Moor-Altar");
			t.add("item.lostchapters.wisp_in_a_bottle.desc", "Flackert schneller, je näher ein Schatz ist. Benutzen lässt das Irrlicht frei, es führt dich hin.");
			t.add("item.lostchapters.wisp_ember.desc", "Braut mit einem seltsamen Trank Nachtsicht.");
			t.add("item.lostchapters.schrat_root.desc", "Wie Knochenmehl, aber auf 5×5 Blöcken.");
			t.add("item.lostchapters.bog_boots.desc", "Du sinkst im Moorboden nicht ein.");
			t.add("item.lostchapters.bronze_fibula.desc", "Eine Grabbeigabe. Auf dem Moor-Altar weckt sie den Moorwächter.");
			t.add("item.lostchapters.heart_of_the_bog.desc", "In der Zweithand: Regeneration im Moor, und du sinkst nie ein.");
			t.add("item.lostchapters.alder_bark.desc", "Biber lieben sie. Damit zähmst du sie.");
			t.add("block.lostchapters.bog_altar.desc", "Lege eine Bronzefibel darauf, um den Moorwächter zu wecken.");
			t.add("block.lostchapters.bog_soil.desc", "Wer stehen bleibt, sinkt ein. In Bewegung bleiben!");
			t.add("advancements.lostchapters.root.title", "Ins Moor");
			t.add("advancements.lostchapters.root.description", "Betrete ein Moor");
			t.add("advancements.lostchapters.peat_cutter.title", "Torfstecher");
			t.add("advancements.lostchapters.peat_cutter.description", "Stich Torf");
			t.add("advancements.lostchapters.dry_feet.title", "Trockene Füße");
			t.add("advancements.lostchapters.dry_feet.description", "Stelle Moorstiefel aus Biberfell her");
			t.add("advancements.lostchapters.bog_stew.title", "Deftig wie im Moor");
			t.add("advancements.lostchapters.bog_stew.description", "Iss einen Moor-Eintopf");
			t.add("advancements.lostchapters.beaver_friend.title", "Nagefreund");
			t.add("advancements.lostchapters.beaver_friend.description", "Zähme einen Biber mit Erlenrinde");
			t.add("advancements.lostchapters.wisp_catcher.title", "Licht in der Flasche");
			t.add("advancements.lostchapters.wisp_catcher.description", "Fange ein Irrlicht mit einer leeren Flasche");
			t.add("advancements.lostchapters.all_moors.title", "Moorkenner");
			t.add("advancements.lostchapters.all_moors.description", "Besuche Irrlichtmoor und Wurzelwald");
			t.add("advancements.lostchapters.barrow.title", "Hier ruht …");
			t.add("advancements.lostchapters.barrow.description", "Betrete ein Hünengrab");
			t.add("advancements.lostchapters.grave_robber.title", "Grabräuber");
			t.add("advancements.lostchapters.grave_robber.description", "Finde eine Bronzefibel");
			t.add("advancements.lostchapters.monastery.title", "Stille Mauern");
			t.add("advancements.lostchapters.monastery.description", "Finde ein Moorkloster");
			t.add("advancements.lostchapters.heart_of_the_bog.title", "Herz des Moores");
			t.add("advancements.lostchapters.heart_of_the_bog.description", "Besiege den Moorwächter");
			t.add("block.lostchapters.bog_altar.awake", "Der Moorwächter erwacht!");
			t.add("block.lostchapters.bog_altar.busy", "Der Moorwächter ist schon wach.");
			t.add(ModItems.HEART_OF_THE_BOG, "Herz des Moores");
			t.add(ModItems.BOG_WARDEN_SPAWN_EGG, "Moorwächter-Spawn-Ei");
			t.add(de.derpvpclient.lostchapters.ModEntities.BOG_WARDEN, "Moorwächter");
			t.add(de.derpvpclient.lostchapters.ModEntities.MOSS_CLUMP, "Moosbrocken");
			t.add(de.derpvpclient.lostchapters.ModEntities.BOSS_HAZARD, "Bossangriff");
			t.add(SPHAGNUM_MOSS, "Torfmoos");
			t.add(WET_SPHAGNUM_MOSS, "Nasses Torfmoos");
			t.add(COTTON_GRASS, "Wollgras");
			t.add(SUNDEW, "Sonnentau");
			t.add(CRANBERRY_BUSH, "Moosbeerenstrauch");
			t.add(BOG_IRON_ORE, "Raseneisenerz");
			t.add(AMBER_BLOCK, "Bernsteinblock");
			t.add(AMBER_LANTERN, "Bernsteinlaterne");
			t.add(BEAVER_DAM, "Biberdamm");
			t.add("biome.lostchapters.raised_bog", "Irrlichtmoor");
			t.add("effect.lostchapters.sinking", "Einsinken");
			t.add("biome.lostchapters.alder_carr", "Wurzelwald");
			t.add("biome.lostchapters.bog_lake", "Bernsteinsee");
		t.add(ModItems.PEAT_BRICK, "Torfziegelstein");
			t.add(ModItems.BOG_AMBER, "Moorbernstein");
			t.add(ModItems.CRANBERRIES, "Moosbeeren");
			t.add(ModItems.CRANBERRY_PIE, "Moosbeerenkuchen");
			t.add(ModItems.ALDER_BARK, "Erlenrinde");
			t.add(ModItems.CRANE_FEATHER, "Kranichfeder");
			t.add(ModItems.BEAVER_PELT, "Biberfell");
			t.add(ModItems.RAW_CRANE, "Rohes Kranichfleisch");
			t.add(ModItems.COOKED_CRANE, "Gebratenes Kranichfleisch");
			t.add(ModItems.RAW_BEAVER, "Rohes Biberfleisch");
			t.add(ModItems.COOKED_BEAVER, "Gebratenes Biberfleisch");
			t.add(ModItems.CRANE_WITH_CRANBERRY_SAUCE, "Kranich mit Moosbeerensoße");
			t.add(ModItems.BOG_STEW, "Moor-Eintopf");
			t.add(ModItems.WISP_EMBER, "Irrlichtglut");
			t.add(ModItems.BRONZE_FIBULA, "Bronzefibel");
			t.add(ModItems.SCHRAT_ROOT, "Schratwurzel");
			t.add(ModItems.BOG_BOOTS, "Moorstiefel");
			t.add(ModItems.BOG_BODY_SPAWN_EGG, "Moorleichen-Spawn-Ei");
			t.add(ModItems.BOG_SCHRAT_SPAWN_EGG, "Moorschrat-Spawn-Ei");
			t.add(de.derpvpclient.lostchapters.ModEntities.BOG_BODY, "Moorleiche");
			t.add(de.derpvpclient.lostchapters.ModEntities.BOG_SCHRAT, "Moorschrat");
			t.add(ModItems.WISP_IN_A_BOTTLE, "Irrlicht in der Flasche");
			t.add(ModItems.WISP_SPAWN_EGG, "Irrlicht-Spawn-Ei");
			t.add(de.derpvpclient.lostchapters.ModEntities.WISP, "Irrlicht");
			t.add(ModItems.CRANE_SPAWN_EGG, "Kranich-Spawn-Ei");
			t.add(ModItems.BEAVER_SPAWN_EGG, "Biber-Spawn-Ei");
			t.add(de.derpvpclient.lostchapters.ModEntities.CRANE, "Kranich");
			t.add(ModItems.RAW_GROUSE, "Rohes Birkhuhn");
			t.add(ModItems.COOKED_GROUSE, "Gebratenes Birkhuhn");
			t.add(ModItems.GROUSE_WITH_MUSHROOMS, "Birkhuhn mit Pilzen");
			t.add(ModItems.OWL_SPAWN_EGG, "Sumpfohreulen-Spawn-Ei");
			t.add(ModItems.BLACK_GROUSE_SPAWN_EGG, "Birkhuhn-Spawn-Ei");
			t.add(ModItems.DRAGONFLY_SPAWN_EGG, "Libellen-Spawn-Ei");
			t.add(de.derpvpclient.lostchapters.ModEntities.OWL, "Sumpfohreule");
			t.add(de.derpvpclient.lostchapters.ModEntities.BLACK_GROUSE, "Birkhuhn");
			t.add(de.derpvpclient.lostchapters.ModEntities.DRAGONFLY, "Libelle");
			t.add("item.lostchapters.grouse_with_mushrooms.desc", "Sättigt fast wie ein Festmahl");
			t.add("subtitles.lostchapters.entity.owl.hoot", "Eule ruft");
			t.add("subtitles.lostchapters.entity.owl.hurt", "Eule wird verletzt");
			t.add("subtitles.lostchapters.entity.black_grouse.ambient", "Birkhuhn gluckst");
			t.add("subtitles.lostchapters.entity.black_grouse.lek", "Birkhahn balzt");
			t.add("subtitles.lostchapters.entity.black_grouse.hurt", "Birkhuhn wird verletzt");
			t.add("subtitles.lostchapters.entity.dragonfly.buzz", "Libelle surrt");
			t.add(de.derpvpclient.lostchapters.ModEntities.BEAVER, "Biber");
		}
	}

	public static class Austrian extends German {
		public Austrian(FabricPackOutput out, CompletableFuture<HolderLookup.Provider> reg) {
			super(out, "de_at", reg);
		}
	}

	/** Schweizer Schreibweise: ss statt ß. */
	public static class Swiss extends German {
		public Swiss(FabricPackOutput out, CompletableFuture<HolderLookup.Provider> reg) {
			super(out, "de_ch", reg);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider reg, TranslationBuilder t) {
			super.generateTranslations(reg, new TranslationBuilder() {
				@Override
				public boolean has(String key) {
					return t.has(key);
				}

				@Override
				public String overwrite(String key, String value) {
					return t.overwrite(key, value.replace("ß", "ss"));
				}
			});
		}
	}

	public static class English extends FabricLanguageProvider {
		public English(FabricPackOutput out, CompletableFuture<HolderLookup.Provider> reg) {
			super(out, "en_us", reg);
		}

		@Override
		public void generateTranslations(HolderLookup.Provider reg, TranslationBuilder t) {
			t.add("itemGroup.lostchapters.moor", "Lost Chapters: The Bog");
			CoastLang.english(t);
			VolcanoLang.english(t);
			BetaLang.english(t);
			PrehistoricLang.english(t);
			DungeonLang.english(t);
			MeteorLang.english(t);
			MonsterLang.english(t);
			ShroomLang.english(t);
			StormLang.english(t);
			WeatherLang.english(t);
			DeadSeaLang.english(t);
			SilkWorldLang.english(t);
			SilkMobLang.english(t);
			CaravanLang.english(t);
			BeaverLang.english(t);
			CrowLang.english(t);
			RootLang.english(t);
			SpringLang.english(t);
			FjordLang.english(t);
			QueenLang.english(t);
			MarbleGen.english(t);
			t.add("modmenu.summaryTranslation.lostchapters", "New places for Minecraft, built like real updates.");
			t.add("modmenu.descriptionTranslation.lostchapters", "New places for Minecraft, built like real updates. Every update brings its own place with blocks, animals, food and secrets.\n\n\u00a72\u2766 \u00a7fThe Bog\n\u00a7a\u2714 \u00a7fWisp Mire with amber pools and Rootwood\u00a77, two new biomes\n\u00a76\u2726 \u00a7fWisps, cranes and beavers\u00a77, and the Mire Colossus\n\u00a7e\u2668 \u00a7fAlder wood, peat and amber\u00a77, cranberries and bog dishes\n\u00a7b\u2604 \u00a7fBarrows and a forgotten bog monastery\n\n\u00a73\u2693 \u00a7fThe Coast\n\u00a7a\u2714 \u00a7fSalt marsh, tidal flats and chalk cliffs\u00a77, with real tides\n\u00a76\u2726 \u00a7fSeals, gulls and crabs\u00a77, and the Wreck Crab\n\n\u00a78More updates to come.");
			t.add("lostchapters.update.message", "v%s on Modrinth and CurseForge");
			t.add("lostchapters.update.message.curseforge", "v%s on CurseForge and Modrinth");
			t.add(ALDER_LOG, "Alder Log");
			t.add(ALDER_WOOD, "Alder Wood");
			t.add(STRIPPED_ALDER_LOG, "Stripped Alder Log");
			t.add(STRIPPED_ALDER_WOOD, "Stripped Alder Wood");
			t.add(ALDER_PLANKS, "Alder Planks");
			t.add(ALDER_STAIRS, "Alder Stairs");
			t.add(ALDER_SLAB, "Alder Slab");
			t.add(ALDER_FENCE, "Alder Fence");
			t.add(ALDER_FENCE_GATE, "Alder Fence Gate");
			t.add(ALDER_DOOR, "Alder Door");
			t.add(ALDER_TRAPDOOR, "Alder Trapdoor");
			t.add(ALDER_PRESSURE_PLATE, "Alder Pressure Plate");
			t.add(ALDER_BUTTON, "Alder Button");
			t.add(ALDER_SIGN, "Alder Sign");
			t.add(ALDER_HANGING_SIGN, "Alder Hanging Sign");
			t.add(ALDER_LEAVES, "Alder Leaves");
			t.add(ALDER_SAPLING, "Alder Sapling");
			t.add(POTTED_ALDER_SAPLING, "Potted Alder Sapling");
			t.add(PEAT, "Peat");
			t.add(DRIED_PEAT, "Dried Peat");
			t.add(PEAT_BRICKS, "Peat Bricks");
			t.add(PEAT_BRICK_STAIRS, "Peat Brick Stairs");
			t.add(PEAT_BRICK_SLAB, "Peat Brick Slab");
			t.add(PEAT_BRICK_WALL, "Peat Brick Wall");
			t.add(CRACKED_PEAT_BRICKS, "Cracked Peat Bricks");
			t.add(CHISELED_PEAT_BRICKS, "Chiseled Peat Bricks");
			t.add(MOSSY_PEAT_BRICKS, "Mossy Peat Bricks");
			t.add(MOSSY_PEAT_BRICK_STAIRS, "Mossy Peat Brick Stairs");
			t.add(MOSSY_PEAT_BRICK_SLAB, "Mossy Peat Brick Slab");
			t.add(MOSSY_PEAT_BRICK_WALL, "Mossy Peat Brick Wall");
			t.add(SUSPICIOUS_PEAT, "Suspicious Peat");
			t.add(BOG_SOIL, "Bog Soil");
			t.add(BOG_ALTAR, "Bog Altar");
			t.add("item.lostchapters.wisp_in_a_bottle.desc", "Flickers faster the closer a treasure is. Use it to release the wisp; it leads you there.");
			t.add("item.lostchapters.wisp_ember.desc", "Brews night vision from an awkward potion.");
			t.add("item.lostchapters.schrat_root.desc", "Like bone meal, but on 5×5 blocks.");
			t.add("item.lostchapters.bog_boots.desc", "You do not sink into bog soil.");
			t.add("item.lostchapters.bronze_fibula.desc", "A grave offering. On the Bog Altar it wakes the Mire Colossus.");
			t.add("item.lostchapters.heart_of_the_bog.desc", "In the off hand: regeneration in the bog, and you never sink.");
			t.add("item.lostchapters.alder_bark.desc", "Beavers love it. Use it to tame them.");
			t.add("block.lostchapters.bog_altar.desc", "Place a Bronze Fibula on it to wake the Mire Colossus.");
			t.add("block.lostchapters.bog_soil.desc", "Stand still and you sink. Keep moving!");
			t.add("advancements.lostchapters.root.title", "Into the Bog");
			t.add("advancements.lostchapters.root.description", "Enter a bog");
			t.add("advancements.lostchapters.peat_cutter.title", "Peat Cutter");
			t.add("advancements.lostchapters.peat_cutter.description", "Cut some peat");
			t.add("advancements.lostchapters.dry_feet.title", "Dry Feet");
			t.add("advancements.lostchapters.dry_feet.description", "Make Bog Boots from beaver pelt");
			t.add("advancements.lostchapters.bog_stew.title", "Hearty as the Bog");
			t.add("advancements.lostchapters.bog_stew.description", "Eat a Bog Stew");
			t.add("advancements.lostchapters.beaver_friend.title", "Gnawing Buddy");
			t.add("advancements.lostchapters.beaver_friend.description", "Tame a beaver with alder bark");
			t.add("advancements.lostchapters.wisp_catcher.title", "Light in a Bottle");
			t.add("advancements.lostchapters.wisp_catcher.description", "Catch a wisp with an empty bottle");
			t.add("advancements.lostchapters.all_moors.title", "Bog Expert");
			t.add("advancements.lostchapters.all_moors.description", "Visit the Wisp Mire and the Rootwood");
			t.add("advancements.lostchapters.barrow.title", "Here Lies …");
			t.add("advancements.lostchapters.barrow.description", "Enter a barrow");
			t.add("advancements.lostchapters.grave_robber.title", "Grave Robber");
			t.add("advancements.lostchapters.grave_robber.description", "Find a Bronze Fibula");
			t.add("advancements.lostchapters.monastery.title", "Silent Walls");
			t.add("advancements.lostchapters.monastery.description", "Find a bog monastery");
			t.add("advancements.lostchapters.heart_of_the_bog.title", "Heart of the Bog");
			t.add("advancements.lostchapters.heart_of_the_bog.description", "Defeat the Mire Colossus");
			t.add("block.lostchapters.bog_altar.awake", "The Mire Colossus awakens!");
			t.add("block.lostchapters.bog_altar.busy", "The Mire Colossus is already awake.");
			t.add(ModItems.HEART_OF_THE_BOG, "Heart of the Bog");
			t.add(ModItems.BOG_WARDEN_SPAWN_EGG, "Mire Colossus Spawn Egg");
			t.add(de.derpvpclient.lostchapters.ModEntities.BOG_WARDEN, "Mire Colossus");
			t.add(de.derpvpclient.lostchapters.ModEntities.MOSS_CLUMP, "Moss Clump");
			t.add(de.derpvpclient.lostchapters.ModEntities.BOSS_HAZARD, "Boss Attack");
			t.add(SPHAGNUM_MOSS, "Sphagnum Moss");
			t.add(WET_SPHAGNUM_MOSS, "Wet Sphagnum Moss");
			t.add(COTTON_GRASS, "Cotton Grass");
			t.add(SUNDEW, "Sundew");
			t.add(CRANBERRY_BUSH, "Cranberry Bush");
			t.add(BOG_IRON_ORE, "Bog Iron Ore");
			t.add(AMBER_BLOCK, "Block of Amber");
			t.add(AMBER_LANTERN, "Amber Lantern");
			t.add(BEAVER_DAM, "Beaver Dam");
			t.add("biome.lostchapters.raised_bog", "Wisp Mire");
			t.add("effect.lostchapters.sinking", "Sinking");
			t.add("biome.lostchapters.alder_carr", "Rootwood");
			t.add("biome.lostchapters.bog_lake", "Amber Lake");
		t.add(ModItems.PEAT_BRICK, "Peat Brick");
			t.add(ModItems.BOG_AMBER, "Bog Amber");
			t.add(ModItems.CRANBERRIES, "Cranberries");
			t.add(ModItems.CRANBERRY_PIE, "Cranberry Pie");
			t.add(ModItems.ALDER_BARK, "Alder Bark");
			t.add(ModItems.CRANE_FEATHER, "Crane Feather");
			t.add(ModItems.BEAVER_PELT, "Beaver Pelt");
			t.add(ModItems.RAW_CRANE, "Raw Crane");
			t.add(ModItems.COOKED_CRANE, "Cooked Crane");
			t.add(ModItems.RAW_BEAVER, "Raw Beaver");
			t.add(ModItems.COOKED_BEAVER, "Cooked Beaver");
			t.add(ModItems.CRANE_WITH_CRANBERRY_SAUCE, "Crane with Cranberry Sauce");
			t.add(ModItems.BOG_STEW, "Bog Stew");
			t.add(ModItems.WISP_EMBER, "Wisp Ember");
			t.add(ModItems.BRONZE_FIBULA, "Bronze Fibula");
			t.add(ModItems.SCHRAT_ROOT, "Schrat Root");
			t.add(ModItems.BOG_BOOTS, "Bog Boots");
			t.add(ModItems.BOG_BODY_SPAWN_EGG, "Bog Body Spawn Egg");
			t.add(ModItems.BOG_SCHRAT_SPAWN_EGG, "Bog Schrat Spawn Egg");
			t.add(de.derpvpclient.lostchapters.ModEntities.BOG_BODY, "Bog Body");
			t.add(de.derpvpclient.lostchapters.ModEntities.BOG_SCHRAT, "Bog Schrat");
			t.add(ModItems.WISP_IN_A_BOTTLE, "Wisp in a Bottle");
			t.add(ModItems.WISP_SPAWN_EGG, "Wisp Spawn Egg");
			t.add(de.derpvpclient.lostchapters.ModEntities.WISP, "Wisp");
			t.add(ModItems.CRANE_SPAWN_EGG, "Crane Spawn Egg");
			t.add(ModItems.BEAVER_SPAWN_EGG, "Beaver Spawn Egg");
			t.add(de.derpvpclient.lostchapters.ModEntities.CRANE, "Crane");
			t.add(ModItems.RAW_GROUSE, "Raw Grouse");
			t.add(ModItems.COOKED_GROUSE, "Cooked Grouse");
			t.add(ModItems.GROUSE_WITH_MUSHROOMS, "Grouse with Mushrooms");
			t.add(ModItems.OWL_SPAWN_EGG, "Short-eared Owl Spawn Egg");
			t.add(ModItems.BLACK_GROUSE_SPAWN_EGG, "Black Grouse Spawn Egg");
			t.add(ModItems.DRAGONFLY_SPAWN_EGG, "Dragonfly Spawn Egg");
			t.add(de.derpvpclient.lostchapters.ModEntities.OWL, "Short-eared Owl");
			t.add(de.derpvpclient.lostchapters.ModEntities.BLACK_GROUSE, "Black Grouse");
			t.add(de.derpvpclient.lostchapters.ModEntities.DRAGONFLY, "Dragonfly");
			t.add("item.lostchapters.grouse_with_mushrooms.desc", "Almost as filling as a feast");
			t.add("subtitles.lostchapters.entity.owl.hoot", "Owl hoots");
			t.add("subtitles.lostchapters.entity.owl.hurt", "Owl hurts");
			t.add("subtitles.lostchapters.entity.black_grouse.ambient", "Grouse clucks");
			t.add("subtitles.lostchapters.entity.black_grouse.lek", "Black grouse displays");
			t.add("subtitles.lostchapters.entity.black_grouse.hurt", "Grouse hurts");
			t.add("subtitles.lostchapters.entity.dragonfly.buzz", "Dragonfly buzzes");
			t.add(de.derpvpclient.lostchapters.ModEntities.BEAVER, "Beaver");
		}
	}
}
