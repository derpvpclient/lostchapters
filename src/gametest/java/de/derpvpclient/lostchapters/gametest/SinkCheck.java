package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.server.MinecraftServer;

/** Prüft den Moorboden mit echtem Client: kein Wackeln beim Laufen und Stehen, Einsinken erst nach Stillstand. Schreibt sink-result.txt. */
final class SinkCheck {
	private SinkCheck() {
	}

	static void run(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).create()) {
			context.waitTicks(60);
			world.getServer().runOnServer(server -> {
				cmd(server, "gamemode creative @a");
				cmd(server, "tp @a 600 210 600 0 0");
			});
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				cmd(server, "fill 590 199 590 640 199 640 lostchapters:bog_soil");
				cmd(server, "fill 590 200 590 640 206 640 air");
				cmd(server, "fill 589 198 589 641 198 641 stone");
				cmd(server, "gamemode survival @a");
				cmd(server, "tp @a 600 200 600 0 0");
			});
			context.waitTicks(5);
			context.getInput().holdKey(o -> o.keyUp);
			out.append("Laufen 40 Ticks: ").append(sample(context, 40)).append(" x=").append((String) context.computeOnClient(c -> String.format("%.1f", c.player.getZ()))).append('\n');
			context.getInput().releaseKey(o -> o.keyUp);
			out.append("Stehen 20 Ticks: ").append(sample(context, 20)).append('\n');
			out.append("Stehen 80 Ticks: ").append(sample(context, 80)).append('\n');
			world.getServer().runOnServer(server -> cmd(server, "tp @a 600.5 199 600.5 0 0"));
			world.getServer().runOnServer(server -> cmd(server, "fill 595 198 595 605 198 605 stone"));
			world.getServer().runOnServer(server -> cmd(server, "fill 595 199 595 605 199 605 air"));
			context.waitTicks(20);
			out.append("Kontrolle Stein, stehen: ").append(sample(context, 20)).append('\n');
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("sink-result.txt"), out);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	/** Client-Höhe jeden Tick: Anzahl Höhenwechsel nach oben (Zurücksetzen/Wackeln), Start- und Endhöhe. */
	private static String sample(ClientGameTestContext context, int ticks) {
		double first = context.computeOnClient(c -> c.player.getY());
		double prev = first;
		int ups = 0;
		double min = first;
		StringBuilder trace = new StringBuilder();
		for (int i = 0; i < ticks; i++) {
			context.waitTick();
			double y = context.computeOnClient(c -> c.player.getY());
			if (y > prev + 1e-4) ups++;
			min = Math.min(min, y);
			if (trace.length() < 400) trace.append(String.format("%.3f%s%s ", y - 200, context.computeOnClient(c -> c.player.hasEffect(de.derpvpclient.lostchapters.block.BogSoilBlock.SINKING_EFFECT)) ? "E" : "", context.computeOnClient(c -> String.format("/%.3f", c.getSingleplayerServer().getPlayerList().getPlayers().get(0).getY() - 200))));
			prev = y;
		}
		return String.format("von %.3f nach %.3f, tiefster %.4f, Rücksprünge nach oben: %d | %s", first, prev, min, ups, trace);
	}

	private static void cmd(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
