package de.derpvpclient.lostchapters.beaver.world;

import de.derpvpclient.lostchapters.beaver.BeaverBlocks;
import de.derpvpclient.lostchapters.beaver.BeaverSounds;
import de.derpvpclient.lostchapters.beaver.block.DamBlock;
import de.derpvpclient.lostchapters.beaver.block.PondWaterBlock;
import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Schaltet das Stauen eines Damms an und aus. Das Steigen und Sinken übernimmt danach PondWaterBlock. */
public final class Pond {
	private Pond() {}

	private static final int MOST = 160;

	/** Lässt den Damm an dieser Stelle stauen. Gibt false zurück, wenn die Umgebung noch nicht geladen ist. */
	public static boolean start(ServerLevel level, BlockPos pos) {
		int r = PondWaterBlock.REACH + 4;
		if (!level.hasChunksAt(pos.offset(-r, 0, -r), pos.offset(r, 0, r))) return false;
		while (level.getBlockState(pos.above()).getBlock() instanceof DamBlock) pos = pos.above();
		Set<BlockPos> crest = row(level, pos, s -> s.getBlock() instanceof DamBlock);
		Vec3 up = upstream(level, pos, crest);
		for (BlockPos p : crest) level.setBlock(p, level.getBlockState(p).setValue(DamBlock.HOLDS, true), Block.UPDATE_ALL);
		for (BlockPos p : crest) for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos beside = p.relative(d);
			if (d.getStepX() * up.x + d.getStepZ() * up.z > 0.3 && PondWaterBlock.canFill(level, beside)) level.setBlock(beside, BeaverBlocks.POND_WATER.defaultBlockState(), Block.UPDATE_ALL);
		}
		level.playSound(null, pos, BeaverSounds.POND_RISE, SoundSource.BLOCKS, 1.0F, 1.0F);
		return true;
	}

	/** Der Damm hat ein Loch: die ganze Reihe hält nicht mehr. */
	public static void release(ServerLevel level, BlockPos hole) {
		boolean any = false;
		for (BlockPos p : row(level, hole, s -> s.getBlock() instanceof DamBlock && s.getValue(DamBlock.HOLDS))) {
			BlockState s = level.getBlockState(p);
			if (!(s.getBlock() instanceof DamBlock)) continue;
			level.setBlock(p, s.setValue(DamBlock.HOLDS, false), Block.UPDATE_ALL);
			any = true;
		}
		if (any) level.playSound(null, hole, BeaverSounds.POND_DRAIN, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	/** Alle zusammenhängenden Blöcke auf dieser Höhe, auch über Eck. Der Anfang zählt immer mit. */
	public static Set<BlockPos> row(ServerLevel level, BlockPos start, Predicate<BlockState> test) {
		Set<BlockPos> found = new LinkedHashSet<>();
		ArrayDeque<BlockPos> open = new ArrayDeque<>();
		found.add(start.immutable());
		open.add(start.immutable());
		while (!open.isEmpty() && found.size() < MOST) {
			BlockPos p = open.poll();
			for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
				BlockPos next = p.offset(x, 0, z);
				if (!found.contains(next) && level.isLoaded(next) && test.test(level.getBlockState(next))) {
					found.add(next);
					open.add(next);
				}
			}
		}
		return found;
	}

	/** Quer zum Damm, gegen die Strömung. */
	private static Vec3 upstream(ServerLevel level, BlockPos pos, Set<BlockPos> crest) {
		Vec3 flow = RiverFlow.at(level, pos);
		double mx = 0, mz = 0, xx = 0, zz = 0, xz = 0;
		for (BlockPos p : crest) {
			mx += p.getX();
			mz += p.getZ();
		}
		mx /= crest.size();
		mz /= crest.size();
		for (BlockPos p : crest) {
			double x = p.getX() - mx, z = p.getZ() - mz;
			xx += x * x;
			zz += z * z;
			xz += x * z;
		}
		double along = 0.5 * Math.atan2(2 * xz, xx - zz);
		Vec3 normal = crest.size() < 3 ? flow : new Vec3(-Math.sin(along), 0, Math.cos(along));
		return normal.dot(flow) > 0 ? normal.scale(-1) : normal;
	}
}
