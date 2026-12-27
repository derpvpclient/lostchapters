package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

/** Baut die drei verlassenen Windmühlen als Vorlagen (Test weather-millbuild) und sucht sie in der Welt (weather-mill). */
final class WeatherMill {
	private WeatherMill() {}

	/** Baustoffe einer Mühle: Sockel und Wand als Mischung, Holz als Name, ground liegt vor der Tür. */
	private record Kind(String name, String base, String wall, String wood, String log, String extra) {}

	private static final Kind[] KINDS = {
		new Kind("windmill_meadow", "cobblestone*5 mossy_cobblestone*3 stone*1", "calcite*9 diorite*1 birch_planks*1", "spruce", "stripped_spruce_log", "moss_carpet"),
		new Kind("windmill_desert", "smooth_sandstone*4 cut_sandstone*2 sandstone*2", "sandstone*5 smooth_sandstone*6", "acacia", "stripped_acacia_log", "dead_bush"),
		new Kind("windmill_snow", "stone_bricks*4 cracked_stone_bricks*2 cobblestone*2", "spruce_planks*7 stripped_spruce_wood*2", "dark_oak", "stripped_dark_oak_log", "snow[layers=2]")};
	private static final int C = 6;

	private static double radius(int y) {
		return 4.6 - y * 0.125;
	}

	/** 13 x 17 x 13. Der Boden liegt bei y=0, die Tür im Osten, die Flügel drehen sich im Süden. */
	private static void mill(MinecraftServer server, BlockPos origin, Kind k, long seed) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(13, 17, 13), seed);
		b.fill(0, 1, 0, 12, 16, 12, "air");
		// Ecken bleiben, wie das Gelände ist.
		b.fill(0, 0, 0, 12, 0, 12, "structure_void");
		String planks = k.wood + "_planks", slab = k.wood + "_slab";
		for (int x = 0; x <= 12; x++) for (int z = 0; z <= 12; z++) {
			double d = Math.hypot(x - C, z - C);
			for (int y = 0; y <= 11; y++) {
				double r = radius(y);
				if (d > r) continue;
				boolean wall = d > r - 1;
				if (y == 0) b.set(x, y, z, wall ? b.pick(k.base) : b.chance(0.2) ? "coarse_dirt" : planks);
				else if (wall) {
					// Nach oben hin bröckelt der Putz, einzelne Löcher sind schon durch.
					if (y < 5 || !b.chance(0.05)) b.set(x, y, z, y <= 2 ? b.pick(k.base) : y == 4 || y == 8 ? k.log + (Math.abs(x - C) > Math.abs(z - C) ? "[axis=z]" : "[axis=x]") : b.pick(k.wall));
				} else if ((y == 4 || y == 8) && !b.chance(y == 4 ? 0.12 : 0.06)) b.set(x, y, z, planks);
			}
			// Haube aus Holz.
			for (int i = 0; i < 4; i++) if (d <= new double[] {4.0, 3.2, 2.0, 0.9}[i] && d > new double[] {2.6, 1.7, 0.8, -1}[i]) b.set(x, 12 + i, z, i == 0 && d > 3.4 ? slab + "[type=top]" : planks);
		}
		// Königswelle mit Leiter, oben die Flügelwelle.
		b.fill(C, 1, C, C, 11, C, k.log + "[axis=y]");
		b.fill(C, 1, C + 1, C, 9, C + 1, "ladder[facing=south]");
		b.fill(C, 10, C + 1, C, 10, C + 3, k.log + "[axis=z]");
		b.set(C, 10, C + 4, "lostchapters:windmill_sails[facing=south]");
		// Tür im Osten, kleine Fenster ringsum.
		b.fill(9, 1, C, 11, 2, C, "air");
		b.set(10, 1, C, k.wood + "_door[facing=west,half=lower,open=true]");
		b.set(10, 2, C, k.wood + "_door[facing=west,half=upper,open=true]");
		b.fill(1, 2, C, 3, 2, C, "air");
		for (int[] w : new int[][] {{C, 6, 2}, {2, 6, C}, {10, 6, C}, {C, 10, 3}}) b.set(w[0], w[1], w[2], "air");
		// Unten Mehlkammer, darüber der Mahlboden, ganz oben die Truhe des Müllers.
		b.set(4, 1, 4, "hay_block[axis=y]");
		b.set(5, 1, 3, "hay_block[axis=x]");
		b.set(4, 2, 4, "hay_block[axis=z]");
		b.set(8, 1, 4, "composter[level=3]");
		b.set(4, 1, 8, "barrel[facing=up]");
		b.set(8, 1, 8, "cobweb");
		b.fill(4, 4, 5, 4, 4, 6, planks);
		b.set(4, 5, 6, "smooth_stone");
		b.set(4, 6, 6, "smooth_stone_slab[type=bottom]");
		b.set(8, 4, 5, planks);
		b.set(8, 5, 5, "barrel[facing=up]");
		b.set(5, 7, 4, "cobweb");
		b.set(7, 4, 8, planks);
		b.set(7, 5, 8, "hay_block[axis=y]");
		b.fill(5, 8, 5, 5, 8, 6, planks);
		b.set(5, 9, 5, CoastStructures.chest("south", "windmill"));
		b.set(7, 11, 5, "cobweb");
		b.set(8, 8, 6, planks);
		b.set(8, 9, 6, "decorated_pot");
		b.set(11, 1, 5, k.extra);
		b.set(3, 1, 1, k.extra);
		b.save(k.name);
	}

	static void build(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(20);
			world.getServer().runOnServer(server -> StormCheck.run(server, "gamerule spawn_mobs false", "time set 4000", "forceload add 0 0 80 30", "gamemode spectator @a", "tp @a 30 -50 38 180 5"));
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				for (int i = 0; i < KINDS.length; i++) mill(server, new BlockPos(i * 24, -61, 0), KINDS[i], 51 + i);
			});
			context.getInput().pressKey(o -> o.keyToggleGui);
			context.waitTicks(40);
			context.takeScreenshot("weather-mill-1");
			world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a 15 -59 2 75 10"));
			context.waitTicks(10);
			context.takeScreenshot("weather-mill-2-door");
			world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a 7.8 -52 8.4 150 22"));
			context.waitTicks(10);
			context.takeScreenshot("weather-mill-3-top");
		}
	}

	/** Sucht jede Mühle in einer normalen Welt, schaut in die Truhe und macht ein Bild. */
	static void find(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(20);
			context.getInput().pressKey(o -> o.keyToggleGui);
			world.getServer().runOnServer(server -> StormCheck.run(server, "time set 4000", "gamerule advance_time false", "gamerule advance_weather false", "weather clear", "gamerule spawn_mobs false", "gamemode spectator @a"));
			for (Kind k : KINDS) {
				BlockPos at = world.getServer().computeOnServer(server -> {
					ServerLevel level = server.overworld();
					var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath("lostchapters", k.name)));
					var hit = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder), BlockPos.ZERO, 60, false);
					return hit == null ? null : hit.getFirst();
				});
				WeatherCheck.check(at != null, k.name + " bei " + at);
				if (at == null) continue;
				world.getServer().runOnServer(server -> StormCheck.run(server, "tp @a " + at.getX() + " 200 " + at.getZ()));
				context.waitTicks(160);
				BlockPos sails = world.getServer().computeOnServer(server -> {
					ServerLevel level = server.overworld();
					for (BlockPos p : BlockPos.betweenClosed(at.getX() - 16, 60, at.getZ() - 16, at.getX() + 30, 260, at.getZ() + 30)) {
						if (level.getBlockEntity(p) instanceof RandomizableContainerBlockEntity c && c.getLootTable() != null && c.getLootTable().identifier().getPath().equals("chests/windmill")) {
							c.unpackLootTable(null);
							StringBuilder out = new StringBuilder();
							for (int i = 0; i < c.getContainerSize(); i++) if (!c.getItem(i).isEmpty()) out.append(c.getItem(i)).append(", ");
							WeatherCheck.check(!out.isEmpty(), "Truhe: " + out);
						}
					}
					for (BlockPos p : BlockPos.betweenClosed(at.getX() - 16, 60, at.getZ() - 16, at.getX() + 30, 260, at.getZ() + 30)) if (level.getBlockState(p).is(WeatherBlocks.WINDMILL_SAILS)) return p.immutable();
					return null;
				});
				WeatherCheck.check(sails != null, "Flügel bei " + sails);
				if (sails == null) continue;
				world.getServer().runOnServer(server -> {
					var state = server.overworld().getBlockState(sails);
					var f = state.getValue(de.derpvpclient.lostchapters.weather.block.WindmillSailsBlock.FACING);
					int x = sails.getX() + f.getStepX() * 20 + f.getStepZ() * 12, z = sails.getZ() + f.getStepZ() * 20 + f.getStepX() * 12;
					StormCheck.run(server, "tp @a " + x + " " + (sails.getY() + 2) + " " + z + " facing " + sails.getX() + " " + (sails.getY() - 2) + " " + sails.getZ());
				});
				context.waitTicks(60);
				context.takeScreenshot("weather-" + k.name);
			}
		}
	}
}
