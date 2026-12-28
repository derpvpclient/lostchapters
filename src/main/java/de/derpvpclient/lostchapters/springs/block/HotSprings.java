package de.derpvpclient.lostchapters.springs.block;

import de.derpvpclient.lostchapters.springs.SpringBlocks;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Wie weit Quellstein das Wasser heizt: sechs Schritte weit durch zusammenhängendes, stehendes Wasser. */
final class HotSprings {
	private HotSprings() {}

	private static final int REACH = 6;

	private static boolean stillWater(BlockState state) {
		return state.is(SpringBlocks.HOT_SPRING_WATER) || state.is(Blocks.WATER) && state.getFluidState().isSource();
	}

	static boolean isHeated(Level level, BlockPos start) {
		Set<BlockPos> seen = new HashSet<>();
		ArrayDeque<BlockPos> now = new ArrayDeque<>();
		now.add(start);
		seen.add(start);
		for (int step = 0; step < REACH && !now.isEmpty(); step++) {
			ArrayDeque<BlockPos> next = new ArrayDeque<>();
			for (BlockPos p : now) for (Direction d : Direction.values()) {
				BlockPos q = p.relative(d);
				if (seen.contains(q) || !level.isLoaded(q)) continue;
				BlockState state = level.getBlockState(q);
				if (state.is(SpringBlocks.SPRING_STONE)) return true;
				if (stillWater(state) && seen.add(q)) next.add(q);
			}
			now = next;
		}
		return false;
	}

	/** Heizt das stehende Wasser direkt neben pos. Jeder neue Block gibt die Wärme von selbst weiter. */
	static void warmAround(Level level, BlockPos pos) {
		for (Direction d : Direction.values()) {
			BlockPos p = pos.relative(d);
			if (!level.isLoaded(p)) continue;
			BlockState state = level.getBlockState(p);
			if (state.is(Blocks.WATER) && state.getFluidState().isSource() && isHeated(level, p)) level.setBlock(p, SpringBlocks.HOT_SPRING_WATER.defaultBlockState(), Block.UPDATE_ALL);
		}
	}
}
