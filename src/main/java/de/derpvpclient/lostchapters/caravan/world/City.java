package de.derpvpclient.lostchapters.caravan.world;

import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.block.CanalTileBlock;
import de.derpvpclient.lostchapters.caravan.block.ClayJarBlock;
import de.derpvpclient.lostchapters.caravan.block.DateClusterBlock;
import de.derpvpclient.lostchapters.caravan.block.PetroglyphBlock;
import de.derpvpclient.lostchapters.caravan.block.SluiceWheelBlock;
import de.derpvpclient.lostchapters.caravan.block.SunSailBlock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Bauplan der versunkenen Stadt in Koordinaten um den Brunnen (0 = Pflaster). Stufe 0 baut die Weltgenerierung,
 * die Stufen 1 bis 3 setzt der Brunnen, wenn die Schleusen aufgehen. Aus demselben Startwert entsteht immer derselbe Plan.
 */
public final class City {
	/** Halbmesser von Stadt und Sandhügel. */
	public static final int RADIUS = 36;
	public static final int BOTTOM = -12, TOP = 22;
	private static final int TUNNEL = -9;

	/** stage: ab wann der Block da ist. */
	public record Cell(BlockState state, int stage) {}

	/** Was in der Stadt wohnt: Punkte für Händler, Krugkriecher und Skorpione. */
	public final List<BlockPos> traders = new ArrayList<>(), crawlers = new ArrayList<>(), scorpions = new ArrayList<>(), chests = new ArrayList<>();
	public final Map<BlockPos, BlockState> base = new HashMap<>();
	/** Je Stufe das, was dazukommt. */
	public final List<Map<BlockPos, BlockState>> later = List.of(new HashMap<>(), new HashMap<>(), new HashMap<>());

	private static final BlockState AIR = Blocks.AIR.defaultBlockState();
	private static final BlockState WALL = Blocks.CUT_SANDSTONE.defaultBlockState();
	private static final BlockState SMOOTH = Blocks.SMOOTH_SANDSTONE.defaultBlockState();
	private static final BlockState PLAIN = Blocks.SANDSTONE.defaultBlockState();
	private static final BlockState TILE = CaravanBlocks.TURQUOISE_TILES.defaultBlockState();
	private static final BlockState ORNATE = CaravanBlocks.ORNATE_TURQUOISE_TILES.defaultBlockState();
	private static final BlockState LATTICE = CaravanBlocks.WIND_LATTICE.defaultBlockState();
	private static final BlockState WATER = Blocks.WATER.defaultBlockState();
	private final RandomSource random;
	private final SmoothSand sand;

	private City(long seed) {
		this.random = RandomSource.create(seed);
		this.sand = new SmoothSand(seed);
		this.tunnels();
		this.sandRoom();
		this.canalRoom();
		this.jarRoom();
		this.plaza();
		this.palace();
		this.house(-30, -9, 9, 9, 5, Direction.EAST);
		this.house(21, -7, 9, 9, 6, Direction.WEST);
		this.house(-14, 19, 9, 8, 5, Direction.NORTH);
		this.house(6, 20, 10, 8, 6, Direction.NORTH);
		this.house(-30, 3, 8, 7, 4, Direction.EAST);
		this.house(22, 5, 8, 7, 4, Direction.WEST);
		for (int x : new int[] {-20, 20}) for (int z : new int[] {-17, 15}) this.windTower(x, z);
		this.greenery();
		this.bazaar();
	}

	private static City last;
	private static long lastSeed;

	public static synchronized City of(long seed) {
		if (last == null || lastSeed != seed) {
			last = new City(seed);
			lastSeed = seed;
		}
		return last;
	}

	/** So hoch liegt der Sand über dem Pflaster (0 = keiner). */
	public int sandHeight(int x, int z, int stage) {
		if (stage >= 3) return 0;
		double d = Math.sqrt(x * x + z * z) / RADIUS;
		if (d >= 1) return 0;
		double dome = 1 - d * d, rough = this.sand.at(x, z);
		double h = switch (stage) {
			case 0 -> 11 * Math.pow(dome, 0.8) + rough * 2.5 * dome;
			case 1 -> 5 * Math.sqrt(dome) * (0.35 + 0.65 * rough) + 0.5;
			// Zuletzt liegen nur noch Verwehungen am Rand.
			default -> d < 0.45 ? 0 : (rough - 0.45) * 6 * dome;
		};
		return Math.max(0, (int) Math.round(h));
	}

	// ---------- Helfer ----------

	private void set(int x, int y, int z, BlockState state) {
		this.base.put(new BlockPos(x, y, z), state);
	}

	private void later(int stage, int x, int y, int z, BlockState state) {
		this.later.get(stage - 1).put(new BlockPos(x, y, z), state);
	}

	private void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
		for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) this.set(x, y, z, state);
	}

	/** Mauerwerk mit etwas Abwechslung, damit große Wände nicht kahl wirken. */
	private BlockState masonry(int y) {
		return y == 0 ? WALL : this.random.nextInt(9) == 0 ? PLAIN : SMOOTH;
	}

	/** Hohler Raum mit Wänden aus geschnittenem Sandstein, Maße innen. */
	private void chamber(int x0, int z0, int x1, int z1, int height) {
		for (int x = x0 - 1; x <= x1 + 1; x++) for (int z = z0 - 1; z <= z1 + 1; z++) for (int y = TUNNEL - 1; y <= TUNNEL + height; y++) {
			boolean inside = x >= x0 && x <= x1 && z >= z0 && z <= z1 && y >= TUNNEL && y < TUNNEL + height;
			if (inside) this.set(x, y, z, AIR);
			else if (this.base.get(new BlockPos(x, y, z)) != AIR) this.set(x, y, z, y == TUNNEL + 2 ? TILE : y == TUNNEL - 1 ? SMOOTH : WALL);
		}
	}

	private static BlockState facing(Block block, Direction d) {
		return block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d);
	}

	private static BlockState stairs(Block block, Direction d) {
		return block.defaultBlockState().setValue(StairBlock.FACING, d);
	}

	private BlockState jar(ClayJarBlock.Content content) {
		return CaravanBlocks.CLAY_JAR.defaultBlockState().setValue(ClayJarBlock.CONTENT, content);
	}

	private void lamp(int x, int y, int z) {
		this.set(x, y, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}

	// ---------- Unter der Stadt ----------

	/** Ringkanal, der die vier Windtürme verbindet, mit trockener Rinne in der Mitte. */
	private void tunnels() {
		for (int s : new int[] {-17, 15}) this.chamber(-21, s - 1, 21, s + 1, 4);
		for (int s : new int[] {-20, 20}) this.chamber(s - 1, -18, s + 1, 16, 4);
		for (int x = -21; x <= 21; x++) for (int s : new int[] {-17, 15}) this.gutter(x, s);
		for (int z = -17; z <= 15; z++) for (int s : new int[] {-20, 20}) this.gutter(s, z);
		for (int i = -14; i <= 14; i += 7) {
			for (int s : new int[] {-17, 15}) if (i != 0) this.lamp(i, TUNNEL + 3, s);
			for (int s : new int[] {-20, 20}) this.lamp(s, TUNNEL + 3, i - 1);
		}
	}

	private void gutter(int x, int z) {
		this.set(x, TUNNEL - 1, z, AIR);
		this.set(x, TUNNEL - 2, z, TILE);
		// Mit der ersten Schleuse läuft wieder Wasser.
		this.later(1, x, TUNNEL - 1, z, WATER);
	}

	private void wheel(int x, int y, int z, Direction out, SluiceWheelBlock.Lock lock) {
		this.set(x, y, z, facing(CaravanBlocks.SLUICE_WHEEL, out).setValue(SluiceWheelBlock.LOCK, lock));
		Direction side = out.getClockWise();
		for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++)
			this.set(x - out.getStepX() + side.getStepX() * i, y + j, z - out.getStepZ() + side.getStepZ() * i, i == 0 && j == 0 ? ORNATE : TILE);
	}

	/** Schleuse 1: ein Raum voll Rieselsand. Wer sich zum Rad gräbt, bekommt immer neuen Sand auf den Kopf. */
	private void sandRoom() {
		this.chamber(-5, -30, 5, -20, 6);
		for (int x = -1; x <= 1; x++) for (int y = TUNNEL; y < TUNNEL + 3; y++) this.set(x, y, -19, AIR);
		for (int x = -5; x <= 5; x++) for (int z = -29; z <= -20; z++) {
			int h = z == -20 ? 3 : 5 + this.random.nextInt(2);
			// Schräge zum Eingang, sonst rutscht der Sand sofort in den Kanal.
			for (int y = 0; y < Math.min(6, h); y++) if (z < -20 || Math.abs(x) > 1) this.set(x, TUNNEL + y, z, Blocks.SAND.defaultBlockState());
		}
		this.wheel(0, TUNNEL + 1, -30, Direction.SOUTH, SluiceWheelBlock.Lock.NONE);
		for (int x : new int[] {-4, 4}) this.set(x, TUNNEL + 4, -31, Blocks.GLOWSTONE.defaultBlockState());
		this.scorpions.add(new BlockPos(-10, TUNNEL, -18));
		this.scorpions.add(new BlockPos(10, TUNNEL, -16));
	}

	/** Schleuse 2: das Kanalrätsel. Die Lösung wird ausgewürfelt, danach wird jeder Stein zufällig verdreht. */
	private void canalRoom() {
		this.chamber(23, -6, 32, 4, 5);
		for (int z = -2; z <= 0; z++) for (int y = TUNNEL; y < TUNNEL + 3; y++) this.set(22, y, z, AIR);
		// Feld 5 x 5 im Boden, x 25 bis 29, z -3 bis 1. Quelle links, Ablauf rechts.
		int floor = TUNNEL - 1, x0 = 25, z0 = -3;
		int[][] type = new int[5][5];
		int row = this.random.nextInt(5), start = row;
		Direction in = Direction.WEST;
		for (int col = 0; col < 5; col++) {
			int to = col == 4 ? row : this.random.nextInt(5);
			if (to == row) type[col][row] = 1;
			else {
				int dir = Integer.signum(to - row);
				type[col][row] = 2;
				for (int r = row + dir; r != to; r += dir) type[col][r] = 1;
				type[col][to] = 2;
				row = to;
			}
		}
		for (int c = 0; c < 5; c++) for (int r = 0; r < 5; r++) {
			int t = type[c][r] == 0 ? 1 + this.random.nextInt(2) : type[c][r];
			this.set(x0 + c, floor, z0 + r, facing(CaravanBlocks.CANAL_TILE, Direction.from2DDataValue(this.random.nextInt(4)))
				.setValue(CanalTileBlock.SHAPE, t == 1 ? CanalTileBlock.Shape.STRAIGHT : CanalTileBlock.Shape.CORNER));
		}
		this.set(x0 - 1, floor, z0 + start, facing(CaravanBlocks.CANAL_TILE, in.getOpposite()).setValue(CanalTileBlock.SHAPE, CanalTileBlock.Shape.SPRING).setValue(CanalTileBlock.FILLED, true));
		this.set(x0 + 5, floor, z0 + row, facing(CaravanBlocks.CANAL_TILE, Direction.WEST).setValue(CanalTileBlock.SHAPE, CanalTileBlock.Shape.END));
		// Das Rad hängt dem Ablauf gegenüber an der Wand.
		this.wheel(32, TUNNEL + 1, Math.clamp(z0 + row, -4, 2), Direction.WEST, SluiceWheelBlock.Lock.CANAL);
		for (int z : new int[] {-5, 3}) for (int x : new int[] {24, 31}) this.lamp(x, TUNNEL + 4, z);
		for (int z : new int[] {-6, 4}) for (int x = 24; x <= 31; x += 7) this.set(x, TUNNEL, z, this.jar(ClayJarBlock.Content.LOOT));
	}

	/** Schleuse 3: das Krüglager. In einem Krug liegt die Kurbel, in manchen wohnt jemand. */
	private void jarRoom() {
		this.chamber(-33, -6, -23, 4, 5);
		for (int z = -2; z <= 0; z++) for (int y = TUNNEL; y < TUNNEL + 3; y++) this.set(-22, y, z, AIR);
		List<BlockPos> spots = new ArrayList<>();
		for (int x = -32; x <= -24; x++) for (int z = -6; z <= 4; z++) {
			if (Math.floorMod(z, 5) == 4 || z == 0 || z == -2 || x % 4 == 0) continue;
			spots.add(new BlockPos(x, TUNNEL, z));
			if (this.random.nextInt(3) == 0) spots.add(new BlockPos(x, TUNNEL + 1, z));
		}
		int crank = this.random.nextInt(spots.size());
		for (int i = 0; i < spots.size(); i++) this.base.put(spots.get(i), this.jar(i == crank ? ClayJarBlock.Content.CRANK : ClayJarBlock.Content.LOOT));
		int crawlers = 0;
		for (BlockPos p : spots) {
			if (crawlers == 5 || this.random.nextInt(4) != 0 || p.equals(spots.get(crank)) || p.getY() != TUNNEL || spots.contains(p.above())) continue;
			this.base.put(p, AIR);
			this.crawlers.add(p);
			crawlers++;
		}
		this.wheel(-33, TUNNEL + 1, -1, Direction.EAST, SluiceWheelBlock.Lock.CRANK);
		for (int z : new int[] {-4, 2}) for (int x : new int[] {-31, -25}) this.lamp(x, TUNNEL + 4, z);
	}

	// ---------- Auf dem Platz ----------

	private static double basin(int x, int z) {
		return Math.max(Math.max(Math.abs(x), Math.abs(z)), (Math.abs(x) + Math.abs(z)) * 0.72);
	}

	private void plaza() {
		for (int x = -RADIUS; x <= RADIUS; x++) for (int z = -RADIUS; z <= RADIUS; z++) {
			double d = Math.sqrt(x * x + z * z), b = basin(x, z);
			if (d > RADIUS - 3) continue;
			if (b <= 7) {
				boolean edge = b > 6;
				for (int y = -3; y <= 0; y++) this.set(x, y, z, y == -3 ? TILE : edge ? TILE : AIR);
				if (edge) this.set(x, 1, z, Math.floorMod(x + z, 4) == 0 ? ORNATE : CaravanBlocks.TURQUOISE_TILE_SLAB.defaultBlockState());
				else {
					this.later(1, x, -2, z, WATER);
					this.later(2, x, -1, z, WATER);
					this.later(3, x, 0, z, WATER);
				}
			} else {
				boolean path = Math.abs(x) <= 2 || Math.abs(z) <= 2 || d < 12;
				BlockState s = path ? (this.random.nextInt(5) == 0 ? PLAIN : WALL) : this.random.nextInt(3) == 0 ? SMOOTH : Blocks.SAND.defaultBlockState();
				this.set(x, -1, z, PLAIN);
				this.set(x, 0, z, s);
			}
		}
		// Sockel mit dem Brunnen.
		for (int y = -2; y <= 0; y++) this.set(0, y, 0, ORNATE);
		this.set(0, 1, 0, CaravanBlocks.CITY_WELL.defaultBlockState());
	}

	/** Kuppelbau im Norden. */
	private void palace() {
		int x0 = -11, x1 = 11, z0 = -28, z1 = -13, h = 7;
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
			boolean wall = x == x0 || x == x1 || z == z0 || z == z1;
			this.set(x, 0, z, (x + z) % 2 == 0 ? SMOOTH : wall ? WALL : TILE);
			for (int y = 1; y <= h; y++) this.set(x, y, z, wall ? (y == h - 1 ? TILE : this.masonry(y)) : AIR);
			this.set(x, h + 1, z, wall ? WALL : SMOOTH);
			if (wall && (x + z) % 2 == 0) this.set(x, h + 2, z, WALL);
		}
		// Portal mit türkisem Rahmen.
		for (int x = -3; x <= 3; x++) for (int y = 1; y <= 7; y++) {
			boolean frame = Math.abs(x) == 3 || y == 7;
			boolean open = Math.abs(x) <= 1 && y <= 4 || x == 0 && y == 5;
			this.set(x, y, z1 + (frame ? 1 : 0), frame ? TILE : open ? AIR : y == 6 && x == 0 ? ORNATE : SMOOTH);
			if (frame && y < 7) this.set(x, y, z1, WALL);
		}
		for (int s : new int[] {-1, 1}) for (int x : new int[] {5, 8}) for (int y = 3; y <= 4; y++) this.set(s * x, y, z1, LATTICE);
		for (int z = -25; z <= -16; z += 3) for (int s : new int[] {x0, x1}) for (int y = 3; y <= 4; y++) this.set(s, y, z, LATTICE);
		// Trommel und Kuppel, innen offen.
		int cz = -20;
		for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
			double d = Math.sqrt(x * x + z * z);
			if (d < 5.6) this.set(x, h + 1, cz + z, AIR);
			if (d <= 6.6 && d >= 5.6) for (int y = h + 1; y <= h + 3; y++) this.set(x, y, cz + z, y == h + 3 ? TILE : (x == 0 || z == 0) ? LATTICE : SMOOTH);
			else if (d < 5.6) for (int y = h + 2; y <= h + 3; y++) this.set(x, y, cz + z, AIR);
			for (int y = 0; y <= 8; y++) {
				// Zwiebelform: erst leicht ausladend, dann spitz.
				double r = 6.9 * Math.pow(Math.max(0, 1 - Math.pow(y / 8.6, 1.7)), 0.62);
				if (d <= r) this.set(x, h + 4 + y, cz + z, d > r - 1.25 || y == 8 ? TILE : AIR);
			}
		}
		this.set(0, h + 13, cz, Blocks.GOLD_BLOCK.defaultBlockState());
		this.set(0, h + 14, cz, Blocks.LIGHTNING_ROD.weathering().unaffected().defaultBlockState());
		// Säulen, Laternen und die Schatzkammer hinten.
		for (int s : new int[] {-1, 1}) for (int z : new int[] {-25, -16}) {
			for (int y = 1; y <= h; y++) this.set(s * 7, y, z, y == 1 || y == h ? Blocks.CHISELED_SANDSTONE.defaultBlockState() : Blocks.CUT_SANDSTONE.defaultBlockState());
			this.later(3, s * 6, h, z, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
		}
		for (int x = -2; x <= 2; x++) for (int z = -26; z <= -24; z++) this.set(x, 1, z, z == -24 ? stairs(CaravanBlocks.TURQUOISE_TILE_STAIRS, Direction.NORTH) : TILE);
		this.set(0, 2, -26, Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.SOUTH));
		this.chests.add(new BlockPos(0, 2, -26));
		for (int s : new int[] {-1, 1}) {
			this.set(s * 2, 2, -26, this.jar(ClayJarBlock.Content.LOOT));
			this.set(s * 9, 1, -27, this.jar(ClayJarBlock.Content.LOOT));
			this.set(s * 8, 1, -27, this.jar(ClayJarBlock.Content.LOOT));
		}
		this.crawlers.add(new BlockPos(9, 1, -26));
	}

	/** Flaches Wohnhaus. Die Tür zeigt zum Platz. */
	private void house(int x0, int z0, int w, int d, int h, Direction door) {
		int x1 = x0 + w - 1, z1 = z0 + d - 1;
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
			boolean wall = x == x0 || x == x1 || z == z0 || z == z1, corner = (x == x0 || x == x1) && (z == z0 || z == z1);
			this.set(x, 0, z, WALL);
			for (int y = 1; y <= h; y++) this.set(x, y, z, wall ? (y == h ? (corner ? ORNATE : TILE) : corner ? WALL : this.masonry(y)) : AIR);
			this.set(x, h + 1, z, wall ? Blocks.SANDSTONE_SLAB.defaultBlockState() : SMOOTH);
		}
		int mx = (x0 + x1) / 2, mz = (z0 + z1) / 2;
		int dx = door == Direction.EAST ? x1 : door == Direction.WEST ? x0 : mx, dz = door == Direction.SOUTH ? z1 : door == Direction.NORTH ? z0 : mz;
		this.set(dx, 1, dz, AIR);
		this.set(dx, 2, dz, AIR);
		this.set(dx, 3, dz, Blocks.CHISELED_SANDSTONE.defaultBlockState());
		Direction side = door.getClockWise();
		for (int s : new int[] {-3, 3}) {
			this.set(dx + side.getStepX() * s, 2, dz + side.getStepZ() * s, LATTICE);
			if (h > 4) this.set(dx + side.getStepX() * s, 3, dz + side.getStepZ() * s, LATTICE);
		}
		// Einrichtung: Regal, Teppich, Krüge.
		BlockPos back = new BlockPos(mx, 1, mz).relative(door, -((door.getAxis() == Direction.Axis.X ? w : d) / 2 - 1));
		this.base.put(back.relative(side, 2), this.jar(ClayJarBlock.Content.LOOT));
		this.base.put(back.relative(side, -2), this.jar(ClayJarBlock.Content.LOOT));
		if (this.random.nextBoolean()) this.crawlers.add(back.relative(side));
		else this.base.put(back.relative(side), Blocks.BARREL.defaultBlockState());
		for (int x = mx - 1; x <= mx + 1; x++) for (int z = mz - 1; z <= mz + 1; z++) this.later(3, x, 1, z, CaravanBlocks.SHAGGY_CARPET.defaultBlockState());
		this.later(3, mx, h, mz, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}

	/** Windturm: ragt immer aus dem Sand. Innen führt eine Leiter bis in die Kanäle hinunter. */
	private void windTower(int cx, int cz) {
		Direction in = Math.abs(cx) > 0 ? (cx < 0 ? Direction.EAST : Direction.WEST) : Direction.SOUTH;
		int h = 14;
		for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
			int m = Math.max(Math.abs(x), Math.abs(z));
			boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
			for (int y = 0; y <= h; y++) {
				BlockState s = m < 2 ? AIR : corner ? WALL : y >= 10 && y <= 12 ? LATTICE : y == 9 || y == 13 ? TILE : this.masonry(y);
				this.set(cx + x, y, cz + z, y == h ? TILE : s);
			}
			if (m < 2) for (int y = TUNNEL + 4; y < 0; y++) this.set(cx + x, y, cz + z, AIR);
			else for (int y = TUNNEL + 4; y < 0; y++) this.set(cx + x, y, cz + z, WALL);
		}
		for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (Math.max(Math.abs(x), Math.abs(z)) == 3) this.set(cx + x, h, cz + z, CaravanBlocks.TURQUOISE_TILE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
		this.set(cx, h + 1, cz, CaravanBlocks.TURQUOISE_TILE_SLAB.defaultBlockState());
		// Zwischenboden in Sandhöhe mit Einstieg, außen und innen eine Leiter.
		for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) this.set(cx + x, 7, cz + z, CaravanBlocks.DATE_PALM.planks.defaultBlockState());
		int ix = in.getStepX();
		for (int y = 8; y <= 9; y++) this.set(cx + ix * 2, y, cz, AIR);
		this.set(cx + ix * 2, 7, cz, WALL);
		BlockState outer = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, in), inner = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, in);
		for (int y = 1; y <= 7; y++) this.set(cx + ix * 3, y, cz, outer);
		for (int y = TUNNEL; y <= 7; y++) {
			this.set(cx - ix, y, cz, inner);
			this.set(cx - ix * 2, y, cz, WALL);
		}
		for (int y = TUNNEL; y < TUNNEL + 4; y++) this.set(cx - ix * 2, y, cz, WALL);
		this.lamp(cx, 13, cz + 1);
		this.set(cx, 8, cz + 1, this.jar(ClayJarBlock.Content.LOOT));
	}

	// ---------- Wenn das Leben zurückkehrt ----------

	private void greenery() {
		for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) {
			double b = basin(x, z);
			if (b <= 7 || b > 9.2 || Math.abs(x) <= 2 || Math.abs(z) <= 2) continue;
			this.later(2, x, 0, z, Blocks.GRASS_BLOCK.defaultBlockState());
			int r = this.random.nextInt(9);
			BlockState plant = r < 3 ? Blocks.SHORT_GRASS.defaultBlockState() : r == 3 ? Blocks.FERN.defaultBlockState() : r == 4 ? Blocks.POPPY.defaultBlockState()
				: r == 5 ? Blocks.DANDELION.defaultBlockState() : r == 6 ? Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true) : null;
			if (plant != null) this.later(2, x, 1, z, plant);
		}
		for (int[] p : new int[][] {{-10, -9}, {10, -9}, {-10, 9}, {10, 9}, {-15, -4}, {15, 6}}) {
			this.later(2, p[0], 0, p[1], Blocks.GRASS_BLOCK.defaultBlockState());
			DatePalm.build(this.random, new BlockPos(p[0], 1, p[1]), (pos, state) -> this.later.get(1).put(pos, state.hasProperty(DateClusterBlock.AGE) ? state.setValue(DateClusterBlock.AGE, 1) : state));
		}
	}

	private void bazaar() {
		this.stall(-16, 6, DyeColor.RED, Direction.EAST);
		this.stall(14, -4, DyeColor.CYAN, Direction.WEST);
		this.stall(-5, 13, DyeColor.YELLOW, Direction.NORTH);
		this.stall(4, 13, DyeColor.ORANGE, Direction.NORTH);
		for (int[] p : new int[][] {{-4, -11}, {4, -11}, {-12, 3}, {12, -3}, {-12, -3}, {12, 3}}) {
			for (int y = 1; y <= 2; y++) this.later(3, p[0], y, p[1], CaravanBlocks.DATE_PALM.fence.defaultBlockState());
			this.later(3, p[0], 3, p[1], Blocks.LANTERN.defaultBlockState());
		}
	}

	/** Marktstand: Tresen, vier Pfosten, Sonnensegel. */
	private void stall(int x0, int z0, DyeColor color, Direction front) {
		boolean alongX = front.getAxis() == Direction.Axis.Z;
		int w = alongX ? 5 : 3, d = alongX ? 3 : 5;
		x0 -= w / 2;
		z0 -= d / 2;
		for (int x = 0; x < w; x++) for (int z = 0; z < d; z++) {
			boolean corner = (x == 0 || x == w - 1) && (z == 0 || z == d - 1);
			if (corner) for (int y = 1; y <= 2; y++) this.later(3, x0 + x, y, z0 + z, CaravanBlocks.DATE_PALM.fence.defaultBlockState());
			BlockState sail = CaravanBlocks.SUN_SAILS.get(color).defaultBlockState();
			sail = sail.setValue(SunSailBlock.SIDES.get(Direction.WEST), x > 0).setValue(SunSailBlock.SIDES.get(Direction.EAST), x < w - 1)
				.setValue(SunSailBlock.SIDES.get(Direction.NORTH), z > 0).setValue(SunSailBlock.SIDES.get(Direction.SOUTH), z < d - 1);
			this.later(3, x0 + x, 3, z0 + z, sail);
			boolean counter = !corner && (front == Direction.EAST && x == w - 1 || front == Direction.WEST && x == 0 || front == Direction.NORTH && z == 0);
			if (counter) this.later(3, x0 + x, 1, z0 + z, this.random.nextInt(3) == 0 ? this.jar(ClayJarBlock.Content.EMPTY) : Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP));
		}
		this.traders.add(new BlockPos(x0 + w / 2, 1, z0 + d / 2));
	}

	/** Wert zwischen 0 und 1, der sich über einige Blöcke weich ändert. */
	private static final class SmoothSand {
		private final de.derpvpclient.lostchapters.storm.world.SmoothNoise noise;

		SmoothSand(long seed) {
			this.noise = new de.derpvpclient.lostchapters.storm.world.SmoothNoise(seed);
		}

		double at(int x, int z) {
			return this.noise.at(x, z, 8);
		}
	}
}
