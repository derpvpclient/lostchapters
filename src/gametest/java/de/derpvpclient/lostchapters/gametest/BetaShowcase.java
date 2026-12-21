package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.Heightmap;

/** Spieltest "beta": Anteil des Beta-Lands an der Welt und Bilder davon. Ergebnis in beta-result.txt. */
final class BetaShowcase {
	private BetaShowcase() {}

	static void run(ClientGameTestContext context) {
		StringBuilder result = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"time set 6000", "gamerule advance_time false", "weather clear", "gamerule spawn_mobs false", "gamemode spectator @a"}) run(server, c);
			});
			String shares = world.getServer().computeOnServer(server -> {
				var level = server.overworld();
				var resolver = level.getChunkSource().getGenerator().getBiomeSource().createCachingResolver(level.getChunkSource().randomState());
				int total = 0, beta = 0, plains = 0, shroom = 0, dark = 0, prehistoric = 0;
				for (int x = -6000; x < 6000; x += 64) for (int z = -6000; z < 6000; z += 64) {
					total++;
					String b = resolver.getNoiseBiome(x >> 2, 63 >> 2, z >> 2).unwrapKey().orElseThrow().identifier().getPath();
					if (b.equals("beta_land")) beta++;
					if (b.equals("plains")) plains++;
					if (b.equals("giant_mushroom_forest")) shroom++;
					if (b.equals("dark_forest")) dark++;
					if (b.equals("prehistoric_valley")) prehistoric++;
				}
				return "Stichproben " + total + ": beta_land=" + beta + ", plains=" + plains + ", giant_mushroom_forest=" + shroom + ", dark_forest=" + dark + ", prehistoric_valley=" + prehistoric + "\n";
			});
			result.append(shares);
			for (String name : new String[] {"beta_land", "giant_mushroom_forest", "prehistoric_valley"}) {
				var key = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("lostchapters", name));
				BlockPos found = world.getServer().computeOnServer(server -> {
					var hit = server.overworld().findClosestBiome3d(h -> h.is(key), BlockPos.containing(0, 64, 0), 8000, 32, 64);
					if (hit == null) return null;
					// Vom Rand ins Innere: erste Stelle in der Nähe, die rundum 40 Blöcke weit im Biom liegt.
					var level = server.overworld();
					var resolver = level.getChunkSource().getGenerator().getBiomeSource().createCachingResolver(level.getChunkSource().randomState());
					BlockPos h = hit.getFirst();
					for (int r = 0; r <= 400; r += 16) for (int dx = -r; dx <= r; dx += 16) for (int dz = -r; dz <= r; dz += 16) {
						if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
						int cx = h.getX() + dx, cz = h.getZ() + dz;
						boolean inside = true;
						for (int[] o : new int[][] {{0, 0}, {40, 0}, {-40, 0}, {0, 40}, {0, -40}})
							inside &= resolver.getNoiseBiome((cx + o[0]) >> 2, 63 >> 2, (cz + o[1]) >> 2).is(key);
						if (inside) return new BlockPos(cx, 64, cz);
					}
					return h;
				});
				result.append(name).append(": ").append(found).append('\n');
				if (found == null) continue;
				world.getServer().runOnServer(server -> run(server, "tp @a " + found.getX() + " 120 " + found.getZ()));
				context.waitTicks(260);
				world.getServer().runOnServer(server -> {
					int y = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, found.getX(), found.getZ());
					run(server, "tp @a " + found.getX() + " " + (y + 8) + " " + (found.getZ() - 20) + " 0 15");
					if (name.equals("prehistoric_valley"))
						run(server, "summon lostchapters:meganeura " + found.getX() + " " + (y + 8) + " " + (found.getZ() - 16) + " {NoAI:1b,Rotation:[90f,0f]}");
				});
				context.waitTicks(160);
				context.takeScreenshot(name);
				world.getServer().runOnServer(server -> {
					int y = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, found.getX(), found.getZ());
					run(server, "tp @a " + (found.getX() - 30) + " " + (y + 25) + " " + (found.getZ() - 30) + " -45 30");
				});
				context.waitTicks(120);
				context.takeScreenshot(name + "-wide");
				if (name.equals("giant_mushroom_forest")) {
					world.getServer().runOnServer(server -> {
						int y = server.overworld().getHeight(Heightmap.Types.WORLD_SURFACE, found.getX(), found.getZ() + 6);
						run(server, "time set 18000");
						run(server, "tp @a " + found.getX() + " " + Math.min(y + 2, 120) + " " + (found.getZ() - 6) + " 0 -10");
					});
					context.waitTicks(100);
					context.takeScreenshot(name + "-night");
					world.getServer().runOnServer(server -> run(server, "time set 6000"));
				}
			}
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("beta-result.txt"), result);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
