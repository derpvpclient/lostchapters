package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.entity.Dragonfly;
import de.derpvpclient.lostchapters.prehistoric.PrehistoricAnimal;
import de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootTable;

/** Urzeittal: Tiere, Verhalten und Biom. ./gradlew runClientGameTest -Ptest=prehistoric (oder prehistoric-look, -behaviour, -dragonflies, -biome), Ergebnis in prehistoric-result.txt. */
final class PrehistoricShowcase {
	private PrehistoricShowcase() {}

	private static final int Y = 100;
	private static final String[] ANIMALS = {"brachiosaurus", "triceratops", "raptor", "giant_millipede"};

	/** part: "", "look", "behaviour", "dragonflies" oder "biome". Leer heißt alles. */
	static void run(ClientGameTestContext context, String part) {
		StringBuilder out = new StringBuilder();
		if (!part.equals("biome")) try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"time set 6000", "weather clear", "difficulty normal", "gamerule spawn_mobs false", "gamerule advance_time false", "gamemode creative @a",
					"effect give @a invisibility infinite 0 true", "effect give @a resistance infinite 2 true", "forceload add -40 -40 70 70"}) run(server, c);
				platform(server);
				out.append(data(server));
			});
			if (part.isEmpty() || part.equals("look")) {
				animals(context, world);
				plants(context, world);
			}
			if (part.equals("dragonflies")) {
				out.append(dragonflies(context, world, "meganeura"));
				out.append(dragonflies(context, world, "dragonfly"));
			} else if (!part.equals("look")) {
				// Getrennt, weil die große die kleine frisst.
				out.append(dragonflies(context, world, "meganeura"));
				out.append(dragonflies(context, world, "dragonfly"));
				out.append(fights(context, world));
				out.append(eggs(world));
			}
		}
		if (part.isEmpty() || part.equals("biome")) try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			out.append(biome(context, world));
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("prehistoric-result.txt"), out);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
		if (out.toString().contains("FEHLT") || out.toString().contains("FALSCH")) throw new AssertionError(out);
	}

	private static void platform(MinecraftServer server) {
		run(server, "kill @e[type=!player]");
		for (int x = -30; x < 60; x += 30) {
			run(server, "fill " + x + " " + (Y - 3) + " -30 " + (x + 29) + " " + (Y - 1) + " 29 grass_block");
			for (int y = Y; y < Y + 24; y += 12) run(server, "fill " + x + " " + y + " -30 " + (x + 29) + " " + (y + 11) + " 29 air");
		}
	}

	private static String data(MinecraftServer server) {
		StringBuilder out = new StringBuilder();
		for (var type : PrehistoricSetup.ANIMALS) {
			boolean there = server.reloadableRegistries().getLootTable(type.getDefaultLootTable().orElseThrow()) != LootTable.EMPTY;
			out.append("Beute ").append(BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath()).append(there ? ": da\n" : ": FEHLT\n");
		}
		for (String a : new String[] {"egg_thief", "dont_turn_around", "taken_by_the_horns", "stone_age_barbecue"})
			out.append("Errungenschaft ").append(a).append(server.getAdvancements().get(Identifier.fromNamespaceAndPath("lostchapters", a)) != null ? ": da\n" : ": FEHLT\n");
		return out.toString();
	}

	private static void animals(ClientGameTestContext context, TestSingleplayerContext world) {
		world.getServer().runOnServer(server -> {
			double[] x = {0, 9, 14, 18};
			for (int i = 0; i < ANIMALS.length; i++) {
				run(server, "summon lostchapters:" + ANIMALS[i] + " " + x[i] + " " + Y + " 8 {NoAI:1b,PersistenceRequired:1b,Rotation:[140f,0f]}");
				run(server, "summon lostchapters:" + ANIMALS[i] + " " + (x[i] + 1) + " " + Y + " 3 {NoAI:1b,PersistenceRequired:1b,Age:-24000,Rotation:[140f,0f]}");
			}
			run(server, "summon lostchapters:meganeura 21 " + (Y + 1.5) + " 6 {NoAI:1b,Rotation:[140f,0f]}");
			run(server, "summon cow 23.5 " + Y + " 8 {NoAI:1b,Rotation:[140f,0f]}");
			run(server, "summon sniffer 27 " + Y + " 8 {NoAI:1b,Rotation:[140f,0f]}");
			run(server, "tp @a 9 " + (Y + 3) + " -9 0 5");
		});
		context.waitTicks(60);
		context.takeScreenshot("prehistoric-1-animals");
		double[][] cams = {{-6, 4, -3, -30, -5}, {9, 1.5, 1.5, 0, 12}, {14.5, 0.3, 4.5, 0, 12}, {18.5, 0.3, 4.5, 0, 20}, {21, 0.3, 3, 0, 5}};
		String[] names = {"brachiosaurus", "triceratops", "raptor", "millipede", "meganeura"};
		for (int i = 0; i < cams.length; i++) {
			double[] c = cams[i];
			world.getServer().runOnServer(server -> run(server, "tp @a " + c[0] + " " + (Y + c[1]) + " " + c[2] + " " + c[3] + " " + c[4]));
			context.waitTicks(15);
			context.takeScreenshot("prehistoric-2-" + names[i]);
		}
	}

	private static void plants(ClientGameTestContext context, TestSingleplayerContext world) {
		world.getServer().runOnServer(server -> {
			platform(server);
			String[] blocks = {"fern_trunk", "scale_log", "scale_leaves", "fern_frond", "brachiosaurus_egg", "triceratops_egg", "raptor_egg", "raptor_egg[hatch=2]", "fern_sprout", "scale_sapling", "horsetail"};
			for (int i = 0; i < blocks.length; i++) {
				run(server, "setblock " + i * 2 + " " + Y + " 4 lostchapters:" + blocks[i]);
				if (blocks[i].equals("horsetail")) run(server, "setblock " + i * 2 + " " + (Y + 1) + " 4 lostchapters:horsetail[half=upper]");
			}
			String[] vanilla = {"jungle_log", "spruce_log", "azalea_leaves[persistent=true]", "jungle_leaves[persistent=true]", "sniffer_egg", "turtle_egg", "dragon_egg", "fern", "oak_sapling", "spruce_sapling"};
			for (int i = 0; i < vanilla.length; i++) run(server, "setblock " + i * 2 + " " + Y + " 7 " + vanilla[i]);
			for (int i = 0; i < 4; i++) run(server, "fill " + i * 4 + " " + Y + " 10 " + (i * 4 + 2) + " " + (Y + 2) + " 10 lostchapters:" + blocks[i]);
			run(server, "tp @a 10 " + (Y + 2) + " -3 0 18");
		});
		context.waitTicks(110);
		context.takeScreenshot("prehistoric-3-blocks");
	}

	/** Eine Libellenart eine halbe Minute beobachten: fliegen sie, landen sie, stecken sie fest? */
	private static String dragonflies(ClientGameTestContext context, TestSingleplayerContext world, String kind) {
		StringBuilder out = new StringBuilder();
		world.getServer().runOnServer(server -> {
			platform(server);
			run(server, "fill -8 " + (Y - 1) + " -8 8 " + (Y - 1) + " 8 water");
			for (int[] p : new int[][] {{-12, -6}, {12, 5}, {4, 13}, {-9, 12}}) {
				run(server, "fill " + p[0] + " " + Y + " " + p[1] + " " + p[0] + " " + (Y + 4) + " " + p[1] + " oak_log");
				run(server, "fill " + (p[0] - 2) + " " + (Y + 4) + " " + (p[1] - 2) + " " + (p[0] + 2) + " " + (Y + 6) + " " + (p[1] + 2) + " oak_leaves[persistent=true]");
			}
			// Zwei über dem Teich, zwei darin: sie müssen wieder herauskommen.
			for (int i = 0; i < 4; i++) run(server, "summon lostchapters:" + kind + " " + (i * 4 - 6) + " " + (i < 2 ? Y + 2 : Y - 0.6) + " 0");
			run(server, "gamemode spectator @a");
			run(server, "tp @a 0 " + (Y + 6) + " -24 0 12");
		});
		Map<Integer, double[]> stats = new HashMap<>();
		Map<Integer, String> names = new TreeMap<>();
		for (int s = 0; s < 160; s++) {
			context.waitTicks(4);
			world.getServer().runOnServer(server -> {
				for (Entity e : server.overworld().getAllEntities()) {
					if (!(e instanceof Dragonfly d) || !d.isAlive()) continue;
					names.put(d.getId(), BuiltInRegistries.ENTITY_TYPE.getKey(d.getType()).getPath());
					// Weg, sitzend, längste Zeit reglos in der Luft, im Block, letzte Stelle.
					double[] v = stats.computeIfAbsent(d.getId(), k -> new double[] {0, 0, 0, 0, d.getX(), d.getY(), d.getZ(), 0});
					double moved = Math.sqrt(d.distanceToSqr(v[4], v[5], v[6]));
					v[0] += moved;
					if (d.isPerched()) v[1]++;
					v[7] = moved < 0.05 && !d.isPerched() ? v[7] + 1 : 0;
					v[2] = Math.max(v[2], v[7]);
					if (d.isInWall() || d.isInWater()) v[3]++;
					v[4] = d.getX(); v[5] = d.getY(); v[6] = d.getZ();
				}
			});
			if (s == 80) context.takeScreenshot("prehistoric-4-" + kind);
		}
		int perched = 0;
		for (var e : stats.entrySet()) {
			double[] v = e.getValue();
			perched += v[1];
			boolean bad = v[0] < 20 && v[1] < 48 || v[2] > 20 || v[3] > 10;
			out.append(String.format("%s: %.0f Blöcke in 32 s, sitzt %.0f%%, reglos in der Luft max %.1f s, im Block/Wasser %.1f s%s%n",
				names.get(e.getKey()), v[0], v[1] / 1.6, v[2] / 5, v[3] / 5, bad ? " FALSCH" : ""));
		}
		int alive = world.getServer().computeOnServer(server -> {
			int n = 0;
			for (Entity e : server.overworld().getAllEntities()) if (e instanceof Dragonfly d && d.isAlive()) n++;
			return n;
		});
		if (alive != 4) out.append("Libellen übrig: ").append(alive).append(" FALSCH\n");
		if (perched == 0) out.append("Keine Libelle ist gelandet FALSCH\n");
		return out.toString();
	}

	private static String fights(ClientGameTestContext context, TestSingleplayerContext world) {
		StringBuilder out = new StringBuilder();
		// Triceratops: Spieler schlägt ihn, er muss scharren, dann rennen.
		out.append("Triceratops geschlagen: ").append(watch(context, world, "triceratops", 0, 10, 180, true, 200, new int[] {1, 2}, null)).append('\n');
		// Raptor: Spieler schaut weg, dann muss er schleichen und springen.
		out.append("Raptor, Spieler schaut weg: ").append(watch(context, world, "raptor", 0, 12, 180, false, 400, new int[] {1, 3}, null)).append('\n');
		out.append("Raptor, Spieler schaut hin: ").append(watch(context, world, "raptor", 0, 12, 0, false, 160, new int[] {}, 3)).append('\n');
		out.append("Brachiosaurus geschlagen: ").append(watch(context, world, "brachiosaurus", 0, 4, 0, true, 100, new int[] {2}, null)).append('\n');
		// Tausendfüßer frisst sich durch Pflanzen.
		world.getServer().runOnServer(server -> {
			platform(server);
			run(server, "gamemode spectator @a");
			run(server, "tp @a 0 " + (Y + 4) + " -6 0 30");
			run(server, "fill -4 " + Y + " 0 4 " + Y + " 8 oak_sapling");
			for (int i = 0; i < 3; i++) run(server, "summon lostchapters:giant_millipede " + (i * 2 - 2) + " " + Y + " 4 {PersistenceRequired:1b}");
		});
		int munch = 0;
		for (int s = 0; s < 240; s++) {
			context.waitTicks(5);
			munch += world.getServer().computeOnServer(server -> count(server, 1));
		}
		context.takeScreenshot("prehistoric-5-millipede");
		int logs = world.getServer().computeOnServer(server -> {
			int n = 0;
			for (BlockPos p : BlockPos.betweenClosed(-6, Y, -2, 6, Y + 3, 10)) if (server.overworld().getBlockState(p).is(net.minecraft.tags.BlockTags.LOGS)) n++;
			return n;
		});
		out.append("Tausendfüßer: ").append(munch).append(" Messungen beim Fressen, ").append(logs).append(" Stämme gewachsen").append(munch == 0 ? " FALSCH\n" : "\n");
		return out.toString();
	}

	private static int count(MinecraftServer server, int action) {
		int n = 0;
		for (Entity e : server.overworld().getAllEntities()) if (e instanceof PrehistoricAnimal a && a.action() == action) n++;
		return n;
	}

	/** Stellt ein Tier vor den Spieler und schreibt mit, welche Aktionen es der Reihe nach macht. */
	private static String watch(ClientGameTestContext context, TestSingleplayerContext world, String animal, int x, int z, int yaw, boolean hit, int ticks, int[] expected, Integer forbidden) {
		world.getServer().runOnServer(server -> {
			platform(server);
			var player = server.getPlayerList().getPlayers().getFirst();
			run(server, "gamemode survival @a");
			run(server, "effect clear @a invisibility");
			run(server, "tp @a 0.5 " + Y + " 0.5 " + yaw + " 0");
			player.setHealth(20);
			run(server, "summon lostchapters:" + animal + " " + x + " " + Y + " " + z + " {PersistenceRequired:1b,Rotation:[180f,0f]}");
		});
		context.waitTicks(10);
		if (hit) world.getServer().runOnServer(server -> {
			var player = server.getPlayerList().getPlayers().getFirst();
			for (Entity e : server.overworld().getAllEntities()) if (e instanceof PrehistoricAnimal a) a.hurtServer(server.overworld(), server.overworld().damageSources().playerAttack(player), 1);
		});
		StringBuilder seen = new StringBuilder();
		int[] last = {0};
		float[] lowest = {20};
		boolean[] had = new boolean[8];
		for (int t = 0; t < ticks; t += 2) {
			context.waitTicks(2);
			world.getServer().runOnServer(server -> {
				lowest[0] = Math.min(lowest[0], server.getPlayerList().getPlayers().getFirst().getHealth());
				for (Entity e : server.overworld().getAllEntities()) if (e instanceof PrehistoricAnimal a) {
					had[a.action()] = true;
					if (a.action() != last[0]) seen.append(last[0] = a.action()).append(' ');
				}
			});
			if (t == 40) context.takeScreenshot("prehistoric-5-" + animal + "-" + yaw);
		}
		boolean ok = forbidden == null || !had[forbidden];
		for (int e : expected) ok &= had[e];
		return "Aktionen " + seen + "| Spielerleben mindestens " + lowest[0] + (ok ? "" : " FALSCH");
	}

	private static String eggs(TestSingleplayerContext world) {
		return world.getServer().computeOnServer(server -> {
			platform(server);
			var level = server.overworld();
			StringBuilder out = new StringBuilder();
			int i = 0;
			for (Block egg : new Block[] {PrehistoricSetup.BRACHIOSAURUS_EGG, PrehistoricSetup.TRICERATOPS_EGG, PrehistoricSetup.RAPTOR_EGG}) {
				BlockPos pos = new BlockPos(i++ * 6, Y, 5);
				level.setBlockAndUpdate(pos, egg.defaultBlockState());
				for (int t = 0; t < 3; t++) level.getBlockState(pos).tick(level, pos, level.getRandom());
				int babies = level.getEntitiesOfClass(PrehistoricAnimal.class, new net.minecraft.world.phys.AABB(pos).inflate(2), PrehistoricAnimal::isBaby).size();
				out.append(BuiltInRegistries.BLOCK.getKey(egg).getPath()).append(": ").append(babies).append(babies > 0 && level.getBlockState(pos).isAir() ? " Jungtier geschlüpft\n" : " FALSCH nicht geschlüpft\n");
			}
			return out.toString();
		});
	}

	private static String biome(ClientGameTestContext context, TestSingleplayerContext world) {
		StringBuilder out = new StringBuilder();
		world.getServer().runOnServer(server -> {
			for (String c : new String[] {"time set 6000", "gamerule advance_time false", "weather clear", "gamemode spectator @a"}) run(server, c);
		});
		var key = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("lostchapters", "prehistoric_valley"));
		BlockPos found = world.getServer().computeOnServer(server -> {
			var level = server.overworld();
			var resolver = level.getChunkSource().getGenerator().getBiomeSource().createCachingResolver(level.getChunkSource().randomState());
			for (int r = 0; r <= 8000; r += 64) for (int dx = -r; dx <= r; dx += 64) for (int dz = -r; dz <= r; dz += dx == -r || dx == r ? 64 : 2 * Math.max(r, 1)) {
				boolean inside = true;
				for (int[] o : new int[][] {{0, 0}, {64, 0}, {-64, 0}, {0, 64}, {0, -64}, {45, 45}, {-45, 45}, {45, -45}, {-45, -45}})
					inside &= resolver.getNoiseBiome((dx + o[0]) >> 2, 63 >> 2, (dz + o[1]) >> 2).is(key);
				if (inside) return new BlockPos(dx, 64, dz);
			}
			return null;
		});
		if (found == null) return "Urzeittal FEHLT\n";
		out.append("Urzeittal bei ").append(found.toShortString()).append('\n');
		world.getServer().runOnServer(server -> {
			run(server, "forceload add " + (found.getX() - 80) + " " + (found.getZ() - 80) + " " + (found.getX() + 79) + " " + (found.getZ() + 79));
			run(server, "tp @a " + found.getX() + " 130 " + found.getZ());
		});
		context.waitTicks(300);
		Map<String, BlockPos> spots = new HashMap<>();
		String counts = world.getServer().computeOnServer(server -> {
			var level = server.overworld();
			Map<String, Integer> n = new TreeMap<>();
			for (BlockPos p : BlockPos.betweenClosed(found.getX() - 80, 50, found.getZ() - 80, found.getX() + 79, 160, found.getZ() + 79)) {
				if (!level.getBiome(p).is(key)) continue;
				String id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).toString();
				if (!id.startsWith("lostchapters:") && !id.contains("bone_block") && !id.contains("suspicious") && !id.contains("terracotta") && !id.contains("podzol") && !id.contains("moss_block") && !id.contains("jungle")) continue;
				n.merge(id, 1, Integer::sum);
				spots.putIfAbsent(id, p.immutable());
			}
			Map<String, Integer> mobs = new TreeMap<>();
			for (Entity e : level.getAllEntities()) mobs.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString(), 1, Integer::sum);
			return "Blöcke auf 160x160: " + n + "\nTiere: " + mobs + "\n";
		});
		out.append(counts);
		shot(context, world, "prehistoric-6-biome", found.getX(), found.getZ() - 20, 6, 0, 10);
		shot(context, world, "prehistoric-6-biome-wide", found.getX() - 45, found.getZ() - 45, 28, -45, 28);
		// Frei lebende Tiere, so wie man sie im Tal antrifft.
		for (String animal : ANIMALS) {
			boolean there = world.getServer().computeOnServer(server -> {
				for (Entity e : server.overworld().getAllEntities()) {
					if (!BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(animal)) continue;
					double d = 3 + e.getBbWidth() * 2.5;
					run(server, "tp @a " + (e.getX() - d) + " " + (e.getY() + 1 + e.getBbHeight() * 0.6) + " " + (e.getZ() - d) + " -45 12");
					return true;
				}
				return false;
			});
			if (!there) continue;
			context.waitTicks(50);
			context.takeScreenshot("prehistoric-8-" + animal);
		}
		for (String id : new String[] {"lostchapters:tar", "minecraft:bone_block", "lostchapters:raptor_egg", "lostchapters:triceratops_egg", "lostchapters:brachiosaurus_egg", "lostchapters:scale_log", "lostchapters:horsetail", "minecraft:suspicious_gravel"}) {
			BlockPos p = spots.get(id);
			if (p == null) {
				out.append(id).append(": auf dieser Fläche keins\n");
				continue;
			}
			world.getServer().runOnServer(server -> run(server, "tp @a " + (p.getX() - 7) + " " + (p.getY() + 6) + " " + (p.getZ() - 7) + " -45 30"));
			context.waitTicks(60);
			context.takeScreenshot("prehistoric-7-" + id.substring(id.indexOf(':') + 1));
		}
		return out.toString();
	}

	private static void shot(ClientGameTestContext context, TestSingleplayerContext world, String name, int x, int z, int up, int yaw, int pitch) {
		world.getServer().runOnServer(server -> {
			int y = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			run(server, "tp @a " + x + " " + (y + up) + " " + z + " " + yaw + " " + pitch);
		});
		context.waitTicks(120);
		context.takeScreenshot(name);
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
