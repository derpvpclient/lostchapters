package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import java.nio.file.Files;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/**
 * Dungeons mit Stockwerken: -Ptest=floorsbuild baut die vier Vorlagen, -Ptest=floors setzt sie ein, prüft die Wege
 * und macht Bilder jeder Etage. -Ptest=floorsmobs lässt jede Art Prüfungsspawner anlaufen, -Ptest=floorsworld sucht alle vier in der echten Welt.
 * Ergebnis in floors*-result.txt.
 */
final class FloorDungeonCheck {
	private FloorDungeonCheck() {}

	/** Name, Spawner, Truhen, Tresore, dann je Bild: x, y, z, Blickrichtung, Neigung. */
	private record Dungeon(String name, int spawners, int chests, int vaults, int[] door, double[][] views) {}

	private static final Dungeon[] ALL = {
		new Dungeon("ruined_watchtower", 4, 4, 0, new int[] {8, 4, 14}, new double[][] {{12.5, 4, 5.5, 45, 10}, {12.5, 10, 11.5, 135, 10}, {12.5, 16, 5.5, 45, 5}, {12.5, 22, 11.5, 135, 10}, {4.5, 28, 11.5, 215, 15}}),
		new Dungeon("flooded_cistern", 6, 5, 1, new int[] {3, 26, 7}, new double[][] {{8.5, 18, 19.5, 215, 5}, {4.5, 10, 14.5, 245, 10}, {15.5, 2, 19.5, 160, 10}}),
		new Dungeon("frost_crypt", 8, 6, 1, new int[] {13, 23, 26}, new double[][] {{13.5, 15, 16.5, 180, 5}, {24.5, 8, 15.5, 90, 5}, {17.5, 1, 23.5, 155, 5}}),
		new Dungeon("ember_forge", 10, 7, 1, new int[] {13, 32, 19}, new double[][] {{18.5, 24, 16.5, 120, 10}, {19.5, 17, 19.5, 140, 10}, {21.5, 10, 18.5, 145, 5}, {4.5, 3, 16.5, 235, 10}}),
	};

	static void build(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				run(server, "gamerule spawn_mobs false");
				run(server, "forceload add 0 0 64 64");
			});
			context.waitTicks(40);
			world.getServer().runOnServer(server -> FloorDungeons.watchtower(server, FloorDungeons.TOWER));
			world.getServer().runOnServer(server -> FloorDungeons.cistern(server, FloorDungeons.CISTERN));
			world.getServer().runOnServer(server -> FloorDungeons.frost(server, FloorDungeons.FROST));
			world.getServer().runOnServer(server -> FloorDungeons.forge(server, FloorDungeons.FORGE));
			context.waitTicks(20);
		}
	}

	/** part: "" = Aufbau, Wege und Bilder, "mobs" = Spawner und Schlüssel, "world" = echte Weltgenerierung. */
	static void run(ClientGameTestContext context, String part) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"gamerule spawn_mobs false", "gamerule advance_time false", "gamerule advance_weather false", "time set 6000", "gamemode creative @a", "difficulty normal"}) run(server, c);
			});
			for (int i = 0; i < ALL.length && !part.equals("world"); i++) {
				Dungeon d = ALL[i];
				int ox = 100 + i * 64, oy = 120;
				world.getServer().runOnServer(server -> {
					run(server, "forceload add " + ox + " 0 " + (ox + 30) + " 30");
					run(server, "tp @a " + (ox + 13) + " 170 13");
				});
				context.waitTicks(40);
				world.getServer().runOnServer(server -> run(server, "place template lostchapters:" + d.name + " " + ox + " " + oy + " 0"));
				context.waitTicks(60);
				BlockPos o = new BlockPos(ox, oy, 0);
				Map<String, BlockPos> kinds = new TreeMap<>();
				world.getServer().runOnServer(server -> {
					var level = server.overworld();
					int spawners = 0, chests = 0, vaults = 0;
					for (BlockPos p : BlockPos.betweenClosed(o, o.offset(27, 42, 27))) {
						var s = level.getBlockState(p);
						if (s.is(Blocks.TRIAL_SPAWNER)) {
							spawners++;
							var m = java.util.regex.Pattern.compile("lostchapters:dungeon/(\\w+)").matcher(level.getBlockEntity(p).saveWithoutMetadata(level.registryAccess()).toString());
							if (m.find()) kinds.putIfAbsent(m.group(1), p.immutable());
							else out.append("FEHLER Spawner ohne Konfiguration ").append(p.subtract(o)).append('\n');
							if (!level.getBlockState(p.above()).isAir()) out.append("FEHLER Spawner zugebaut ").append(p.subtract(o)).append('\n');
						} else if (s.is(Blocks.CHEST)) {
							chests++;
							if (level.getBlockState(p.above()).isRedstoneConductor(level, p.above())) out.append("FEHLER Truhe blockiert ").append(p.subtract(o)).append('\n');
						} else if (s.is(Blocks.VAULT)) {
							vaults++;
							out.append("Tresor ").append(level.getBlockEntity(p).saveWithoutMetadata(level.registryAccess())).append('\n');
						}
					}
					out.append(d.name).append(": Spawner ").append(spawners).append('/').append(d.spawners).append(", Truhen ").append(chests).append('/').append(d.chests)
						.append(", Tresor ").append(vaults).append('/').append(d.vaults).append('\n');
				});
				world.getServer().runOnServer(server -> reach(server, o, d, out));
				context.runOnClient(client -> {
					if (!client.gui.hud.isHidden()) client.gui.hud.toggle();
				});
				for (int v = 0; v < d.views.length && part.isEmpty(); v++) {
					double[] c = d.views[v];
					world.getServer().runOnServer(server -> run(server, "tp @a " + (ox + c[0]) + " " + (oy + c[1]) + " " + c[2] + " " + c[3] + " " + c[4]));
					context.waitTicks(25);
					context.takeScreenshot("floors-" + d.name + "-" + (v + 1));
				}
				if (part.isEmpty()) continue;
				// Jede Art Spawner läuft bei einem Spieler an und bringt ihre Gegner.
				world.getServer().runOnServer(server -> {
					run(server, "gamerule spawn_mobs true");
					run(server, "gamemode survival @a");
					run(server, "effect give @a resistance infinite 4 true");
					run(server, "effect give @a fire_resistance infinite 0 true");
				});
				for (var e : kinds.entrySet()) {
					BlockPos p = e.getValue();
					world.getServer().runOnServer(server -> run(server, "tp @a " + (p.getX() + 0.5) + " " + (p.getY() + 1) + " " + (p.getZ() + 0.5)));
					context.waitTicks(100);
					world.getServer().runOnServer(server -> {
						Map<String, Integer> mobs = new TreeMap<>();
						for (Mob m : server.overworld().getEntitiesOfClass(Mob.class, new AABB(p).inflate(14, 4, 14))) {
							if (m instanceof net.minecraft.world.entity.monster.skeleton.AbstractSkeleton && m.getMainHandItem().isEmpty()) out.append("FEHLER unbewaffnet: ").append(m.getType().toShortString()).append('\n');
							mobs.merge(m.getType().toShortString() + " " + (int) m.getMaxHealth() + " LP " + m.getMainHandItem().getItem(), 1, Integer::sum);
						}
						out.append(mobs.isEmpty() ? "FEHLER keine Gegner: " : "  ").append(e.getKey()).append(' ').append(mobs).append('\n');
						run(server, "kill @e[type=!player,type=!armor_stand]");
					});
				}
				world.getServer().runOnServer(server -> run(server, "gamemode creative @a"));
			}
			// Schlüssel aus dem Spawner muss genau dem Schlüssel des Tresors gleichen.
			if (part.equals("mobs")) world.getServer().runOnServer(server -> {
				var level = server.overworld();
				for (String n : new String[] {"cistern", "frost", "forge"}) {
					var table = server.reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Ids.of("spawners/dungeon/key_" + n)));
					var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.EMPTY);
					var key = new net.minecraft.world.item.ItemStack(de.derpvpclient.lostchapters.dungeon.Dungeons.DUNGEON_KEY);
					key.set(net.minecraft.core.component.DataComponents.ITEM_NAME, net.minecraft.network.chat.Component.translatable("item.lostchapters.dungeon_key." + n));
					boolean same = table.getRandomItems(params).stream().anyMatch(s -> net.minecraft.world.item.ItemStack.isSameItemSameComponents(s, key));
					out.append(same ? "Schlüssel passt: " : "FEHLER Schlüssel passt nicht: ").append(n).append(" (").append(key.getHoverName().getString()).append(")\n");
				}
			});
			// Echte Weltgenerierung.
			for (Dungeon d : part.equals("world") ? ALL : new Dungeon[0]) {
				int[] at = world.getServer().computeOnServer(server -> {
					var level = server.overworld();
					var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Ids.of(d.name)));
					var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder), new BlockPos(2000, 0, 2000), 100, false);
					if (found == null) return null;
					BlockPos p = found.getFirst();
					var start = level.structureManager().getStartForStructure(holder.value(), level.getChunk(p));
					if (start == null || start.getPieces().isEmpty()) return null;
					var box = start.getPieces().get(0).getBoundingBox();
					return new int[] {box.getCenter().getX(), box.maxY(), box.getCenter().getZ(), (int) Math.hypot(p.getX() - 2000, p.getZ() - 2000)};
				});
				if (at == null) {
					out.append("FEHLER nicht gefunden: ").append(d.name).append('\n');
					continue;
				}
				out.append("In der Welt: ").append(d.name).append(" bei ").append(at[0]).append(' ').append(at[2]).append(", Entfernung ").append(at[3]).append('\n');
				world.getServer().runOnServer(server -> run(server, "gamemode spectator @a"));
				world.getServer().runOnServer(server -> run(server, "tp @a " + (at[0] + 20) + " " + (at[1] + 6) + " " + (at[2] + 24) + " 140 28"));
				context.waitTicks(160);
				context.takeScreenshot("floors-" + d.name + "-world");
			}
		}
		try {
			Files.writeString(FabricLoader.getInstance().getGameDir().resolve("floors" + part + "-result.txt"), out);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	/** Läuft vom Eingang zu Fuß los (eine Stufe hoch oder runter) und prüft, dass jede Truhe, jeder Spawner und der Tresor erreichbar ist. */
	private static void reach(MinecraftServer server, BlockPos o, Dungeon d, StringBuilder out) {
		var level = server.overworld();
		java.util.function.Predicate<BlockPos> free = p -> {
			var s = level.getBlockState(p);
			var shape = s.getCollisionShape(level, p);
			return !s.is(Blocks.LAVA) && !s.is(Blocks.FIRE) && (shape.isEmpty() || shape.max(net.minecraft.core.Direction.Axis.Y) < 0.2);
		};
		java.util.function.Predicate<BlockPos> stand = p -> free.test(p) && free.test(p.above()) && !free.test(p.below()) && !level.getBlockState(p.below()).is(Blocks.LAVA)
			|| level.getBlockState(p).is(Blocks.WATER) && free.test(p.above());
		java.util.Set<BlockPos> seen = new java.util.HashSet<>();
		java.util.ArrayDeque<BlockPos> todo = new java.util.ArrayDeque<>();
		BlockPos door = o.offset(d.door[0], d.door[1], d.door[2]);
		if (!stand.test(door)) out.append("FEHLER Eingang versperrt\n");
		seen.add(door);
		todo.add(door);
		while (!todo.isEmpty()) {
			BlockPos p = todo.poll();
			for (var dir : net.minecraft.core.Direction.Plane.HORIZONTAL) for (int dy = -1; dy <= 1; dy++) {
				BlockPos q = p.relative(dir).above(dy);
				if (q.getX() < o.getX() || q.getZ() < o.getZ() || q.getX() > o.getX() + 26 || q.getZ() > o.getZ() + 26 || !stand.test(q)) continue;
				if (dy == 1 && !free.test(p.above(2)) || dy == -1 && !free.test(q.above(2))) continue;
				if (seen.add(q)) todo.add(q);
			}
		}
		for (BlockPos p : BlockPos.betweenClosed(o, o.offset(27, 42, 27))) {
			var s = level.getBlockState(p);
			if (!s.is(Blocks.TRIAL_SPAWNER) && !s.is(Blocks.CHEST) && !s.is(Blocks.VAULT)) continue;
			if (net.minecraft.core.Direction.Plane.HORIZONTAL.stream().noneMatch(dir -> seen.contains(p.relative(dir)))) out.append("FEHLER nicht erreichbar: ").append(s.getBlock()).append(' ').append(p.subtract(o)).append('\n');
		}
		out.append("  begehbare Felder: ").append(seen.size()).append('\n');
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
	}
}
