package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.deadsea.DeadSeaBiomes;
import de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

/** Spieltests des Nether-Updates: "nether-biomes" sieht sich beide Biome in einer echten Welt an, "nether-blocks" alle Bauteile. */
final class DeadSeaCheck {
	private DeadSeaCheck() {}

	static void run(ClientGameTestContext context, String part) {
		switch (part) {
			case "biomes" -> biomes(context);
			case "places" -> DeadSeaPlaces.run(context);
			case "boss" -> LeviathanCheck.run(context);
			case "harpoon" -> LeviathanCheck.harpoon(context);
			case "mobs" -> DeadSeaMobCheck.run(context);
			default -> blocks(context);
		}
	}

	static void shot(ClientGameTestContext context, TestSingleplayerContext world, String name, String where) {
		world.getServer().runOnServer(server -> StormCheck.run(server, "execute in the_nether run tp @a " + where));
		context.waitTicks(20);
		context.takeScreenshot(name);
	}

	static BlockPos biome(ServerLevel nether, ResourceKey<Biome> key) {
		var hit = nether.findClosestBiome3d(b -> b.is(key), BlockPos.ZERO.atY(48), 6400, 32, 64);
		return hit == null ? null : hit.getFirst();
	}

	/** Mitte eines Biomfelds: vom ersten Treffer aus so lange weiter, bis ringsum dasselbe Biom liegt. */
	private static BlockPos middle(ServerLevel nether, ResourceKey<Biome> key, BlockPos from) {
		BlockPos best = from;
		int most = -1;
		for (int x = -256; x <= 256; x += 32) for (int z = -256; z <= 256; z += 32) {
			BlockPos p = from.offset(x, 0, z);
			int same = 0;
			for (int a = 0; a < 16; a++) for (int r = 24; r <= 96; r += 24)
				if (nether.getUncachedBiome(p.getX() + (int) (Math.cos(a * Math.PI / 8) * r), 48, p.getZ() + (int) (Math.sin(a * Math.PI / 8) * r)).is(key)) same++;
			if (same > most) {
				most = same;
				best = p;
			}
		}
		return best;
	}

	private static void biomes(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(40);
			context.getInput().pressKey(o -> o.keyToggleGui);
			world.getServer().runOnServer(server -> {
				StormCheck.run(server, "difficulty normal", "gamemode spectator @a");
				ServerLevel nether = server.getLevel(Level.NETHER);
				Map<String, Integer> share = new TreeMap<>();
				for (int x = -3000; x < 3000; x += 40) for (int z = -3000; z < 3000; z += 40)
					share.merge(nether.getUncachedBiome(x, 48, z).unwrapKey().orElseThrow().identifier().toString(), 1, Integer::sum);
				share.forEach((k, v) -> out.append(k).append(": ").append(v * 1000 / 22500 / 10.0).append(" %\n"));
			});
			for (var key : new ResourceKey[] {DeadSeaBiomes.SALT_SEA, DeadSeaBiomes.BONE_REEF}) {
				@SuppressWarnings("unchecked") ResourceKey<Biome> biome = key;
				String name = biome.identifier().getPath();
				BlockPos at = world.getServer().computeOnServer(server -> {
					ServerLevel nether = server.getLevel(Level.NETHER);
					BlockPos first = biome(nether, biome);
					return first == null ? null : middle(nether, biome, first);
				});
				out.append(name).append(" bei ").append(at).append('\n');
				if (at == null) continue;
				int x = at.getX(), z = at.getZ();
				world.getServer().runOnServer(server -> StormCheck.run(server, "execute in the_nether run tp @a " + x + " 52 " + z + " 0 12"));
				context.waitTicks(260);
				for (int i = 0; i < 4; i++) shot(context, world, "nether-" + name + "-" + i, x + " " + (i % 2 == 0 ? 44 : 60) + " " + z + " " + (i * 90 + 20) + " " + (i % 2 == 0 ? 8 : 28));
				world.getServer().runOnServer(server -> {
					ServerLevel nether = server.getLevel(Level.NETHER);
					Map<String, Integer> mobs = new TreeMap<>();
					nether.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(at).inflate(110)).forEach(m -> mobs.merge(BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath(), 1, Integer::sum));
					out.append("  Wesen: ").append(mobs).append('\n');
					Map<String, Integer> found = new TreeMap<>();
					int low = 999, high = 0;
					for (int dx = -64; dx <= 64; dx++) for (int dz = -64; dz <= 64; dz++) {
						int top = 0;
						for (int y = 90; y > 30; y--) {
							var s = nether.getBlockState(new BlockPos(x + dx, y, z + dz));
							if (s.isAir()) continue;
							found.merge(BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString(), 1, Integer::sum);
							if (top == 0 && s.is(DeadSeaBlocks.SALT_CRUST)) top = y;
						}
						if (top > 0) {
							low = Math.min(low, top);
							high = Math.max(high, top);
						}
					}
					out.append("  Kruste von y ").append(low).append(" bis ").append(high).append("\n  ").append(found).append('\n');
				});
			}
		}
		StormCheck.write("nether-biomes.txt", out);
	}

	private static void blocks(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			context.getInput().pressKey(o -> o.keyToggleGui);
			world.getServer().runOnServer(server -> {
				StormCheck.run(server, "gamerule spawn_mobs false", "time set 6000", "gamemode spectator @a", "fill -6 -61 -6 30 -61 20 lostchapters:salt_crust");
				int i = 0;
				ServerLevel level = server.overworld();
				for (var item : DeadSeaBlocks.CREATIVE) if (item instanceof net.minecraft.world.item.BlockItem b) {
					BlockPos p = new BlockPos(i % 12 * 2, -60, i / 12 * 3);
					level.setBlockAndUpdate(p, b.getBlock().defaultBlockState());
					i++;
				}
				StormCheck.run(server, "fill 24 -61 0 28 -61 4 lostchapters:brine", "setblock 20 -60 14 lostchapters:brine",
					"fill -4 -60 2 -4 -60 8 lostchapters:salt_trail", "setblock -3 -60 5 lostchapters:salt_trail[worn=2]", "setblock -2 -60 5 lostchapters:salt_trail[worn=3]",
					"fill 0 -60 12 10 -56 12 lostchapters:reefwood_planks", "fill 0 -60 12 0 -56 12 lostchapters:reefwood_log", "fill 2 -58 12 4 -57 12 lostchapters:salt_bricks", "fill 6 -58 12 8 -57 12 lostchapters:reef_polyps",
					"setblock 5 -60 12 lostchapters:reefwood_door[facing=north,half=lower]", "setblock 5 -59 12 lostchapters:reefwood_door[facing=north,half=upper]",
					"setblock 9 -58 11 lostchapters:reefwood_shelf[facing=north]", "place feature lostchapters:reef_tree 16 -60 13");
			});
			context.waitTicks(60);
			for (String[] s : new String[][] {{"1", "11 -52 -9 0 35"}, {"2", "4 -57 5 0 5"}, {"3", "22 -56 -3 -20 35"}, {"4", "-4 -57 1 0 55"}, {"5", "16 -55 1 0 5"}}) {
				world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a " + s[1]));
				context.waitTicks(15);
				context.takeScreenshot("nether-blocks-" + s[0]);
			}
		}
	}
}
