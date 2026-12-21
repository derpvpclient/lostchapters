package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.MinecraftServer;

/** Spieltest "sea": alle neuen Meerestiere in einem Glasbecken hoch in der Luft, am Tag und in der Nacht. */
final class SeaShowcase {
	private SeaShowcase() {}

	static void run(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"time set 6000", "gamerule advance_time false", "weather clear", "gamerule spawn_mobs false", "gamemode spectator @a",
					"tp @a 10 157 -6 0 15"}) run(server, c);
			});
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				run(server, "fill 0 150 0 20 160 6 barrier hollow");
				run(server, "fill 1 151 1 19 159 5 water");
				run(server, "fill 1 151 1 19 151 5 sand");
				String[][] mobs = {{"mackerel", "3 157.5 2"}, {"trout", "6 157.5 2"}, {"catfish", "10 157.5 2"}, {"tuna", "16 157 3"},
					{"manta_ray", "4 153.5 3"}, {"shark", "11 153 4"}, {"anglerfish", "17 152.5 2"}};
				for (String[] m : mobs) run(server, "summon lostchapters:" + m[0] + " " + m[1] + " {NoAI:1b,Silent:1b,Rotation:[90f,0f]}");
			});
			context.waitTicks(60);
			context.takeScreenshot("sea-day");
			world.getServer().runOnServer(server -> run(server, "tp @a 7 157 -1 20 35"));
			context.waitTicks(30);
			context.takeScreenshot("sea-shark-manta");
			world.getServer().runOnServer(server -> run(server, "tp @a 17 154 -2 0 25"));
			context.waitTicks(30);
			context.takeScreenshot("sea-anglerfish");
			world.getServer().runOnServer(server -> run(server, "time set 18000"));
			context.waitTicks(40);
			context.takeScreenshot("sea-anglerfish-night");
		}
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
