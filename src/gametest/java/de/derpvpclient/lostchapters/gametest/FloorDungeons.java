package de.derpvpclient.lostchapters.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;

/**
 * Vier Dungeons mit mehreren Stockwerken, jeder mit eigenem Grundriss. Das Aussehen zeigt die Gefahr:
 * Wachturm (leicht, hinauf), Zisterne (mittel, immer mehr Wasser), Frostgruft (schwer, immer mehr Eis),
 * Glutschmiede (sehr schwer, jede Etage breiter und mit mehr Lava).
 */
final class FloorDungeons {
	private FloorDungeons() {}

	static final BlockPos TOWER = new BlockPos(0, -40, 0), CISTERN = new BlockPos(32, -40, 0), FROST = new BlockPos(0, -40, 32), FORGE = new BlockPos(32, -40, 32);

	// ---------- Verfallener Wachturm: 17 x 36 x 17, Boden y=3, Stockwerke y=3, 9, 15, 21, Dach y=27 ----------

	static void watchtower(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(17, 36, 17), 51);
		String[] wall = {"cobblestone*4 mossy_cobblestone*3 stone_bricks*3", "stone_bricks*7 mossy_stone_bricks*2 cobblestone*1",
			"stone_bricks*5 cracked_stone_bricks*3 mossy_stone_bricks*1", "stone_bricks*4 cracked_stone_bricks*4 andesite*1"};
		String[] floor = {"cobblestone*3 mossy_cobblestone*2 dirt_path*0 gravel*1", "spruce_planks", "spruce_planks*5 dark_oak_planks*2", "dark_oak_planks*5 spruce_planks*2"};
		b.mix(2, 0, 2, 14, 2, 14, "cobblestone*3 mossy_cobblestone*1");
		for (int f = 0; f < 4; f++) {
			int y = 3 + f * 6;
			b.mix(2, y, 2, 14, y + 5, 14, wall[f]);
			b.mix(3, y, 3, 13, y, 13, floor[f].replace(" dirt_path*0", ""));
			b.fill(3, y + 1, 3, 13, y + 5, 13, "air");
			// Deckenbalken und Eckpfosten.
			for (int x : new int[] {5, 11}) b.fill(x, y + 5, 3, x, y + 5, 13, "stripped_spruce_log[axis=z]");
			for (int[] c : new int[][] {{2, 2}, {14, 2}, {2, 14}, {14, 14}}) b.fill(c[0], y, c[1], c[0], y + 5, c[1], "spruce_log");
			// Schießscharten.
			for (int s : new int[] {5, 11}) {
				if (f == 0) continue;
				b.fill(s, y + 2, 2, s, y + 3, 2, "air");
				b.fill(s, y + 2, 14, s, y + 3, 14, "air");
				b.fill(2, y + 2, s, 2, y + 3, s, "air");
				b.fill(14, y + 2, s, 14, y + 3, s, "air");
			}
		}
		// Dach mit überstehendem Wehrgang.
		b.mix(2, 27, 2, 14, 27, 14, "stone_bricks*4 cracked_stone_bricks*3 mossy_stone_bricks*2");
		for (int i = 1; i <= 15; i++) {
			b.set(i, 27, 1, "stone_brick_stairs[facing=south,half=top]");
			b.set(i, 27, 15, "stone_brick_stairs[facing=north,half=top]");
			b.set(1, 27, i, "stone_brick_stairs[facing=east,half=top]");
			b.set(15, 27, i, "stone_brick_stairs[facing=west,half=top]");
			for (int[] c : new int[][] {{i, 1}, {i, 15}, {1, i}, {15, i}}) {
				b.set(c[0], 28, c[1], b.pick("stone_bricks*3 mossy_stone_bricks*2"));
				if (i % 2 == 1) b.set(c[0], 29, c[1], "stone_brick_wall");
			}
		}
		// Treppen, abwechselnd an Nord- und Südwand.
		stairs(b, 10, 9, 3, -1, 0, 6, 2, "cobblestone_stairs", null);
		stairs(b, 6, 15, 12, 1, 0, 6, 2, "spruce_stairs", null);
		stairs(b, 10, 21, 3, -1, 0, 6, 2, "spruce_stairs", null);
		stairs(b, 6, 27, 12, 1, 0, 6, 2, "dark_oak_stairs", null);

		// Erdgeschoss: Vorratslager, noch friedlich.
		b.fill(7, 4, 14, 9, 6, 14, "air");
		b.set(7, 6, 14, "cobblestone_stairs[facing=west,half=top]");
		b.set(9, 6, 14, "cobblestone_stairs[facing=east,half=top]");
		for (int[] p : new int[][] {{13, 4, 13}, {13, 4, 12}, {13, 5, 13}, {12, 4, 13}, {3, 4, 13}}) b.set(p[0], p[1], p[2], "barrel[facing=up]");
		for (int[] p : new int[][] {{3, 4, 9}, {3, 4, 10}, {3, 5, 10}, {4, 4, 10}}) b.set(p[0], p[1], p[2], "hay_block");
		b.set(13, 4, 8, chest("west", "watchtower_low"));
		b.set(8, 8, 8, "lantern[hanging=true]");
		b.set(4, 8, 12, "lantern[hanging=true]");

		// 1. Stock: Schlafraum der Wache.
		for (int z : new int[] {6, 8, 10}) {
			b.set(3, 10, z, "red_bed[facing=west,part=head]");
			b.set(4, 10, z, "red_bed[facing=west,part=foot]");
		}
		b.set(13, 10, 6, "crafting_table");
		b.set(13, 10, 7, "loom");
		b.set(13, 10, 9, chest("west", "watchtower_low"));
		b.fill(7, 10, 7, 9, 10, 9, "red_carpet");
		spawner(b, 8, 10, 8, "watchtower_1");
		b.set(12, 14, 8, "lantern[hanging=true]");
		b.set(4, 14, 4, "cobweb");

		// 2. Stock: Spinnennest, nur eine Laterne.
		for (int x = 3; x <= 13; x++) for (int z = 5; z <= 11; z++) for (int y = 16; y <= 20; y++) {
			boolean edge = x <= 4 || x >= 12 || y >= 19;
			if (b.chance(edge ? 0.22 : 0.04)) b.set(x, y, z, "cobweb");
		}
		spawner(b, 8, 16, 8, "watchtower_2");
		b.set(3, 16, 8, chest("east", "watchtower_low"));
		b.set(13, 16, 12, "bookshelf");
		b.set(13, 17, 12, "bookshelf");
		b.set(4, 20, 8, "lantern[hanging=true]");

		// 3. Stock: Bogenschützen, Zielscheiben und Knochen.
		spawner(b, 5, 22, 8, "watchtower_3");
		spawner(b, 11, 22, 8, "watchtower_3");
		b.set(13, 23, 8, "target");
		b.set(3, 23, 8, "target");
		b.set(8, 22, 5, "fletching_table");
		b.set(8, 22, 10, "skeleton_skull[rotation=6]");
		b.set(12, 22, 11, "bone_block[axis=x]");
		b.set(8, 26, 8, "soul_lantern[hanging=true]");

		// Dach: Alarmglocke und der Schatz des Hauptmanns.
		b.set(8, 28, 4, chest("south", "watchtower_top"));
		b.set(7, 28, 4, "barrel[facing=up]");
		b.set(4, 28, 8, "bell[attachment=floor,facing=east]");
		b.set(12, 28, 12, "campfire[lit=true]");
		// Die Nordostecke ist eingestürzt; das Geröll liegt am Fuß.
		for (int x = 9; x <= 15; x++) for (int z = 1; z <= 7; z++) for (int y = 24; y <= 29; y++)
			if (Math.sqrt(Math.pow(x - 15.5, 2) + Math.pow(y - 30, 2) + Math.pow(z - 0.5, 2)) < 5.6 + (b.chance(0.5) ? 0.7 : 0)) b.set(x, y, z, "air");
		for (int[] r : new int[][] {{15, 3}, {15, 4}, {15, 1}, {13, 1}, {16, 2}, {12, 0}, {16, 5}, {11, 1}}) b.set(r[0], 4, r[1], b.pick("mossy_cobblestone*2 cracked_stone_bricks*2 mossy_stone_brick_slab*2"));
		b.set(15, 5, 3, "cracked_stone_bricks");
		// Ranken an den Außenwänden.
		for (int i = 3; i <= 13; i++) for (int side = 0; side < 4; side++) {
			if (!b.chance(0.3) || side == 1 && i >= 6 && i <= 10) continue;
			int top = b.chance(0.4) ? 22 : 13, bottom = b.chance(0.5) ? 4 : 8;
			for (int y = bottom; y <= top; y++) switch (side) {
				case 0 -> b.set(i, y, 1, "vine[south=true]");
				case 1 -> b.set(i, y, 15, "vine[north=true]");
				case 2 -> b.set(1, y, i, "vine[east=true]");
				default -> b.set(15, y, i, "vine[west=true]");
			}
		}
		b.save("ruined_watchtower");
	}

	// ---------- Überflutete Zisterne: rund, 25 x 34 x 25, Etagen y=17, 9, 1, Gelände y=25 ----------

	static void cistern(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(25, 34, 25), 52);
		int c = 12;
		String[] wall = {"dark_prismarine*5 deepslate_tiles*3 prismarine_bricks*1", "weathered_cut_copper*3 oxidized_cut_copper*4 prismarine_bricks*3", "stone_bricks*4 mossy_stone_bricks*4 tuff_bricks*2"};
		String[] floor = {"dark_prismarine*4 deepslate_tiles*2", "prismarine_bricks*4 oxidized_cut_copper*2", "stone_bricks*3 mossy_stone_bricks*3 mossy_cobblestone*2"};
		String[] column = {"dark_prismarine", "oxidized_copper", "chiseled_stone_bricks"};
		for (int x = 0; x <= 24; x++) for (int z = 0; z <= 24; z++) {
			double d = Math.hypot(x - c, z - c);
			if (d > 11.6) continue;
			for (int f = 0; f < 3; f++) {
				int y = 1 + f * 8;
				b.mix(x, y - 1, z, x, y, z, floor[f]);
				if (d > 10.4) b.mix(x, y + 1, z, x, y + 6, z, wall[f]);
				else b.fill(x, y + 1, z, x, y + 6, z, "air");
			}
			b.mix(x, 24, z, x, 24, z, wall[2]);
			// Unten steht alles unter Wasser bis auf Rundgang und Stege, in der Mitte nur eine Rinne.
			boolean path = Math.abs(x - c) <= 1 || Math.abs(z - c) <= 1;
			if (d < 7.6 && (!path || d < 1.2)) b.set(x, 1, z, "water");
			if (d > 3.6 && d < 5.4 && !path) b.set(x, 9, z, "water");
			// Platz an der Oberfläche.
			if (d <= 5.5) {
				b.set(x, 25, z, b.pick("mossy_cobblestone*3 mossy_stone_bricks*3 stone_bricks*2 grass_block*2"));
				b.fill(x, 26, z, x, 31, z, "air");
			}
		}
		for (int f = 0; f < 3; f++) {
			int y = 1 + f * 8;
			for (int[] p : new int[][] {{7, 0}, {-7, 0}, {0, 7}, {0, -7}, {5, 5}, {5, -5}, {-5, 5}, {-5, -5}}) {
				b.fill(c + p[0], y, c + p[1], c + p[0], y + 6, c + p[1], f == 0 ? "dark_prismarine" : f == 1 ? "oxidized_cut_copper" : "mossy_stone_bricks");
				b.set(c + p[0], y + 4, c + p[1], column[f]);
			}
			for (int[] l : f == 0 ? new int[][] {{4, 12}, {20, 12}, {9, 7}, {15, 7}, {9, 17}, {15, 17}} : new int[][] {{12, 7}, {12, 17}, {5, 9}, {19, 15}})
				b.set(l[0], f == 0 ? 8 : y + 6, l[1], f == 0 ? "sea_lantern" : f == 1 ? "oxidized_copper_lantern[hanging=true]" : "lantern[hanging=true]");
		}
		// Das alte Brunnenrohr läuft durch alle Etagen und ist ganz unten abgebrochen.
		for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
			if (dx == 0 && dz == 0) continue;
			boolean corner = dx != 0 && dz != 0;
			b.fill(c + dx, 6, c + dz, c + dx, 25, c + dz, corner ? "weathered_cut_copper" : "light_blue_stained_glass");
			b.set(c + dx, 26, c + dz, corner ? "mossy_stone_bricks" : "mossy_stone_brick_wall");
			if (corner) b.fill(c + dx, 27, c + dz, c + dx, 28, c + dz, "oak_fence");
			b.set(c + dx, 29, c + dz, "oak_slab");
		}
		b.set(c, 29, c, "oak_planks");
		b.set(c, 28, c, "lantern[hanging=true]");
		b.fill(c, 6, c, c, 25, c, "water");

		// Treppen entlang der Rundwand.
		b.mix(2, 25, 7, 5, 25, 15, "mossy_stone_bricks*2 stone_bricks*2 mossy_cobblestone*1");
		b.fill(2, 26, 6, 5, 29, 12, "air");
		stairs(b, 3, 25, 8, 0, 1, 8, 2, "mossy_stone_brick_stairs", null);
		for (int z = 8; z <= 12; z++) {
			b.set(2, 26, z, "mossy_stone_brick_wall");
			b.set(5, 26, z, "mossy_stone_brick_wall");
		}
		b.fill(2, 26, 12, 5, 26, 12, "mossy_stone_bricks");
		stairs(b, 16, 17, 3, -1, 0, 8, 2, "weathered_cut_copper_stairs", null);
		stairs(b, 8, 9, 20, 1, 0, 8, 2, "dark_prismarine_stairs", null);

		// Etage 1: trocken, bemoost.
		b.set(20, 18, 9, chest("west", "cistern_1"));
		b.set(9, 18, 20, "decorated_pot");
		b.set(10, 18, 21, "decorated_pot");
		for (int x = 3; x <= 21; x++) for (int z = 6; z <= 20; z++)
			if (Math.hypot(x - c, z - c) < 9.5 && Math.hypot(x - c, z - c) > 3 && x > 5 && b.chance(0.12)) b.set(x, 18, z, "moss_carpet");
		spawner(b, 12, 18, 16, "cistern_1");

		// Etage 2: Kupferwerk, das Wasser kommt.
		spawner(b, 17, 10, 12, "cistern_2");
		spawner(b, 7, 10, 12, "cistern_2");
		b.set(3, 10, 9, chest("east", "cistern_2"));
		b.set(21, 10, 15, chest("west", "cistern_2"));
		for (int x : new int[] {10, 14}) b.set(x, 10, 21, "oxidized_copper_grate");
		b.set(20, 10, 8, "cauldron");

		// Etage 3: überflutet, dunkel, Tresor am Nordrand.
		spawner(b, 12, 2, 6, "cistern_3");
		spawner(b, 6, 2, 12, "cistern_3");
		spawner(b, 18, 2, 12, "cistern_3");
		vault(b, 12, 2, 3, "south", "cistern");
		b.set(11, 2, 2, "sea_lantern");
		b.set(13, 2, 2, "sea_lantern");
		b.set(3, 2, 15, chest("east", "cistern_3"));
		b.set(21, 2, 15, chest("west", "cistern_3"));
		b.save("flooded_cistern");
	}

	// ---------- Frostgruft: Kreuz aus zwei Hallen über einem Saal, 27 x 31 x 27, Etagen y=14, 7, 0, Gelände y=22 ----------

	static void frost(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(27, 31, 27), 53);
		hall(b, 1, 25, 1, 25, 0, 6, "deepslate_tiles*5 cracked_deepslate_tiles*1", "polished_deepslate", "blue_ice", 0.1);
		hall(b, 1, 25, 8, 18, 7, 13, "deepslate_bricks*5 cracked_deepslate_bricks*1", "deepslate_tiles", "packed_ice", 0.35);
		hall(b, 8, 18, 1, 25, 14, 20, "stone_bricks*5 cracked_stone_bricks*1", "stone_bricks*4 polished_andesite*1", "snow_block", 0.75);

		// Etage 1: verschneite Kapelle mit Bänken.
		for (int z = 4; z <= 16; z += 3) for (int x : new int[] {11, 12, 14, 15}) b.set(x, 15, z, "spruce_stairs[facing=south]");
		for (int z : new int[] {2, 7, 20, 24}) for (int x : new int[] {8, 18}) b.fill(x, 15, z, x, 19, z, "stripped_spruce_log");
		for (int z : new int[] {5, 12}) b.set(13, 19, z, "lantern[hanging=true]");
		b.set(17, 15, 2, chest("south", "frost_1"));
		b.set(10, 15, 24, chest("north", "frost_1"));
		b.fill(12, 15, 1, 14, 15, 1, "polished_andesite");
		b.set(13, 16, 1, "candle[candles=3,lit=true]");
		spawner(b, 13, 15, 8, "frost_1");
		spawner(b, 16, 15, 14, "frost_1");

		// Etage 2: Eisgang, in den Wänden stehen die Erfrorenen.
		for (int x : new int[] {4, 7, 19, 22}) for (int z : new int[] {7, 19}) {
			b.fill(x, 8, z, x, 9, z, "air");
			frozen(b, x + 0.5, 8, z + 0.5, z == 7 ? 0 : 180, "chainmail");
			b.fill(x, 8, z == 7 ? 8 : 18, x, 9, z == 7 ? 8 : 18, "light_blue_stained_glass");
		}
		for (int x : new int[] {3, 13, 23}) b.set(x, 12, 13, "soul_lantern[hanging=true]");
		b.set(1, 8, 13, chest("east", "frost_2"));
		b.set(25, 8, 10, chest("west", "frost_2"));
		spawner(b, 5, 8, 13, "frost_2");
		spawner(b, 21, 8, 13, "frost_2");

		// Etage 3: Saal aus blauem Eis, in der Mitte der Sarg des Eiskönigs.
		for (int x : new int[] {6, 20}) for (int z : new int[] {5, 13, 21}) {
			b.fill(x, 1, z, x + 1, 5, z + 1, "blue_ice");
			b.set(x, 1, z, "packed_ice");
			b.set(x + 1, 1, z + 1, "packed_ice");
		}
		b.fill(11, 1, 11, 15, 1, 15, "deepslate_tile_slab");
		b.fill(12, 1, 12, 14, 1, 14, "chiseled_deepslate");
		b.fill(13, 2, 13, 13, 3, 13, "air");
		frozen(b, 13.5, 2, 13.5, 180, "diamond");
		for (int[] g : new int[][] {{12, 13}, {14, 13}, {13, 12}, {13, 14}}) b.fill(g[0], 2, g[1], g[0], 3, g[1], "light_blue_stained_glass");
		b.set(13, 4, 13, "blue_ice");
		spawner(b, 13, 1, 7, "frost_3");
		spawner(b, 4, 1, 18, "frost_3");
		spawner(b, 22, 1, 18, "frost_3");
		spawner(b, 13, 1, 19, "frost_3");
		vault(b, 13, 1, 2, "south", "frost");
		for (int x : new int[] {11, 15}) {
			b.fill(x, 1, 1, x, 3, 2, "chiseled_deepslate");
			b.set(x, 4, 2, "soul_lantern");
			b.set(x, 1, 3, "skeleton_skull[rotation=8]");
		}
		b.set(1, 1, 1, chest("south", "frost_3"));
		b.set(25, 1, 25, chest("north", "frost_3"));
		for (int[] l : new int[][] {{4, 9}, {22, 9}, {10, 22}, {10, 9}, {16, 9}, {4, 21}, {23, 21}, {10, 17}, {16, 17}}) b.set(l[0], 5, l[1], "soul_lantern[hanging=true]");

		// Eiszapfen: je tiefer, desto mehr.
		icicles(b, 8, 18, 1, 16, 19, 0.05);
		icicles(b, 1, 25, 9, 17, 12, 0.10);
		icicles(b, 1, 25, 4, 25, 5, 0.14);

		// Eingang: kleines Mausoleum im Schnee.
		b.mix(11, 20, 17, 15, 22, 26, "stone_bricks*4 cracked_stone_bricks*2 packed_ice*1");
		b.mix(11, 23, 20, 15, 25, 26, "stone_bricks*4 cracked_stone_bricks*2 packed_ice*1");
		b.fill(12, 23, 21, 14, 25, 26, "air");
		b.fill(11, 26, 20, 11, 26, 26, "deepslate_tile_stairs[facing=east]");
		b.fill(15, 26, 20, 15, 26, 26, "deepslate_tile_stairs[facing=west]");
		b.fill(12, 26, 20, 14, 26, 26, "deepslate_tiles");
		b.fill(12, 27, 20, 14, 27, 26, "snow[layers=3]");
		b.set(11, 23, 26, "chiseled_stone_bricks");
		b.set(15, 23, 26, "chiseled_stone_bricks");
		b.set(13, 25, 26, "soul_lantern[hanging=true]");
		stairs(b, 12, 22, 25, 0, -1, 8, 3, "stone_brick_stairs", "stone_bricks");
		stairs(b, 8, 14, 9, 0, 1, 7, 2, "deepslate_brick_stairs", null);
		stairs(b, 17, 7, 17, 0, -1, 7, 2, "deepslate_tile_stairs", null);
		b.save("frost_crypt");
	}

	// ---------- Glutschmiede: jede Etage breiter, 27 x 42 x 27, Etagen y=23, 16, 9, 2, Gelände y=31 ----------

	static void forge(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(27, 42, 27), 54);
		String bb = "lostchapters:basalt_bricks";
		hall(b, 1, 25, 1, 25, 2, 8, "polished_blackstone_bricks*5 cracked_polished_blackstone_bricks*3 gilded_blackstone*1", "polished_blackstone*4 blackstone*3", "magma_block", 1.3);
		hall(b, 3, 23, 3, 23, 9, 15, "nether_bricks*5 cracked_nether_bricks*1", "polished_blackstone_bricks", "magma_block", 1.45);
		hall(b, 5, 21, 5, 21, 16, 22, bb, bb, "polished_basalt", 0.9);
		hall(b, 7, 19, 7, 19, 23, 29, "bricks", "polished_andesite", bb, 0.6);

		// Etage 1: Kohlenlager.
		for (int[] p : new int[][] {{7, 24, 10}, {7, 24, 11}, {7, 25, 10}, {8, 24, 10}, {19, 24, 7}, {19, 24, 8}, {19, 25, 7}, {7, 24, 19}}) b.set(p[0], p[1], p[2], "coal_block");
		for (int z = 10; z <= 16; z++) b.set(16, 24, z, "rail[shape=north_south]");
		for (int[] p : new int[][] {{19, 24, 12}, {19, 24, 13}, {19, 25, 13}}) b.set(p[0], p[1], p[2], "barrel[facing=up]");
		b.set(7, 24, 14, chest("east", "forge_1"));
		b.set(13, 28, 13, "lantern[hanging=true]");
		spawner(b, 13, 24, 13, "forge_1");

		// Etage 2: Schmelze mit Lavarinnen und Öfen.
		for (int z = 7; z <= 18; z++) {
			if (z == 10 || z == 11 || z == 15) continue;
			b.set(9, 16, z, "lava");
			b.set(17, 16, z, "lava");
		}
		for (int z : new int[] {8, 11, 14, 17}) {
			b.set(5, 17, z, "blast_furnace[facing=east]");
			b.set(5, 18, z, "bricks");
			b.set(21, 17, z, "blast_furnace[facing=west]");
			b.set(21, 18, z, "bricks");
		}
		b.set(13, 17, 10, "anvil[facing=east]");
		b.set(12, 17, 10, "smithing_table");
		b.set(14, 17, 10, "lava_cauldron");
		b.set(13, 17, 5, chest("south", "forge_2"));
		b.set(21, 17, 5, chest("west", "forge_2"));
		b.set(13, 21, 13, "lantern[hanging=true]");
		spawner(b, 13, 17, 13, "forge_2");
		spawner(b, 19, 17, 13, "forge_2");

		// Etage 3: Gießerei mit Lavafällen und hängenden Ketten.
		for (int x : new int[] {8, 13, 18}) {
			b.fill(x - 1, 9, 3, x + 1, 9, 4, "lava");
			b.set(x, 14, 3, "lava");
			b.fill(x - 1, 14, 3, x - 1, 14, 3, "nether_brick_fence");
			b.set(x + 1, 14, 3, "nether_brick_fence");
			b.set(x, 14, 4, "nether_bricks");
		}
		for (int[] p : new int[][] {{8, 9}, {18, 9}, {8, 17}, {18, 17}, {13, 13}}) {
			b.fill(p[0], 12, p[1], p[0], 14, p[1], "iron_chain[axis=y]");
			b.set(p[0], 11, p[1], p[0] == 13 ? "iron_block" : "soul_lantern[hanging=true]");
		}
		b.set(23, 10, 8, chest("west", "forge_3"));
		b.set(23, 10, 22, chest("west", "forge_3"));
		spawner(b, 13, 10, 9, "forge_3");
		spawner(b, 19, 10, 13, "forge_3");
		spawner(b, 9, 10, 13, "forge_3");

		// Etage 4: Lavasee mit Stegen, in der Mitte die Insel, im Norden der Tresor.
		for (int x = 1; x <= 25; x++) for (int z = 1; z <= 25; z++) {
			int dx = Math.abs(x - 13), dz = Math.abs(z - 13);
			boolean island = dx <= 5 && dz <= 5 && dx + dz <= 8;
			boolean path = dx <= 1 && z < 14 || dz <= 1;
			boolean landing = x <= 5 && z >= 7 && z <= 19;
			boolean altar = z <= 5 && dx <= 4;
			if (!(island || path || landing || altar)) b.set(x, 2, z, "lava");
		}
		for (int[] p : new int[][] {{9, 9}, {17, 9}, {9, 17}, {17, 17}, {9, 2}, {17, 2}}) {
			b.fill(p[0], 2, p[1], p[0], 7, p[1], "polished_blackstone_bricks");
			b.set(p[0], 5, p[1], "crying_obsidian");
		}
		for (int x : new int[] {11, 15}) {
			b.set(x, 3, 3, "soul_campfire[lit=true]");
			b.set(x, 3, 1, "wither_skeleton_skull[rotation=8]");
		}
		b.fill(12, 3, 1, 14, 5, 1, "chiseled_polished_blackstone");
		vault(b, 13, 3, 2, "south", "forge");
		b.set(24, 2, 13, "gold_block");
		b.set(25, 3, 13, chest("west", "forge_4"));
		b.set(1, 3, 18, chest("east", "forge_4"));
		spawner(b, 10, 3, 13, "forge_4");
		spawner(b, 16, 3, 13, "forge_4");
		spawner(b, 13, 3, 16, "forge_4");
		spawner(b, 13, 3, 10, "forge_4");

		// Oben: ausgebrannte Schmiede, aus dem Schornstein steigt noch Rauch.
		b.mix(7, 30, 12, 19, 31, 20, "bricks*2 cobbled_deepslate*3 polished_andesite*2");
		b.fill(8, 32, 13, 18, 36, 19, "air");
		int[] h = {4, 3, 4, 2, 3, 1, 2, 4, 3, 2, 1, 3, 4};
		for (int i = 7; i <= 19; i++) {
			b.mix(i, 32, 12, i, 31 + h[i - 7], 12, "bricks*4 cobbled_deepslate*2 coal_block*1");
			if (i < 10 || i > 13) b.mix(i, 32, 20, i, 31 + h[19 - i], 20, "bricks*4 cobbled_deepslate*2 coal_block*1");
			if (i >= 12) for (int x : new int[] {7, 19}) b.mix(x, 32, i, x, 31 + h[(i + x) % 13], i, "bricks*4 cobbled_deepslate*2 coal_block*1");
		}
		b.mix(12, 32, 12, 14, 40, 14, "bricks*5 cobbled_deepslate*1");
		b.fill(13, 33, 14, 13, 34, 14, "air");
		b.fill(13, 33, 13, 13, 34, 13, "air");
		b.set(13, 32, 13, "magma_block");
		b.set(13, 39, 13, "hay_block");
		b.set(13, 40, 13, "campfire[lit=true,signal_fire=true]");
		b.set(16, 32, 14, "anvil[facing=north]");
		b.set(17, 32, 13, "cauldron");
		b.set(9, 32, 14, "lantern");
		stairs(b, 9, 31, 18, 1, 0, 8, 2, "brick_stairs", null);
		stairs(b, 17, 23, 7, -1, 0, 7, 2, "lostchapters:basalt_brick_stairs", null);
		stairs(b, 9, 16, 20, 1, 0, 7, 2, "nether_brick_stairs", null);
		stairs(b, 3, 9, 17, 0, -1, 7, 2, "polished_blackstone_brick_stairs", null);
		b.save("ember_forge");
	}

	// ---------- Werkzeuge ----------

	/** Halle: Innenraum x1..x2, z1..z2 mit Wänden rundum, Boden (zwei dick) bei y, Decke bei top. patch wächst in zusammenhängenden Flecken; je höher rare, desto weniger. */
	private static void hall(CoastStructures b, int x1, int x2, int z1, int z2, int y, int top, String wall, String floor, String patch, double rare) {
		b.mix(x1 - 1, Math.max(0, y - 1), z1 - 1, x2 + 1, top, z2 + 1, wall);
		b.mix(x1, y, z1, x2, y, z2, floor);
		for (int x = x1 - 1; x <= x2 + 1; x++) for (int z = z1 - 1; z <= z2 + 1; z++) for (int h = y; h <= top; h++)
			if (Math.sin(x * 0.7 + h * 0.5) + Math.sin(z * 0.6 - h * 0.8 + x * 0.2) > rare) b.set(x, h, z, patch);
		b.fill(x1, y + 1, z1, x2, top - 1, z2, "air");
	}

	/** Treppe abwärts ab Bodenhöhe y in Richtung (dx, dz), n Stufen, Breite quer dazu in positiver Richtung. */
	private static void stairs(CoastStructures b, int x, int y, int z, int dx, int dz, int n, int width, String block, String support) {
		String facing = dx > 0 ? "west" : dx < 0 ? "east" : dz > 0 ? "north" : "south";
		for (int i = 0; i < n; i++) for (int w = 0; w < width; w++) {
			int px = x + dx * i + (dz != 0 ? w : 0), pz = z + dz * i + (dx != 0 ? w : 0), py = y - i;
			b.fill(px, py + 1, pz, px, py + 3, pz, "air");
			b.set(px, py, pz, block + "[facing=" + facing + "]");
			if (support != null && py - 1 > y - n) b.fill(px, y - n + 1, pz, px, py - 1, pz, support);
		}
	}

	private static void icicles(CoastStructures b, int x1, int x2, int z1, int z2, int y, double chance) {
		for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) {
			if (!b.chance(chance)) continue;
			b.keep(x, y, z, "packed_ice");
			if (b.chance(0.4)) b.keep(x, y - 1, z, "packed_ice");
		}
	}

	/** Ein Erfrorener: Rüstungsständer in Rüstung hinter Eis. */
	private static void frozen(CoastStructures b, double x, double y, double z, int yaw, String armor) {
		b.summon("armor_stand", x, y, z, "{Rotation:[" + yaw + "f,0f],ShowArms:1b,Invulnerable:1b,DisabledSlots:4144959,equipment:{head:{id:\"skeleton_skull\"},chest:{id:\"" + armor
			+ "_chestplate\"},legs:{id:\"" + armor + "_leggings\"},feet:{id:\"" + armor + "_boots\"}},drop_chances:{head:0f,chest:0f,legs:0f,feet:0f}}");
	}

	private static String chest(String facing, String table) {
		return CoastStructures.chest(facing, "dungeon/" + table);
	}

	private static void spawner(CoastStructures b, int x, int y, int z, String name) {
		String cfg = "\"lostchapters:dungeon/" + name + "\"";
		b.set(x, y, z, "trial_spawner{normal_config:" + cfg + ",ominous_config:" + cfg + "}");
	}

	/** Jeder Tresor nimmt nur den Schlüssel seines eigenen Dungeons: gleiches Item, anderer Name. */
	private static void vault(CoastStructures b, int x, int y, int z, String facing, String dungeon) {
		b.set(x, y, z, "vault[facing=" + facing + "]" + vaultData(dungeon));
	}

	static String vaultData(String dungeon) {
		return "{config:{key_item:{id:\"lostchapters:dungeon_key\",count:1,components:{\"minecraft:item_name\":{translate:\"item.lostchapters.dungeon_key."
			+ dungeon + "\"}}},loot_table:\"lostchapters:dungeon/vault_" + dungeon + "\"}}";
	}
}
