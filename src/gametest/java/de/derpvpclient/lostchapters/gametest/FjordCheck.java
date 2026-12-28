package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.fjord.FjordTags;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.AABB;

/** Spieltests des Fjord-Updates: "fjord-land" zeigt die Landschaft. */
final class FjordCheck {
	private FjordCheck() {}

	private static final StringBuilder OUT = new StringBuilder();
	private static final String N = "lostchapters:";

	static void run(ClientGameTestContext context, String part) {
		OUT.setLength(0);
		try {
			switch (part) {
				case "land" -> land(context);
				default -> throw new IllegalArgumentException(part);
			}
		} finally {
			StormCheck.write("fjord-" + part + ".txt", OUT);
		}
	}

	private static void check(String what, boolean ok) {
		OUT.append(ok ? "OK    " : "FEHLT ").append(what).append('\n');
	}

	private static void run(TestSingleplayerContext world, String... commands) {
		world.getServer().runOnServer(s -> StormCheck.run(s, commands));
	}

	private static void shot(ClientGameTestContext context, TestSingleplayerContext world, String name, double x, double y, double z, double yaw, double pitch) {
		run(world, "gamemode spectator @a");
		CaravanCheck.shot(context, world, "fjord-" + name, x, y, z, yaw, pitch);
	}

	/** Mitten auf dem Wasser, möglichst weit vom Rand des Bioms: die nächsten Fjorde beim Ursprung. */
	private static List<BlockPos> fjords(ServerLevel level, int count) {
		Map<String, Integer> share = new TreeMap<>();
		List<BlockPos> hits = new java.util.ArrayList<>();
		int all = 0;
		for (int x = -9600; x < 9600; x += 64) for (int z = -9600; z < 9600; z += 64) {
			var biome = level.getUncachedBiome(x, 80, z);
			share.merge(biome.unwrapKey().orElseThrow().identifier().getPath(), 1, Integer::sum);
			all++;
			if (biome.is(FjordTags.FJORD)) hits.add(new BlockPos(x, 0, z));
		}
		for (String k : new String[] {"fjord", "storm_highlands", "lightning_forest", "chalk_cliffs", "taiga", "snowy_plains", "snowy_slopes", "river", "beaver_river"}) OUT.append("      ").append(k).append(' ').append(share.getOrDefault(k, 0) * 1000 / all / 10.0).append(" %\n");
		hits.sort(java.util.Comparator.comparingDouble(p -> p.distSqr(BlockPos.ZERO)));
		List<BlockPos> out = new java.util.ArrayList<>();
		var gen = level.getChunkSource().getGenerator();
		var state = level.getChunkSource().randomState();
		for (BlockPos p : hits) {
			if (out.size() >= count) break;
			if (out.stream().anyMatch(o -> o.distSqr(p) < 700 * 700)) continue;
			// Tiefste Stelle in der Nähe suchen.
			BlockPos best = null;
			for (int dx = -48; dx <= 48; dx += 12) for (int dz = -48; dz <= 48; dz += 12) {
				int y = gen.getFirstOccupiedHeight(p.getX() + dx, p.getZ() + dz, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, state);
				if (y > 24 && y < 42 && (best == null || y < best.getY())) best = new BlockPos(p.getX() + dx, y, p.getZ() + dz);
			}
			if (best != null) out.add(best);
		}
		return out;
	}

	private static void land(ClientGameTestContext context) {
		try (TestSingleplayerContext world = CaravanCheck.real(context)) {
			long from = System.nanoTime();
			List<BlockPos> at = world.getServer().computeOnServer(s -> fjords(s.overworld(), 3));
			OUT.append("      ").append(at).append(" Suche ").append((System.nanoTime() - from) / 1000000).append(" ms\n");
			int i = 0;
			for (BlockPos p : at) {
				int x = p.getX(), z = p.getZ();
				run(world, "tp @a " + x + " 120 " + z + " 0 40");
				context.waitTicks(200);
				shot(context, world, "land-" + i + "-oben", x, 150, z - 60, 0, 42);
				for (int k = 0; k < 4; k++) shot(context, world, "land-" + i + "-wasser-" + k, x, 67, z, k * 90 + 45, -4);
				i++;
			}
		}
	}
}
