package de.derpvpclient.lostchapters.gametest;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * Bauwerke von Kapitel 2 (Küste). Baut sie mit Befehlen in eine Testwelt und speichert sie als Vorlagen nach
 * src/main/resources/data/lostchapters/structure. Structure Void bleibt beim Generieren natürliches Gelände.
 * Bauen: ./gradlew runClientGameTest -Ptest=coaststructures · Ansehen: -Ptest=coastplaces
 */
final class CoastStructures {
	private static final String WALL = "lostchapters:chalk_bricks*6 lostchapters:chalk*1";
	private static final String PLANKS = "lostchapters:driftwood_planks";
	private static final String LOG = "lostchapters:driftwood_log";
	private static final String THATCH = "lostchapters:reed_thatch";

	private final MinecraftServer server;
	private final BlockPos origin;
	private final Vec3i size;
	private final Random random;

	private CoastStructures(MinecraftServer server, BlockPos origin, Vec3i size, long seed) {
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
		this.cmd("setblock " + this.at(x, y, z) + " " + block);
	}

	void fill(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
		this.cmd("fill " + this.at(x1, y1, z1) + " " + this.at(x2, y2, z2) + " " + block);
	}

	/** Zufällige Mischung, z. B. "a*5 b*2". */
	String pick(String palette) {
		List<String> bag = new ArrayList<>();
		for (String p : palette.split(" ")) {
			String[] w = p.split("\\*");
			for (int i = 0; i < (w.length > 1 ? Integer.parseInt(w[1]) : 1); i++) bag.add(w[0]);
		}
		return bag.get(this.random.nextInt(bag.size()));
	}

	void mix(int x1, int y1, int z1, int x2, int y2, int z2, String palette) {
		for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
			for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
				for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) this.set(x, y, z, this.pick(palette));
	}

	boolean chance(double p) {
		return this.random.nextDouble() < p;
	}

	void summon(String type, double x, double y, double z, String nbt) {
		this.cmd("summon " + type + " " + (this.origin.getX() + x) + " " + (this.origin.getY() + y) + " " + (this.origin.getZ() + z) + " " + nbt);
	}

	static String chest(String facing, String table) {
		return "chest[facing=" + facing + "]{LootTable:\"lostchapters:chests/" + table + "\"}";
	}

	/** Satteldach aus Reet entlang der x-Achse: Traufe bei z1/z2, First in der Mitte. */
	void gableRoof(int x1, int x2, int z1, int z2, int y) {
		int half = (z2 - z1) / 2;
		for (int i = 0; i <= half; i++) {
			int zn = z1 + i, zs = z2 - i;
			if (zn >= zs) {
				this.fill(x1, y + i, zn, x2, y + i, zn, THATCH);
				break;
			}
			this.fill(x1, y + i, zn, x2, y + i, zn, "lostchapters:reed_thatch_stairs[facing=south]");
			this.fill(x1, y + i, zs, x2, y + i, zs, "lostchapters:reed_thatch_stairs[facing=north]");
		}
	}

	/** Giebel: füllt das Dreieck unter dem Dach an einer Stirnseite. */
	void gable(int x, int z1, int z2, int y, String block) {
		for (int i = 0; z1 + i + 1 <= z2 - i - 1; i++) this.fill(x, y + i, z1 + i + 1, x, y + i, z2 - i - 1, block);
	}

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

	// ---------- Leuchtturm ----------

	/** 20 x 34 x 13. Boden-Oberfläche bei y=3 (reicht 4 Blöcke in den Fels). Rot-weißer Turm auf den Kreideklippen, daneben die Wärterkate. */
	static void lighthouse(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(20, 34, 13), 21);
		int cx = 6, cz = 6;
		for (int x = 0; x <= 12; x++) {
			for (int z = 0; z <= 12; z++) {
				double d = Math.hypot(x - cx, z - cz);
				if (d > 5.5) continue;
				b.fill(x, 0, z, x, 2, z, "lostchapters:chalk");
				b.set(x, 3, z, b.pick(WALL));
				for (int y = 4; y <= 24; y++) {
					double r = y < 14 ? 4 : 3.4;
					boolean red = ((y - 4) / 4) % 2 == 1;
					if (d <= r + 0.5 && d > r - 0.6) b.set(x, y, z, red ? "red_terracotta" : b.pick(WALL));
					else if (d <= r - 0.6) b.set(x, y, z, "air");
				}
				// Rundgang mit Geländer.
				b.set(x, 25, z, b.pick(WALL));
				if (d > 4.5) b.set(x, 26, z, "lostchapters:driftwood_fence");
				else if (d > 2.5) b.fill(x, 26, z, x, 29, z, "air");
				// Laternenraum aus Glas, Kuppel aus Terrakotta.
				if (d <= 2.5 && d > 1.5) b.fill(x, 26, z, x, 29, z, "glass");
				if (d <= 1.5) b.fill(x, 26, z, x, 29, z, "air");
				if (d <= 3.5) b.set(x, 30, z, "red_terracotta");
				if (d <= 2.2) b.set(x, 31, z, "red_terracotta");
				if (d <= 1.1) b.set(x, 32, z, "red_terracotta");
			}
		}
		b.set(cx, 33, cz, "lightning_rod");
		b.set(cx, 26, cz, "lostchapters:chiseled_chalk_bricks");
		b.fill(cx, 27, cz, cx, 28, cz, "sea_lantern");
		b.set(cx, 29, cz, "glowstone");
		b.fill(cx, 26, cz - 2, cx, 27, cz - 2, "air");
		// Leiter an der Nordwand, Zwischenböden mit Luke.
		for (int y : new int[] {11, 18}) {
			for (int x = 3; x <= 9; x++)
				for (int z = 3; z <= 9; z++)
					if (Math.hypot(x - cx, z - cz) <= (y < 14 ? 3.4 : 2.8)) b.set(x, y, z, PLANKS);
			b.set(cx + 1, y + 3, cz, "lantern[hanging=true]");
		}
		int ladderZ = cz - 2;
		b.fill(cx, 4, ladderZ - 1, cx, 24, ladderZ - 1, "lostchapters:chalk_bricks");
		b.fill(cx, 4, ladderZ, cx, 25, ladderZ, "ladder[facing=south]");
		// Tür im Süden, Fenster auf jeder Höhe.
		b.fill(cx, 4, cz + 4, cx, 5, cz + 4, "air");
		b.set(cx, 4, cz + 4, "lostchapters:driftwood_door[half=lower,facing=south]");
		b.set(cx, 5, cz + 4, "lostchapters:driftwood_door[half=upper,facing=south]");
		for (int y : new int[] {8, 15, 22}) {
			int r = y < 14 ? 4 : 3;
			b.set(cx + r, y, cz, "glass_pane[east=true,west=true]");
			b.set(cx - r, y, cz, "glass_pane[east=true,west=true]");
			b.set(cx, y, cz + r, "glass_pane[north=true,south=true]");
		}
		b.set(cx + 2, 4, cz + 2, "barrel[facing=up]");
		b.set(cx - 2, 4, cz + 2, "lantern");
		// Wärterkate im Osten.
		b.fill(11, 0, 3, 17, 2, 9, "lostchapters:chalk");
		b.fill(11, 3, 3, 17, 3, 9, PLANKS);
		b.fill(11, 4, 3, 17, 6, 9, PLANKS);
		b.fill(12, 4, 4, 16, 6, 8, "air");
		for (int[] c : new int[][] {{11, 3}, {17, 3}, {11, 9}, {17, 9}}) b.fill(c[0], 4, c[1], c[0], 6, c[1], LOG);
		b.gableRoof(10, 18, 2, 10, 7);
		b.gable(11, 2, 10, 7, PLANKS);
		b.gable(17, 2, 10, 7, PLANKS);
		b.set(14, 4, 9, "lostchapters:driftwood_door[half=lower,facing=south]");
		b.set(14, 5, 9, "lostchapters:driftwood_door[half=upper,facing=south]");
		b.set(17, 5, 6, "glass_pane[north=true,south=true]");
		b.set(12, 5, 3, "glass_pane[east=true,west=true]");
		b.set(16, 4, 4, chest("west", "lighthouse"));
		b.set(16, 4, 5, "smoker[facing=west]");
		b.set(12, 4, 4, "crafting_table");
		b.set(12, 4, 8, "barrel[facing=up]");
		b.set(13, 4, 8, "lostchapters:salt_block");
		b.set(16, 4, 8, "candle[candles=2,lit=true]");
		b.set(14, 6, 6, "lantern[hanging=true]");
		b.save("lighthouse");
	}

	// ---------- Fischerkate ----------

	/** 11 x 13 x 13. Boden bei y=3 (die Pfähle reichen 4 Blöcke tief). Pfahlhaus im Watt mit Steg und Räucherfeuer. */
	static void fisherHut(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(11, 13, 13), 22);
		for (int x : new int[] {1, 5, 9}) for (int z : new int[] {1, 5, 9}) b.fill(x, 0, z, x, 6, z, LOG);
		b.fill(1, 6, 1, 9, 6, 9, PLANKS);
		for (int x = 1; x <= 9; x++) for (int z = 1; z <= 9; z++) if (b.chance(0.06)) b.set(x, 6, z, "lostchapters:driftwood_slab[type=top]");
		// Hütte.
		b.fill(2, 7, 1, 8, 9, 6, PLANKS);
		b.fill(3, 7, 2, 7, 9, 5, "air");
		for (int[] c : new int[][] {{2, 1}, {8, 1}, {2, 6}, {8, 6}}) b.fill(c[0], 7, c[1], c[0], 9, c[1], LOG);
		b.gableRoof(1, 9, 0, 7, 10);
		b.gable(2, 0, 7, 10, PLANKS);
		b.gable(8, 0, 7, 10, PLANKS);
		b.set(5, 7, 6, "lostchapters:driftwood_door[half=lower,facing=south]");
		b.set(5, 8, 6, "lostchapters:driftwood_door[half=upper,facing=south]");
		b.set(2, 8, 3, "glass_pane[north=true,south=true]");
		b.set(8, 8, 4, "glass_pane[north=true,south=true]");
		b.set(3, 7, 2, chest("south", "fisher_hut"));
		b.set(4, 7, 2, "barrel[facing=up]");
		b.set(7, 7, 2, "lostchapters:salt_block");
		b.set(7, 7, 3, "cauldron");
		b.set(3, 7, 5, "lostchapters:driftwood_trapdoor[half=bottom,open=false]");
		b.set(5, 9, 3, "lantern[hanging=true]");
		// Vorplatz mit Geländer, Räucherfeuer und Netztrockner.
		for (int x = 1; x <= 9; x++) if (x != 5) b.set(x, 7, 9, "lostchapters:driftwood_fence");
		for (int z = 7; z <= 9; z++) {
			b.set(1, 7, z, "lostchapters:driftwood_fence");
			b.set(9, 7, z, "lostchapters:driftwood_fence");
		}
		b.set(7, 7, 8, "campfire[lit=true]");
		b.set(3, 7, 8, "barrel[facing=up]");
		b.fill(9, 8, 7, 9, 8, 9, "lostchapters:driftwood_fence");
		b.set(9, 9, 8, "lantern");
		// Treppe hinunter ins Watt.
		b.set(5, 5, 10, "lostchapters:driftwood_stairs[facing=north]");
		b.set(5, 4, 11, "lostchapters:driftwood_stairs[facing=north]");
		b.set(5, 3, 12, "lostchapters:driftwood_stairs[facing=north]");
		b.fill(5, 0, 11, 5, 3, 11, LOG);
		b.save("fisher_hut");
	}

	// ---------- Warft ----------

	/** 25 x 17 x 25. Boden-Oberfläche bei y=2 (reicht 3 Blöcke tief). Aufgeschütteter Hügel mit friesischem Reetdachhof. */
	static void warft(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(25, 17, 25), 23);
		int cx = 12, cz = 12;
		int[][] top = new int[25][25];
		for (int x = 0; x < 25; x++) {
			for (int z = 0; z < 25; z++) {
				double d = Math.hypot(x - cx, z - cz);
				if (d > 12) continue;
				int h = d < 8 ? 4 : (int) Math.round(4 * (12 - d) / 4.0);
				top[x][z] = 2 + h;
				b.fill(x, 0, z, x, 1 + h, z, "dirt");
				b.set(x, 2 + h, z, "grass_block");
				if (h < 4 && b.chance(0.3)) b.set(x, 3 + h, z, b.chance(0.5) ? "short_grass" : "lostchapters:sea_lavender");
			}
		}
		// Langes Haus: Wohnteil aus Ziegeln, Stall aus Treibholz, alles unter einem Walmdach aus Reet.
		int x1 = 6, x2 = 18, z1 = 9, z2 = 15, floor = 6;
		b.fill(x1, floor, z1, x2, floor, z2, PLANKS);
		b.fill(x1, floor + 1, z1, x2, floor + 3, z2, "bricks");
		b.fill(13, floor + 1, z1, x2, floor + 3, z2, PLANKS);
		b.fill(x1 + 1, floor + 1, z1 + 1, x2 - 1, floor + 3, z2 - 1, "air");
		for (int[] c : new int[][] {{x1, z1}, {x2, z1}, {x1, z2}, {x2, z2}, {13, z1}, {13, z2}}) b.fill(c[0], floor + 1, c[1], c[0], floor + 3, c[1], LOG);
		for (int i = 0; i <= 4; i++) {
			int ax = x1 - 1 + i, bx = x2 + 1 - i, az = z1 - 1 + i, bz = z2 + 1 - i, y = floor + 4 + i;
			if (az >= bz) break;
			b.fill(ax, y, az, bx, y, az, "lostchapters:reed_thatch_stairs[facing=south]");
			b.fill(ax, y, bz, bx, y, bz, "lostchapters:reed_thatch_stairs[facing=north]");
			b.fill(ax, y, az + 1, ax, y, bz - 1, "lostchapters:reed_thatch_stairs[facing=east]");
			b.fill(bx, y, az + 1, bx, y, bz - 1, "lostchapters:reed_thatch_stairs[facing=west]");
			for (int[] c : new int[][] {{ax, az}, {bx, az}, {ax, bz}, {bx, bz}}) b.set(c[0], y, c[1], THATCH);
			if (az + 1 >= bz - 1) b.fill(ax + 1, y, az + 1, bx - 1, y, bz - 1, THATCH);
		}
		b.fill(x1 + 4, floor + 7, z1 + 3, x2 - 4, floor + 7, z1 + 3, THATCH);
		b.set(9, floor + 8, 12, "bricks");
		b.set(9, floor + 9, 12, "campfire[lit=false]");
		// Türen und Fenster.
		b.set(9, floor + 1, z2, "lostchapters:driftwood_door[half=lower,facing=south]");
		b.set(9, floor + 2, z2, "lostchapters:driftwood_door[half=upper,facing=south]");
		b.fill(15, floor + 1, z2, 16, floor + 2, z2, "air");
		b.set(15, floor + 1, z2, "lostchapters:driftwood_fence_gate[facing=south]");
		b.set(16, floor + 1, z2, "lostchapters:driftwood_fence_gate[facing=south]");
		for (int x : new int[] {7, 11}) {
			b.set(x, floor + 2, z1, "glass_pane[east=true,west=true]");
			b.set(x, floor + 2, z2, "glass_pane[east=true,west=true]");
		}
		b.set(x1, floor + 2, 12, "glass_pane[north=true,south=true]");
		// Wohnteil.
		b.set(7, floor + 1, 10, chest("south", "warft"));
		b.set(8, floor + 1, 10, "smoker[facing=south]");
		b.set(9, floor + 1, 10, "bricks");
		b.set(9, floor + 2, 10, "campfire[lit=true]");
		b.set(10, floor + 1, 10, "barrel[facing=up]");
		b.set(11, floor + 1, 10, "lostchapters:salt_block");
		b.set(7, floor + 1, 14, "red_bed[part=head,facing=west]");
		b.set(8, floor + 1, 14, "red_bed[part=foot,facing=west]");
		b.set(11, floor + 1, 13, "lostchapters:driftwood_fence");
		b.set(11, floor + 2, 13, "white_carpet");
		b.set(10, floor + 1, 13, "lostchapters:driftwood_stairs[facing=east]");
		b.set(10, floor + 3, 12, "lantern[hanging=true]");
		b.fill(12, floor + 1, 10, 12, floor + 3, 14, "bricks");
		b.set(12, floor + 1, 12, "air");
		b.set(12, floor + 2, 12, "air");
		// Stall mit Heu und Tieren.
		b.fill(14, floor + 1, 10, 17, floor + 1, 10, "hay_block");
		b.set(17, floor + 2, 10, "hay_block");
		b.set(17, floor + 1, 14, "composter");
		b.set(15, floor + 3, 12, "lantern[hanging=true]");
		b.summon("sheep", 15.5, floor + 1, 12.5, "{PersistenceRequired:1b}");
		b.summon("cow", 16.5, floor + 1, 13.5, "{PersistenceRequired:1b}");
		// Brunnen, Gänseweide und ein Weg den Hügel hinab.
		b.fill(4, 6, 5, 6, 6, 7, "lostchapters:chalk_bricks");
		b.set(5, 6, 6, "water");
		for (int[] p : new int[][] {{4, 7, 5}, {6, 7, 5}, {4, 7, 7}, {6, 7, 7}}) b.set(p[0], p[1], p[2], "lostchapters:driftwood_fence");
		b.fill(4, 8, 5, 6, 8, 7, "lostchapters:reed_thatch_slab");
		for (int z = 16; z <= 24; z++) if (top[9][z] > 0) b.set(9, top[9][z], z, "dirt_path");
		for (int x = 14; x <= 20; x++) {
			if (top[x][4] > 0) b.set(x, top[x][4] + 1, 4, "lostchapters:driftwood_fence");
			if (top[x][8] > 0 && x != 17) b.set(x, top[x][8] + 1, 8, "lostchapters:driftwood_fence");
		}
		for (int z = 4; z <= 8; z++) {
			if (top[14][z] > 0) b.set(14, top[14][z] + 1, z, "lostchapters:driftwood_fence");
			if (top[20][z] > 0) b.set(20, top[20][z] + 1, z, "lostchapters:driftwood_fence");
		}
		b.summon("lostchapters:brent_goose", 16.5, 7, 6.5, "{PersistenceRequired:1b}");
		b.summon("lostchapters:brent_goose", 18.5, 7, 5.5, "{PersistenceRequired:1b}");
		b.save("warft");
	}

	// ---------- Schmugglerhöhle ----------

	/** 15 x 14 x 15. Oberfläche bei y=12 (reicht 13 Blöcke tief). Unter einer Falltür im Gras: Schacht hinab in eine Kreidehöhle voller Schmuggelgut. */
	static void smugglersCave(MinecraftServer server, BlockPos origin) {
		CoastStructures b = new CoastStructures(server, origin, new Vec3i(15, 14, 15), 24);
		String rock = "lostchapters:chalk*8 lostchapters:flint_nodule stone";
		b.mix(0, 0, 0, 14, 6, 14, rock);
		for (int x = 1; x <= 13; x++)
			for (int y = 1; y <= 5; y++)
				for (int z = 1; z <= 13; z++) {
					double e = Math.pow((x - 7) / 6.2, 2) + Math.pow((y - 2.2) / 3.4, 2) + Math.pow((z - 7) / 5.6, 2);
					if (e < 1 - b.random.nextDouble() * 0.12) b.set(x, y, z, "air");
				}
		b.fill(2, 0, 2, 12, 0, 12, "lostchapters:chalk");
		b.mix(3, 1, 3, 11, 1, 11, "air*12 gravel lostchapters:shell_grit");
		// Schacht mit Leiter und versteckter Falltür.
		b.mix(6, 6, 6, 8, 11, 8, rock);
		b.fill(7, 5, 7, 7, 12, 7, "air");
		b.fill(7, 5, 7, 7, 11, 7, "ladder[facing=south]");
		b.set(7, 12, 7, "lostchapters:driftwood_trapdoor[half=top,open=false,facing=south]");
		b.set(7, 1, 7, "air");
		// Schmuggelgut.
		b.set(3, 1, 6, chest("east", "smugglers_cave"));
		b.set(11, 1, 9, chest("west", "smugglers_cave"));
		for (int[] p : new int[][] {{3, 1, 8}, {3, 1, 9}, {3, 2, 9}, {4, 1, 10}, {10, 1, 4}, {11, 1, 5}}) b.set(p[0], p[1], p[2], "barrel[facing=up]");
		for (int[] p : new int[][] {{10, 1, 10}, {11, 1, 10}, {11, 2, 10}, {10, 1, 11}}) b.set(p[0], p[1], p[2], "lostchapters:salt_block");
		b.fill(6, 1, 10, 8, 1, 10, PLANKS);
		b.set(7, 2, 10, "candle[candles=3,lit=true]");
		b.set(6, 2, 10, "lostchapters:driftwood_pressure_plate");
		b.set(5, 1, 10, "lostchapters:driftwood_stairs[facing=east]");
		b.set(9, 1, 10, "lostchapters:driftwood_stairs[facing=west]");
		b.set(4, 4, 7, "lantern[hanging=true]");
		b.set(10, 4, 7, "lantern[hanging=true]");
		b.set(4, 1, 4, "tnt");
		b.set(3, 3, 4, "cobweb");
		b.set(11, 3, 11, "cobweb");
		b.save("smugglers_cave");
	}

	// ---------- Spieltests ----------

	/** Baut alle Küsten-Bauwerke und speichert die Vorlagen. */
	static void build(ClientGameTestContext context) {
		try (TestSingleplayerContext world = context.worldBuilder().create()) {
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				run(server, "gamerule doMobSpawning false");
				run(server, "forceload add 0 0 160 40");
			});
			context.waitTicks(40);
			world.getServer().runOnServer(server -> {
				lighthouse(server, new BlockPos(0, -40, 0));
				fisherHut(server, new BlockPos(30, -40, 0));
				warft(server, new BlockPos(50, -40, 0));
				smugglersCave(server, new BlockPos(90, -40, 0));
			});
			context.waitTicks(20);
		}
	}

	/** Sucht jedes Küsten-Bauwerk in einer echten Welt und macht Bilder. Ergebnis in coastplaces-result.txt. */
	static void places(ClientGameTestContext context) {
		StringBuilder result = new StringBuilder();
		try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> s.setSeed("lostchapters")).create()) {
			context.waitTicks(100);
			world.getServer().runOnServer(server -> {
				for (String c : new String[] {"time set 6000", "gamerule doDaylightCycle false", "weather clear", "gamemode spectator @a"}) run(server, c);
			});
			for (String name : new String[] {"lighthouse", "fisher_hut", "warft", "smugglers_cave"}) {
				var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
					net.minecraft.resources.Identifier.fromNamespaceAndPath("lostchapters", name));
				BoundingBox box = world.getServer().computeOnServer(server -> {
					var level = server.overworld();
					var holder = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).getOrThrow(key);
					BlockPos found = level.findNearestMapStructure(net.minecraft.core.HolderSet.direct(holder), BlockPos.ZERO, 300, false);
					if (found == null) return null;
					var start = level.structureManager().getStartForStructure(holder.value(), level.getChunk(found));
					return start == null || start.getPieces().isEmpty() ? null : start.getPieces().get(0).getBoundingBox();
				});
				result.append(name).append(": ").append(box).append('\n');
				if (box == null) continue;
				var c = box.getCenter();
				world.getServer().runOnServer(server -> run(server, "tp @a " + (c.getX() + 0.5) + " " + (box.maxY() + 3) + " " + (box.maxZ() + 14) + " 180 20"));
				context.waitTicks(200);
				context.takeScreenshot("coastplace-" + name + "-1");
				world.getServer().runOnServer(server -> run(server, "tp @a " + (box.minX() - 10) + " " + (box.maxY() + 6) + " " + (box.minZ() - 10) + " -45 30"));
				context.waitTicks(60);
				context.takeScreenshot("coastplace-" + name + "-2");
				if (name.equals("smugglers_cave") || name.equals("lighthouse")) {
					world.getServer().runOnServer(server -> {
						BlockPos p = findBlock(server, box, name.equals("lighthouse") ? "sea_lantern" : "candle");
						if (p != null) run(server, "tp @a " + (p.getX() + 0.5) + " " + (p.getY() + (name.equals("lighthouse") ? -1 : 2)) + " "
							+ (p.getZ() + (name.equals("lighthouse") ? 4.5 : -3.5)) + (name.equals("lighthouse") ? " 180 10" : " 0 30"));
					});
					context.waitTicks(40);
					context.takeScreenshot("coastplace-" + name + "-inside");
				}
			}
		}
		try {
			Files.writeString(FabricLoader.getInstance().getGameDir().resolve("coastplaces-result.txt"), result);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	private static BlockPos findBlock(MinecraftServer server, BoundingBox box, String id) {
		var level = server.overworld();
		for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
			if (net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().equals(id)) return p.immutable();
		}
		return null;
	}

	private static void run(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
	}
}
