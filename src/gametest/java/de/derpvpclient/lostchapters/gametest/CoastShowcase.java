package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;

/** Kapitel 2: Ausstellung der Küsten-Blöcke und Bilder der drei Küsten-Biome. ./gradlew runClientGameTest -Ptest=coast */
final class CoastShowcase {
	private CoastShowcase() {}

	private static final String[] ROW = {"driftwood_log", "driftwood_wood", "stripped_driftwood_log", "driftwood_planks", "driftwood_stairs", "driftwood_slab",
		"driftwood_fence", "driftwood_trapdoor", "tamarisk_log", "tamarisk_wood", "stripped_tamarisk_log", "tamarisk_planks", "tamarisk_stairs", "tamarisk_fence",
		"tamarisk_trapdoor", "tamarisk_leaves", "chalk", "chalk_bricks", "chiseled_chalk_bricks", "chalk_brick_wall", "flint_nodule", "tidal_mud", "shell_grit",
		"reed_thatch", "reed_thatch_stairs"};
	private static final int BASE = 200;

	static void run(ClientGameTestContext context) {
		StringBuilder result = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				run(server, "time set 6000");
				run(server, "gamerule doDaylightCycle false");
				run(server, "weather clear");
				run(server, "gamerule doMobSpawning false");
				run(server, "gamemode spectator @a");
			});
			// Wie häufig sind die Küsten-Biome? Stichprobe alle 64 Blöcke in 8000 x 8000 auf Meereshöhe.
			String shares = world.getServer().computeOnServer(server -> {
				var level = server.overworld();
				var resolver = level.getChunkSource().getGenerator().getBiomeSource().createCachingResolver(level.getChunkSource().randomState());
				java.util.Map<String, Integer> counts = new java.util.TreeMap<>();
				for (int x = -4000; x < 4000; x += 64) for (int z = -4000; z < 4000; z += 64) {
					String b = resolver.getNoiseBiome(x >> 2, 63 >> 2, z >> 2).unwrapKey().orElseThrow().identifier().getPath();
					if (b.contains("beach") || b.contains("shore") || b.equals("tidal_flats") || b.equals("salt_marsh") || b.equals("chalk_cliffs")) counts.merge(b, 1, Integer::sum);
				}
				return "Anteile (Stichproben): " + counts + "\n";
			});
			result.append(shares);
			for (String name : new String[] {"tidal_flats", "salt_marsh", "chalk_cliffs"}) {
				var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME,
					net.minecraft.resources.Identifier.fromNamespaceAndPath("lostchapters", name));
				// Biom an der Oberfläche suchen und die Mitte der größten Fläche nehmen, nicht den nächsten Treffer in 3D.
				BlockPos found = world.getServer().computeOnServer(server -> {
					var level = server.overworld();
					var gen = level.getChunkSource().getGenerator();
					var rs = level.getChunkSource().randomState();
					var resolver = gen.getBiomeSource().createCachingResolver(rs);
					java.util.List<BlockPos> hits = new java.util.ArrayList<>();
					for (int x = -2048; x <= 2048; x += 32) for (int z = -2048; z <= 2048; z += 32) {
						int y = gen.getFirstFreeHeight(x, z, net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, level, rs);
						if (y >= 62 && resolver.getNoiseBiome(x >> 2, y >> 2, z >> 2).is(key)) hits.add(new BlockPos(x, y, z));
					}
					return hits.stream().max(java.util.Comparator.comparingLong(p -> hits.stream().filter(q -> q.distManhattan(p) <= 160).count())).orElse(null);
				});
				result.append(name).append(": ").append(found).append('\n');
				if (found == null) continue;
				world.getServer().runOnServer(server -> run(server, "tp @a " + found.getX() + " 120 " + found.getZ() + " 0 25"));
				context.waitTicks(260);
				// Kamera übers Wasser stellen und zur Küste schauen.
				world.getServer().runOnServer(server -> {
					var level = server.overworld();
					int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, found.getX(), found.getZ());
					double best = 0; int bx = 0, bz = -1;
					for (int i = 0; i < 16; i++) {
						double a = i * Math.PI / 8; int ox = (int) Math.round(Math.cos(a) * 40), oz = (int) Math.round(Math.sin(a) * 40);
						int h = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, found.getX() + ox, found.getZ() + oz);
						if (64 - h > best) { best = 64 - h; bx = ox; bz = oz; }
					}
					double len = Math.hypot(bx, bz); int cx = found.getX() + (int) (bx / len * 34), cz = found.getZ() + (int) (bz / len * 34);
					float yaw = (float) Math.toDegrees(Math.atan2(-(found.getX() - cx), found.getZ() - cz));
					run(server, "tp @a " + cx + " " + Math.max(y + 6, 72) + " " + cz + " " + yaw + " 15");
				});
				context.waitTicks(160);
				context.takeScreenshot("coast-biome-" + name);
				world.getServer().runOnServer(server -> {
					int y = server.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, found.getX(), found.getZ());
					run(server, "tp @a " + (found.getX() + 30) + " " + (y + 30) + " " + (found.getZ() + 30) + " 135 35");
				});
				context.waitTicks(120);
				context.takeScreenshot("coast-biome-" + name + "-2");
			}
			world.getServer().runOnServer(server -> {
				run(server, "forceload add -8 -8 40 40");
				run(server, "tp @a 10 " + (BASE + 5) + " 10");
				run(server, "fill -4 " + (BASE - 1) + " -4 36 " + (BASE - 1) + " 30 grass_block");
				run(server, "fill -4 " + BASE + " -4 36 " + (BASE + 20) + " 30 air");
				for (int i = 0; i < ROW.length; i++) run(server, "setblock " + i + " " + BASE + " 4 lostchapters:" + ROW[i]);
				String[] plants = {"samphire", "sea_lavender", "beach_grass", "tamarisk_sapling"};
				for (int i = 0; i < plants.length; i++) {
					run(server, "setblock " + (i * 2) + " " + (BASE - 1) + " 10 lostchapters:tidal_mud");
					run(server, "setblock " + (i * 2) + " " + BASE + " 10 lostchapters:" + plants[i]);
				}
				run(server, "setblock 10 " + BASE + " 10 lostchapters:driftwood_door");
				run(server, "setblock 12 " + BASE + " 10 lostchapters:tamarisk_door");
				run(server, "setblock 14 " + BASE + " 10 lostchapters:driftwood_sign[rotation=8]");
				run(server, "setblock 16 " + BASE + " 10 lostchapters:tamarisk_sign[rotation=8]");
				run(server, "setblock 18 " + BASE + " 10 lostchapters:potted_tamarisk_sapling");
				run(server, "place feature lostchapters:tamarisk 8 " + BASE + " 20");
				run(server, "place feature lostchapters:tamarisk 16 " + BASE + " 22");
				run(server, "place feature lostchapters:fallen_driftwood 24 " + BASE + " 20");
			});
			context.waitTicks(80);
			world.getServer().runOnServer(server -> run(server, "tp @a -2 " + (BASE + 2) + " -2 -30 20"));
			context.waitTicks(40);
			context.takeScreenshot("coast-1-row-left");
			world.getServer().runOnServer(server -> run(server, "tp @a 18 " + (BASE + 2) + " -2 20 20"));
			context.waitTicks(40);
			context.takeScreenshot("coast-2-row-right");
			world.getServer().runOnServer(server -> run(server, "tp @a 9 " + (BASE + 3) + " 4 0 25"));
			context.waitTicks(40);
			context.takeScreenshot("coast-3-plants-trees");
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("coast-result.txt"), result);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	/** Gezeiten: sucht ein großes Watt, zeigt es bei Flut und bei Ebbe. ./gradlew runClientGameTest -Ptest=tide */
	static void tide(ClientGameTestContext context) {
		StringBuilder result = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			BlockPos spot = world.getServer().computeOnServer(server -> {
				var level = server.overworld();
				var resolver = level.getChunkSource().getGenerator().getBiomeSource().createCachingResolver(level.getChunkSource().randomState());
				BlockPos best = null;
				int bestCount = 0;
				for (int x = -3000; x < 3000; x += 64) for (int z = -3000; z < 3000; z += 64) {
					int count = 0;
					for (int dx = -48; dx <= 48; dx += 16) for (int dz = -48; dz <= 48; dz += 16)
						if (resolver.getNoiseBiome((x + dx) >> 2, 15, (z + dz) >> 2).is(de.derpvpclient.lostchapters.coast.CoastBiomes.TIDAL_FLATS)) count++;
					if (count > bestCount) { bestCount = count; best = new BlockPos(x, 64, z); }
				}
				return best;
			});
			result.append("watt: ").append(spot).append('\n');
			if (spot != null) {
				world.getServer().runOnServer(server -> {
					run(server, "gamerule doDaylightCycle false");
					run(server, "weather clear");
					run(server, "gamemode spectator @a");
					run(server, "tag @a add lostchapters.tide_watcher");
					run(server, "time set 0");
					run(server, "tp @a " + spot.getX() + " 80 " + (spot.getZ() - 30) + " 0 35");
				});
				context.waitTicks(600);
				context.takeScreenshot("tide-1-flood");
				world.getServer().runOnServer(server -> run(server, "time set 6000"));
				context.waitTicks(300);
				context.takeScreenshot("tide-2-ebb");
				world.getServer().runOnServer(server -> run(server, "tp @a " + spot.getX() + " 66 " + (spot.getZ() - 10) + " 0 20"));
				context.waitTicks(200);
				context.takeScreenshot("tide-3-ebb-close");
				world.getServer().runOnServer(server -> run(server, "time set 12000"));
				context.waitTicks(300);
				context.takeScreenshot("tide-4-flood-again");
			}
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("tide-result.txt"), result);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	/** Küstentiere in einer Reihe (ohne KI), dazu Essen in Rahmen und ein Becken. ./gradlew runClientGameTest -Ptest=coastmobs */
	static void mobs(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				run(server, "time set 6000");
				run(server, "weather clear");
				run(server, "gamerule doMobSpawning false");
				run(server, "gamemode spectator @a");
				run(server, "forceload add -8 -8 40 40");
				run(server, "fill -4 " + (BASE - 1) + " -4 30 " + (BASE - 1) + " 20 lostchapters:tidal_mud");
				run(server, "fill -4 " + BASE + " -4 30 " + (BASE + 12) + " 20 air");
				run(server, "fill 14 " + (BASE - 2) + " 0 22 " + (BASE - 1) + " 6 water");
				String[][] mobs = {{"seal", "0"}, {"seal", "-24000"}, {"brent_goose", "0"}, {"brent_goose", "-24000"}, {"oystercatcher", "0"}, {"oystercatcher", "-24000"}};
				for (int i = 0; i < mobs.length; i++) {
					run(server, "summon lostchapters:" + mobs[i][0] + " " + (i * 2 + 0.5) + " " + BASE + " 6.5 {NoAI:1b,PersistenceRequired:1b,Age:" + mobs[i][1] + ",Rotation:[160f,0f]}");
				}
				run(server, "summon lostchapters:seal 16.5 " + (BASE - 1) + " 3.5 {PersistenceRequired:1b,Rotation:[120f,0f]}");
				run(server, "summon lostchapters:brent_goose 19.5 " + (BASE - 1) + " 4.5 {PersistenceRequired:1b,Rotation:[200f,0f]}");
				run(server, "fill -2 " + BASE + " 14 12 " + (BASE + 3) + " 14 lostchapters:chalk_bricks");
				String[] items = {"raw_herring", "cooked_herring", "raw_goose", "roast_goose", "raw_wader", "cooked_wader", "goose_down"};
				for (int i = 0; i < items.length; i++) {
					run(server, "summon item_frame " + i + " " + (BASE + 1) + " 13 {Facing:2b,Fixed:1b,Item:{id:\"lostchapters:" + items[i] + "\",count:1}}");
				}
			});
			context.waitTicks(80);
			world.getServer().runOnServer(server -> run(server, "tp @a 6 " + (BASE + 2) + " 0 0 15"));
			context.waitTicks(30);
			context.takeScreenshot("coastmobs-1-front");
			world.getServer().runOnServer(server -> run(server, "tp @a 4 " + (BASE + 1) + " 3 0 8"));
			context.waitTicks(30);
			context.takeScreenshot("coastmobs-2-close");
			world.getServer().runOnServer(server -> run(server, "tp @a -2 " + (BASE + 3) + " 10 -120 20"));
			context.waitTicks(30);
			context.takeScreenshot("coastmobs-3-side");
			world.getServer().runOnServer(server -> run(server, "tp @a 5 " + (BASE + 1) + " 9 180 5"));
			context.waitTicks(30);
			context.takeScreenshot("coastmobs-4-items");
			world.getServer().runOnServer(server -> run(server, "tp @a 18 " + (BASE + 3) + " -3 0 35"));
			context.waitTicks(60);
			context.takeScreenshot("coastmobs-5-water");
		}
	}

	/** Küche: prüft Rezepte, Hungerwerte und Hering beim Angeln an der Küste. Ergebnis in kitchen-result.txt. ./gradlew runClientGameTest -Ptest=kitchen */
	static void kitchen(ClientGameTestContext context) {
		String result, tabs;
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(60);
			world.getServer().runOnServer(server -> server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "gamemode creative @a"));
			context.waitTicks(5);
			// Kreativ-Inventar öffnen: lädt den Tooltip-Mixin und baut die Reiter auf.
			context.runOnClient(mc -> mc.gui.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player, mc.player.connection.enabledFeatures(), false)));
			context.waitTicks(10);
			tabs = context.computeOnClient(mc -> {
				StringBuilder sb = new StringBuilder();
				for (var tab : net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB) {
					var id = net.minecraft.core.registries.BuiltInRegistries.CREATIVE_MODE_TAB.getKey(tab);
					if (!id.getNamespace().equals("lostchapters")) continue;
					long food = tab.getDisplayItems().stream().filter(st -> st.has(net.minecraft.core.component.DataComponents.FOOD)).count();
					sb.append(id.getPath()).append(": ").append(tab.getDisplayItems().size()).append(" Items, davon Essen ").append(food).append("\n");
				}
				return sb.toString();
			});
			context.takeScreenshot("kitchen-creative");
			context.runOnClient(mc -> mc.gui.setScreen(null));
			result = world.getServer().computeOnServer(server -> {
				StringBuilder out = new StringBuilder();
				var level = server.overworld();
				for (String r : new String[] {"cooked_herring_from_smelting", "roast_goose_from_campfire_cooking", "cooked_wader_from_smoking"}) {
					var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.RECIPE, net.minecraft.resources.Identifier.fromNamespaceAndPath("lostchapters", r));
					out.append("Rezept ").append(r).append(": ").append(level.recipeAccess().byKey(key).isPresent() ? "da" : "FEHLT").append('\n');
				}
				for (var item : new net.minecraft.world.item.Item[] {de.derpvpclient.lostchapters.coast.CoastItems.ROAST_GOOSE, de.derpvpclient.lostchapters.coast.CoastItems.SMOKED_EEL,
					net.minecraft.world.item.Items.GOLDEN_CARROT, net.minecraft.world.item.Items.RABBIT_STEW}) {
					var food = new net.minecraft.world.item.ItemStack(item).get(net.minecraft.core.component.DataComponents.FOOD);
					out.append("Essen ").append(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item)).append(": ").append(food.nutrition()).append(" / ").append(food.saturation()).append('\n');
				}
				var spot = level.findClosestBiome3d(h -> h.is(de.derpvpclient.lostchapters.coast.CoastBiomes.TIDAL_FLATS), BlockPos.containing(0, 64, 0), 6400, 32, 64).getFirst();
				var table = server.reloadableRegistries().getLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.FISHING_FISH);
				for (BlockPos at : new BlockPos[] {spot, BlockPos.ZERO.offset(4000, 64, 4000)}) {
					java.util.Map<String, Integer> counts = new java.util.TreeMap<>();
					var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
						.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(at))
						.withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.TOOL, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.FISHING_ROD))
						.create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.FISHING);
					for (int i = 0; i < 400; i++) for (var stack : table.getRandomItems(params)) counts.merge(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath(), 1, Integer::sum);
					out.append("Angeln bei ").append(at.toShortString()).append(" (").append(level.getBiome(at).unwrapKey().orElseThrow().identifier().getPath()).append("): ").append(counts).append('\n');
				}
				return out.toString();
			});
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("kitchen-result.txt"), tabs + result);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	/** Möwe, Einsiedlerkrebs und Laternenmann, bei Tag und bei Nacht. ./gradlew runClientGameTest -Ptest=coastmobs2 */
	static void mobs2(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"time set 6000", "weather clear", "gamerule doMobSpawning false", "gamerule doDaylightCycle false", "gamemode spectator @a",
					"forceload add -8 -8 40 40"}) run(server, c);
				run(server, "fill -4 " + (BASE - 1) + " -4 30 " + (BASE - 1) + " 20 lostchapters:tidal_mud");
				run(server, "fill -4 " + BASE + " -4 30 " + (BASE + 12) + " 20 air");
				String[][] mobs = {{"gull", "0"}, {"gull", "-24000"}, {"hermit_crab", "0"}, {"hermit_crab", "-24000"}};
				for (int i = 0; i < mobs.length; i++) {
					run(server, "summon lostchapters:" + mobs[i][0] + " " + (i * 1.5 + 0.5) + " " + BASE + " 6.5 {NoAI:1b,PersistenceRequired:1b,Age:" + mobs[i][1] + ",Rotation:[160f,0f]}");
				}
				run(server, "summon lostchapters:lantern_man 8.5 " + BASE + " 7.5 {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}");
				run(server, "summon lostchapters:lantern_man 11.5 " + BASE + " 7.5 {NoAI:1b,PersistenceRequired:1b,Lit:0b,Rotation:[160f,0f]}");
				run(server, "setblock 14 " + BASE + " 7 lostchapters:ghost_lantern");
				run(server, "fill -2 " + BASE + " 14 12 " + (BASE + 3) + " 14 lostchapters:chalk_bricks");
				String[] items = {"raw_crab", "cooked_crab", "seashell", "gull_feather", "ghost_lantern",
					"gull_spawn_egg", "hermit_crab_spawn_egg", "lantern_man_spawn_egg"};
				for (int i = 0; i < items.length; i++) {
					run(server, "summon item_frame " + i + " " + (BASE + 1) + " 13 {Facing:2b,Fixed:1b,Item:{id:\"lostchapters:" + items[i] + "\",count:1}}");
				}
			});
			context.waitTicks(80);
			world.getServer().runOnServer(server -> run(server, "tp @a 3 " + (BASE + 1.5) + " 2 -10 25"));
			context.waitTicks(30);
			context.takeScreenshot("coastmobs2-1-small");
			world.getServer().runOnServer(server -> run(server, "tp @a 10 " + (BASE + 2) + " 1 0 10"));
			context.waitTicks(30);
			context.takeScreenshot("coastmobs2-2-lanternman");
			world.getServer().runOnServer(server -> run(server, "tp @a 5 " + (BASE + 1) + " 9 180 5"));
			context.waitTicks(30);
			context.takeScreenshot("coastmobs2-3-items");
			world.getServer().runOnServer(server -> {
				run(server, "time set 18000");
				run(server, "tp @a 10 " + (BASE + 2) + " -1 0 8");
			});
			context.waitTicks(60);
			context.takeScreenshot("coastmobs2-4-night");
		}
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
