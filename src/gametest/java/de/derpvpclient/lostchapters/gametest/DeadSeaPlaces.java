package de.derpvpclient.lostchapters.gametest;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks;
import de.derpvpclient.lostchapters.deadsea.entity.PickledPiglin;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Spieltest "nether-places": sucht die drei Orte in einer echten Welt, zählt ihre wichtigsten Teile und macht Bilder. Danach dürfen Wesen spawnen. */
final class DeadSeaPlaces {
	private DeadSeaPlaces() {}

	static void run(ClientGameTestContext context) {
		StringBuilder out = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(40);
			context.getInput().pressKey(o -> o.keyToggleGui);
			var server = world.getServer();
			server.runOnServer(s -> StormCheck.run(s, "gamerule spawn_mobs false", "difficulty normal", "gamemode spectator @a"));
			for (String name : new String[] {"great_carcass", "salt_harbor", "saltworks"}) {
				long start = System.nanoTime();
				BlockPos at = server.computeOnServer(s -> {
					ServerLevel nether = s.getLevel(Level.NETHER);
					var hit = nether.getChunkSource().getGenerator().findNearestMapStructure(nether,
						HolderSet.direct(nether.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOrThrow(ResourceKey.create(Registries.STRUCTURE, Ids.of(name)))), BlockPos.ZERO, 40, false);
					return hit == null ? null : hit.getFirst();
				});
				out.append(name).append(" bei ").append(at).append(", Suche ").append((System.nanoTime() - start) / 1000000).append(" ms\n");
				if (at == null) continue;
				int x = at.getX() + 8, z = at.getZ() + 8;
				server.runOnServer(s -> StormCheck.run(s, "execute in the_nether run tp @a " + x + " 60 " + z + " 0 40"));
				context.waitTicks(200);
				int[] floor = new int[1];
				server.runOnServer(s -> {
					ServerLevel nether = s.getLevel(Level.NETHER);
					Map<String, Integer> found = new TreeMap<>();
					int bottom = 0;
					for (int dx = -46; dx <= 46; dx++) for (int dz = -46; dz <= 46; dz++) for (int y = 25; y < 90; y++) {
						var b = nether.getBlockState(new BlockPos(x + dx, y, z + dz));
						if (b.is(DeadSeaBlocks.PETRIFIED_HEART)) bottom = y;
						if (!b.isAir() && !b.is(Blocks.NETHERRACK)) found.merge(BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath(), 1, Integer::sum);
					}
					for (int y = 70; y > 30 && bottom == 0; y--) if (nether.getBlockState(new BlockPos(x + 1, y, z + 9)).is(DeadSeaBlocks.SALT_CRUST)) bottom = y + 1;
					floor[0] = bottom == 0 ? 40 : bottom;
					out.append("  Boden y ").append(floor[0]).append(", Piglins ").append(nether.getEntitiesOfClass(PickledPiglin.class, new AABB(at).inflate(60)).size()).append("\n  ").append(found).append('\n');
				});
				int y = floor[0];
				String[] views = {(x + 30) + " " + (y + 20) + " " + (z + 30) + " 135 32", (x - 30) + " " + (y + 14) + " " + (z + 26) + " 230 24", x + " " + (y + 7) + " " + (z - 34) + " 0 12", (x + 6) + " " + (y + 2) + " " + (z + 8) + " 150 -8"};
				for (int i = 0; i < views.length; i++) DeadSeaCheck.shot(context, world, "nether-" + name + "-" + i, views[i]);
			}
			// Natürliche Spawns: ein paar Sekunden lang zählen, was von selbst erscheint.
			server.runOnServer(s -> StormCheck.run(s, "gamerule spawn_mobs true", "gamemode creative @a"));
			context.waitTicks(300);
			server.runOnServer(s -> {
				Map<String, Integer> mobs = new TreeMap<>();
				ServerLevel nether = s.getLevel(Level.NETHER);
				nether.getEntitiesOfClass(Mob.class, new AABB(s.getPlayerList().getPlayers().getFirst().blockPosition()).inflate(128)).forEach(m -> mobs.merge(BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath(), 1, Integer::sum));
				out.append("Wesen nach 15 s: ").append(mobs).append('\n');
			});
		}
		StormCheck.write("nether-places.txt", out);
	}
}
