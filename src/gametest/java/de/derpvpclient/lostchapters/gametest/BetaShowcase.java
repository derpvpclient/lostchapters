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
				int total = 0, beta = 0, plains = 0;
				for (int x = -6000; x < 6000; x += 64) for (int z = -6000; z < 6000; z += 64) {
					total++;
					String b = resolver.getNoiseBiome(x >> 2, 63 >> 2, z >> 2).unwrapKey().orElseThrow().identifier().getPath();
					if (b.equals("beta_land")) beta++;
					if (b.equals("plains")) plains++;
				}
				return "Stichproben " + total + ": beta_land=" + beta + ", plains=" + plains + "\n";
			});
			result.append(shares);
			var key = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("lostchapters", "beta_land"));
			BlockPos found = world.getServer().computeOnServer(server -> {
				var hit = server.overworld().findClosestBiome3d(h -> h.is(key), BlockPos.containing(0, 64, 0), 8000, 32, 64);
				return hit == null ? null : hit.getFirst();
			});
			result.append("beta_land: ").append(found).append('\n');
			if (found != null) {
				world.getServer().runOnServer(server -> run(server, "tp @a " + found.getX() + " 120 " + found.getZ()));
				context.waitTicks(260);
				world.getServer().runOnServer(server -> {
					int y = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, found.getX(), found.getZ());
					run(server, "tp @a " + found.getX() + " " + (y + 8) + " " + (found.getZ() - 20) + " 0 15");
				});
				context.waitTicks(160);
				context.takeScreenshot("beta-land");
				world.getServer().runOnServer(server -> {
					int y = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, found.getX(), found.getZ());
					run(server, "tp @a " + (found.getX() - 30) + " " + (y + 25) + " " + (found.getZ() - 30) + " -45 30");
				});
				context.waitTicks(120);
				context.takeScreenshot("beta-land-wide");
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
