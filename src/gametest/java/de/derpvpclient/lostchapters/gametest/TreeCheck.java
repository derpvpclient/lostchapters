package de.derpvpclient.lostchapters.gametest;

import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.gametest.v1.screenshot.TestScreenshotOptions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;

/** Spieltests der Baumformen: "trees-row" stellt alle Formen nebeneinander, "trees-world" zeigt sie in ihren Biomen. */
final class TreeCheck {
	private TreeCheck() {}

	private static final int Y = 200, GAP = 14;
	private static final String[][] ROWS = {
		{"alder", "stilt_alder", "young_alder", "crooked_alder", "broad_alder", "fallen_alder", "dead_alder"},
		{"lightning_pine", "young_lightning_pine", "slender_lightning_pine", "wind_bent_lightning_pine", "giant_lightning_pine", "fallen_lightning_pine"},
		{"ember_tree", "ember_bush", "crooked_ember_tree", "broad_ember_tree", "tall_ember_tree", "dead_ember_tree", "fallen_ember_tree"},
		{"tamarisk", "crooked_tamarisk", "broad_tamarisk", "scale_tree", "scale_tree", "scale_tree", "scale_tree"}};
	private static final String[] BIOMES = {"alder_carr", "raised_bog", "bog_lake", "lightning_forest", "storm_highlands", "steam_jungle", "ash_fields", "prehistoric_valley"};

	static void run(ClientGameTestContext context, String part) {
		if (part.equals("row")) row(context);
		else if (part.equals("count")) count(context);
		else world(context, part.equals("world") ? BIOMES : part.split(","));
	}

	private static void row(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			context.getInput().pressKey(o -> o.keyToggleGui);
			for (int r = 0; r < ROWS.length; r++) {
				String[] row = ROWS[r];
				int z = r * 80;
				world.getServer().runOnServer(server -> {
					StormCheck.run(server, "time set 6000", "weather clear", "gamerule spawn_mobs false", "gamerule advance_time false", "gamemode spectator @a",
						"tp @a 42 212 " + (z - 26) + " 0 8", "forceload add -10 " + (z - 10) + " 100 " + (z + 40));
				});
				context.waitTicks(80);
				world.getServer().runOnServer(server -> {
					StormCheck.run(server, "fill -10 199 " + (z - 6) + " 100 199 " + (z + 30) + " grass_block");
					for (int i = 0; i < row.length; i++) {
						int placed = 0;
						for (int k = 0; k < 2; k++) if (place(server, row[i], new BlockPos(i * GAP, Y, z + k * 16))) placed++;
						out.append(row[i]).append(": ").append(placed).append(" von 2\n");
					}
				});
				context.waitTicks(80);
				shot(context, "trees-row-" + (r + 1));
			}
		}
		StormCheck.write("trees-row-result.txt", out);
	}

	/** Setzt jede Form zwölfmal und zählt die Blätter, gleich danach und nach einer Weile. So fallen kahle und zerfallende Kronen auf. */
	private static void count(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> StormCheck.run(server, "gamemode spectator @a", "tp @a 96 230 96", "gamerule random_tick_speed 0", "forceload add 0 0 220 220"));
			context.waitTicks(100);
			for (String[] row : ROWS) for (String name : new java.util.LinkedHashSet<>(java.util.List.of(row))) {
				world.getServer().runOnServer(server -> {
					StormCheck.run(server, "gamerule random_tick_speed 0");
					for (int y = 200; y < 240; y += 5) StormCheck.run(server, "fill 0 " + y + " 0 79 " + (y + 4) + " 59 air");
					StormCheck.run(server, "fill 0 199 0 79 199 59 " + (name.contains("ember") ? "lostchapters:volcanic_ash" : "grass_block"), "fill 0 198 0 79 198 59 stone");
					int placed = 0;
					for (int i = 0; i < 12; i++) if (place(server, name, new BlockPos(10 + i % 4 * 20, Y, 10 + i / 4 * 20))) placed++;
					out.append(name).append(": gesetzt ").append(placed).append(", Blätter ").append(leaves(server));
					StormCheck.run(server, "gamerule random_tick_speed 1000");
				});
				context.waitTicks(60);
				world.getServer().runOnServer(server -> out.append(", später ").append(leaves(server)).append('\n'));
			}
		}
		StormCheck.write("trees-count-result.txt", out);
	}

	private static java.util.List<Integer> leaves(MinecraftServer server) {
		java.util.List<Integer> counts = new java.util.ArrayList<>();
		for (int i = 0; i < 12; i++) {
			int n = 0;
			BlockPos at = new BlockPos(10 + i % 4 * 20, Y, 10 + i / 4 * 20);
			for (BlockPos p : BlockPos.betweenClosed(at.offset(-10, 0, -10), at.offset(9, 39, 9))) if (server.overworld().getBlockState(p).is(net.minecraft.tags.BlockTags.LEAVES)) n++;
			counts.add(n);
		}
		return counts;
	}

	private static void shot(ClientGameTestContext context, String name) {
		context.takeScreenshot(TestScreenshotOptions.of(name).withSize(1280, 720));
	}

	private static boolean place(MinecraftServer server, String name, BlockPos pos) {
		var level = server.overworld();
		var feature = level.registryAccess().lookupOrThrow(Registries.FEATURE).getValueOrThrow(ResourceKey.create(Registries.FEATURE, Identifier.fromNamespaceAndPath("lostchapters", name)));
		return feature.place(level, level.getChunkSource().getGenerator(), level.getRandom(), pos);
	}

	/** Die Stelle, um die herum am meisten von diesem Biom liegt, damit das Bild nicht nur den Rand zeigt. */
	private static BlockPos middle(MinecraftServer server, ResourceKey<Biome> key) {
		var level = server.overworld();
		var resolver = level.getChunkSource().getGenerator().getBiomeSource().createCachingResolver(level.getChunkSource().randomState());
		int step = 48, n = 125;
		boolean[][] hit = new boolean[2 * n + 1][2 * n + 1];
		for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) hit[x + n][z + n] = resolver.getNoiseBiome(x * step >> 2, 20, z * step >> 2).is(key);
		BlockPos best = null;
		int most = 0;
		for (int x = 2; x <= 2 * n - 2; x++) for (int z = 2; z <= 2 * n - 2; z++) {
			if (!hit[x][z]) continue;
			int count = 0;
			for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) if (hit[x + dx][z + dz]) count++;
			if (count > most) {
				most = count;
				best = new BlockPos((x - n) * step, 80, (z - n) * step);
			}
		}
		return best;
	}

	private static void world(ClientGameTestContext context, String[] biomes) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(60);
			world.getServer().runOnServer(server -> StormCheck.run(server, "time set 4000", "gamerule advance_time false", "gamerule advance_weather false", "weather clear", "gamemode spectator @a"));
			context.getInput().pressKey(o -> o.keyToggleGui);
			for (String name : biomes) {
				var key = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("lostchapters", name));
				BlockPos at = world.getServer().computeOnServer(server -> middle(server, key));
				out.append(name).append(": ").append(at).append('\n');
				if (at == null) continue;
				world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a " + at.getX() + " 200 " + at.getZ()));
				context.waitTicks(200);
				world.getServer().runOnServer(server -> {
					StormCheck.run(server, "tp @a " + at.getX() + " " + (StormCheck.top(server.overworld(), at) + 24) + " " + at.getZ() + " 45 25");
					Map<String, Integer> blocks = new TreeMap<>();
					for (BlockPos p : BlockPos.betweenClosed(at.offset(-40, -30, -40), at.offset(40, 80, 40))) {
						BlockState state = server.overworld().getBlockState(p);
						String block = state.typeHolder().unwrapKey().orElseThrow().identifier().getPath();
						if (block.endsWith("_log") || block.endsWith("_wood") || block.endsWith("_leaves")) blocks.merge(block, 1, Integer::sum);
					}
					out.append("  ").append(blocks).append('\n');
				});
				context.waitTicks(200);
				shot(context, "trees-world-" + name + "-1-above");
				world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a " + at.getX() + " " + (StormCheck.top(server.overworld(), at) + 3) + " " + at.getZ() + " 200 -5"));
				context.waitTicks(60);
				shot(context, "trees-world-" + name + "-2-ground");
			}
		}
		StormCheck.write("trees-world-result.txt", out);
	}
}
