package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.beta.BetaBiomes;
import de.derpvpclient.lostchapters.beta.BetaSetup;
import de.derpvpclient.lostchapters.client.beta.BetaSounds;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;

/** Spieltest "betalook": Ist im Beta-Land alles auf die alten Blöcke umgestellt, sind Bilder und Klänge da? Ergebnis in betalook-result.txt. */
final class BetaLookCheck {
	private BetaLookCheck() {}

	static void run(ClientGameTestContext context) {
		context.runOnClient(client -> {
			client.options.cloudStatus().set(net.minecraft.client.CloudStatus.FANCY);
			client.options.renderDistance().set(14);
		});
		StringBuilder result = new StringBuilder();
		context.runOnClient(client -> {
			for (String s : new String[] {"block.beta_grass", "block.beta_stone", "block.beta_wood", "block.beta_gravel", "block.beta_sand", "entity.player.beta_hurt", "music.beta_land"}) {
				var event = client.getSoundManager().getSoundEvent(Ids.of(s));
				if (event == null || event.getWeight() == 0) throw new AssertionError("Klang fehlt: " + s);
			}
			// Jeder Klang, der getauscht wird, braucht einen spielbaren Ersatz.
			for (var id : client.getSoundManager().getAvailableSounds()) {
				var old = BetaSounds.old(id);
				if (old == id) continue;
				var event = client.getSoundManager().getSoundEvent(old);
				if (event == null || event.getWeight() == 0) throw new AssertionError("Kein Ersatzklang für " + id + ": " + old);
			}
			// Kämen die Bilder nicht aus Programmer Art, wären sie gleich den heutigen.
			for (String t : new String[] {"block/%scoal_ore.png", "block/%soak_leaves.png", "entity/%szombie/zombie.png"}) {
				byte[] old = bytes(client, Ids.of("textures/" + t.formatted("beta/"))), today = bytes(client, net.minecraft.resources.Identifier.withDefaultNamespace("textures/" + t.formatted("")));
				if (java.util.Arrays.equals(old, today)) throw new AssertionError("Kein altes Bild: " + t);
			}
			bytes(client, Ids.of("textures/block/beta/dirt.png"));
		});
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(40);
			BlockPos spot = world.getServer().computeOnServer(server -> {
				for (String c : new String[] {"time set 6000", "gamerule advance_time false", "weather clear", "gamerule spawn_mobs false", "gamemode spectator @a"}) run(server, c);
				var level = server.overworld();
				var resolver = level.getChunkSource().getGenerator().getBiomeSource().createCachingResolver(level.getChunkSource().randomState());
				// Alle Flecken in 8000 x 8000 Blöcken, Raster 32: Größe und Mitte des größten.
				int n = 250, step = 32;
				boolean[][] beta = new boolean[n][n];
				for (int i = 0; i < n; i++) for (int j = 0; j < n; j++)
					beta[i][j] = resolver.getNoiseBiome((i - n / 2) * step >> 2, 80 >> 2, (j - n / 2) * step >> 2).is(BetaBiomes.BETA_LAND);
				Set<Integer> seen = new HashSet<>();
				java.util.List<Integer> sizes = new java.util.ArrayList<>();
				BlockPos best = null;
				int most = 0;
				for (int s = 0; s < n * n; s++) {
					if (!beta[s / n][s % n] || !seen.add(s)) continue;
					var todo = new ArrayDeque<Integer>(java.util.List.of(s));
					int size = 0, sx = 0, sz = 0;
					java.util.List<Integer> cells = new java.util.ArrayList<>();
					while (!todo.isEmpty()) {
						int c = todo.poll(), x = c / n, z = c % n;
						size++; sx += x; sz += z;
						cells.add(c);
						for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
							int a = x + d[0], b = z + d[1];
							if (a >= 0 && b >= 0 && a < n && b < n && beta[a][b] && seen.add(a * n + b)) todo.add(a * n + b);
						}
					}
					sizes.add(size);
					if (size > most) {
						most = size;
						final int mx = sx / size, mz = sz / size;
						int c = cells.stream().min(java.util.Comparator.comparingInt(k -> Math.abs(k / n - mx) + Math.abs(k % n - mz))).orElseThrow();
						best = new BlockPos((c / n - n / 2) * step, 80, (c % n - n / 2) * step);
					}
				}
				sizes.sort(java.util.Comparator.reverseOrder());
				result.append("Flecken (je Zelle 32x32): ").append(sizes).append("\nBild bei ").append(best).append('\n');
				return best;
			});
			world.getServer().runOnServer(server -> run(server, "tp @a " + spot.getX() + " 130 " + spot.getZ()));
			context.waitTicks(500);
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				Map<String, Integer> left = new TreeMap<>(), placed = new TreeMap<>();
				BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
				for (int x = spot.getX() - 48; x < spot.getX() + 48; x++) for (int z = spot.getZ() - 48; z < spot.getZ() + 48; z++) for (int y = level.getMinY(); y < 160; y++) {
					Block block = level.getBlockState(pos.set(x, y, z)).getBlock();
					String name = BuiltInRegistries.BLOCK.getKey(block).toString();
					if (BetaSetup.OLD.containsValue(block)) placed.merge(name, 1, Integer::sum);
					else if (!block.defaultBlockState().isAir() && level.getBiome(pos).is(BetaBiomes.BETA_LAND)) left.merge(name, 1, Integer::sum);
				}
				result.append("Beta-Blöcke: ").append(placed).append("\nÜbrige Blöcke im Beta-Land: ").append(left).append('\n');
			});
			int x = spot.getX(), z = spot.getZ();
			view(context, world, x, z - 20, 26, "0 25", "betalook-1");
			view(context, world, x - 34, z - 34, 22, "-45 32", "betalook-2");
			view(context, world, x + 40, z + 40, 14, "135 10", "betalook-5");
			view(context, world, x, z, 30, "-135 20", "betalook-6");
			view(context, world, x, z, 30, "45 20", "betalook-7");
			world.getServer().runOnServer(server -> run(server, "time set 18000"));
			view(context, world, x + 40, z + 40, 14, "135 0", "betalook-8");
			world.getServer().runOnServer(server -> run(server, "time set 6000"));
			world.getServer().runOnServer(server -> {
				var level = server.overworld();
				int[] heights = new int[320];
				int land = 0, high = 0, water = 0;
				for (int a = x - 100; a < x + 100; a++) for (int b = z - 100; b < z + 100; b++) {
					if (!level.getBiome(new BlockPos(a, 80, b)).is(BetaBiomes.BETA_LAND)) continue;
					int h = level.getHeight(Heightmap.Types.OCEAN_FLOOR, a, b);
					land++;
					heights[Math.max(0, h)]++;
					if (h < 63) water++;
					if (h > 85) high++;
				}
				result.append("Gelände: Säulen ").append(land).append(", unter Wasser ").append(water).append(", über 85 ").append(high).append(" ").append(java.util.Arrays.toString(java.util.Arrays.copyOfRange(heights, 50, 130))).append("\n");
			});
			// Alle Blöcke und Wesen nebeneinander auf einer Wiese.
			world.getServer().runOnServer(server -> {
				int y = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
				run(server, "fill " + (x - 14) + " " + y + " " + (z - 14) + " " + (x + 14) + " " + (y + 14) + " " + (z + 8) + " air");
				run(server, "fill " + (x - 14) + " " + (y - 1) + " " + (z - 14) + " " + (x + 14) + " " + (y - 1) + " " + (z + 8) + " lostchapters:beta_grass_block");
				String[] cubes = {"grass_block", "dirt", "stone", "cobblestone", "mossy_cobblestone", "sand", "gravel", "clay", "oak_log", "oak_planks", "oak_leaves[persistent=true]",
					"coal_ore", "iron_ore", "gold_ore", "redstone_ore", "diamond_ore", "lapis_ore", "pumpkin[facing=north]"};
				for (int i = 0; i < cubes.length; i++) for (int h = 0; h < 2; h++)
					run(server, "setblock " + (x + 9 - i % 9 * 2) + " " + (y + (i / 9) * 2 + h) + " " + (z + 6) + " lostchapters:beta_" + cubes[i]);
				String[] plants = {"rose", "dandelion", "short_grass", "oak_sapling", "brown_mushroom", "red_mushroom"};
				for (int i = 0; i < plants.length; i++) run(server, "setblock " + (x + 6 - i * 2) + " " + y + " " + (z + 3) + " lostchapters:beta_" + plants[i]);
				String[] mobs = {"pig", "cow", "sheep", "chicken", "wolf", "zombie", "skeleton", "spider", "creeper", "slime"};
				for (int i = 0; i < mobs.length; i++)
					run(server, "summon " + mobs[i] + " " + (x + 9 - i * 2) + ".5 " + y + " " + z + ".5 {NoAI:1b,Age:0,Size:1,Rotation:[180f,0f],equipment:{head:{id:\"minecraft:stone_button\",count:1}}}");
			});
			view(context, world, x, z - 10, 3, "0 14", "betalook-3");
			// Heutige Blöcke im Beta-Land, wie in früher erzeugten Gebieten und bei Bauten: müssen alt aussehen, ohne dass sich die Welt ändert.
			String[] today = {"grass_block", "dirt", "stone", "deepslate", "andesite", "cobblestone", "gravel", "sand", "oak_log", "oak_planks", "oak_leaves[persistent=true]", "iron_ore",
				"deepslate_diamond_ore", "copper_ore", "glass", "bricks", "bookshelf", "crafting_table", "furnace[facing=north]", "tnt", "white_wool", "sponge", "lapis_block", "poppy", "torch", "chest[facing=north]", "bedrock"};
			BlockPos wall = world.getServer().computeOnServer(server -> {
				int y = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
				run(server, "kill @e[type=!player]");
				run(server, "fill " + (x - 14) + " " + y + " " + (z + 1) + " " + (x + 14) + " " + (y + 8) + " " + (z + 8) + " air");
				for (int i = 0; i < today.length; i++) run(server, "setblock " + (x + 8 - i % 9 * 2) + " " + (y + (2 - i / 9) * 2) + " " + (z + 5) + " " + today[i]);
				return new BlockPos(x + 8, y, z + 5);
			});
			view(context, world, x, z - 5, 3, "0 10", "betalook-4");
			context.runOnClient(client -> {
				BlockPos cobble = wall.offset(-10, 4, 0), copper = wall.offset(-8, 2, 0);
				String old = sprite(client, cobble), rare = sprite(client, copper);
				if (!client.level.getBlockState(cobble).is(net.minecraft.world.level.block.Blocks.COBBLESTONE)) throw new AssertionError("Welt verändert: " + client.level.getBlockState(cobble));
				if (!old.equals("lostchapters:block/beta/cobblestone") || !rare.equals("minecraft:block/copper_ore")) throw new AssertionError("Falsche Bilder: " + old + ", " + rare);
				var step = net.minecraft.resources.Identifier.withDefaultNamespace("block.grass.step");
				if (BetaSounds.at(step, x, wall.getY(), z).equals(step)) throw new AssertionError("Schrittklang nicht getauscht");
				result.append("Heutiger Bruchstein: ").append(old).append('\n');
			});
			hurt(context, world, x, z, true, result);
			// Hinaus in ein anderes Biom und wieder zurück: der Laut wechselt jedes Mal mit.
			BlockPos outside = world.getServer().computeOnServer(server -> {
				for (int d = 100; ; d += 50) if (!server.overworld().getBiome(new BlockPos(x + d, 80, z)).is(BetaBiomes.BETA_LAND)) return new BlockPos(x + d + 40, 80, z);
			});
			hurt(context, world, outside.getX(), outside.getZ(), false, result);
			hurt(context, world, x, z, true, result);
			world.getServer().runOnServer(server -> run(server, "gamemode spectator @a"));
			// Außerhalb bleibt alles heutig.
			world.getServer().runOnServer(server -> run(server, "execute in minecraft:the_nether run tp @a 0 90 0"));
			context.waitTicks(100);
			context.runOnClient(client -> {
				BlockPos pos = client.player.blockPosition();
				client.level.setBlock(pos, net.minecraft.world.level.block.Blocks.COBBLESTONE.defaultBlockState(), 3);
				if (!sprite(client, pos).equals("minecraft:block/cobblestone")) throw new AssertionError("Altes Bild außerhalb des Beta-Lands");
			});
		}
		try {
			java.nio.file.Files.writeString(net.fabricmc.loader.api.FabricLoader.getInstance().getGameDir().resolve("betalook-result.txt"), result);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	/** Fügt dem Spieler jede Art Schaden zu, am Ende einen echten Sturz, und prüft, welche Aufnahme zu hören ist. */
	private static void hurt(ClientGameTestContext context, TestSingleplayerContext world, int x, int z, boolean beta, StringBuilder result) {
		java.util.List<String> heard = new java.util.concurrent.CopyOnWriteArrayList<>();
		net.minecraft.client.sounds.SoundEventListener listener = (sound, event, range, loaded) -> {
			if (sound.getIdentifier().getPath().matches("entity\\.player\\.(hurt.*|death)")) heard.add(sound.getSound().getLocation().toString());
		};
		int[] at = new int[1];
		world.getServer().runOnServer(server -> {
			var level = server.overworld();
			level.getChunk(x >> 4, z >> 4);
			at[0] = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
			run(server, "fill " + (x - 2) + " " + at[0] + " " + (z - 2) + " " + (x + 2) + " " + at[0] + " " + (z + 2) + " stone");
			run(server, "gamemode survival @a");
			run(server, "effect clear @a");
			run(server, "tp @a " + x + ".5 " + (at[0] + 1) + " " + z + ".5");
			if (level.getBiome(new BlockPos(x, at[0] + 1, z)).is(BetaBiomes.BETA_LAND) != beta) throw new AssertionError("Falsches Biom");
		});
		context.waitTicks(80);
		context.runOnClient(client -> client.getSoundManager().addListener(listener));
		for (String type : new String[] {"generic", "fall", "drown", "on_fire", "freeze", "sweet_berry_bush", "player_attack", "sturz"}) {
			heard.clear();
			world.getServer().runOnServer(server -> {
				run(server, "effect give @a instant_health 1 5 true");
				run(server, type.equals("sturz") ? "tp @a " + x + ".5 " + (at[0] + 9) + " " + z + ".5" : "damage @p 2 minecraft:" + type);
			});
			context.waitTicks(type.equals("sturz") ? 40 : 25);
			if (heard.isEmpty() || heard.stream().anyMatch(h -> h.equals("minecraft:random/classic_hurt") != beta)) throw new AssertionError("Schmerzlaut " + type + (beta ? " im" : " außerhalb des") + " Beta-Land: " + heard);
			result.append(beta ? "Beta " : "außen ").append(type).append(' ').append(heard).append('\n');
		}
		context.runOnClient(client -> client.getSoundManager().removeListener(listener));
	}

	private static String sprite(net.minecraft.client.Minecraft client, BlockPos pos) {
		var state = client.level.getBlockState(pos);
		return client.getModelManager().getBlockStateModelSet().get(state).particleMaterial(client.level, pos, state).sprite().contents().name().toString();
	}

	private static byte[] bytes(net.minecraft.client.Minecraft client, net.minecraft.resources.Identifier id) {
		try (var in = client.getResourceManager().getResource(id).orElseThrow().open()) {
			return in.readAllBytes();
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static void view(ClientGameTestContext context, TestSingleplayerContext world, int x, int z, int above, String angle, String name) {
		world.getServer().runOnServer(server -> {
			int y = server.overworld().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
			run(server, "tp @a " + x + " " + (y + above) + " " + z + " " + angle);
		});
		context.waitTicks(80);
		context.takeScreenshot(name);
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
