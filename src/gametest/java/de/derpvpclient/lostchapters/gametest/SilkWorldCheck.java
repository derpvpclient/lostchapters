package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.silkwood.SilkBlocks;
import de.derpvpclient.lostchapters.silkwood.SilkTags;
import de.derpvpclient.lostchapters.silkwood.block.MoonbloomBlock;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/** Spieltests der End-Welt: "end-world-blocks" (alle Bauteile), "end-world-biomes" (echtes Ende) und "end-world-places" (die drei Orte). */
final class SilkWorldCheck {
	private SilkWorldCheck() {}

	static void run(ClientGameTestContext context, String part) {
		switch (part.replace("-", "")) {
			case "biomes" -> biomes(context);
			case "places" -> places(context);
			default -> blocks(context);
		}
	}

	private static void shot(ClientGameTestContext context, TestSingleplayerContext world, String name, double x, double y, double z, double yaw, double pitch) {
		world.getServer().runOnServer(server -> StormCheck.run(server, "execute in the_end run tp @a " + x + " " + y + " " + z + " " + yaw + " " + pitch));
		context.waitTicks(25);
		context.takeScreenshot(name);
	}

	private static TestSingleplayerContext realWorld(ClientGameTestContext context) {
		TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create();
		context.waitTicks(40);
		context.getInput().pressKey(o -> o.keyToggleGui);
		world.getServer().runOnServer(s -> StormCheck.run(s, "difficulty normal", "gamemode spectator @a"));
		return world;
	}

	private static void count(Map<String, Integer> found, ServerLevel level, BlockPos at, int reach, int down, int up) {
		for (BlockPos p : BlockPos.betweenClosed(at.offset(-reach, -down, -reach), at.offset(reach, up, reach))) {
			var b = level.getBlockState(p);
			if (!b.isAir() && !b.is(Blocks.END_STONE)) found.merge(BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath(), 1, Integer::sum);
		}
	}

	private static Map<String, Integer> mobs(ServerLevel level, BlockPos at, double reach) {
		Map<String, Integer> mobs = new TreeMap<>();
		level.getEntitiesOfClass(Mob.class, new AABB(at).inflate(reach)).forEach(m -> mobs.merge(BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath(), 1, Integer::sum));
		return mobs;
	}

	// ---------- Biome ----------
	private static void biomes(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = realWorld(context)) {
			world.getServer().runOnServer(server -> {
				ServerLevel end = server.getLevel(Level.END);
				Map<String, Integer> share = new TreeMap<>();
				int all = 0;
				for (int x = -8000; x < 8000; x += 64) for (int z = -8000; z < 8000; z += 64) if (x * x + z * z > 1100 * 1100) {
					share.merge(end.getUncachedBiome(x, 64, z).unwrapKey().orElseThrow().identifier().toString(), 1, Integer::sum);
					all++;
				}
				for (var e : share.entrySet()) out.append(e.getKey()).append(": ").append(e.getValue() * 1000 / all / 10.0).append(" %\n");
			});
			for (ResourceKey<Biome> biome : List.of(SilkTags.SILKWOOD, SilkTags.MOTH_MEADOW)) {
				String name = biome.identifier().getPath();
				BlockPos at = world.getServer().computeOnServer(server -> middle(server.getLevel(Level.END), biome));
				out.append(name).append(" bei ").append(at).append('\n');
				if (at == null) continue;
				int x = at.getX(), z = at.getZ();
				world.getServer().runOnServer(server -> StormCheck.run(server, "execute in the_end run tp @a " + x + " 90 " + z + " 0 12"));
				context.waitTicks(320);
				int top = world.getServer().computeOnServer(server -> server.getLevel(Level.END).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
				for (int i = 0; i < 4; i++) shot(context, world, "end-" + name + "-" + i, x + 0.5, top + (i % 2 == 0 ? 2.5 : 22), z + 0.5, i * 90 + 20, i % 2 == 0 ? 2 : 30);
				world.getServer().runOnServer(server -> {
					ServerLevel end = server.getLevel(Level.END);
					Map<String, Integer> found = new TreeMap<>();
					count(found, end, new BlockPos(x, top, z), 64, 30, 40);
					out.append("  Wesen ").append(mobs(end, at, 110)).append("\n  ").append(found).append('\n');
				});
			}
		}
		StormCheck.write("end-biomes.txt", out);
	}

	/** Nächste Stelle, um die herum möglichst viel Land dieses Bioms liegt. */
	private static BlockPos middle(ServerLevel end, ResourceKey<Biome> key) {
		BlockPos best = null;
		int most = 0;
		for (int x = -2600; x <= 2600; x += 50) for (int z = -2600; z <= 2600; z += 50) {
			if (x * x + z * z < 1100 * 1100 || !end.getUncachedBiome(x, 64, z).is(key)) continue;
			int same = 0;
			for (int a = 0; a < 12; a++) for (int r = 20; r <= 80; r += 20)
				if (end.getUncachedBiome(x + (int) (Math.cos(a * Math.PI / 6) * r), 64, z + (int) (Math.sin(a * Math.PI / 6) * r)).is(key)) same++;
			if (same > most) {
				most = same;
				best = new BlockPos(x, 64, z);
			}
		}
		return best;
	}

	// ---------- Orte ----------
	private static void places(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = realWorld(context)) {
			var server = world.getServer();
			server.runOnServer(s -> StormCheck.run(s, "gamerule spawn_mobs false"));
			for (String name : new String[] {"ring_of_lights", "cocooned_tower", "beetle_burrow", "end_city"}) {
				long start = System.nanoTime();
				boolean own = !name.equals("end_city");
				BlockPos found = server.computeOnServer(s -> {
					ServerLevel end = s.getLevel(Level.END);
					var key = ResourceKey.create(Registries.STRUCTURE, own ? Ids.of(name) : net.minecraft.resources.Identifier.withDefaultNamespace(name));
					var hit = end.getChunkSource().getGenerator().findNearestMapStructure(end, HolderSet.direct(end.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(key)), new BlockPos(1100, 64, 0), 60, false);
					return hit == null ? null : hit.getFirst();
				});
				out.append(name).append(" bei ").append(found).append(", Suche ").append((System.nanoTime() - start) / 1000000).append(" ms, Entfernung ")
					.append(found == null ? -1 : (int) Math.hypot(found.getX() - 1100, found.getZ())).append('\n');
				// Wie weit ist der nächste Ort im Mittel? Gesucht von acht Stellen aus.
				server.runOnServer(s -> {
					ServerLevel end = s.getLevel(Level.END);
					var key = ResourceKey.create(Registries.STRUCTURE, own ? Ids.of(name) : net.minecraft.resources.Identifier.withDefaultNamespace(name));
					List<Integer> far = new java.util.ArrayList<>();
					for (int i = 0; i < 8; i++) {
						BlockPos from = new BlockPos((int) (Math.cos(i * Math.PI / 4) * 4000), 64, (int) (Math.sin(i * Math.PI / 4) * 4000));
						var hit = end.getChunkSource().getGenerator().findNearestMapStructure(end, HolderSet.direct(end.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(key)), from, 60, false);
						far.add(hit == null ? -1 : (int) Math.hypot(hit.getFirst().getX() - from.getX(), hit.getFirst().getZ() - from.getZ()));
					}
					out.append("  Entfernung von acht Stellen: ").append(far).append('\n');
				});
				if (found == null || !own) continue;
				server.runOnServer(s -> StormCheck.run(s, "execute in the_end run tp @a " + (found.getX() + 8) + " 110 " + (found.getZ() + 8) + " 0 40"));
				context.waitTicks(260);
				// Die echte Mitte und Höhe stehen im Bauteil selbst.
				BlockPos at = server.computeOnServer(s -> {
					ServerLevel end = s.getLevel(Level.END);
					var box = end.getChunk(found).getAllStarts().values().stream().filter(b -> !b.getPieces().isEmpty() && b.getPieces().getFirst().getClass().getName().contains("Silkwood")).findFirst().orElseThrow().getBoundingBox();
					int deep = name.equals("ring_of_lights") ? 18 : name.equals("cocooned_tower") ? 14 : 24;
					return new BlockPos((box.minX() + box.maxX()) / 2, box.minY() + deep, (box.minZ() + box.maxZ()) / 2);
				});
				int x = at.getX(), y = at.getY(), z = at.getZ();
				server.runOnServer(s -> {
					ServerLevel end = s.getLevel(Level.END);
					Map<String, Integer> parts = new TreeMap<>();
					count(parts, end, at, 28, 24, 44);
					out.append("  Mitte ").append(at).append(", Block dort ").append(end.getBlockState(at)).append(", Wesen ").append(mobs(end, at, 40)).append("\n  ").append(parts).append('\n');
				});
				if (name.equals("beetle_burrow")) {
					shot(context, world, "end-" + name + "-0", x + 30, y + 16, z + 30, 135, 32);
					for (int i = 0; i < 4; i++) shot(context, world, "end-" + name + "-hall-" + i, x + 0.5, y - 11, z + 0.5, i * 90 + 45, 8);
					// Kommt man aus der Halle ins Freie und zu allen Truhen?
					server.runOnServer(s -> {
						ServerLevel end = s.getLevel(Level.END);
						var open = new java.util.ArrayDeque<BlockPos>(List.of(at.below(11)));
						var seen = new java.util.HashSet<BlockPos>(open);
						int chests = 0;
						BlockPos exit = null;
						while (!open.isEmpty()) {
							BlockPos p = open.poll();
							if (p.getY() >= end.getHeight(Heightmap.Types.WORLD_SURFACE, p.getX(), p.getZ())) {
								if (exit == null) exit = p;
								continue;
							}
							for (var d : net.minecraft.core.Direction.values()) {
								BlockPos q = p.relative(d);
								var b = end.getBlockState(q);
								if (Math.abs(q.getX() - x) > 30 || Math.abs(q.getZ() - z) > 30 || !seen.add(q)) continue;
								if (b.is(Blocks.CHEST)) chests++;
								if (b.getCollisionShape(end, q).isEmpty()) open.add(q);
							}
						}
						out.append("  Ausgang bei ").append(exit).append(", erreichbare Truhen ").append(chests).append(", Höhlenraum ").append(seen.size()).append('\n');
						for (BlockPos p : BlockPos.betweenClosed(at.offset(-26, -22, -26), at.offset(26, -4, 26))) if (end.getBlockState(p).is(Blocks.CHEST) && !seen.contains(p)) {
							out.append("  nicht erreichbar: ").append(p.subtract(at));
							for (var d : net.minecraft.core.Direction.values()) out.append(' ').append(d).append('=').append(BuiltInRegistries.BLOCK.getKey(end.getBlockState(p.relative(d)).getBlock()).getPath());
							out.append('\n');
						}
						if (exit != null) StormCheck.run(s, "execute in the_end run tp @a " + (exit.getX() + 9) + " " + (exit.getY() + 9) + " " + (exit.getZ() + 9) + " 135 38");
					});
					context.waitTicks(25);
					context.takeScreenshot("end-" + name + "-exit");
					// Vor dem Eingang: (21, -13) in den Koordinaten des Baus, je nach Drehung.
					for (int[] m : new int[][] {{21, -13, 10, -6}, {13, 21, 6, 10}, {-21, 13, -10, 6}, {-13, -21, -6, -10}}) {
						boolean open = server.computeOnServer(s -> s.getLevel(Level.END).getBlockState(new BlockPos(x + m[2], y - 2, z + m[3])).isAir());
						if (open) shot(context, world, "end-" + name + "-mouth", x + m[0] * 1.35, y + 7, z + m[1] * 1.35, Math.toDegrees(Math.atan2(m[0], -m[1])), 32);
					}
					server.runOnServer(s -> {
						ServerLevel end = s.getLevel(Level.END);
						BlockPos ball = null;
						for (BlockPos p : BlockPos.betweenClosed(at.offset(-26, -22, -26), at.offset(26, -6, 26))) if (end.getBlockState(p).is(Blocks.CHEST)) ball = p.immutable();
						if (ball != null) StormCheck.run(s, "execute in the_end run tp @a " + (ball.getX() + 0.5) + " " + (ball.getY() + 0.8) + " " + (ball.getZ() - 2.2) + " 0 20");
					});
					context.waitTicks(25);
					context.takeScreenshot("end-" + name + "-chest");
				} else if (name.equals("ring_of_lights")) {
					shot(context, world, "end-" + name + "-0", x + 34, y + 26, z + 34, 135, 32);
					shot(context, world, "end-" + name + "-1", x + 0.5, y + 1, z - 17, 0, 0);
					shot(context, world, "end-" + name + "-2", x + 0.5, y + 30, z + 0.5, 0, 90);
					shot(context, world, "end-" + name + "-3", x - 45, y + 6, z + 20, 246, 8);
				} else {
					shot(context, world, "end-" + name + "-0", x + 32, y + 16, z + 32, 135, 5);
					shot(context, world, "end-" + name + "-1", x + 0.5, y + 2, z + 22, 180, -18);
					for (int f = 0; f < 5; f++) shot(context, world, "end-" + name + "-floor-" + f, x + 3.5, y + f * 6 + 1.2, z + 3.5, 135, 8);
				}
			}
		}
		StormCheck.write("end-places.txt", out);
	}

	// ---------- Bauteile ----------
	private static void blocks(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			context.getInput().pressKey(o -> o.keyToggleGui);
			world.getServer().runOnServer(server -> {
				StormCheck.run(server, "gamerule spawn_mobs false", "time set 6000", "gamemode spectator @a", "fill -10 -61 -6 50 -61 50 lostchapters:moon_turf", "fill 0 -61 14 50 -61 15 end_stone");
				ServerLevel level = server.overworld();
				int i = 0;
				for (var item : SilkBlocks.CREATIVE) if (item instanceof net.minecraft.world.item.BlockItem b) {
					BlockPos p = new BlockPos(i % 12 * 2, -60, i / 12 * 3);
					i++;
					if (b.getBlock() == SilkBlocks.COCOON || b.getBlock() == SilkBlocks.SILK_STRANDS || b.getBlock() == SilkBlocks.SILK_ROPE) {
						level.setBlockAndUpdate(p.above(3), SilkBlocks.SILK_BLOCK.defaultBlockState());
						level.setBlockAndUpdate(p.above(2), b.getBlock().defaultBlockState());
					} else level.setBlockAndUpdate(p, b.getBlock().defaultBlockState());
				}
				StormCheck.run(server, "fill 0 -60 18 9 -56 18 lostchapters:moonwood_planks", "fill 0 -60 18 0 -56 18 lostchapters:moonwood_log", "fill 2 -58 18 3 -57 18 lostchapters:silk_block", "fill 6 -59 18 8 -57 18 lostchapters:chitin_tiles", "setblock 7 -58 18 lostchapters:chiseled_chitin_tiles",
					"setblock 5 -60 18 lostchapters:moonwood_door[facing=north,half=lower]", "setblock 5 -59 18 lostchapters:moonwood_door[facing=north,half=upper]", "setblock 4 -58 17 lostchapters:moonwood_shelf[facing=north]", "setblock 1 -59 17 lostchapters:moonwood_wall_sign[facing=north]",
					"fill 11 -60 17 14 -60 19 lostchapters:moon_grass", "setblock 12 -60 17 lostchapters:moonbloom", "setblock 13 -60 18 lostchapters:moonbloom", "setblock 14 -60 17 lostchapters:beetle_ball",
					// Seil: Balken in 40 Blöcken Höhe
					"fill -8 -20 10 -4 -20 10 lostchapters:moonwood_planks", "setblock -6 -21 10 lostchapters:silk_rope[coil=24]");
				MoonbloomBlock.light(level.getBlockState(new BlockPos(13, -60, 18)), level, new BlockPos(13, -60, 18));
				for (int k = 0; k < 6; k++) StormCheck.run(server, "place feature lostchapters:moon_tree " + (k * 15 - 18) + " -60 " + (38 + k % 2 * 6));
			});
			context.waitTicks(70);
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				int rope = 0;
				for (int y = -60; y < -20; y++) if (level.getBlockState(new BlockPos(-6, y, 10)).is(SilkBlocks.SILK_ROPE)) rope++;
				out.append("Seil abgerollt: ").append(rope).append(" Blöcke (soll 25)\nMondblüte leuchtet: ").append(level.getBlockState(new BlockPos(13, -60, 18)).getValue(MoonbloomBlock.LIT)).append('\n');
				Map<String, Integer> drops = new TreeMap<>();
				for (var b : List.of(SilkBlocks.COCOON, SilkBlocks.BEETLE_BALL, SilkBlocks.MOON_TURF, SilkBlocks.MOON_LEAVES)) for (int n = 0; n < 200; n++)
					for (var stack : net.minecraft.world.level.block.Block.getDrops(b.defaultBlockState(), level, BlockPos.ZERO, null, null, net.minecraft.world.item.ItemStack.EMPTY)) drops.merge(BuiltInRegistries.BLOCK.getKey(b).getPath() + " > " + stack.getItem(), stack.getCount(), Integer::sum);
				BlockPos young = new BlockPos(-6, -60, 24);
				level.setBlockAndUpdate(young, SilkBlocks.MOON_SAPLING.defaultBlockState());
				for (int n = 0; n < 2; n++) ((net.minecraft.world.level.block.SaplingBlock) SilkBlocks.MOON_SAPLING).advanceTree(level, young, level.getBlockState(young), level.getRandom());
				out.append("Setzling wird zu: ").append(level.getBlockState(young)).append('\n');
				out.append("Beute aus je 200: ").append(drops).append('\n');
			});
			for (double[] s : new double[][] {{11, -52, -9, 0, 35}, {4.5, -57, 11, 0, 5}, {13, -57.5, 13, 0, 30}, {-14, -50, 2, -35, 5}, {4, -50, 16, 20, 5}, {40, -52, 18, -15, 5}, {10, -58, 36, 0, -30}}) {
				world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a " + s[0] + " " + s[1] + " " + s[2] + " " + s[3] + " " + s[4]));
				context.waitTicks(15);
				context.takeScreenshot("end-blocks-" + (int) (s[0] * 10) + "_" + (int) s[2]);
			}
			world.getServer().runOnServer(server -> StormCheck.run(server, "setblock -6 -21 10 air destroy", "gamemode survival @a", "setblock 12 -60 17 air destroy"));
			context.waitTicks(160);
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				int rope = 0;
				for (int y = -60; y < -20; y++) if (level.getBlockState(new BlockPos(-6, y, 10)).is(SilkBlocks.SILK_ROPE)) rope++;
				out.append("Seil nach dem Abbau: ").append(rope).append(" Blöcke, Items ").append(level.getEntitiesOfClass(ItemEntity.class, new AABB(new BlockPos(-6, -40, 10)).inflate(24)).stream().map(e -> e.getItem().toString()).toList())
					.append("\nMondblüte nach 10 s: ").append(level.getBlockState(new BlockPos(13, -60, 18))).append('\n');
			});
		}
		StormCheck.write("end-blocks.txt", out);
	}
}
