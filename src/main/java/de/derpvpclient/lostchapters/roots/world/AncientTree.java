package de.derpvpclient.lostchapters.roots.world;

import de.derpvpclient.lostchapters.roots.RootBlocks;
import de.derpvpclient.lostchapters.roots.block.GlowTuberBlock;
import de.derpvpclient.lostchapters.roots.block.RootStrandBlock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bauplan eines uralten Baums. Null ist der Boden unter dem Stamm (erster freier Block ist y = 1).
 * Der Stamm ist hohl, innen führt eine Wurzelwendel hinab in die Halle, in der Mitte hängt ein Strang zum Klettern.
 */
final class AncientTree {
	static final int RADIUS = 24, TOP = 30;
	/** Halbachsen der Halle. */
	static final double HALL = 11.5, HALL_HEIGHT = 7;

	final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
	final List<BlockPos> hills = new ArrayList<>(), moles = new ArrayList<>(), beetles = new ArrayList<>(), spiders = new ArrayList<>();
	/** Höhe der Hallenmitte und ihres Bodens unter dem Stamm (negativ). */
	final int middle, floor;
	private final RandomSource random;
	private final double[] waves = new double[4];

	AncientTree(long seed, int depth) {
		this.random = RandomSource.create(seed);
		this.middle = -depth;
		this.floor = this.middle - 5;
		for (int i = 0; i < 4; i++) this.waves[i] = this.random.nextDouble() * Math.PI * 2;
		this.hall();
		this.crown();
		this.trunk();
		this.groundRoots();
		this.spiral();
		this.life();
	}

	private void put(int x, int y, int z, BlockState state) {
		this.blocks.put(new BlockPos(x, y, z), state);
	}

	private BlockState at(int x, int y, int z) {
		return this.blocks.get(new BlockPos(x, y, z));
	}

	private BlockState root(Direction.Axis axis) {
		return RootFeature.wood(this.random, axis);
	}

	// ---------- Halle ----------

	/** Kleiner als 1 = innen. Der Rand ist gewellt, der Boden flach. */
	private double inside(int x, int y, int z) {
		double turn = Math.atan2(z, x), r = HALL * (1 + 0.1 * Math.sin(turn * 3 + this.waves[0]) + 0.07 * Math.sin(turn * 5 + this.waves[1]));
		double up = (y - this.middle) / HALL_HEIGHT, side = Math.sqrt(x * x + z * z) / r;
		if (y <= this.floor + (int) Math.round(Math.sin(x * 0.45 + this.waves[2]) * 0.6 + Math.cos(z * 0.5 + this.waves[3]) * 0.6)) return 2;
		return side * side + up * up;
	}

	private boolean hallAir(int x, int y, int z) {
		return this.inside(x, y, z) < 1;
	}

	private void hall() {
		int n = (int) Math.ceil(HALL * 1.2) + 2;
		for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) for (int y = this.floor - 4; y <= this.middle + HALL_HEIGHT + 3; y++) {
			if (this.hallAir(x, y, z)) {
				this.put(x, y, z, Blocks.CAVE_AIR.defaultBlockState());
				continue;
			}
			boolean shell = false;
			for (Direction d : Direction.values()) shell |= this.hallAir(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ());
			if (shell) {
				boolean ground = this.hallAir(x, y + 1, z);
				double patch = Math.sin(x * 0.7 + this.waves[1]) + Math.cos(z * 0.6 + this.waves[0]);
				this.put(x, y, z, ground && patch > 0.1 ? Blocks.MOSS_BLOCK.defaultBlockState() : this.random.nextInt(5) == 0 ? Blocks.ROOTED_DIRT.defaultBlockState() : RootBlocks.HUMUS.defaultBlockState());
			} else if (this.hallAir(x, y + 2, z) || this.hallAir(x, y - 2, z) || this.hallAir(x + 2, y, z) || this.hallAir(x - 2, y, z) || this.hallAir(x, y, z + 2) || this.hallAir(x, y, z - 2))
				this.put(x, y, z, (this.random.nextInt(3) == 0 ? Blocks.ROOTED_DIRT : RootBlocks.HUMUS).defaultBlockState());
		}
		this.ores();
		// Neun dicke Wurzeln laufen von der Decke an den Wänden hinab und breiten sich am Boden aus.
		for (int i = 0; i < 9; i++) {
			double turn = (i + this.random.nextDouble() * 0.5) * Math.PI * 2 / 9, far = HALL * (0.78 + this.random.nextDouble() * 0.2), thick = i % 3 == 0 ? 1.5 : 1.0;
			for (double t = 0; t <= 1; t += 0.02) {
				double r = 2.5 + (far - 2.5) * Math.sin(t * Math.PI / 2), y = this.middle + HALL_HEIGHT + 1 - Math.pow(t, 2.2) * (HALL_HEIGHT + 1 + this.middle - this.floor), a = turn + Math.sin(t * 5 + i) * 0.12;
				this.blob(Math.cos(a) * r, y, Math.sin(a) * r, thick * (1.1 - 0.3 * t), t > 0.55 ? Direction.Axis.Y : Math.abs(Math.cos(a)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z);
			}
			if (i % 2 == 0) for (double r = far; r > far - 4; r -= 0.4) this.blob(Math.cos(turn + 0.3) * r, this.floor + 0.4, Math.sin(turn + 0.3) * r, 0.8, Math.abs(Math.cos(turn)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z);
		}
		this.grow(n);
	}

	private void blob(double x, double y, double z, double r, Direction.Axis axis) {
		for (int bx = (int) Math.floor(x - r); bx <= Math.ceil(x + r); bx++) for (int by = (int) Math.floor(y - r); by <= Math.ceil(y + r); by++) for (int bz = (int) Math.floor(z - r); bz <= Math.ceil(z + r); bz++)
			if ((bx - x) * (bx - x) + (by - y) * (by - y) + (bz - z) * (bz - z) <= r * r) this.put(bx, by, bz, this.root(axis));
	}

	/** Drei kleine Erznester im Humus: das Versteck der Maulwürfe. */
	private void ores() {
		BlockState[] kinds = {Blocks.IRON_ORE.defaultBlockState(), Blocks.COAL_ORE.defaultBlockState(), Blocks.COPPER_ORE.defaultBlockState(), Blocks.GOLD_ORE.defaultBlockState()};
		for (int i = 0; i < 4; i++) {
			double turn = this.random.nextDouble() * Math.PI * 2;
			int y = this.floor + 1 + this.random.nextInt(4), r = 6;
			while (this.hallAir((int) Math.round(Math.cos(turn) * r), y, (int) Math.round(Math.sin(turn) * r))) r++;
			int x = (int) Math.round(Math.cos(turn) * r), z = (int) Math.round(Math.sin(turn) * r);
			for (int k = 0; k < 7; k++) {
				BlockPos p = new BlockPos(x + this.random.nextInt(2), y + this.random.nextInt(2), z + this.random.nextInt(2));
				BlockState old = this.blocks.get(p);
				if (old != null && !old.isAir()) this.blocks.put(p, kinds[i]);
			}
		}
	}

	private void grow(int n) {
		for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
			// Die Mitte bleibt frei für die Wendel.
			boolean centre = x * x + z * z < 14;
			for (int y = this.floor - 3; y <= this.middle + HALL_HEIGHT + 2; y++) {
				BlockState here = this.at(x, y, z), under = this.at(x, y - 1, z), over = this.at(x, y + 1, z);
				if (here == null || !here.isAir() || centre) continue;
				int r = this.random.nextInt(100);
				if (under != null && !under.isAir() && under.canOcclude()) {
					if (r < 5) this.put(x, y, z, this.tuber(Direction.UP));
					else if (under.is(Blocks.MOSS_BLOCK)) {
						if (r < 24) this.put(x, y, z, Blocks.MOSS_CARPET.defaultBlockState());
						else if (r < 40) this.put(x, y, z, Blocks.FERN.defaultBlockState());
					} else if (r < 8) this.put(x, y, z, Blocks.BROWN_MUSHROOM.defaultBlockState());
				} else if (over != null && !over.isAir() && over.canOcclude()) {
					if (r < 14) {
						int length = 1 + this.random.nextInt(4);
						for (int i = 0; i < length; i++) {
							BlockState free = this.at(x, y - i, z), next = this.at(x, y - i - 2, z);
							if (free == null || !free.isAir()) break;
							boolean last = i == length - 1 || next == null || !next.isAir();
							this.put(x, y - i, z, RootBlocks.ROOT_STRAND.defaultBlockState().setValue(RootStrandBlock.TIP, last));
							if (last) break;
						}
					} else if (r < 34 && !over.is(RootBlocks.ROOT.log) && !over.is(RootBlocks.GLOWING_ROOT)) this.put(x, y, z, Blocks.HANGING_ROOTS.defaultBlockState());
					else if (r < 42) this.put(x, y, z, this.tuber(Direction.DOWN));
				} else if (r < 6) for (Direction d : Direction.Plane.HORIZONTAL) {
					BlockState wall = this.at(x - d.getStepX(), y, z - d.getStepZ());
					if (wall == null || wall.isAir() || !wall.canOcclude()) continue;
					this.put(x, y, z, this.tuber(d));
					break;
				}
			}
		}
	}

	private BlockState tuber(Direction side) {
		return RootBlocks.GLOW_TUBER.defaultBlockState().setValue(GlowTuberBlock.FACING, side).setValue(GlowTuberBlock.AGE, 1 + this.random.nextInt(2));
	}

	// ---------- Baum ----------

	private static boolean core(int x, int z) {
		return Math.abs(x) <= 2 && Math.abs(z) <= 2 && Math.abs(x) + Math.abs(z) < 4;
	}

	private static boolean ring(int x, int z) {
		return !core(x, z) && Math.abs(x) <= 3 && Math.abs(z) <= 3 && Math.abs(x) + Math.abs(z) < 6;
	}

	/** Oben Eichenholz, unten geht es in Wurzelholz über. */
	private void trunk() {
		int height = 13, ceiling = 6;
		for (int y = this.middle + (int) HALL_HEIGHT - 1; y <= height; y++) for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
			boolean flare = y >= 0 && y <= 1 && !core(x, z) && Math.abs(x) + Math.abs(z) < 7 && x * x + z * z < 21;
			if (core(x, z)) this.put(x, y, z, y > ceiling ? this.bark(y) : Blocks.CAVE_AIR.defaultBlockState());
			else if (ring(x, z) && (y < 9 || x * x + z * z < 13)) this.put(x, y, z, y < 0 && this.hallAir(x, y, z) ? this.at(x, y, z) : this.bark(y));
			else if (flare) this.put(x, y, z, this.bark(y));
		}
		// Eingang: zwei breit, drei hoch, nach Süden.
		for (int x = 0; x <= 1; x++) for (int y = 1; y <= 3; y++) for (int z = 2; z <= 5; z++) this.put(x, y, z, Blocks.AIR.defaultBlockState());
		this.put(0, 4, 3, this.bark(9));
		// Vier dicke Äste
		for (int i = 0; i < 5; i++) {
			double turn = i * Math.PI * 2 / 5 + this.waves[0];
			for (double t = 0; t <= 1; t += 0.05) {
				double r = 2 + t * 8, y = 9 + i % 2 * 2 + t * 5 + Math.sin(t * Math.PI) * 1.5;
				double x = Math.cos(turn) * r, z = Math.sin(turn) * r;
				for (int dx = 0; dx <= (t < 0.6 ? 1 : 0); dx++) for (int dy = 0; dy <= (t < 0.6 ? 1 : 0); dy++)
					this.put((int) Math.round(x) + dx, (int) Math.round(y) + dy, (int) Math.round(z), Blocks.OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Math.abs(Math.cos(turn)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z));
			}
		}
	}

	private BlockState bark(int y) {
		if (y > 4 + this.random.nextInt(4)) return Blocks.OAK_WOOD.defaultBlockState();
		return this.random.nextInt(y < 0 ? 9 : 14) == 0 ? RootBlocks.GLOWING_ROOT.defaultBlockState() : RootBlocks.ROOT.wood.defaultBlockState();
	}

	private void crown() {
		BlockState leaf = Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
		double[][] clouds = new double[8][];
		clouds[0] = new double[] {0, 18, 0, 6.5, 4.2};
		clouds[1] = new double[] {this.random.nextInt(3) - 1, 21, this.random.nextInt(3) - 1, 4.2, 3.2};
		for (int i = 0; i < 5; i++) {
			double turn = i * Math.PI * 2 / 5 + this.waves[0];
			clouds[2 + i] = new double[] {Math.cos(turn) * 9, 15 + i % 2 * 2, Math.sin(turn) * 9, 5.2, 3.1};
		}
		clouds[7] = new double[] {0, 15, 0, 7, 2.6};
		for (double[] c : clouds) for (int x = (int) (c[0] - c[3]) - 1; x <= c[0] + c[3] + 1; x++) for (int y = (int) (c[1] - c[4]) - 1; y <= c[1] + c[4] + 1; y++) for (int z = (int) (c[2] - c[3]) - 1; z <= c[2] + c[3] + 1; z++) {
			double dx = (x - c[0]) / c[3], dy = (y - c[1]) / c[4], dz = (z - c[2]) / c[3], d = dx * dx + dy * dy + dz * dz;
			if (d < 0.78 || d < 1.05 && this.random.nextInt(3) > 0) this.put(x, y, z, leaf);
		}
	}

	/** Wurzeln kriechen rund um den Stamm über den Boden. Der Eingang bleibt frei. */
	private void groundRoots() {
		for (int i = 0; i < 7; i++) {
			double turn = Math.PI / 2 + (i + 1) * Math.PI * 2 / 8 + (this.random.nextDouble() - 0.5) * 0.3, length = 5 + this.random.nextInt(4);
			for (double r = 3; r < 3 + length; r += 0.5) {
				double a = turn + Math.sin(r * 0.6 + i) * 0.14;
				int x = (int) Math.round(Math.cos(a) * r), z = (int) Math.round(Math.sin(a) * r), high = r < 4.5 ? 2 : r < 3 + length - 2 ? 1 : 0;
				Direction.Axis axis = Math.abs(Math.cos(a)) > 0.7 ? Direction.Axis.X : Direction.Axis.Z;
				for (int y = -1; y <= high; y++) this.put(x, y, z, this.root(axis));
			}
		}
	}

	/** Die zwölf Felder am Rand des Schachts, im Uhrzeigersinn ab dem Eingang. */
	private static final int[][] STEPS = {{1, 2}, {0, 2}, {-1, 2}, {-2, 1}, {-2, 0}, {-2, -1}, {-1, -2}, {0, -2}, {1, -2}, {2, -1}, {2, 0}, {2, 1}};

	/** Wendel: je zwei Felder eine Stufe tiefer, bis zum Hallenboden. Oben am Eingang ein fester Absatz. */
	private void spiral() {
		int step = 0, y = 0;
		this.put(1, 0, 2, RootBlocks.ROOT.wood.defaultBlockState());
		for (int n = 0; ; n++) {
			int[] c = STEPS[step % 12];
			y = -(n / 2);
			if (y < this.middle && !this.isFree(c[0], y, c[1])) break;
			if (y <= this.floor - 2) break;
			boolean hall = y < this.middle + HALL_HEIGHT - 1;
			this.put(c[0], y, c[1], n % 9 == 4 ? RootBlocks.GLOWING_ROOT.defaultBlockState() : RootBlocks.ROOT.wood.defaultBlockState());
			if (hall && this.isFree(c[0], y - 1, c[1])) this.put(c[0], y - 1, c[1], this.root(Direction.Axis.Y));
			for (int up = 1; up <= 3; up++) if (!this.isStep(c[0], y + up, c[1])) this.put(c[0], y + up, c[1], Blocks.CAVE_AIR.defaultBlockState());
			step++;
		}
		// Der Strang in der Mitte, von der Decke des Stamms bis kurz über den Hallenboden.
		int end = this.floor + 3;
		for (int k = 6; k >= end; k--) this.put(0, k, 0, RootBlocks.ROOT_STRAND.defaultBlockState().setValue(RootStrandBlock.TIP, k == end));
	}

	private boolean isFree(int x, int y, int z) {
		BlockState s = this.at(x, y, z);
		return s != null && (s.isAir() || s.canBeReplaced() || !s.canOcclude());
	}

	private boolean isStep(int x, int y, int z) {
		BlockState s = this.at(x, y, z);
		return s != null && (s.is(RootBlocks.ROOT.wood) || s.is(RootBlocks.GLOWING_ROOT));
	}

	// ---------- Bewohner ----------

	private void life() {
		for (int i = 0; i < 9; i++) {
			double turn = this.random.nextDouble() * Math.PI * 2, r = 9 + this.random.nextDouble() * 13;
			this.hills.add(new BlockPos((int) (Math.cos(turn) * r), 0, (int) (Math.sin(turn) * r)));
		}
		for (int i = 0; i < 9; i++) {
			double turn = i * Math.PI * 2 / 9, r = 5 + this.random.nextInt(4);
			int x = (int) (Math.cos(turn) * r), z = (int) (Math.sin(turn) * r), y = this.floor - 2;
			while (y < this.middle && !(this.isFree(x, y, z) && this.isFree(x, y + 1, z))) y++;
			if (i < 3) this.moles.add(new BlockPos(x, y, z));
			else if (i < 8) this.beetles.add(new BlockPos(x, y + 2 + this.random.nextInt(3), z));
			else this.spiders.add(new BlockPos(x, y, z));
		}
	}
}
