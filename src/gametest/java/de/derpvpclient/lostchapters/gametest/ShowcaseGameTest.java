package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;

/** Baut eine Ausstellung aller Blöcke, macht Bilder davon und vom Mod-Menü. Nur zum Testen, nicht im Jar. */
public class ShowcaseGameTest implements FabricClientGameTest {
	private static final String[] ROW = {
		"alder_log", "alder_wood", "stripped_alder_log", "stripped_alder_wood", "alder_planks", "alder_stairs", "alder_slab", "alder_fence",
		"alder_fence_gate", "alder_trapdoor", "alder_leaves", "peat", "dried_peat", "bog_soil", "suspicious_peat", "sphagnum_moss",
		"wet_sphagnum_moss", "bog_iron_ore", "amber_block", "beaver_dam", "peat_bricks", "peat_brick_stairs", "peat_brick_wall",
		"cracked_peat_bricks", "chiseled_peat_bricks", "mossy_peat_bricks", "mossy_peat_brick_slab", "mossy_peat_brick_wall"};
	private static final String[] PLANTS = {"cotton_grass", "sundew", "cranberry_bush[age=0]", "cranberry_bush[age=1]", "cranberry_bush[age=2]", "cranberry_bush[age=3]", "alder_sapling"};

	@Override
	public void runTest(ClientGameTestContext context) {
		context.runOnClient(client -> client.options.getSoundSourceOptionInstance(net.minecraft.sounds.SoundSource.MASTER).set(0.0));
		if ("biomes".equals(System.getProperty("lostchapters.test"))) {
			biomes(context);
			return;
		}
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(ShowcaseGameTest::build);
			context.waitTicks(80);
			view(world, -2, 2, -2, -30, 20);
			context.takeScreenshot("showcase-1-row");
			view(world, 10, 4, -4, 20, 20);
			context.takeScreenshot("showcase-2-right");
			view(world, 18, 3, 14, 150, 15);
			context.takeScreenshot("showcase-3-trees");
			view(world, 4, 2, 9, 90, 35);
			context.takeScreenshot("showcase-4-plants");
			context.runOnClient(client -> {
				try {
					client.gui.setScreen((net.minecraft.client.gui.screens.Screen) Class.forName("com.terraformersmc.modmenu.api.ModMenuApi")
						.getMethod("createModsScreen", net.minecraft.client.gui.screens.Screen.class).invoke(null, (Object) null));
				} catch (ReflectiveOperationException e) {
					throw new IllegalStateException(e);
				}
			});
			context.waitTicks(40);
			context.getInput().typeChars("Lost");
			context.waitTicks(10);
			context.takeScreenshot("modmenu-1-list");
			context.getInput().setCursorPos(60, 80);
			context.getInput().pressMouse(0);
			context.waitTicks(10);
			context.takeScreenshot("modmenu-2-entry");
		}
	}

	/** Sucht in einer normalen Welt jedes Moor-Biom, fliegt hin und macht ein Bild. Ergebnis in biomes-result.txt. */
	private static void biomes(ClientGameTestContext context) {
		StringBuilder result = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			for (String name : new String[] {"raised_bog", "alder_carr", "bog_lake"}) {
				var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, net.minecraft.resources.Identifier.fromNamespaceAndPath("lostchapters", name));
				BlockPos found = world.getServer().computeOnServer(server -> {
					var level = server.overworld();
					var hit = level.findClosestBiome3d(h -> h.is(key), BlockPos.containing(0, 64, 0), 6400, 32, 64);
					return hit == null ? null : hit.getFirst();
				});
				result.append(name).append(": ").append(found).append('\n');
				if (found == null) continue;
				world.getServer().runOnServer(server -> {
					run(server, "time set 6000");
					run(server, "weather clear");
					run(server, "gamemode spectator @a");
					run(server, "tp @a " + found.getX() + " 110 " + found.getZ() + " 0 25");
				});
				context.waitTicks(260);
				world.getServer().runOnServer(server -> {
					int y = server.overworld().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, found.getX(), found.getZ());
					run(server, "tp @a " + found.getX() + " " + (y + 14) + " " + (found.getZ() - 20) + " 0 30");
				});
				context.waitTicks(160);
				context.takeScreenshot("biome-" + name);
			}
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("biomes-result.txt"), result);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static void view(TestSingleplayerContext world, int x, int y, int z, float yaw, float pitch) {
		world.getServer().runOnServer(server -> run(server, "tp @a " + x + " " + (BASE + y) + " " + z + " " + yaw + " " + pitch));
	}

	private static final int BASE = -60;

	private static void build(MinecraftServer server) {
		run(server, "time set 6000");
		run(server, "weather clear");
		run(server, "gamemode creative @a");
		run(server, "fill -4 " + (BASE - 1) + " -4 36 " + (BASE - 1) + " 30 grass_block");
		run(server, "fill -4 " + BASE + " -4 36 " + (BASE + 20) + " 30 air");
		for (int i = 0; i < ROW.length; i++) {
			run(server, "setblock " + i + " " + BASE + " 4 lostchapters:" + ROW[i]);
		}
		for (int i = 0; i < PLANTS.length; i++) {
			run(server, "setblock " + (i * 2) + " " + (BASE - 1) + " 10 lostchapters:peat");
			run(server, "setblock " + (i * 2) + " " + BASE + " 10 lostchapters:" + PLANTS[i]);
		}
		run(server, "setblock 16 " + BASE + " 10 lostchapters:amber_lantern");
		run(server, "setblock 18 " + BASE + " 10 lostchapters:alder_door");
		run(server, "setblock 20 " + BASE + " 10 lostchapters:alder_sign[rotation=8]");
		run(server, "setblock 22 " + (BASE + 1) + " 10 lostchapters:alder_hanging_sign");
		run(server, "setblock 22 " + (BASE + 2) + " 10 lostchapters:peat_bricks");
		run(server, "place feature lostchapters:alder 8 " + BASE + " 20");
		run(server, "place feature lostchapters:alder_bog 14 " + BASE + " 22");
		run(server, "place feature lostchapters:alder 20 " + BASE + " 19");
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
