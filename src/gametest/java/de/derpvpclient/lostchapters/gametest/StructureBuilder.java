package de.derpvpclient.lostchapters.gametest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * Baut die Bauwerke von Kapitel 1 mit Befehlen in eine Testwelt und speichert sie als Vorlagen nach
 * src/main/resources/data/lostchapters/structure. Was Structure Void ist, bleibt beim Generieren natürliches Gelände.
 * Nur zum Erzeugen der Vorlagen, nicht im Jar.
 */
final class StructureBuilder {
	private final MinecraftServer server;
	private final BlockPos origin;
	private final Vec3i size;
	private final Random random;

	private StructureBuilder(MinecraftServer server, BlockPos origin, Vec3i size, long seed) {
		this.server = server;
		this.origin = origin;
		this.size = size;
		this.random = new Random(seed);
		this.fill(0, 0, 0, size.getX() - 1, size.getY() - 1, size.getZ() - 1, "structure_void");
	}

	// ---------- Werkzeuge ----------

	private void cmd(String command) {
		this.server.getCommands().performPrefixedCommand(this.server.createCommandSourceStack().withSuppressedOutput(), command);
	}

	private String at(int x, int y, int z) {
		return (this.origin.getX() + x) + " " + (this.origin.getY() + y) + " " + (this.origin.getZ() + z);
	}

	void set(int x, int y, int z, String block) {
		this.cmd("setblock " + this.at(x, y, z) + " " + ns(block));
	}

	void fill(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
		this.cmd("fill " + this.at(x1, y1, z1) + " " + this.at(x2, y2, z2) + " " + ns(block));
	}

	/** Füllt Block für Block mit einer zufälligen Mischung, z. B. "peat_bricks*5 cracked_peat_bricks*2". */
	void mix(int x1, int y1, int z1, int x2, int y2, int z2, String palette) {
		String[] parts = palette.split(" ");
		java.util.ArrayList<String> bag = new java.util.ArrayList<>();
		for (String p : parts) {
			String[] w = p.split("\\*");
			for (int i = 0; i < (w.length > 1 ? Integer.parseInt(w[1]) : 1); i++) bag.add(w[0]);
		}
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
			for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
				for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
					this.set(x, y, z, bag.get(this.random.nextInt(bag.size())));
	}

	/** Hohler Quader: Wände aus der Mischung, innen Luft. */
	void room(int x1, int y1, int z1, int x2, int y2, int z2, String palette) {
		this.mix(x1, y1, z1, x2, y2, z2, palette);
		this.fill(x1 + 1, y1 + 1, z1 + 1, x2 - 1, y2 - 1, z2 - 1, "air");
	}

	/** Verfall: entfernt einen Anteil der festen Blöcke im Bereich. */
	void ruin(int x1, int y1, int z1, int x2, int y2, int z2, double chance) {
		for (int x = x1; x <= x2; x++)
			for (int y = y1; y <= y2; y++)
				for (int z = z1; z <= z2; z++)
					if (this.random.nextDouble() < chance) this.set(x, y, z, "air");
	}

	boolean chance(double p) {
		return this.random.nextDouble() < p;
	}

	void summon(String type, double x, double y, double z, String nbt) {
		this.cmd("summon " + ns(type) + " " + (this.origin.getX() + x) + " " + (this.origin.getY() + y) + " " + (this.origin.getZ() + z) + " " + nbt);
	}

	private static String ns(String block) {
		return block.contains(":") || block.equals("air") || block.startsWith("minecraft") ? block
			: MOD_BLOCKS.contains(block.split("[\\[{]")[0]) ? "lostchapters:" + block : block;
	}

	private static final List<String> MOD_BLOCKS = List.of("peat", "dried_peat", "peat_bricks", "peat_brick_stairs", "peat_brick_slab",
		"peat_brick_wall", "cracked_peat_bricks", "chiseled_peat_bricks", "mossy_peat_bricks", "mossy_peat_brick_stairs", "mossy_peat_brick_slab",
		"mossy_peat_brick_wall", "suspicious_peat", "sphagnum_moss", "wet_sphagnum_moss", "cotton_grass", "sundew", "cranberry_bush",
		"alder_log", "alder_wood", "stripped_alder_log", "alder_planks", "alder_stairs", "alder_slab", "alder_fence", "alder_fence_gate",
		"alder_door", "alder_trapdoor", "amber_block", "amber_lantern", "bog_altar", "bog_soil", "beaver_dam");

	/** Speichert den Bereich als Vorlage ins Projekt. */
	private void save(String name) {
		ServerLevel level = this.server.overworld();
		StructureTemplate template = StructureTemplate.createFromWorld(level, this.origin, this.size, "Lost Chapters", true, List.of(Blocks.STRUCTURE_VOID));
		Path file = FabricLoader.getInstance().getGameDir().resolve("../../../src/main/resources/data/lostchapters/structure/" + name + ".nbt").normalize();
		try {
			Files.createDirectories(file.getParent());
			if (!StructureTemplateManager.save(file, template, false)) throw new IllegalStateException("Speichern fehlgeschlagen: " + file);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	// ---------- Hünengrab ----------

	/** 15 x 14 x 19. Boden-Oberfläche bei y=6 (die Vorlage reicht 7 Blöcke in den Boden). */
	static void barrow(MinecraftServer server, BlockPos origin) {
		StructureBuilder b = new StructureBuilder(server, origin, new Vec3i(15, 14, 19), 1);
		String stone = "mossy_cobblestone*4 cobblestone*2 mossy_stone_bricks*3 mossy_peat_bricks*2 peat_bricks";
		// Grabhügel aus Torf, oben mit Moos bewachsen.
		int[][] top = new int[15][19];
		for (int x = 0; x < 15; x++) {
			for (int z = 0; z < 15; z++) {
				double d = Math.sqrt((x - 7) * (x - 7) + (z - 7) * (z - 7));
				int h = (int) Math.round(3.6 * (1 - (d / 7.2) * (d / 7.2)));
				if (d > 7.2 || h < 0) continue;
				top[x][z] = 6 + h;
				if (h > 0) b.fill(x, 6, z, x, 5 + h, z, "peat");
				b.set(x, 6 + h, z, b.chance(0.8) ? "moss_block" : "peat");
				if (b.chance(0.25)) b.set(x, 7 + h, z, b.chance(0.5) ? "moss_carpet" : "cotton_grass");
			}
		}
		// Grabkammer.
		b.room(3, 0, 3, 11, 5, 11, stone);
		b.fill(4, 0, 4, 10, 0, 10, "peat");
		for (int[] p : new int[][] {{5, 9}, {9, 5}, {9, 9}, {5, 6}, {7, 10}}) {
			b.set(p[0], 0, p[1], "suspicious_peat{LootTable:\"lostchapters:archaeology/barrow\"}");
		}
		b.fill(6, 1, 7, 8, 1, 7, "chiseled_peat_bricks");
		b.set(7, 2, 7, "skeleton_skull[rotation=8]");
		b.set(6, 2, 7, "candle[candles=3,lit=true]");
		b.set(8, 2, 7, "candle[candles=2,lit=true]");
		b.set(7, 1, 4, "chest[facing=south]{LootTable:\"lostchapters:chests/barrow\"}");
		b.set(4, 1, 10, "bone_block");
		b.set(10, 1, 4, "bone_block[axis=x]");
		for (int[] c : new int[][] {{4, 4}, {10, 4}, {4, 10}, {10, 10}}) b.set(c[0], 4, c[1], "cobweb");
		b.set(7, 4, 9, "amber_lantern[hanging=true]");
		// Abstieg von Süden.
		for (int i = 0; i < 6; i++) {
			int z = 12 + i, y = 1 + i;
			b.mix(6, y - 1, z, 6, y + 3, z, stone);
			b.mix(8, y - 1, z, 8, y + 3, z, stone);
			b.mix(7, y + 3, z, 7, y + 3, z, stone);
			b.fill(7, y + 1, z, 7, y + 2, z, "air");
			b.set(7, y, z, "stone_brick_stairs[facing=south]");
			b.mix(7, Math.max(0, y - 1), z, 7, y - 1, z, "cobblestone");
		}
		b.fill(7, 1, 11, 7, 2, 11, "air");
		b.fill(7, 7, 18, 7, 9, 18, "air");
		// Eingangssteine und Dolmen.
		b.fill(6, 7, 18, 6, 8, 18, "mossy_cobblestone");
		b.fill(8, 7, 18, 8, 8, 18, "mossy_cobblestone");
		b.fill(6, 9, 18, 8, 9, 18, "mossy_stone_brick_slab");
		for (int[] p : new int[][] {{5, 5}, {9, 5}, {5, 9}, {9, 9}}) {
			b.mix(p[0], top[p[0]][p[1]] + 1, p[1], p[0], 11, p[1], "mossy_cobblestone*2 andesite cobblestone");
		}
		b.mix(4, 12, 5, 10, 12, 9, "andesite*3 mossy_cobblestone*2 tuff");
		b.set(4, 12, 5, "structure_void");
		b.set(10, 12, 9, "structure_void");
		b.set(7, 13, 7, "moss_carpet");
		b.set(6, 13, 8, "moss_carpet");
		b.set(7, 11, 7, "amber_lantern[hanging=true]");
		// Steinkreis.
		for (int a = 0; a < 360; a += 36) {
			int x = 7 + (int) Math.round(Math.cos(Math.toRadians(a)) * 7), z = 7 + (int) Math.round(Math.sin(Math.toRadians(a)) * 7);
			if (z >= 13 && Math.abs(x - 7) <= 1) continue;
			b.mix(x, 7, z, x, 7 + (a % 72 == 0 ? 1 : 0), z, "mossy_cobblestone andesite");
		}
		b.summon("lostchapters:bog_body", 5.5, 1, 8.5, "{PersistenceRequired:1b,Rotation:[90f,0f]}");
		b.summon("lostchapters:bog_body", 9.5, 1, 8.5, "{PersistenceRequired:1b,Rotation:[270f,0f]}");
		b.save("barrow");
	}

	// ---------- Bohlenweg ----------

	/** 5 x 8 x 33. Laufsteg bei y=5 (die Vorlage reicht 5 Blöcke in den Boden oder ins Wasser). */
	static void boardwalk(MinecraftServer server, BlockPos origin) {
		StructureBuilder b = new StructureBuilder(server, origin, new Vec3i(5, 8, 33), 2);
		for (int z = 0; z < 33; z++) {
			for (int x = 1; x <= 3; x++) {
				if (z < 28 && b.chance(0.09)) continue; // morsche, fehlende Bohlen
				b.set(x, 5, z, "alder_slab");
			}
			if (z % 4 == 0) {
				for (int x : new int[] {0, 4}) {
					int height = b.chance(0.3) ? 5 : 6;
					b.fill(x, 0, z, x, height, z, "alder_log");
				}
				b.fill(1, 4, z, 3, 4, z, "stripped_alder_log[axis=x]");
			} else if (b.chance(0.35)) {
				b.set(b.chance(0.5) ? 0 : 4, 5, z, "alder_fence");
			}
		}
		b.set(0, 7, 16, "amber_lantern");
		b.set(4, 7, 4, "amber_lantern");
		// Rastplatz am Ende.
		b.fill(0, 5, 29, 4, 5, 32, "alder_slab");
		b.fill(0, 4, 29, 4, 4, 32, "alder_planks");
		b.set(1, 6, 32, "alder_stairs[facing=south]");
		b.set(2, 6, 32, "alder_stairs[facing=south]");
		b.set(3, 6, 31, "chest[facing=west]{LootTable:\"lostchapters:chests/boardwalk\"}");
		b.set(0, 6, 32, "barrel[facing=up]");
		b.set(4, 6, 32, "campfire[lit=false]");
		b.save("boardwalk");
	}

	// ---------- Moorkloster ----------

	/** 23 x 16 x 27. Boden-Oberfläche bei y=3 (die Vorlage reicht 4 Blöcke in den Boden). */
	static void monastery(MinecraftServer server, BlockPos origin) {
		StructureBuilder b = new StructureBuilder(server, origin, new Vec3i(23, 16, 27), 3);
		String bricks = "peat_bricks*6 cracked_peat_bricks*2 mossy_peat_bricks*3";
		// Sockel.
		b.fill(0, 0, 0, 22, 2, 26, "peat");
		b.mix(0, 3, 0, 22, 3, 26, "moss_block*3 grass_block*2 peat");
		// Kapelle.
		b.room(1, 3, 1, 9, 11, 19, bricks);
		b.fill(2, 3, 2, 8, 3, 18, "alder_planks");
		for (int y = 12; y <= 14; y++) b.mix(1 + (y - 11), y, 1, 9 - (y - 11), y, 1, bricks);
		for (int y = 12; y <= 14; y++) b.mix(1 + (y - 11), y, 19, 9 - (y - 11), y, 19, bricks);
		for (int i = 0; i <= 4; i++) {
			b.fill(i, 11 + i, 0, i, 11 + i, 20, "alder_stairs[facing=east]");
			b.fill(10 - i, 11 + i, 0, 10 - i, 11 + i, 20, "alder_stairs[facing=west]");
		}
		b.fill(5, 15, 0, 5, 15, 20, "alder_slab");
		for (int z = 4; z <= 16; z += 4) {
			for (int x : new int[] {1, 9}) b.fill(x, 6, z, x, 8, z, b.chance(0.5) ? "air" : "iron_bars");
		}
		b.fill(5, 4, 19, 5, 6, 19, "air");
		b.set(5, 4, 19, "alder_door[half=lower,facing=south]");
		b.set(5, 5, 19, "alder_door[half=upper,facing=south]");
		b.fill(4, 4, 3, 6, 4, 3, "chiseled_peat_bricks");
		b.set(4, 5, 3, "candle[candles=4,lit=true]");
		b.set(6, 5, 3, "candle[candles=3,lit=true]");
		b.set(5, 5, 3, "amber_block");
		b.set(5, 4, 5, "lectern[facing=south]");
		b.set(8, 4, 3, "chest[facing=west]{LootTable:\"lostchapters:chests/monastery\"}");
		b.set(2, 4, 3, "brewing_stand");
		b.fill(2, 4, 6, 2, 5, 7, "bookshelf");
		for (int z = 8; z <= 15; z += 2) {
			b.fill(2, 4, z, 3, 4, z, "alder_stairs[facing=north]");
			b.fill(7, 4, z, 8, 4, z, "alder_stairs[facing=north]");
		}
		b.set(5, 10, 10, "amber_lantern[hanging=true]");
		b.set(2, 10, 2, "cobweb");
		b.set(8, 10, 17, "cobweb");
		// Eingestürzter Teil von Dach und Mauer.
		b.fill(0, 11, 8, 10, 15, 13, "air");
		b.ruin(8, 8, 6, 9, 10, 15, 0.45);
		b.mix(3, 4, 10, 6, 4, 12, "air*4 peat_bricks cracked_peat_bricks moss_carpet*2 alder_slab");
		b.summon("lostchapters:bog_body", 5.5, 4, 14.5, "{PersistenceRequired:1b,Rotation:[0f,0f]}");
		// Kreuzgang mit Altar.
		for (int x = 10; x <= 21; x++) {
			b.mix(x, 4, 1, x, 4, 1, "mossy_peat_brick_wall*2 peat_brick_wall air");
			if (x != 16) b.mix(x, 4, 19, x, 4, 19, "mossy_peat_brick_wall*2 peat_brick_wall air");
		}
		for (int z = 1; z <= 19; z++) b.mix(21, 4, z, 21, 4, z, "mossy_peat_brick_wall*2 peat_brick_wall air");
		for (int[] p : new int[][] {{21, 1}, {21, 7}, {21, 13}, {21, 19}, {13, 1}, {17, 1}, {13, 19}, {19, 19}}) {
			b.fill(p[0], 4, p[1], p[0], 6, p[1], "peat_bricks");
			b.set(p[0], 7, p[1], "amber_lantern");
		}
		b.fill(15, 3, 2, 15, 3, 18, "peat_bricks");
		b.fill(10, 3, 10, 20, 3, 10, "peat_bricks");
		b.fill(13, 4, 8, 18, 4, 12, "peat_bricks");
		b.fill(14, 4, 9, 17, 4, 11, "chiseled_peat_bricks");
		b.set(15, 5, 10, "bog_altar");
		for (int[] p : new int[][] {{13, 8}, {18, 8}, {13, 12}, {18, 12}}) {
			b.set(p[0], 5, p[1], "peat_brick_wall");
			b.set(p[0], 6, p[1], "amber_lantern");
		}
		for (int[] p : new int[][] {{11, 3}, {12, 3}, {11, 4}, {19, 16}, {20, 16}, {20, 17}, {11, 17}, {12, 17}}) {
			b.set(p[0], 4, p[1], "cranberry_bush[age=3]");
		}
		for (int i = 0; i < 18; i++) {
			int x = 10 + b.random.nextInt(11), z = 2 + b.random.nextInt(17);
			if (Math.abs(x - 15) > 3 || Math.abs(z - 10) > 3) b.set(x, 4, z, b.chance(0.6) ? "moss_carpet" : "cotton_grass");
		}
		// Schreibstube.
		b.room(12, 3, 20, 20, 8, 25, bricks);
		b.fill(13, 3, 21, 19, 3, 24, "alder_planks");
		b.fill(16, 4, 20, 16, 5, 20, "air");
		b.fill(12, 9, 20, 20, 9, 25, "alder_slab");
		b.ruin(12, 9, 20, 20, 9, 25, 0.3);
		b.fill(13, 4, 24, 19, 5, 24, "bookshelf");
		b.set(16, 4, 22, "lectern[facing=north]");
		b.set(13, 4, 21, "cauldron");
		b.set(14, 4, 21, "crafting_table");
		b.set(19, 4, 21, "chest[facing=west]{LootTable:\"lostchapters:chests/monastery\"}");
		b.set(18, 4, 21, "candle[candles=2,lit=true]");
		b.set(16, 7, 23, "amber_lantern[hanging=true]");
		b.save("monastery");
	}
}
