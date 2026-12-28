package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.storm.StormWeather;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

/** Spieltests des Gewitter-Updates: "storm-blocks" zeigt alle Blöcke, "storm-world" sucht die Biome und prüft das örtliche Gewitter. */
final class StormCheck {
	private StormCheck() {}

	static final int Y = 200;
	private static final String[] ROW = {"lightning_pine_log", "split_lightning_pine_log", "stripped_lightning_pine_log", "lightning_pine_planks", "lightning_pine_stairs", "lightning_pine_fence",
		"lightning_pine_door", "lightning_pine_trapdoor", "lightning_pine_leaves", "schist", "schist_bricks", "schist_brick_stairs", "schist_brick_wall", "chiseled_schist_bricks",
		"lightning_glass", "storm_lamp", "spark_wool", "thunder_drum", "thunder_drum[charged=true]"};

	static void run(ClientGameTestContext context, String part) {
		switch (part) {
			case "blocks" -> blocks(context);
			case "items" -> items(context);
			case "world" -> world(context);
			case "god" -> StormGodCheck.run(context);
			case "wedge" -> StormWedgeCheck.run(context);
			case "hut" -> StormPlaces.buildHut(context);
			case "temple" -> StormPlaces.run(context, true);
			case "hutplace" -> StormPlaces.run(context, false);
			case "mobs" -> StormMobCheck.run(context);
			default -> throw new IllegalArgumentException(part);
		}
	}

	static void run(MinecraftServer server, String... commands) {
		for (String c : commands) server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), c);
	}

	static void write(String name, CharSequence text) {
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve(name), text);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static void blocks(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				run(server, "time set 6000", "weather clear", "gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false", "gamemode spectator @a", "forceload add -8 -8 40 40",
					"fill -4 199 -4 36 199 30 grass_block", "fill -4 199 12 36 199 20 lostchapters:schist");
				for (int i = 0; i < ROW.length; i++) run(server, "setblock " + i * 2 + " 200 6 " + "lostchapters:" + ROW[i]);
				run(server, "setblock 12 201 6 lostchapters:lightning_pine_door[half=upper]");
				for (int i = 0; i < 4; i++) run(server, "setblock " + i * 2 + " 200 2 lostchapters:shrine_drum_" + new String[] {"blue", "yellow", "red", "green"}[i],
					"setblock " + i * 2 + " 201 2 lostchapters:shrine_drum_" + new String[] {"blue", "yellow", "red", "green"}[i] + "[lit=true]", "setblock " + (10 + i * 2) + " 200 2 lostchapters:storm_lamp[storm=" + i + "]");
				run(server, "setblock 18 200 2 lostchapters:lightning_glass[storm=3]", "setblock 20 200 2 lostchapters:spark_wool[powered=true]", "setblock 22 200 2 lostchapters:lightning_pine_sapling", "setblock 24 200 2 lostchapters:lightning_pine_sign",
					"fill 0 200 9 5 204 9 lostchapters:lightning_pine_planks", "fill 6 200 9 11 204 9 lostchapters:schist_bricks", "fill 12 200 9 17 204 9 lostchapters:lightning_pine_log", "fill 18 200 9 23 204 9 lostchapters:lightning_glass",
					"fill 24 200 9 29 204 9 lostchapters:schist", "fill 30 200 9 35 204 9 lostchapters:lightning_pine_leaves[persistent=true]", "tp @a 6 202 -3 -12 14");
			});
			context.getInput().pressKey(o -> o.keyToggleGui);
			context.waitTicks(60);
			context.takeScreenshot("storm-blocks-1");
			world.getServer().runOnServer(server -> run(server, "tp @a 27 203 -1 0 18"));
			context.waitTicks(20);
			context.takeScreenshot("storm-blocks-2");
			world.getServer().runOnServer(server -> run(server, "time set 18000", "tp @a 10 203 -4 0 14"));
			context.waitTicks(40);
			context.takeScreenshot("storm-blocks-3-night");
		}
	}

	/** Alle Gegenstände des Reiters im Inventar und die Errungenschaften. */
	private static void items(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				run(server, "gamerule spawn_mobs false", "time set 6000", "gamemode survival @a", "advancement grant @a from lostchapters:storm/root");
				var inventory = server.getPlayerList().getPlayers().getFirst().getInventory();
				int slot = 0;
				for (int i = de.derpvpclient.lostchapters.storm.StormBlocks.CREATIVE.size() - 1; i >= 0 && slot < 36; i--) inventory.setItem(slot++, new net.minecraft.world.item.ItemStack(de.derpvpclient.lostchapters.storm.StormBlocks.CREATIVE.get(i)));
			});
			context.waitTicks(120);
			context.getInput().pressKey(o -> o.keyInventory);
			context.waitTicks(10);
			context.takeScreenshot("storm-items-1-inventory");
			context.setScreen(() -> null);
			context.waitTicks(5);
			context.getInput().pressKey(o -> o.keyAdvancements);
			context.waitTicks(10);
			context.takeScreenshot("storm-items-2-advancements");
			context.setScreen(() -> null);
		}
	}

	private static void world(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(60);
			world.getServer().runOnServer(server -> run(server, "time set 4000", "gamerule advance_time false", "gamerule advance_weather false", "weather clear", "gamemode spectator @a"));
			String shares = world.getServer().computeOnServer(server -> {
				var level = server.overworld();
				var resolver = level.getChunkSource().getGenerator().getBiomeSource().createCachingResolver(level.getChunkSource().randomState());
				Map<String, Integer> counts = new TreeMap<>();
				int total = 0;
				for (int x = -6000; x < 6000; x += 96) for (int z = -6000; z < 6000; z += 96) {
					total++;
					counts.merge(resolver.getNoiseBiome(x >> 2, 40, z >> 2).unwrapKey().orElseThrow().identifier().getPath(), 1, Integer::sum);
				}
				return "Stichproben " + total + ": " + counts + "\n";
			});
			out.append(shares);
			context.getInput().pressKey(o -> o.keyToggleGui);
			for (String name : new String[] {"storm_highlands", "lightning_forest"}) {
				var key = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("lostchapters", name));
				BlockPos at = world.getServer().computeOnServer(server -> {
					var hit = server.overworld().findClosestBiome3d(h -> h.is(key), BlockPos.containing(0, 120, 0), 8000, 48, 64);
					return hit == null ? null : hit.getFirst();
				});
				out.append(name).append(": ").append(at).append('\n');
				if (at == null) continue;
				world.getServer().runOnServer(server -> {
					StormWeather.force(server.overworld(), StormWeather.Phase.CALM, 100000);
					run(server, "tp @a " + at.getX() + " 200 " + at.getZ());
				});
				context.waitTicks(200);
				world.getServer().runOnServer(server -> run(server, "tp @a " + at.getX() + " " + (top(server.overworld(), at) + 22) + " " + at.getZ() + " 45 20"));
				context.waitTicks(100);
				context.takeScreenshot("storm-world-" + name + "-1-calm");
				world.getServer().runOnServer(server -> run(server, "tp @a " + at.getX() + " " + (top(server.overworld(), at) + 2) + " " + at.getZ() + " 200 5"));
				context.waitTicks(40);
				context.takeScreenshot("storm-world-" + name + "-2-ground");
				// Das Gewitter: Regen nur hier, Kessel füllt sich, Blitze schlagen angekündigt ein, die Welt bleibt trocken.
				world.getServer().runOnServer(server -> {
					ServerLevel level = server.overworld();
					StormWeather.force(level, StormWeather.Phase.STORM, 100000);
					BlockPos p = new BlockPos(at.getX() + 6, top(level, at.offset(6, 0, 0)), at.getZ());
					level.setBlockAndUpdate(p, Blocks.CAULDRON.defaultBlockState());
					for (int i = 0; i < 400; i++) level.tickPrecipitation(p);
					out.append("  Regen hier ").append(level.isRainingAt(p.above())).append(", Weltregen ").append(level.isRaining()).append(", am Weltursprung ")
						.append(StormWeather.isStormAt(level, new BlockPos(0, 100, 0))).append(", Kessel ").append(level.getBlockState(p)).append('\n');
					BlockPos sand = new BlockPos(at.getX() - 6, top(level, at.offset(-6, 0, 0)), at.getZ());
					level.setBlockAndUpdate(sand.below(), Blocks.SANDSTONE.defaultBlockState());
					for (int i = 0; i < 2; i++) level.setBlockAndUpdate(sand.above(i), Blocks.SAND.defaultBlockState());
					StormWeather.bolt(level, net.minecraft.world.phys.Vec3.atBottomCenterOf(sand.above(2)));
				});
				context.waitTicks(120);
				context.takeScreenshot("storm-world-" + name + "-3-storm");
				world.getServer().runOnServer(server -> {
					ServerLevel level = server.overworld();
					int glass = 0, fire = 0;
					for (BlockPos p : BlockPos.betweenClosed(at.offset(-12, -60, -8), at.offset(4, 140, 8))) {
						if (level.getBlockState(p).is(de.derpvpclient.lostchapters.storm.StormBlocks.LIGHTNING_GLASS)) glass++;
						if (level.getBlockState(p).is(Blocks.FIRE)) fire++;
					}
					out.append("  Blitzglas ").append(glass).append(", Feuer ").append(fire).append('\n');
				});
			}
		}
		write("storm-world-result.txt", out);
	}

	static int top(ServerLevel level, BlockPos pos) {
		return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos.getX(), pos.getZ());
	}
}
