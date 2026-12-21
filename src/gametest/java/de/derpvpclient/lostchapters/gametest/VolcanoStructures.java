package de.derpvpclient.lostchapters.gametest;

import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;

/**
 * Bauwerke der Vulkaninseln. Baut sie mit den Werkzeugen der Küsten-Bauwerke und speichert sie als Vorlagen.
 * Bauen: ./gradlew runClientGameTest -Ptest=volcanostructures
 */
final class VolcanoStructures {
	private VolcanoStructures() {}

	private static final String BRICKS = "lostchapters:basalt_bricks*8 lostchapters:chiseled_basalt_bricks*1 minecraft:polished_basalt[axis=y]*2";
	private static final String PLANKS = "lostchapters:ember_planks*6 minecraft:coal_block*1";
	private static final String LOG = "lostchapters:ember_log";

	/** 15 x 9 x 11, Boden bei y=1. Abgebrannte Forscherstation am schwarzen Strand: Hütte auf Stelzen, Zelt, Lagerfeuer, der Forscher selbst. */
	static void researchStation(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(15, 9, 11), 31);
		b.fill(0, 0, 0, 14, 0, 10, "lostchapters:black_sand");
		// Hütte auf Stelzen.
		for (int[] c : new int[][] {{1, 1}, {7, 1}, {1, 7}, {7, 7}}) b.fill(c[0], 1, c[1], c[0], 5, c[1], LOG);
		b.mix(1, 2, 1, 7, 2, 7, PLANKS);
		b.mix(1, 3, 1, 7, 5, 1, PLANKS);
		b.mix(1, 3, 7, 7, 5, 7, PLANKS);
		b.mix(1, 3, 2, 1, 5, 6, PLANKS);
		b.mix(7, 3, 2, 7, 5, 6, PLANKS);
		b.mix(1, 6, 1, 7, 6, 7, "lostchapters:ember_slab*5 air*2 minecraft:coal_block*1");
		// Brandlöcher und Asche.
		ruin(b, 1, 3, 1, 7, 6, 7, 0.12);
		b.fill(2, 3, 2, 6, 5, 6, "air");
		b.set(4, 3, 7, "air");
		b.set(4, 4, 7, "air");
		b.fill(4, 1, 8, 4, 2, 8, "lostchapters:ember_stairs[facing=north]");
		b.set(4, 1, 9, "lostchapters:ember_stairs[facing=north]");
		b.set(2, 3, 2, CoastStructures.chest("south", "research_station"));
		b.set(6, 3, 2, "lectern[facing=south]");
		b.set(2, 3, 6, "brewing_stand");
		b.set(6, 3, 6, "barrel[facing=up]");
		b.set(4, 5, 4, "lantern[hanging=true]");
		b.set(3, 3, 4, "lostchapters:volcanic_ash");
		// Zelt und Lagerfeuer.
		b.fill(10, 1, 2, 13, 1, 2, "white_wool");
		b.fill(10, 2, 3, 13, 2, 3, "white_wool");
		b.fill(10, 1, 4, 13, 1, 4, "white_wool");
		b.set(11, 1, 7, "campfire[lit=false]");
		b.set(12, 1, 8, "lostchapters:ember_slab");
		// Der verkohlte Forscher wartet noch vor seiner Hütte.
		b.summon("lostchapters:charred_zombie", 9.5, 1, 6.5, "{PersistenceRequired:1b,CustomName:{translate:\"entity.lostchapters.charred_explorer\"},equipment:{head:{id:\"leather_helmet\"}}}");
		b.save("research_station");
	}

	/** 11 x 16 x 11, Oberfläche bei y=10. Schwefelmine: Förderturm aus Glutholz, Schacht mit Leiter, unten ein Stollen mit Schwefeladern. */
	static void sulfurMine(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(11, 16, 11), 32);
		b.mix(0, 0, 0, 10, 9, 10, "minecraft:basalt[axis=y]*6 minecraft:tuff*2 lostchapters:basalt_sulfur_ore*1");
		// Schacht.
		b.fill(4, 1, 4, 6, 10, 6, "air");
		b.fill(4, 1, 3, 6, 10, 3, "lostchapters:basalt_bricks");
		b.fill(5, 1, 4, 5, 10, 4, "ladder[facing=south]");
		// Stollen nach Osten und Westen.
		b.fill(1, 1, 4, 9, 3, 6, "air");
		b.fill(1, 0, 4, 9, 0, 6, "minecraft:tuff");
		b.fill(1, 1, 5, 9, 1, 5, "rail[shape=east_west]");
		for (int x : new int[] {2, 8}) {
			b.fill(x, 1, 4, x, 3, 4, LOG);
			b.fill(x, 1, 6, x, 3, 6, LOG);
			b.fill(x, 3, 4, x, 3, 6, LOG + "[axis=z]");
		}
		b.mix(1, 1, 3, 9, 3, 3, "lostchapters:basalt_sulfur_ore*2 minecraft:basalt[axis=y]*3");
		b.mix(1, 1, 7, 9, 3, 7, "lostchapters:basalt_sulfur_ore*2 minecraft:basalt[axis=y]*3");
		b.summon("chest_minecart", 1.5, 1, 5.5, "{LootTable:\"lostchapters:chests/sulfur_mine\"}");
		b.set(9, 1, 4, "lantern");
		b.set(9, 2, 6, "lostchapters:ember_wall_torch[facing=north]");
		// Förderturm.
		for (int[] c : new int[][] {{3, 3}, {7, 3}, {3, 7}, {7, 7}}) b.fill(c[0], 10, c[1], c[0], 14, c[1], LOG);
		b.fill(3, 15, 3, 7, 15, 7, "lostchapters:ember_slab");
		b.fill(4, 15, 4, 6, 15, 6, "air");
		b.set(5, 14, 5, "chain");
		b.set(5, 13, 5, "lantern[hanging=true]");
		b.fill(2, 10, 2, 8, 10, 2, "lostchapters:ember_fence");
		b.save("sulfur_mine");
	}

	/** 19 x 11 x 19, Boden bei y=2. Kratertempel: verfallener Basalt-Tempel mit Säulen, Lavabecken und einem Altar in der Mitte. */
	static void craterTemple(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(19, 11, 19), 33);
		b.mix(0, 0, 0, 18, 1, 18, "minecraft:basalt[axis=y]*3 lostchapters:volcanic_ash*1");
		b.mix(1, 2, 1, 17, 2, 17, BRICKS);
		// Stufen auf allen Seiten.
		b.fill(0, 2, 0, 18, 2, 0, "lostchapters:basalt_brick_stairs[facing=south]");
		b.fill(0, 2, 18, 18, 2, 18, "lostchapters:basalt_brick_stairs[facing=north]");
		b.fill(0, 2, 1, 0, 2, 17, "lostchapters:basalt_brick_stairs[facing=east]");
		b.fill(18, 2, 1, 18, 2, 17, "lostchapters:basalt_brick_stairs[facing=west]");
		// Säulenring.
		for (int i = 0; i < 12; i++) {
			double a = i * Math.PI / 6;
			int x = 9 + (int) Math.round(Math.cos(a) * 7), z = 9 + (int) Math.round(Math.sin(a) * 7);
			int h = 4 + (i * 5 % 4);
			b.fill(x, 3, z, x, 3 + h, z, "minecraft:polished_basalt[axis=y]");
			if (h >= 6) b.set(x, 4 + h, z, "lostchapters:chiseled_basalt_bricks");
		}
		ruin(b, 1, 3, 1, 17, 10, 17, 0.15);
		// Lavabecken an den vier Ecken des Altars.
		for (int[] c : new int[][] {{6, 6}, {12, 6}, {6, 12}, {12, 12}}) {
			b.set(c[0], 2, c[1], "lava");
			b.set(c[0], 1, c[1], "magma_block");
		}
		// Altar.
		b.fill(8, 3, 8, 10, 3, 10, "lostchapters:chiseled_basalt_bricks");
		b.set(9, 4, 9, "lostchapters:obsidian_glass");
		b.set(9, 5, 9, "lostchapters:ember_torch");
		b.set(9, 3, 11, CoastStructures.chest("south", "crater_temple"));
		b.set(9, 3, 7, "lostchapters:basalt_brick_stairs[facing=south]");
		b.save("crater_temple");
	}

	static void build(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				run(server, "gamerule spawn_mobs false");
				run(server, "forceload add 0 0 80 40");
			});
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				researchStation(server, new BlockPos(0, -40, 0));
				sulfurMine(server, new BlockPos(20, -40, 0));
				craterTemple(server, new BlockPos(40, -40, 0));
			});
			context.waitTicks(20);
		}
	}

	/** Verfall: einzelne Blöcke fehlen. */
	private static void ruin(CoastStructures b, int x1, int y1, int z1, int x2, int y2, int z2, double chance) {
		for (int x = x1; x <= x2; x++) for (int y = y1; y <= y2; y++) for (int z = z1; z <= z2; z++) if (b.chance(chance)) b.set(x, y, z, "air");
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
