package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.levelgen.Heightmap;

/** Spieltest "volcano": Wie oft gibt es die Vulkaninseln, wie sehen Biome, Vulkan und Blöcke aus. */
final class VolcanoShowcase {
	private VolcanoShowcase() {}

	private static final String[] ROW = {"ember_log", "ember_wood", "stripped_ember_log", "ember_planks", "ember_stairs", "ember_slab", "ember_fence",
		"ember_leaves", "volcanic_ash", "black_sand", "pumice", "basalt_bricks", "basalt_brick_stairs", "basalt_brick_wall", "chiseled_basalt_bricks",
		"sulfur_ore", "basalt_sulfur_ore", "sulfur_block", "obsidian_glass"};
	private static final int BASE = 200;

	static void run(ClientGameTestContext context) {
		StringBuilder result = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				run(server, "time set 6000");
				run(server, "gamerule advance_time false");
				run(server, "weather clear");
				run(server, "gamerule spawn_mobs false");
				run(server, "gamemode spectator @a");
			});
			// Anteil an der Welt: Stichprobe alle 64 Blöcke in 12000 x 12000.
			String shares = world.getServer().computeOnServer(server -> {
				var level = server.overworld();
				var resolver = level.getChunkSource().getGenerator().getBiomeSource().createCachingResolver(level.getChunkSource().randomState());
				java.util.Map<String, Integer> counts = new java.util.TreeMap<>();
				int total = 0;
				for (int x = -6000; x < 6000; x += 64) for (int z = -6000; z < 6000; z += 64) {
					total++;
					String b = resolver.getNoiseBiome(x >> 2, 63 >> 2, z >> 2).unwrapKey().orElseThrow().identifier().getPath();
					if (b.equals("mushroom_fields") || b.equals("ash_fields") || b.equals("basalt_coast") || b.equals("steam_jungle")) counts.merge(b, 1, Integer::sum);
				}
				return "Stichproben " + total + ": " + counts + "\n";
			});
			result.append(shares);
			for (String name : new String[] {"ash_fields", "basalt_coast", "steam_jungle"}) {
				var key = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath("lostchapters", name));
				BlockPos found = world.getServer().computeOnServer(server -> {
					var hit = server.overworld().findClosestBiome3d(h -> h.is(key), BlockPos.containing(0, 64, 0), 8000, 32, 64);
					return hit == null ? null : hit.getFirst();
				});
				result.append(name).append(": ").append(found).append('\n');
				if (found == null) continue;
				shoot(context, world, found, "volcano-biome-" + name);
			}
			BlockPos cone = world.getServer().computeOnServer(server -> {
				var level = server.overworld();
				var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
					.getOrThrow(ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("lostchapters", "volcano")));
				var hit = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder), BlockPos.ZERO, 120, false);
				return hit == null ? null : hit.getFirst();
			});
			result.append("Vulkan: ").append(cone).append('\n');
			if (cone != null) {
				world.getServer().runOnServer(server -> run(server, "tp @a " + cone.getX() + " 140 " + cone.getZ()));
				context.waitTicks(300);
				world.getServer().runOnServer(server -> run(server, "tp @a " + (cone.getX() - 70) + " 110 " + (cone.getZ() - 70) + " -45 18"));
				context.waitTicks(200);
				context.takeScreenshot("volcano-cone");
				world.getServer().runOnServer(server -> run(server, "tp @a " + cone.getX() + " 135 " + (cone.getZ() - 12) + " 0 70"));
				context.waitTicks(80);
				context.takeScreenshot("volcano-crater");
				world.getServer().runOnServer(server -> {
					var level = server.overworld();
					var crater = de.derpvpclient.lostchapters.volcano.VolcanoEruptions.findCrater(level, cone);
					result.append("Krater: ").append(crater).append("\n");
					if (crater != null) de.derpvpclient.lostchapters.volcano.VolcanoEruptions.start(level, crater);
					run(server, "tp @a " + (cone.getX() - 50) + " 100 " + (cone.getZ() - 50) + " -45 5");
				});
				context.waitTicks(120);
				context.takeScreenshot("volcano-eruption");
			}
			for (String name : new String[] {"research_station", "sulfur_mine", "crater_temple"}) {
				BlockPos at = world.getServer().computeOnServer(server -> {
					var level = server.overworld();
					var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE)
						.getOrThrow(ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("lostchapters", name)));
					var hit = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder), new BlockPos(-1600, 64, 2400), 150, false);
					return hit == null ? null : hit.getFirst();
				});
				result.append(name).append(": ").append(at).append('\n');
				if (at == null) continue;
				world.getServer().runOnServer(server -> run(server, "tp @a " + at.getX() + " 120 " + at.getZ()));
				context.waitTicks(200);
				world.getServer().runOnServer(server -> {
					int y = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX() + 8, at.getZ() + 8);
					run(server, "tp @a " + (at.getX() - 10) + " " + (y + 14) + " " + (at.getZ() - 10) + " -45 40");
				});
				context.waitTicks(100);
				context.takeScreenshot("volcano-place-" + name);
			}
			world.getServer().runOnServer(server -> {
				run(server, "forceload add -8 -8 40 40");
				run(server, "tp @a 10 " + (BASE + 5) + " 10");
				run(server, "fill -4 " + (BASE - 1) + " -4 36 " + (BASE - 1) + " 30 grass_block");
				run(server, "fill -4 " + BASE + " -4 36 " + (BASE + 20) + " 30 air");
				for (int i = 0; i < ROW.length; i++) run(server, "setblock " + i + " " + BASE + " 4 lostchapters:" + ROW[i]);
				String[] plants = {"fire_lily", "steam_fern", "ember_sapling", "ember_torch", "potted_fire_lily"};
				for (int i = 0; i < plants.length; i++) run(server, "setblock " + (i * 2) + " " + BASE + " 10 lostchapters:" + plants[i]);
				run(server, "setblock 10 " + BASE + " 10 lostchapters:ember_door");
				run(server, "setblock 12 " + BASE + " 10 lostchapters:ember_sign[rotation=8]");
				run(server, "place feature lostchapters:ember_tree 8 " + BASE + " 20");
				run(server, "place feature lostchapters:ember_tree 16 " + BASE + " 22");
			});
			context.waitTicks(80);
			world.getServer().runOnServer(server -> run(server, "tp @a -2 " + (BASE + 2) + " -2 -30 20"));
			context.waitTicks(40);
			context.takeScreenshot("volcano-1-row-left");
			world.getServer().runOnServer(server -> run(server, "tp @a 18 " + (BASE + 2) + " -2 20 20"));
			context.waitTicks(40);
			context.takeScreenshot("volcano-2-row-right");
			world.getServer().runOnServer(server -> run(server, "tp @a 9 " + (BASE + 3) + " 4 0 25"));
			context.waitTicks(40);
			context.takeScreenshot("volcano-3-plants-trees");
			world.getServer().runOnServer(server -> {
				run(server, "fill 22 " + (BASE - 1) + " 4 24 " + (BASE - 1) + " 6 lava");
				run(server, "summon lostchapters:flamingo 18 " + BASE + " 8 {NoAI:1b,Rotation:[160f,0f]}");
				run(server, "summon lostchapters:flamingo 20 " + BASE + " 9 {NoAI:1b,Rotation:[200f,0f]}");
				run(server, "summon lostchapters:monitor_lizard 16 " + BASE + " 6 {NoAI:1b,Rotation:[220f,0f]}");
				run(server, "summon lostchapters:lava_crab 23 " + BASE + " 5 {NoAI:1b,Rotation:[180f,0f]}");
				run(server, "summon lostchapters:lava_crab 21 " + BASE + " 7 {NoAI:1b,Rotation:[150f,0f]}");
				run(server, "tp @a 19 " + (BASE + 2) + " 0 0 25");
			});
			context.waitTicks(40);
			context.takeScreenshot("volcano-4-animals");
			world.getServer().runOnServer(server -> {
				String[] mobs = {"charred_zombie", "ember_skeleton", "magma_creeper", "lava_spider"};
				for (int i = 0; i < mobs.length; i++) run(server, "summon lostchapters:" + mobs[i] + " " + (26 + i * 2) + " " + BASE + " 14 {NoAI:1b,PersistenceRequired:1b,Rotation:[180f,0f]}");
				run(server, "tp @a 29 " + (BASE + 2) + " 8 0 15");
			});
			context.waitTicks(40);
			context.takeScreenshot("volcano-5-monsters");
			// Kraterfürst: echter Kampf gegen den Spieler (mit Resistenz, damit er überlebt).
			world.getServer().runOnServer(server -> {
				run(server, "kill @e[type=!player]");
				run(server, "difficulty normal");
				run(server, "gamemode survival @a");
				run(server, "effect give @a resistance infinite 4 true");
				run(server, "effect give @a fire_resistance infinite 0 true");
				run(server, "give @a lostchapters:magma_hammer");
				run(server, "tp @a 29 " + BASE + " 4 0 10");
				run(server, "summon lostchapters:crater_lord 29 " + BASE + " 16 {Rotation:[180f,0f]}");
			});
			context.waitTicks(160);
			context.takeScreenshot("volcano-6-boss");
			String fight = world.getServer().computeOnServer(server -> {
				var lords = server.overworld().getEntitiesOfClass(de.derpvpclient.lostchapters.volcano.entity.CraterLord.class, new net.minecraft.world.phys.AABB(0, BASE - 10, -10, 60, BASE + 20, 40));
				var player = server.getPlayerList().getPlayers().getFirst();
				run(server, "damage @e[type=lostchapters:crater_lord,limit=1] 200 minecraft:player_attack by @p");
				return "Boss da: " + !lords.isEmpty() + ", Spieler-Leben nach 8 s: " + player.getHealth();
			});
			context.waitTicks(20);
			String rage = world.getServer().computeOnServer(server -> "Helfer nach Wutphase: "
				+ server.overworld().getEntitiesOfClass(de.derpvpclient.lostchapters.volcano.monster.MagmaCreeper.class, new net.minecraft.world.phys.AABB(0, BASE - 10, -10, 60, BASE + 20, 40)).size());
			result.append(fight).append('\n').append(rage).append('\n');
			context.waitTicks(40);
			context.takeScreenshot("volcano-7-boss-rage");
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("volcano-result.txt"), result);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static void shoot(ClientGameTestContext context, TestSingleplayerContext world, BlockPos found, String name) {
		world.getServer().runOnServer(server -> run(server, "tp @a " + found.getX() + " 120 " + found.getZ() + " 0 25"));
		context.waitTicks(260);
		world.getServer().runOnServer(server -> {
			int y = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING, found.getX(), found.getZ());
			run(server, "tp @a " + found.getX() + " " + (y + 12) + " " + (found.getZ() - 24) + " 0 25");
		});
		context.waitTicks(160);
		context.takeScreenshot(name);
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
