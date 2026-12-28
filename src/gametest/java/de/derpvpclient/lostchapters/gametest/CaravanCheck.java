package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

/** Spieltests des Karawanen-Updates: "caravan-blocks", "caravan-mobs", "caravan-biomes". */
final class CaravanCheck {
	private CaravanCheck() {}

	static void run(ClientGameTestContext context, String part) {
		switch (part) {
			case "blocks" -> blocks(context);
			case "mobs" -> mobs(context);
			case "biomes" -> biomes(context);
			case "places" -> CaravanCityCheck.run(context);
			case "ride" -> CaravanRideCheck.ride(context);
			case "life" -> CaravanRideCheck.life(context);
			default -> throw new IllegalArgumentException(part);
		}
	}

	static void shot(ClientGameTestContext context, TestSingleplayerContext world, String name, double x, double y, double z, double yaw, double pitch) {
		world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a " + x + " " + y + " " + z + " " + yaw + " " + pitch));
		context.waitTicks(20);
		context.takeScreenshot("caravan-" + name);
	}

	static TestSingleplayerContext flat(ClientGameTestContext context, String... commands) {
		TestSingleplayerContext world = context.worldBuilder().create();
		context.waitTicks(20);
		context.getInput().pressKey(o -> o.keyToggleGui);
		world.getServer().runOnServer(s -> {
			StormCheck.run(s, "time set 5000", "weather clear", "gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false", "gamemode spectator @a", "fill -30 -61 -30 30 -61 30 sand");
			StormCheck.run(s, commands);
		});
		return world;
	}

	private static void blocks(ClientGameTestContext context) {
		try (TestSingleplayerContext world = flat(context)) {
			world.getServer().runOnServer(server -> {
				ServerLevel level = server.overworld();
				int i = 0;
				for (var item : CaravanBlocks.CREATIVE) if (item instanceof net.minecraft.world.item.BlockItem b) {
					level.setBlockAndUpdate(new BlockPos(i % 12 * 2, -60, i / 12 * 3), b.getBlock().defaultBlockState());
					i++;
				}
				String n = "lostchapters:";
				StormCheck.run(server,
					// Hauswand
					"fill 0 -60 18 9 -56 18 " + n + "date_palm_planks", "fill 0 -60 18 0 -56 18 " + n + "date_palm_log", "fill 9 -60 18 9 -56 18 " + n + "stripped_date_palm_log", "fill 6 -59 18 8 -57 18 " + n + "turquoise_tiles", "setblock 7 -58 18 " + n + "ornate_turquoise_tiles",
					"fill 2 -58 18 3 -57 18 " + n + "wind_lattice", "setblock 5 -60 18 " + n + "date_palm_door[facing=north,half=lower]", "setblock 5 -59 18 " + n + "date_palm_door[facing=north,half=upper]", "setblock 4 -58 17 " + n + "date_palm_shelf[facing=north]", "setblock 1 -59 17 " + n + "date_palm_wall_sign[facing=north]",
					"fill 0 -56 15 4 -56 17 " + n + "red_sun_sail", "fill 5 -56 15 9 -56 17 " + n + "cyan_sun_sail",
					// Kanal, Räder, Zeichnungen, Brunnen
					"fill 12 -60 18 24 -57 18 red_sandstone", "setblock 13 -59 18 " + n + "petroglyph[facing=north,sign=giant]", "setblock 14 -59 18 " + n + "petroglyph[facing=north,sign=left]", "setblock 15 -59 18 " + n + "petroglyph[facing=north,sign=right]", "setblock 16 -59 18 " + n + "petroglyph[facing=north,sign=city]",
					"setblock 18 -59 17 " + n + "sluice_wheel[facing=north,lock=none,open=false]", "setblock 20 -59 17 " + n + "sluice_wheel[facing=north,lock=none,open=true]", "setblock 22 -59 17 " + n + "sluice_wheel[facing=north,lock=crank,open=false]", "setblock 24 -59 17 " + n + "sluice_wheel[facing=north,lock=crank,open=true]",
					"setblock 12 -60 14 " + n + "canal_tile[facing=east,shape=spring,filled=true]", "setblock 13 -60 14 " + n + "canal_tile[facing=east,shape=straight,filled=true]", "setblock 14 -60 14 " + n + "canal_tile[facing=west,shape=corner,filled=true]", "setblock 14 -60 13 " + n + "canal_tile[facing=south,shape=end,filled=true]",
					"setblock 16 -60 14 " + n + "canal_tile[facing=north,shape=corner,filled=false]", "setblock 17 -60 14 " + n + "canal_tile[facing=east,shape=straight,filled=false]",
					"setblock 19 -60 14 " + n + "city_well[stage=0]", "setblock 21 -60 14 " + n + "city_well[stage=1]", "setblock 23 -60 14 " + n + "city_well[stage=2]", "setblock 25 -60 14 " + n + "city_well[stage=3]",
					"setblock 27 -60 14 " + n + "caravan_bell[active=true]", "setblock 29 -60 14 " + n + "clay_jar", "setblock 29 -60 15 " + n + "clay_jar", "setblock 28 -60 17 " + n + "ostrich_egg[hatch=2]", "setblock 27 -60 17 " + n + "ostrich_egg");
				for (int k = 0; k < 4; k++) StormCheck.run(server, "place feature lostchapters:date_palm " + (-24 + k * 8) + " -60 " + (18 + k % 2 * 6));
			});
			for (double[] s : new double[][] {{11, -52, -9, 0, 35}, {4.5, -58, 12, 0, 0}, {17, -57.5, 11, 0, 25}, {25, -57.5, 11, 0, 25}, {-12, -56, 6, 0, -2}, {-15, -59, 15, 30, -40}}) shot(context, world, "blocks-" + (int) s[0] + "_" + (int) s[2], s[0], s[1], s[2], s[3], s[4]);
			// Items im Kreativmenü
			world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode creative @a"));
			for (String id : new String[] {"stinger_whip", "raw_giant_haunch", "sand_sailer"}) {
				world.getServer().runOnServer(s -> StormCheck.run(s, "tp @a 4.5 -59 13 0 5", "item replace entity @a weapon.mainhand with lostchapters:" + id));
				context.waitTicks(15);
				context.getInput().pressKey(o -> o.keyToggleGui);
				context.waitTicks(5);
				context.takeScreenshot("caravan-hand-" + id);
				context.getInput().pressKey(o -> o.keyToggleGui);
			}
		}
	}

	private static void mobs(ClientGameTestContext context) {
		String still = "{NoAI:1b,Rotation:[160f,0f]}";
		try (TestSingleplayerContext world = flat(context)) {
			world.getServer().runOnServer(s -> StormCheck.run(s, "summon lostchapters:load_giant 0 -60 8 " + still, "summon lostchapters:load_giant 7 -60 6 {NoAI:1b,Age:-24000,Rotation:[160f,0f]}", "summon lostchapters:ostrich -6 -60 4 " + still,
				"summon lostchapters:ostrich -8 -60 3 {NoAI:1b,Age:-24000,Rotation:[160f,0f]}", "summon lostchapters:jerboa -4 -60 1 " + still, "summon lostchapters:jar_crawler 4 -60 1 " + still, "summon lostchapters:sand_scorpion 6 -60 1 " + still,
				"summon lostchapters:caravan_trader -2 -60 1 " + still, "summon lostchapters:sand_sailer 11 -60 4 {Rotation:[160f,0f]}", "summon villager 1 -60 1 " + still, "summon horse 14 -60 2 " + still));
			context.waitTicks(40);
			shot(context, world, "mobs-all", 1, -56, -8, 0, 15);
			shot(context, world, "mobs-left", -5, -58.5, -2, 0, 5);
			shot(context, world, "mobs-right", 5, -59, -2.5, 0, 12);
			shot(context, world, "mobs-sailer", 10, -58, -2, 0, 2);
			shot(context, world, "mobs-giant", -8, -54, -1, -40, 8);
			// Echte Karawane auf der Wüste
			world.getServer().runOnServer(s -> {
				StormCheck.run(s, "kill @e[type=!player]", "gamemode creative @a", "tp @a 0 -50 -14 0 20");
				de.derpvpclient.lostchapters.caravan.world.CaravanRoutes.of(s.overworld()).start(s.overworld(), new BlockPos(0, -60, 6), 6000);
			});
			context.waitTicks(80);
			shot(context, world, "caravan-0", 0, -54, -8, 0, 5);
			shot(context, world, "caravan-1", -11, -56, 6, -90, -2);
			shot(context, world, "caravan-2", 0, -51.5, 11, 180, 25);
			world.getServer().runOnServer(s -> StormCheck.write("caravan-mobs.txt", around(s.overworld(), new BlockPos(0, -60, 6), 60).toString()));
		}
	}

	static Map<String, Integer> around(ServerLevel level, BlockPos at, double reach) {
		Map<String, Integer> mobs = new TreeMap<>();
		level.getEntitiesOfClass(Mob.class, new AABB(at).inflate(reach)).forEach(m -> mobs.merge(BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath(), 1, Integer::sum));
		return mobs;
	}

	static TestSingleplayerContext real(ClientGameTestContext context) {
		TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create();
		context.waitTicks(40);
		context.getInput().pressKey(o -> o.keyToggleGui);
		world.getServer().runOnServer(s -> StormCheck.run(s, "gamemode spectator @a", "time set 5000", "weather clear", "gamerule advance_time false", "gamerule advance_weather false"));
		return world;
	}

	private static void biomes(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = real(context)) {
			var server = world.getServer();
			server.runOnServer(s -> {
				ServerLevel level = s.overworld();
				Map<String, Integer> share = new TreeMap<>();
				for (int x = -20000; x < 20000; x += 128) for (int z = -20000; z < 20000; z += 128) share.merge(level.getUncachedBiome(x, 80, z).unwrapKey().orElseThrow().identifier().toString(), 1, Integer::sum);
				share.forEach((k, v) -> {
					if (k.contains("desert") || k.contains("dune") || k.contains("gorge") || k.contains("oasis") || k.contains("badlands")) out.append(k).append(' ').append(v * 1000 / 97969 / 10.0).append(" %\n");
				});
			});
			for (ResourceKey<Biome> biome : new ResourceKey[] {CaravanTags.DUNE_SEA, CaravanTags.PAINTED_GORGE}) {
				String name = biome.identifier().getPath();
				BlockPos at = server.computeOnServer(s -> middle(s.overworld(), biome));
				out.append(name).append(" bei ").append(at).append('\n');
				if (at == null) continue;
				int x = at.getX(), z = at.getZ();
				server.runOnServer(s -> StormCheck.run(s, "tp @a " + x + " 130 " + z + " 0 12"));
				context.waitTicks(300);
				int top = server.computeOnServer(s -> s.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
				for (int i = 0; i < 4; i++) shot(context, world, name + "-" + i, x + 0.5, top + (i % 2 == 0 ? 2.5 : 28), z + 0.5, i * 90 + 20, i % 2 == 0 ? 0 : 22);
				server.runOnServer(s -> {
					Map<String, Integer> found = new TreeMap<>();
					for (BlockPos p : BlockPos.betweenClosed(x - 64, top - 40, z - 64, x + 64, top + 60, z + 64)) {
						var b = s.overworld().getBlockState(p);
						if (!b.isAir()) found.merge(BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath(), 1, Integer::sum);
					}
					out.append("  Wesen ").append(around(s.overworld(), at, 128)).append("\n  ").append(found).append('\n');
				});
			}
		}
		StormCheck.write("caravan-biomes.txt", out);
	}

	/** Stelle, um die herum möglichst viel Land dieses Bioms liegt. */
	private static BlockPos middle(ServerLevel level, ResourceKey<Biome> key) {
		BlockPos best = null;
		int most = 0;
		for (int x = -5000; x <= 5000; x += 100) for (int z = -5000; z <= 5000; z += 100) {
			if (!level.getUncachedBiome(x, 80, z).is(key)) continue;
			int same = 0;
			for (int a = 0; a < 12; a++) for (int r = 30; r <= 150; r += 30)
				if (level.getUncachedBiome(x + (int) (Math.cos(a * Math.PI / 6) * r), 80, z + (int) (Math.sin(a * Math.PI / 6) * r)).is(key)) same++;
			if (same > most) {
				most = same;
				best = new BlockPos(x, 80, z);
			}
		}
		return best;
	}
}
