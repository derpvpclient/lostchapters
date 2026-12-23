package de.derpvpclient.lostchapters.gametest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;

/**
 * Tiefes Verlies: zehn Stockwerke unter einem Turmstumpf, verbunden durch eine Wendeltreppe. Jedes Stockwerk ist eine eigene Vorlage
 * (49 x 8 x 49, Boden y=0): Treppenhalle in der Mitte, vier Gänge, vier Räume. Puzzlesteine (Jigsaw) hängen die Stockwerke untereinander.
 * Auf den Stockwerken 4 und 7 endet die Treppe; der Weg nach unten liegt versteckt in einem der vier Räume, das nächste Stockwerk hängt dort.
 */
final class DeepDungeon {
	private DeepDungeon() {}

	static final int FLOORS = 10;
	private static final int C = 24, ROOM = 19;
	/** Außenring der Wendeltreppe im Uhrzeigersinn, 16 halbe Stufen je Stockwerk. */
	private static final int[][] RING = {{2, 0}, {2, 1}, {2, 2}, {1, 2}, {0, 2}, {-1, 2}, {-2, 2}, {-2, 1}, {-2, 0}, {-2, -1}, {-2, -2}, {-1, -2}, {0, -2}, {1, -2}, {2, -2}, {2, -1}};
	private static final int[][] INNER = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};
	private static final int[][] DIRS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
	private static final String[] FACING = {"east", "south", "west", "north"};

	/** Aussehen eines Stockwerks. patch wächst in Flecken; je höher rare, desto seltener. */
	private record Look(String wall, String floor, String patch, double rare, String pillar, String set, String light, double cobweb) {}

	private static final Look[] LOOKS = {
		new Look("stone_bricks", "stone_bricks", "cobblestone", 0.8, "stripped_oak_log", "stone_brick", "lantern", 0),
		new Look("stone_bricks*5 cracked_stone_bricks*1", "polished_andesite", "cracked_stone_bricks", 0.9, "stripped_spruce_log", "stone_brick", "lantern", 0.01),
		new Look("mossy_stone_bricks", "mossy_cobblestone", "moss_block", 0.7, "mossy_stone_bricks", "mossy_stone_brick", "lantern", 0.01),
		new Look("tuff_bricks", "polished_tuff", "chiseled_tuff_bricks", 1.4, "chiseled_tuff", "tuff_brick", "lantern", 0.01),
		new Look("mud_bricks", "packed_mud", "lostchapters:peat_bricks", 0.6, "stripped_dark_oak_log", "mud_brick", "lantern", 0.04),
		new Look("deepslate_bricks*5 cracked_deepslate_bricks*1", "polished_deepslate", "cobbled_deepslate", 0.8, "chiseled_deepslate", "deepslate_brick", "soul_lantern", 0.02),
		new Look("deepslate_tiles", "deepslate_tiles", "bone_block", 1.2, "bone_block", "deepslate_tile", "soul_lantern", 0.02),
		new Look("red_nether_bricks", "nether_bricks", "cracked_nether_bricks", 0.8, "chiseled_nether_bricks", "red_nether_brick", "soul_lantern", 0),
		new Look("polished_blackstone_bricks*5 cracked_polished_blackstone_bricks*1", "polished_blackstone", "gilded_blackstone", 1.5, "chiseled_polished_blackstone", "polished_blackstone_brick", "soul_lantern", 0),
		new Look("lostchapters:basalt_bricks", "obsidian", "crying_obsidian", 1.2, "crying_obsidian", "lostchapters:basalt_brick", "soul_lantern", 0),
	};

	/** Baut Vorlage Nummer index (0 = Eingang) und meldet, ob es noch eine nächste gibt. */
	static boolean build(MinecraftServer server, int index) {
		if (index == 0) {
			entrance(server);
			return true;
		}
		int k = index - 1;
		for (int n = 1; n <= FLOORS; n++) {
			int variants = variants(n);
			if (k < variants) {
				floor(server, n, k);
				return !(n == FLOORS && k == variants - 1);
			}
			k -= variants;
		}
		return false;
	}

	/** Suchstockwerke: eine Vorlage je Himmelsrichtung des versteckten Abstiegs. */
	static int variants(int n) {
		return n == FLOORS ? 1 : search(n) ? 4 : 2;
	}

	static boolean search(int n) {
		return n == 4 || n == 7;
	}

	/** 13 x 18 x 13, Gelände y=8. Turmstumpf mit dem Anfang der Wendeltreppe. */
	private static void entrance(MinecraftServer server) {
		CoastStructures b = new CoastStructures(server, new BlockPos(0, -40, 0), new Vec3i(13, 18, 13), 60);
		int c = 6;
		b.mix(c - 3, 0, c - 3, c + 3, 7, c + 3, "stone_bricks*5 mossy_stone_bricks*2 cracked_stone_bricks*1");
		for (int x = 0; x <= 12; x++) for (int z = 0; z <= 12; z++) {
			double d = Math.hypot(x - c, z - c);
			if (d > 6.3) continue;
			b.mix(x, 7, z, x, 8, z, "mossy_cobblestone*3 stone_bricks*3 cobblestone*2");
			b.fill(x, 9, z, x, 17, z, "air");
			if (d > 5.2) b.mix(x, 9, z, x, 10 + (int) Math.round(3 + 2.5 * Math.sin(Math.atan2(z - c, x - c) + 1) + (b.chance(0.4) ? 1 : 0)), z, "stone_bricks*4 mossy_stone_bricks*3 cracked_stone_bricks*2");
		}
		shaftOpening(b, c, 8, c, "stone_brick", "stone_bricks");
		railing(b, c, 8, c, "stone_brick");
		spiralIn(b, c, c, "stone_brick", "stone_bricks");
		shaftOpening(b, c, 0, c, "stone_brick", "stone_bricks");
		jigsaw(b, c, 0, c, "down", 1, "stone_bricks");
		b.fill(c - 1, 9, 0, c + 1, 11, 1, "air");
		b.fill(c - 1, 9, 11, c + 1, 11, 12, "air");
		b.set(3, 10, 3, "lantern");
		b.set(9, 10, 9, "lantern");
		b.save("deep_dungeon/entrance");
	}

	private static void floor(MinecraftServer server, int n, int variant) {
		Look l = LOOKS[n - 1];
		CoastStructures b = new CoastStructures(server, new BlockPos(0, -40, 0), new Vec3i(49, 8, 49), 60 + n * 10 + variant);
		int stairs = search(n) ? variant : -1;
		shell(b, l, C - 6, C - 6, C + 6, C + 6);
		for (int d = 0; d < 4; d++) {
			int cx = C + DIRS[d][0] * ROOM, cz = C + DIRS[d][1] * ROOM;
			shell(b, l, cx - 5, cz - 5, cx + 5, cz + 5);
			int ax = C + DIRS[d][0] * 7, az = C + DIRS[d][1] * 7, ex = C + DIRS[d][0] * 13, ez = C + DIRS[d][1] * 13;
			int sx = DIRS[d][0] == 0 ? 3 : 0, sz = DIRS[d][1] == 0 ? 3 : 0;
			shell(b, l, Math.min(ax, ex) - sx, Math.min(az, ez) - sz, Math.max(ax, ex) + sx, Math.max(az, ez) + sz);
		}
		b.fill(C - 5, 1, C - 5, C + 5, 6, C + 5, "air");
		for (int d = 0; d < 4; d++) {
			Local r = new Local(b, d);
			r.fill(5, 1, -4, 13, 6, 4, "air", true);
			r.fill(-13, 1, -1, -5, 4, 1, "air", false);
			// Nischen im Gang und Torbögen an beiden Enden.
			r.set(-10, 1, 2, b.chance(0.5) ? "barrel[facing=up]" : "decorated_pot");
			r.set(-10, 2, 2, "air");
			r.set(-9, 1, -2, "candle[candles=" + (1 + d % 4) + ",lit=true]");
			r.set(-9, 2, -2, "air");
			for (int u : new int[] {-13, -5}) for (int v : new int[] {-1, 1}) r.set(u, 4, v, l.set + "_stairs[half=top,facing=" + r.side(v) + "]");
			r.set(-9, 4, 0, l.light + "[hanging=true]");
		}
		for (int[] p : new int[][] {{-5, -5}, {5, -5}, {-5, 5}, {5, 5}}) {
			b.fill(C + p[0], 1, C + p[1], C + p[0], 6, C + p[1], l.pillar);
			b.set(C + p[0] - Integer.signum(p[0]), 6, C + p[1] - Integer.signum(p[1]), l.light + "[hanging=true]");
		}
		// Wendeltreppe von oben, und wenn es hier weitergeht, auch nach unten.
		boolean down = n < FLOORS && stairs < 0;
		if (down) {
			shaftOpening(b, C, 0, C, l.set, l.pillar);
			railing(b, C, 0, C, l.set);
			for (int x : new int[] {-3, 3}) for (int z : new int[] {-3, 3}) b.set(C + x, 2, C + z, l.light);
		}
		spiralIn(b, C, C, l.set, l.pillar);
		if (down) jigsaw(b, C, 0, C, "down", n + 1, l.pillar);
		jigsaw(b, C, 7, C, "up", n, l.pillar);

		// Räume: zwei bis drei mit Gegnern, dazu Lager, Bibliothek oder Kerker. Die Reihenfolge wechselt je Vorlage.
		String[] kinds = n == FLOORS ? new String[] {"vault", "arena", "tomb", "arena"} : (n + variant) % 2 == 0 ? new String[] {"arena", "store", "tomb", "library"} : new String[] {"prison", "arena", "library", "store"};
		if (search(n)) kinds = new String[] {"stairs", "arena", "store", "tomb"};
		for (int i = 0; i < 4; i++) {
			int d = (i + (search(n) ? variant : n * 3 + variant)) % 4;
			room(b, new Local(b, d), kinds[i], n, l);
		}
		if (l.cobweb > 0) for (int x = 0; x < 49; x++) for (int z = 0; z < 49; z++) if (b.chance(l.cobweb)) b.keep(x, 6, z, "cobweb");
		b.save("deep_dungeon/floor_" + n + "_" + variant);
	}

	private static void room(CoastStructures b, Local r, String kind, int n, Look l) {
		for (int u : new int[] {-3, 3}) for (int v : new int[] {-3, 3}) r.set(u, 6, v, l.light + "[hanging=true]");
		switch (kind) {
			case "arena" -> {
				for (int u : new int[] {-2, 2}) for (int v : new int[] {-3, 3}) r.fill(u, 1, v, u, 6, v, l.pillar, false);
				r.set(0, 1, 0, spawner(n));
				for (int v : new int[] {-3, 3}) r.set(4, 1, v, l.light);
				r.set(4, 1, 0, chest(r.back(), n));
			}
			case "tomb" -> {
				for (int v : new int[] {-3, 3}) for (int u : new int[] {-2, 1}) {
					r.fill(u, 1, v, u + 1, 1, v, l.set + "_slab", false);
					r.set(u + 2 > 3 ? 3 : u - 1, 1, v, "skeleton_skull[rotation=" + (n * 3 % 16) + "]");
				}
				r.set(1, 1, 0, spawner(n));
				r.set(4, 1, -1, chest(r.back(), n));
				r.set(4, 1, 1, "candle[candles=4,lit=true]");
			}
			case "prison" -> {
				for (int v : new int[] {-2, 2}) {
					r.fill(-4, 1, v, 4, 3, v, "iron_bars", false);
					for (int u : new int[] {-3, 1}) r.fill(u, 1, v, u, 2, v, "air", false);
					r.fill(-1, 1, v < 0 ? -4 : 3, -1, 3, v < 0 ? -3 : 4, "iron_bars", false);
				}
				r.set(3, 1, 0, spawner(n));
				r.set(4, 1, -4, chest(r.back(), n));
				r.set(-4, 1, 4, "skeleton_skull[rotation=5]");
				r.set(4, 1, 4, "hay_block");
			}
			case "library" -> {
				for (int v : new int[] {-4, 4}) for (int u = -4; u <= 4; u++) if (b.chance(0.75)) r.fill(u, 1, v, u, b.chance(0.5) ? 3 : 2, v, "bookshelf", false);
				for (int u : new int[] {-1, 1}) r.fill(u, 1, -1, u, 2, 1, "bookshelf", false);
				r.set(3, 1, 0, "lectern[facing=" + r.back() + "]");
				r.set(4, 1, 2, chest(r.back(), n));
			}
			case "store" -> {
				for (int[] p : new int[][] {{4, 4}, {3, 4}, {4, 3}, {4, -4}, {-4, 4}, {0, -4}, {1, -4}}) r.set(p[0], 1, p[1], "barrel[facing=up]");
				r.set(4, 2, 4, "barrel[facing=up]");
				r.set(-3, 1, -4, "hay_block");
				r.set(4, 1, 0, chest(r.back(), n));
				r.set(1, 1, 4, chest(r.side(-1), n));
			}
			case "vault" -> {
				r.fill(3, 1, -1, 4, 1, 1, "chiseled_polished_blackstone", false);
				r.set(3, 2, 0, "vault[facing=" + r.back() + "]" + FloorDungeons.vaultData("deep"));
				r.set(3, 1, -2, chest(r.back(), n));
				r.set(3, 1, 2, chest(r.back(), n));
				for (int v : new int[] {-3, 3}) r.set(3, 1, v, "soul_campfire[lit=true]");
				r.fill(4, 2, -1, 4, 4, -1, "crying_obsidian", false);
				r.fill(4, 2, 1, 4, 4, 1, "crying_obsidian", false);
			}
			default -> {
				// Der versteckte Abstieg: gleiche Wendeltreppe, nur am Ende des Ganges.
				shaftOpening(b, r.x(0, 0), 0, r.z(0, 0), l.set, l.pillar);
				railing(b, r.x(0, 0), 0, r.z(0, 0), l.set);
				jigsaw(b, r.x(0, 0), 0, r.z(0, 0), "down", n + 1, l.pillar);
			}
		}
	}

	private static String chest(String facing, int n) {
		return CoastStructures.chest(facing, "dungeon/deep_" + n);
	}

	private static String spawner(int n) {
		String cfg = "\"lostchapters:dungeon/deep_" + n + "\"";
		return "trial_spawner{normal_config:" + cfg + ",ominous_config:" + cfg + "}";
	}

	/** Voller Block von Boden bis Decke mit Flecken; das Innere wird danach ausgeräumt. */
	private static void shell(CoastStructures b, Look l, int x1, int z1, int x2, int z2) {
		b.mix(x1, 1, z1, x2, 7, z2, l.wall);
		b.mix(x1, 0, z1, x2, 0, z2, l.floor);
		for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) for (int h = 0; h <= 7; h++)
			if (Math.sin(x * 0.7 + h * 0.5) + Math.sin(z * 0.6 - h * 0.8 + x * 0.2) > l.rare) b.set(x, h, z, l.patch);
	}

	/** Loch im Boden y für die Treppe nach unten: erste Stufe im Osten und Säule. */
	private static void shaftOpening(CoastStructures b, int cx, int y, int cz, String set, String pillar) {
		b.fill(cx - 2, y, cz - 2, cx + 2, y, cz + 2, "air");
		b.set(cx, y, cz, pillar);
		b.set(cx + 2, y, cz, set + "_slab[type=double]");
		b.set(cx + 1, y, cz, set + "_slab[type=double]");
		b.set(cx + 2, y, cz + 1, set + "_slab[type=bottom]");
	}

	/** Geländer um das Loch mit Zugang im Osten. */
	private static void railing(CoastStructures b, int cx, int y, int cz, String set) {
		for (int i = -3; i <= 3; i++) {
			b.set(cx - 3, y + 1, cz + i, set + "_wall");
			b.set(cx + i, y + 1, cz - 3, set + "_wall");
			b.set(cx + i, y + 1, cz + 3, set + "_wall");
			if (Math.abs(i) > 1) b.set(cx + 3, y + 1, cz + i, set + "_wall");
		}
	}

	/** Die Stufen, die von oben (y=7) auf den Boden (y=0) führen. */
	private static void spiralIn(CoastStructures b, int cx, int cz, String set, String pillar) {
		b.fill(cx - 2, 1, cz - 2, cx + 2, 7, cz + 2, "air");
		b.fill(cx, 1, cz, cx, 7, cz, pillar);
		for (int k = 2; k < 16; k++) {
			int y = 8 - k / 2;
			String slab = set + "_slab[type=" + (k % 2 == 0 ? "top" : "bottom") + "]";
			b.set(cx + RING[k][0], y, cz + RING[k][1], slab);
			if (k % 2 == 0) b.set(cx + INNER[k / 2][0], y, cz + INNER[k / 2][1], slab);
		}
	}

	private static void jigsaw(CoastStructures b, int x, int y, int z, String dir, int floor, String finalState) {
		boolean down = dir.equals("down");
		b.set(x, y, z, "jigsaw[orientation=" + dir + "_north]{name:\"lostchapters:deep_" + dir + "\",target:\"lostchapters:deep_" + (down ? "up" : "down") + "\",pool:\""
			+ (down ? "lostchapters:deep_dungeon/floor_" + floor : "minecraft:empty") + "\",joint:\"aligned\",final_state:\"minecraft:" + finalState + "\"}");
	}

	/** Koordinaten eines Raums: u zeigt vom Treppenhaus weg, v quer dazu, (0, 0) ist die Raummitte. */
	private record Local(CoastStructures b, int d) {
		int x(int u, int v) {
			return C + DIRS[this.d][0] * (ROOM + u) - DIRS[this.d][1] * v;
		}

		int z(int u, int v) {
			return C + DIRS[this.d][1] * (ROOM + u) + DIRS[this.d][0] * v;
		}

		void set(int u, int y, int v, String block) {
			this.b.set(this.x(u, v), y, this.z(u, v), block);
		}

		/** room: u wird ignoriert und der ganze Raum gefüllt. */
		void fill(int u1, int y1, int v1, int u2, int y2, int v2, String block, boolean room) {
			if (room) {
				u1 = -4;
				u2 = 4;
			}
			this.b.fill(this.x(u1, v1), y1, this.z(u1, v1), this.x(u2, v2), y2, this.z(u2, v2), block);
		}

		/** Blick zurück zum Treppenhaus. */
		String back() {
			return FACING[(this.d + 2) % 4];
		}

		/** Richtung von der Seite v zur Wand hin; für Truhen an der Wand v>0 schauen sie in den Raum. */
		String side(int v) {
			return FACING[(this.d + (v > 0 ? 1 : 3)) % 4];
		}
	}
}
