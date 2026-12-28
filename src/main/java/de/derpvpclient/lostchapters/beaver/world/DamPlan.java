package de.derpvpclient.lostchapters.beaver.world;

import de.derpvpclient.lostchapters.beaver.block.DamBlock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * Was ein Biber gerade baut: ein Damm quer über das Wasser oder eine Burg im Teich. Jeder Stamm reicht für einen Abschnitt.
 * Ein Dammabschnitt ist eine Säule vom Grund bis einen Block über das Wasser, ein Burgabschnitt sechs Blöcke.
 */
public final class DamPlan {
	private static final int WIDEST = 26, DEEPEST = 10, PER_LOG = 6;
	/** Oberkante jeder Dammsäule, bei einer Burg nur ihr Mittelpunkt. */
	private final List<BlockPos> tops;
	public final boolean lodge;
	/** War schon einmal fertig. Danach wird nur noch ausgebessert. */
	public boolean finished;
	/** Ein Spieler hat das Holz gebracht. */
	public boolean ordered;

	public DamPlan(List<BlockPos> tops, boolean lodge) {
		this.tops = tops;
		this.lodge = lodge;
	}

	public BlockPos middle() {
		return this.tops.get(this.tops.size() / 2);
	}

	public int size() {
		return this.tops.size();
	}

	// ---------- Planen ----------

	/** Nächster Block, auf den die Bedingung zutrifft. */
	public static @Nullable BlockPos find(BlockPos from, int side, int up, Predicate<BlockPos> what) {
		for (BlockPos p : BlockPos.withinBoxByManhattanDistance(from, side, up, side)) if (what.test(p)) return p.immutable();
		return null;
	}

	/** Nächste offene Wasserfläche: der oberste Wasserblock. */
	public static @Nullable BlockPos water(LevelReader level, BlockPos from, int range) {
		BlockPos best = null;
		for (BlockPos p : BlockPos.betweenClosed(from.offset(-range, -5, -range), from.offset(range, 2, range)))
			if (open(level, p) && (best == null || p.distSqr(from) < best.distSqr(from))) best = p.immutable();
		return best;
	}

	private static boolean open(LevelReader level, BlockPos p) {
		return level.getFluidState(p).is(FluidTags.WATER) && level.getFluidState(p.above()).isEmpty() && replaceable(level.getBlockState(p.above()));
	}

	/** Kürzester Weg von Ufer zu Ufer durch diese Stelle. Null, wenn das Wasser zu breit oder zu tief ist. */
	public static @Nullable DamPlan across(LevelReader level, BlockPos water) {
		List<BlockPos> best = null;
		for (int[] d : new int[][] {{1, 0}, {0, 1}, {1, 1}, {1, -1}}) {
			List<BlockPos> line = new ArrayList<>();
			if (!walk(level, water, -d[0], -d[1], line)) continue;
			java.util.Collections.reverse(line);
			line.add(water.above());
			if (!walk(level, water, d[0], d[1], line) || line.size() > WIDEST) continue;
			if (best == null || line.size() < best.size()) best = line;
		}
		return best == null ? null : new DamPlan(best, false);
	}

	private static boolean walk(LevelReader level, BlockPos water, int dx, int dz, List<BlockPos> out) {
		BlockPos p = water;
		int shore = 0;
		for (int i = 0; i < WIDEST; i++) {
			// Schräge Dämme gehen in Stufen, sonst läuft das Wasser über die Ecken.
			BlockPos[] steps = dx != 0 && dz != 0 ? new BlockPos[] {p.offset(dx, 0, 0), p.offset(dx, 0, dz)} : new BlockPos[] {p.offset(dx, 0, dz)};
			for (BlockPos s : steps) {
				BlockState at = level.getBlockState(s);
				boolean wet = at.getFluidState().is(FluidTags.WATER);
				if (!replaceable(level.getBlockState(s.above()))) return true;
				if (!wet && !at.isFaceSturdy(level, s, Direction.UP)) return true;
				if (wet && depth(level, s) > DEEPEST) return false;
				// Auf flachem Ufer reicht der Damm noch drei Blöcke weiter.
				if (!wet && ++shore > 3) return true;
				out.add(s.above());
			}
			p = steps[steps.length - 1];
		}
		return false;
	}

	private static int depth(LevelReader level, BlockPos p) {
		int n = 0;
		while (n <= DEEPEST && level.getFluidState(p.below(n)).is(FluidTags.WATER)) n++;
		return n;
	}

	/** Schaut sich einen fertigen Damm in der Nähe an, damit der Biber ihn künftig ausbessert. */
	public static @Nullable DamPlan adopt(ServerLevel level, BlockPos from) {
		BlockPos dam = find(from, 16, 4, p -> level.getBlockState(p).getBlock() instanceof DamBlock && level.getBlockState(p).getValue(DamBlock.HOLDS));
		if (dam == null) return null;
		Set<BlockPos> row = Pond.row(level, dam, s -> s.getBlock() instanceof DamBlock && s.getValue(DamBlock.HOLDS));
		DamPlan plan = new DamPlan(new ArrayList<>(row), false);
		plan.finished = true;
		return plan;
	}

	/** Platz für eine Burg im Teich hinter diesem Damm: rundherum Wasser, mindestens zwei Blöcke tief. */
	public @Nullable DamPlan lodge(ServerLevel level) {
		BlockPos middle = this.middle().below();
		for (BlockPos p : BlockPos.withinBoxByManhattanDistance(middle, 13, 0, 13)) {
			if (p.distManhattan(middle) < 7 || this.tops.stream().anyMatch(t -> t.distSqr(p.above()) < 36) || !level.getFluidState(p.above()).is(FluidTags.WATER)) continue;
			boolean fits = true;
			for (int x = -4; x <= 4 && fits; x += 2) for (int z = -4; z <= 4 && fits; z += 2)
				if (x * x + z * z <= 18) fits = level.getFluidState(p.offset(x, 0, z)).is(FluidTags.WATER) && level.getFluidState(p.offset(x, -1, z)).is(FluidTags.WATER);
			if (fits) return new DamPlan(List.of(p.immutable()), true);
		}
		return null;
	}

	// ---------- Bauen ----------

	/** Pflanzen, Luft und Wasser macht der Biber weg, sonst nichts. */
	static boolean replaceable(BlockState s) {
		return s.canBeReplaced() || s.getBlock() instanceof VegetationBlock;
	}

	private static boolean dam(BlockState s) {
		return s.getBlock() instanceof DamBlock;
	}

	/** Abschnitte, die noch fehlen, jeder von unten nach oben. */
	public List<List<BlockPos>> missing(ServerLevel level) {
		List<List<BlockPos>> out = new ArrayList<>();
		if (this.lodge) {
			List<BlockPos> next = new ArrayList<>();
			for (Lodge.Cell c : new Lodge(this.tops.getFirst(), false).cells()) {
				BlockState s = level.getBlockState(c.pos());
				if (c.part() != Lodge.Part.SHELL || dam(s) || !replaceable(s)) continue;
				next.add(c.pos());
				if (next.size() == PER_LOG) {
					out.add(next);
					next = new ArrayList<>();
				}
			}
			if (!next.isEmpty()) out.add(next);
			return out;
		}
		for (BlockPos top : this.tops) {
			List<BlockPos> column = new ArrayList<>();
			for (int i = 0; i <= DEEPEST + 1; i++) {
				BlockState s = level.getBlockState(top.below(i));
				if (dam(s) || !replaceable(s)) break;
				column.addFirst(top.below(i));
			}
			if (!column.isEmpty()) out.add(column);
		}
		return out;
	}

	public static @Nullable List<BlockPos> nearest(List<List<BlockPos>> parts, BlockPos from, boolean inOrder) {
		return parts.isEmpty() ? null : inOrder ? parts.getFirst() : parts.stream().min(Comparator.comparingDouble(p -> p.getLast().distSqr(from))).orElse(null);
	}

	/** Fertig: der Damm staut. In der Burg wird die Kammer trocken. */
	public void complete(ServerLevel level) {
		this.finished = true;
		if (!this.lodge) {
			Pond.start(level, this.middle());
			return;
		}
		int surface = this.tops.getFirst().getY();
		for (Lodge.Cell c : new Lodge(this.tops.getFirst(), false).cells())
			if (c.part() == Lodge.Part.ROOM && c.pos().getY() > surface && replaceable(level.getBlockState(c.pos()))) level.removeBlock(c.pos(), false);
	}

	// ---------- Speichern ----------

	public int[] save() {
		int[] out = new int[this.tops.size() * 3 + 1];
		out[0] = (this.lodge ? 1 : 0) | (this.finished ? 2 : 0) | (this.ordered ? 4 : 0);
		for (int i = 0; i < this.tops.size(); i++) {
			out[i * 3 + 1] = this.tops.get(i).getX();
			out[i * 3 + 2] = this.tops.get(i).getY();
			out[i * 3 + 3] = this.tops.get(i).getZ();
		}
		return out;
	}

	public static @Nullable DamPlan load(int[] data) {
		if (data.length < 4) return null;
		List<BlockPos> tops = new ArrayList<>();
		for (int i = 1; i + 2 < data.length; i += 3) tops.add(new BlockPos(data[i], data[i + 1], data[i + 2]));
		DamPlan plan = new DamPlan(tops, (data[0] & 1) != 0);
		plan.finished = (data[0] & 2) != 0;
		plan.ordered = (data[0] & 4) != 0;
		return plan;
	}
}
