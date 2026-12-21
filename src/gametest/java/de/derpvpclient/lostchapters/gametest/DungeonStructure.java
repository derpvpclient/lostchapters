package de.derpvpclient.lostchapters.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;

/**
 * Baut die Versunkene Feste und speichert sie als structure/sunken_keep.nbt. 23 x 29 x 23.
 * Oben (y=23) eine Ruine mit Leiterschacht, darunter drei Etagen: y=12 (Stein), y=6 (Tiefenschiefer), y=0 (Schwarzstein).
 * Jede Etage hat vier Räume. Je tiefer, desto mehr Prüfungsspawner mit stärkeren Gegnern; ganz unten der Tresor.
 */
final class DungeonStructure {
	private DungeonStructure() {}

	private static final String[] WALL = {
		"stone_bricks*6 mossy_stone_bricks*3 cracked_stone_bricks*2",
		"deepslate_bricks*6 cracked_deepslate_bricks*2 deepslate_tiles*2",
		"polished_blackstone_bricks*6 cracked_polished_blackstone_bricks*2 gilded_blackstone*1"};
	private static final String[] FLOOR = {
		"stone_bricks*5 cobblestone*2 mossy_cobblestone*2",
		"deepslate_tiles*5 cobbled_deepslate*2 deepslate_bricks*2",
		"polished_blackstone*4 blackstone*3 polished_blackstone_bricks*2"};
	private static final String[] LIGHT = {"lantern[hanging=true]", "soul_lantern[hanging=true]", "soul_lantern[hanging=true]"};

	static void build(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(23, 29, 23), 31);
		floor(b, 12, 0);
		floor(b, 6, 1);
		floor(b, 0, 2);
		b.mix(0, 18, 0, 22, 18, 22, WALL[0]);

		// Etage 1: Ankunft per Leiter im Nordwesten, Spinnweben, zwei Spawner.
		spawner(b, 16, 13, 5, 1);
		spawner(b, 5, 13, 16, 1);
		b.set(20, 13, 1, CoastStructures.chest("south", "dungeon_floor_1"));
		b.set(1, 13, 20, CoastStructures.chest("east", "dungeon_floor_1"));
		b.set(21, 13, 13, CoastStructures.chest("west", "dungeon_floor_1"));
		for (int[] c : new int[][] {{1, 17, 10}, {10, 17, 1}, {21, 17, 21}, {12, 17, 1}, {21, 16, 10}, {1, 17, 12}, {10, 16, 21}}) b.set(c[0], c[1], c[2], "cobweb");
		// Treppe hinab nach Etage 2 im Südosten, an der Südwand.
		for (int i = 0; i <= 5; i++) {
			int x = 13 + i, y = 12 - i;
			b.fill(x, y + 1, 21, x, y + 3, 21, "air");
			b.set(x, y, 21, "stone_brick_stairs[facing=west]");
			if (y - 1 >= 7) b.fill(x, 7, 21, x, y - 1, 21, "deepslate_bricks");
		}

		// Etage 2: Ankunft im Südosten, drei Spawner, Gegner in Eisen.
		spawner(b, 16, 7, 5, 2);
		spawner(b, 5, 7, 16, 2);
		spawner(b, 15, 7, 15, 2);
		b.set(20, 7, 1, CoastStructures.chest("south", "dungeon_floor_2"));
		b.set(1, 7, 20, CoastStructures.chest("east", "dungeon_floor_2"));
		for (int[] c : new int[][] {{11, 9, 5}, {11, 9, 17}, {5, 9, 11}, {17, 9, 11}}) b.set(c[0], c[1], c[2], "iron_bars");
		// Treppe hinab nach Etage 3 im Nordwesten, an der Nordwand.
		for (int i = 0; i <= 5; i++) {
			int x = 9 - i, y = 6 - i;
			b.fill(x, y + 1, 1, x, y + 3, 1, "air");
			b.set(x, y, 1, "deepslate_brick_stairs[facing=east]");
			if (y - 1 >= 1) b.fill(x, 1, 1, x, y - 1, 1, "polished_blackstone_bricks");
		}

		// Etage 3: vier Spawner, Gegner in Diamant mit Stärke. Der Tresor steht an der Südwand.
		spawner(b, 16, 1, 5, 3);
		spawner(b, 5, 1, 16, 3);
		spawner(b, 14, 1, 14, 3);
		spawner(b, 19, 1, 14, 3);
		b.set(16, 0, 20, "gold_block");
		b.set(16, 1, 20, "vault[facing=north]{config:{key_item:{id:\"lostchapters:dungeon_key\",count:1},loot_table:\"lostchapters:dungeon/vault\"}}");
		b.set(15, 1, 21, "chiseled_polished_blackstone");
		b.set(17, 1, 21, "chiseled_polished_blackstone");
		b.set(13, 1, 21, CoastStructures.chest("north", "dungeon_floor_3"));
		b.set(19, 1, 21, CoastStructures.chest("north", "dungeon_floor_3"));
		b.set(21, 1, 1, CoastStructures.chest("south", "dungeon_floor_3"));
		for (int[] c : new int[][] {{12, 1, 12}, {21, 1, 12}, {12, 1, 21}, {21, 1, 21}}) b.set(c[0], c[1], c[2], "soul_campfire[lit=true]");

		// Leiterschacht von der Ruine hinab in Etage 1.
		b.fill(0, 18, 0, 2, 22, 2, "stone_bricks");
		for (int y = 13; y <= 23; y++) b.set(1, y, 1, "ladder[facing=east]");

		// Ruine an der Oberfläche: Boden auf y=23, bröckelnde Mauern.
		b.mix(0, 23, 0, 4, 23, 4, "mossy_cobblestone*3 stone_bricks*3 cracked_stone_bricks*2 mossy_stone_bricks*2");
		b.set(1, 23, 1, "ladder[facing=east]");
		b.fill(1, 24, 1, 3, 27, 3, "air");
		int[] heights = {4, 3, 2, 4, 1, 3, 2, 4, 3, 1, 2, 4, 3, 2, 1, 3};
		int k = 0;
		for (int x = 0; x <= 4; x++) {
			for (int z = 0; z <= 4; z++) {
				if (x != 0 && x != 4 && z != 0 && z != 4) continue;
				int h = heights[k++ % heights.length];
				b.mix(x, 24, z, x, 23 + h, z, "mossy_stone_bricks*3 cracked_stone_bricks*2 stone_bricks*2");
			}
		}
		b.fill(2, 24, 4, 2, 25, 4, "air");
		b.set(3, 24, 3, "lantern");
		// Von oben dezent erkennbar: abgebrochene Säule und Geröll rund um die Ruine.
		b.mix(0, 24, 0, 0, 29, 0, "mossy_stone_bricks*3 cracked_stone_bricks*2 chiseled_stone_bricks*1");
		b.set(0, 30, 0, "mossy_stone_brick_slab");
		for (int[] r : new int[][] {{6, 1}, {5, 6}, {7, 3}, {2, 6}, {6, 5}, {1, 7}, {8, 0}})
			b.set(r[0], 24, r[1], r[0] % 2 == 0 ? "mossy_cobblestone" : "mossy_stone_brick_slab");
		b.set(5, 24, 2, "mossy_cobblestone_wall");
		b.set(3, 24, 6, "cracked_stone_bricks");
		b.save("sunken_keep");
	}

	/** Eine Etage: Boden, Außenmauern, Kreuzwände mit Durchgängen, Licht in jedem Raum. */
	private static void floor(CoastStructures b, int y, int level) {
		b.mix(0, y, 0, 22, y, 22, FLOOR[level]);
		b.fill(1, y + 1, 1, 21, y + 5, 21, "air");
		b.mix(0, y + 1, 0, 22, y + 5, 0, WALL[level]);
		b.mix(0, y + 1, 22, 22, y + 5, 22, WALL[level]);
		b.mix(0, y + 1, 1, 0, y + 5, 21, WALL[level]);
		b.mix(22, y + 1, 1, 22, y + 5, 21, WALL[level]);
		b.mix(11, y + 1, 1, 11, y + 5, 21, WALL[level]);
		b.mix(1, y + 1, 11, 21, y + 5, 11, WALL[level]);
		for (int d : new int[] {4, 16}) {
			b.fill(11, y + 1, d, 11, y + 3, d + 2, "air");
			b.fill(d, y + 1, 11, d + 2, y + 3, 11, "air");
		}
		for (int[] c : new int[][] {{6, 6}, {16, 6}, {6, 16}, {16, 16}}) b.set(c[0], y + 5, c[1], LIGHT[level]);
	}

	private static void spawner(CoastStructures b, int x, int y, int z, int floor) {
		String cfg = "\"lostchapters:dungeon/floor_" + floor + "\"";
		b.set(x, y, z, "trial_spawner{normal_config:" + cfg + ",ominous_config:" + cfg + "}");
	}
}
