package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;

/** Baut eine Ausstellung aller Blöcke, macht Bilder davon und vom Mod-Menü. Nur zum Testen, nicht im Jar. */
public class ShowcaseGameTest implements FabricClientGameTest {
	private static final String[] ROW = {
		"alder_log", "alder_wood", "stripped_alder_log", "stripped_alder_wood", "alder_planks", "alder_stairs", "alder_slab", "alder_fence",
		"alder_fence_gate", "alder_trapdoor", "alder_leaves", "peat", "dried_peat", "bog_soil", "suspicious_peat", "sphagnum_moss",
		"wet_sphagnum_moss", "bog_iron_ore", "amber_block", "beaver_dam", "peat_bricks", "peat_brick_stairs", "peat_brick_wall",
		"cracked_peat_bricks", "chiseled_peat_bricks", "mossy_peat_bricks", "mossy_peat_brick_slab", "mossy_peat_brick_wall"};
	private static final String[] PLANTS = {"cotton_grass", "sundew", "cranberry_bush[age=0]", "cranberry_bush[age=1]", "cranberry_bush[age=2]", "cranberry_bush[age=3]", "alder_sapling"};

	@Override
	public void runTest(ClientGameTestContext context) {
		context.runOnClient(client -> client.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(0.0));
		if ("resize".equals(System.getProperty("lostchapters.test"))) {
			WindowResizeCheck.run(context);
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("trees-")) {
			TreeCheck.run(context, System.getProperty("lostchapters.test").substring(6));
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("storm-")) {
			StormCheck.run(context, System.getProperty("lostchapters.test").substring(6));
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("nether-")) {
			DeadSeaCheck.run(context, System.getProperty("lostchapters.test").substring(7));
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("end-")) {
			SilkwoodCheck.run(context, System.getProperty("lostchapters.test").substring(4));
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("weather-")) {
			WeatherCheck.run(context, System.getProperty("lostchapters.test").substring(8));
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("beaver-")) {
			BeaverCheck.run(context, System.getProperty("lostchapters.test").substring(7));
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("crow-")) {
			CrowCheck.run(context, System.getProperty("lostchapters.test").substring(5));
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("roots-")) {
			RootCheck.run(context, System.getProperty("lostchapters.test").substring(6));
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("springs-")) {
			SpringCheck.run(context, System.getProperty("lostchapters.test").substring(8));
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("fjord-")) {
			FjordCheck.run(context, System.getProperty("lostchapters.test").substring(6));
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("caravan-")) {
			CaravanCheck.run(context, System.getProperty("lostchapters.test").substring(8));
			return;
		}
		if ("meteor".equals(System.getProperty("lostchapters.test"))) {
			MeteorCheck.run(context);
			return;
		}
		if ("bausteine".equals(System.getProperty("lostchapters.test"))) {
			StarBlocksCheck.run(context);
			return;
		}
		if ("marmor".equals(System.getProperty("lostchapters.test"))) {
			MarbleCheck.run(context);
			return;
		}
		if ("sterne".equals(System.getProperty("lostchapters.test"))) {
			StarItemsCheck.run(context);
			return;
		}
		if ("tooltip".equals(System.getProperty("lostchapters.test"))) {
			TooltipCheck.run(context);
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("shroom")) {
			ShroomCheck.run(context, System.getProperty("lostchapters.test"));
			return;
		}
		if ("monsters".equals(System.getProperty("lostchapters.test"))) {
			MonsterCheck.run(context);
			return;
		}
		if ("cryptbuild".equals(System.getProperty("lostchapters.test"))) {
			CryptCheck.build(context);
			return;
		}
		if ("knightposes".equals(System.getProperty("lostchapters.test"))) {
			KnightPoses.run(context);
			return;
		}
		if ("crypt".equals(System.getProperty("lostchapters.test"))) {
			CryptCheck.run(context);
			return;
		}
		if ("artifactlook".equals(System.getProperty("lostchapters.test"))) {
			ArtifactLook.run(context);
			return;
		}
		if ("deepbuild".equals(System.getProperty("lostchapters.test"))) {
			FloorDungeonCheck.buildDeep(context);
			return;
		}
		if ("deep".equals(System.getProperty("lostchapters.test"))) {
			FloorDungeonCheck.runDeep(context);
			return;
		}
		if ("floorsbuild".equals(System.getProperty("lostchapters.test"))) {
			FloorDungeonCheck.build(context);
			return;
		}
		if (java.util.List.of("floors", "floorsmobs", "floorsworld").contains(System.getProperty("lostchapters.test"))) {
			FloorDungeonCheck.run(context, System.getProperty("lostchapters.test").substring(6));
			return;
		}
		if ("dungeonbuild".equals(System.getProperty("lostchapters.test"))) {
			DungeonCheck.build(context);
			return;
		}
		if ("dungeon".equals(System.getProperty("lostchapters.test"))) {
			DungeonCheck.run(context);
			return;
		}
		if ("watermobs".equals(System.getProperty("lostchapters.test"))) {
			CoastStructures.waterMobs(context);
			return;
		}
		if ("coastbirds".equals(System.getProperty("lostchapters.test"))) {
			CoastStructures.birds(context);
			return;
		}
		if ("coastwood".equals(System.getProperty("lostchapters.test"))) {
			CoastStructures.wood(context);
			return;
		}
		if ("wreckcrab".equals(System.getProperty("lostchapters.test"))) {
			WeaponCheck.run(context);
			BossCheck.run(context, "storm_warden");
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("bosses")) {
			BossCheck.run(context, System.getProperty("lostchapters.test").replaceFirst("^bosses-?", ""));
			return;
		}
		if ("stormwarden".equals(System.getProperty("lostchapters.test"))) {
			CoastStructures.stormWarden(context);
			return;
		}
		if ("sea".equals(System.getProperty("lostchapters.test"))) {
			SeaShowcase.run(context);
			return;
		}
		if ("betalook".equals(System.getProperty("lostchapters.test"))) {
			BetaLookCheck.run(context);
			return;
		}
		if (System.getProperty("lostchapters.test", "").startsWith("prehistoric")) {
			PrehistoricShowcase.run(context, System.getProperty("lostchapters.test").replaceFirst("^prehistoric-?", ""));
			return;
		}
		if ("beta".equals(System.getProperty("lostchapters.test"))) {
			BetaShowcase.run(context);
			return;
		}
		if ("volcanostructures".equals(System.getProperty("lostchapters.test"))) {
			VolcanoStructures.build(context);
			return;
		}
		if ("coaststructures".equals(System.getProperty("lostchapters.test"))) {
			CoastStructures.build(context);
			return;
		}
		if ("coastplaces".equals(System.getProperty("lostchapters.test"))) {
			CoastStructures.places(context);
			return;
		}
		if ("coastmobs2".equals(System.getProperty("lostchapters.test"))) {
			CoastShowcase.mobs2(context);
			return;
		}
		if ("kitchen".equals(System.getProperty("lostchapters.test"))) {
			CoastShowcase.kitchen(context);
			return;
		}
		if ("coastmobs".equals(System.getProperty("lostchapters.test"))) {
			CoastShowcase.mobs(context);
			return;
		}
		if ("tide".equals(System.getProperty("lostchapters.test"))) {
			CoastShowcase.tide(context);
			return;
		}
		if ("volcano".equals(System.getProperty("lostchapters.test"))) {
			VolcanoShowcase.run(context);
			return;
		}
		if ("coast".equals(System.getProperty("lostchapters.test"))) {
			CoastShowcase.run(context);
			return;
		}
		if ("sink".equals(System.getProperty("lostchapters.test"))) {
			SinkCheck.run(context);
			return;
		}
		if ("fight".equals(System.getProperty("lostchapters.test"))) {
			FightCheck.run(context);
			return;
		}
		if ("places".equals(System.getProperty("lostchapters.test"))) {
			places(context);
			return;
		}
		if ("structures".equals(System.getProperty("lostchapters.test"))) {
			try (TestSingleplayerContext world = context.worldBuilder().create()) {
				context.waitTicks(40);
				world.getServer().runOnServer(server -> {
					run(server, "gamerule doMobSpawning false");
					run(server, "forceload add 0 0 120 40");
				});
				context.waitTicks(40);
				world.getServer().runOnServer(server -> {
					StructureBuilder.barrow(server, new BlockPos(0, -40, 0));
					StructureBuilder.boardwalk(server, new BlockPos(30, -40, 0));
					StructureBuilder.monastery(server, new BlockPos(50, -40, 0));
				});
				context.waitTicks(20);
			}
			return;
		}
		if ("mobs".equals(System.getProperty("lostchapters.test"))) {
			mobs(context);
			return;
		}
		if ("biomes".equals(System.getProperty("lostchapters.test"))) {
			biomes(context);
			return;
		}
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(ShowcaseGameTest::build);
			context.waitTicks(80);
			view(world, -2, 2, -2, -30, 20);
			context.takeScreenshot("showcase-1-row");
			view(world, 10, 4, -4, 20, 20);
			context.takeScreenshot("showcase-2-right");
			view(world, 18, 3, 14, 150, 15);
			context.takeScreenshot("showcase-3-trees");
			view(world, 4, 2, 9, 90, 35);
			context.takeScreenshot("showcase-4-plants");
			context.runOnClient(client -> {
				try {
					client.gui.setScreen((net.minecraft.client.gui.screens.Screen) Class.forName("com.terraformersmc.modmenu.api.ModMenuApi")
						.getMethod("createModsScreen", net.minecraft.client.gui.screens.Screen.class).invoke(null, (Object) null));
				} catch (ReflectiveOperationException e) {
					throw new IllegalStateException(e);
				}
			});
			context.waitTicks(40);
			context.getInput().typeChars("Lost");
			context.waitTicks(10);
			context.takeScreenshot("modmenu-1-list");
			context.getInput().setCursorPos(60, 80);
			context.getInput().pressMouse(0);
			context.waitTicks(10);
			context.takeScreenshot("modmenu-2-entry");
		}
	}

	/** Sucht in einer normalen Welt jedes neue Bauwerk, fliegt hin und macht Bilder von außen (und beim Grab von innen). */
	private static void places(ClientGameTestContext context) {
		StringBuilder result = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				run(server, "time set 6000");
				run(server, "gamerule doDaylightCycle false");
				run(server, "weather clear");
				run(server, "gamemode spectator @a");
			});
			for (String name : new String[] {"monastery", "barrow", "boardwalk"}) {
				var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE, net.minecraft.resources.Identifier.fromNamespaceAndPath("lostchapters", name));
				net.minecraft.world.level.levelgen.structure.BoundingBox box = world.getServer().computeOnServer(server -> {
					var level = server.overworld();
					var holder = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getOrThrow(key);
					BlockPos found = level.findNearestMapStructure(net.minecraft.core.HolderSet.direct(holder), BlockPos.ZERO, 200, false);
					if (found == null) return null;
					var start = level.structureManager().getStartForStructure(holder.value(), level.getChunk(found));
					return start == null || start.getPieces().isEmpty() ? null : start.getPieces().get(0).getBoundingBox();
				});
				result.append(name).append(": ").append(box).append('\n');
				if (box == null) continue;
				var c = box.getCenter();
				world.getServer().runOnServer(server -> run(server, "tp @a " + (c.getX() + 0.5) + " " + (box.maxY() + 4) + " " + (box.maxZ() + 10) + " 180 25"));
				context.waitTicks(200);
				context.takeScreenshot("place-" + name + "-1");
				world.getServer().runOnServer(server -> run(server, "tp @a " + (box.minX() - 8) + " " + (box.maxY() + 8) + " " + (box.minZ() - 8) + " -45 35"));
				context.waitTicks(60);
				context.takeScreenshot("place-" + name + "-2");
				if (name.equals("barrow")) {
					world.getServer().runOnServer(server -> {
						BlockPos skull = findBlock(server, box, "skeleton_skull");
						if (skull != null) run(server, "tp @a " + (skull.getX() + 0.5) + " " + (skull.getY() + 2.2) + " " + (skull.getZ() + 0.5) + " 0 75");
					});
					context.waitTicks(40);
					context.takeScreenshot("place-barrow-inside");
				}
				if (name.equals("monastery")) {
					world.getServer().runOnServer(server -> {
						run(server, "difficulty peaceful");
						run(server, "difficulty normal");
						BlockPos altar = findBlock(server, box, "bog_altar");
						if (altar != null) {
							run(server, "summon lostchapters:bog_warden " + (altar.getX() + 0.5) + " " + (altar.getY() + 1) + " " + (altar.getZ() + 0.5) + " {NoAI:1b,Rotation:[0f,0f]}");
							run(server, "tp @a " + (altar.getX() + 0.5) + " " + (altar.getY() + 4) + " " + (altar.getZ() + 9.5) + " 180 15");
						}
					});
					context.waitTicks(40);
					context.takeScreenshot("place-monastery-boss");
					world.getServer().runOnServer(server -> run(server, "kill @e[type=lostchapters:bog_warden]"));
				}
			}
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("places-result.txt"), result);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	/** Sucht in einer normalen Welt jedes Moor-Biom, fliegt hin und macht ein Bild. Ergebnis in biomes-result.txt. */
	private static void biomes(ClientGameTestContext context) {
		StringBuilder result = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			for (String name : new String[] {"raised_bog", "alder_carr"}) {
				var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, net.minecraft.resources.Identifier.fromNamespaceAndPath("lostchapters", name));
				BlockPos found = world.getServer().computeOnServer(server -> {
					var level = server.overworld();
					var hit = level.findClosestBiome3d(h -> h.is(key), BlockPos.containing(0, 64, 0), 6400, 32, 64);
					if (hit == null) return null;
					// Einen Punkt tief im Biom suchen, damit Himmel und Nebel ganz zum Biom gehören.
					BlockPos best = hit.getFirst();
					BlockPos chosen = best;
					int bestScore = -1;
					var source = level.getChunkSource().getGenerator().getBiomeSource();
					var resolver = source.createResolver(level.getChunkSource().randomState().createClimateSampler(net.minecraft.world.level.levelgen.densityfunction.SamplerContext.EMPTY_UNCACHED));
					for (int dx = -160; dx <= 160; dx += 16) for (int dz = -160; dz <= 160; dz += 16) {
						int score = 0;
						for (int ox = -40; ox <= 40; ox += 20) for (int oz = -40; oz <= 40; oz += 20) {
							int x = best.getX() + dx + ox, z = best.getZ() + dz + oz;
							if (resolver.getNoiseBiome(x >> 2, 16, z >> 2).is(key)) score++;
						}
						if (score > bestScore) { bestScore = score; chosen = best.offset(dx, 0, dz); }
					}
					return chosen;
				});
				result.append(name).append(": ").append(found).append('\n');
				if (found == null) continue;
				world.getServer().runOnServer(server -> {
					run(server, "time set 6000");
					run(server, "weather clear");
					run(server, "gamemode spectator @a");
					run(server, "tp @a " + found.getX() + " 110 " + found.getZ() + " 0 25");
				});
				context.waitTicks(260);
				world.getServer().runOnServer(server -> {
					int y = server.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, found.getX(), found.getZ());
					run(server, "tp @a " + found.getX() + " " + (y + 14) + " " + (found.getZ() - 20) + " 0 30");
				});
				context.waitTicks(160);
				context.takeScreenshot("biome-" + name);
				world.getServer().runOnServer(server -> run(server, "time set 12600"));
				context.waitTicks(60);
				context.takeScreenshot("biome-" + name + "-dusk");
			}
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("biomes-result.txt"), result);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static final String[] ITEMS = {"alder_bark", "crane_feather", "beaver_pelt", "raw_crane", "cooked_crane", "raw_beaver", "cooked_beaver",
		"crane_with_cranberry_sauce", "bog_stew", "wisp_ember", "wisp_in_a_bottle", "bronze_fibula", "schrat_root", "bog_boots",
		"crane_spawn_egg", "beaver_spawn_egg", "wisp_spawn_egg", "bog_body_spawn_egg", "bog_schrat_spawn_egg", "raw_grouse", "cooked_grouse", "grouse_with_mushrooms", "owl_spawn_egg", "black_grouse_spawn_egg", "dragonfly_spawn_egg"};

	/** Stellt alle Moor-Mobs (ohne KI) in eine Reihe, dazu die neuen Items in Rahmen an einer Wand. */
	private static void mobs(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				run(server, "time set 6000");
				run(server, "weather clear");
				run(server, "gamerule doMobSpawning false");
				run(server, "gamemode spectator @a");
				run(server, "fill -4 " + (BASE - 1) + " -4 30 " + (BASE - 1) + " 20 lostchapters:peat");
				run(server, "fill -4 " + BASE + " -4 30 " + (BASE + 12) + " 20 air");
				String[] mobs = {"crane", "beaver", "wisp", "bog_body", "bog_schrat", "owl", "black_grouse", "dragonfly"};
				for (int i = 0; i < mobs.length; i++) {
					int y = mobs[i].equals("wisp") || mobs[i].equals("dragonfly") ? BASE + 1 : BASE;
					run(server, "summon lostchapters:" + mobs[i] + " " + (i * 3 + 0.5) + " " + y + " 6.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}");
				}
				run(server, "summon lostchapters:crane 24.5 " + BASE + " 6.5 {NoAI:1b,PersistenceRequired:1b,Age:-24000,Rotation:[150f,0f]}");
				run(server, "summon lostchapters:beaver 26.5 " + BASE + " 6.5 {NoAI:1b,PersistenceRequired:1b,Age:-24000,Rotation:[210f,0f]}");
				run(server, "summon minecraft:frog 28.5 " + BASE + " 6.5 {NoAI:1b,PersistenceRequired:1b,variant:\"lostchapters:moor\",Rotation:[180f,0f]}");
				run(server, "summon lostchapters:black_grouse 21.5 " + BASE + " 4.5 {NoAI:1b,PersistenceRequired:1b,Age:-24000,Rotation:[180f,0f]}");
				run(server, "item replace entity @e[type=lostchapters:bog_body] armor.feet with lostchapters:bog_boots");
				run(server, "fill -2 " + BASE + " 16 22 " + (BASE + 3) + " 16 lostchapters:peat_bricks");
				for (int i = 0; i < ITEMS.length; i++) {
					int x = i % 13, y = BASE + (i < 13 ? 2 : 1);
					run(server, "summon item_frame " + x + " " + y + " 15 {Facing:2b,Fixed:1b,Item:{id:\"lostchapters:" + ITEMS[i] + "\",count:1}}");
				}
			});
			context.waitTicks(80);
			view(world, 7, 2, 0, 0, 12);
			context.waitTicks(30);
			context.takeScreenshot("mobs-1-front");
			view(world, 19, 1, 2, 0, 8);
			context.waitTicks(30);
			context.takeScreenshot("mobs-6-birds");
			view(world, -4, 3, 3, -60, 18);
			context.waitTicks(30);
			context.takeScreenshot("mobs-2-side");
			view(world, 10, 1, 2, 0, 5);
			context.waitTicks(30);
			context.takeScreenshot("mobs-3-close");
			view(world, 4, 1, 8, 0, 8);
			context.waitTicks(30);
			context.takeScreenshot("mobs-4-items");
			world.getServer().runOnServer(server -> run(server, "time set 18000"));
			view(world, 7, 2, 0, 0, 12);
			context.waitTicks(40);
			context.takeScreenshot("mobs-5-night");
		}
	}

	private static BlockPos findBlock(MinecraftServer server, net.minecraft.world.level.levelgen.structure.BoundingBox box, String path) {
		var level = server.overworld();
		for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			if (net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().equals(path)) return p.immutable();
		}
		return null;
	}

	private static void view(TestSingleplayerContext world, int x, int y, int z, float yaw, float pitch) {
		world.getServer().runOnServer(server -> run(server, "tp @a " + x + " " + (BASE + y) + " " + z + " " + yaw + " " + pitch));
	}

	private static final int BASE = -60;

	private static void build(MinecraftServer server) {
		run(server, "time set 6000");
		run(server, "weather clear");
		run(server, "gamemode creative @a");
		run(server, "fill -4 " + (BASE - 1) + " -4 36 " + (BASE - 1) + " 30 grass_block");
		run(server, "fill -4 " + BASE + " -4 36 " + (BASE + 20) + " 30 air");
		for (int i = 0; i < ROW.length; i++) {
			run(server, "setblock " + i + " " + BASE + " 4 lostchapters:" + ROW[i]);
		}
		for (int i = 0; i < PLANTS.length; i++) {
			run(server, "setblock " + (i * 2) + " " + (BASE - 1) + " 10 lostchapters:peat");
			run(server, "setblock " + (i * 2) + " " + BASE + " 10 lostchapters:" + PLANTS[i]);
		}
		run(server, "setblock 16 " + BASE + " 10 lostchapters:amber_lantern");
		run(server, "setblock 18 " + BASE + " 10 lostchapters:alder_door");
		run(server, "setblock 20 " + BASE + " 10 lostchapters:alder_sign[rotation=8]");
		run(server, "setblock 22 " + (BASE + 1) + " 10 lostchapters:alder_hanging_sign");
		run(server, "setblock 22 " + (BASE + 2) + " 10 lostchapters:peat_bricks");
		run(server, "place feature lostchapters:alder 8 " + BASE + " 20");
		run(server, "place feature lostchapters:alder_bog 14 " + BASE + " 22");
		run(server, "place feature lostchapters:alder 20 " + BASE + " 19");
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
