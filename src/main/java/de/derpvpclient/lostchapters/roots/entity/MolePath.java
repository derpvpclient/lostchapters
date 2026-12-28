package de.derpvpclient.lostchapters.roots.entity;

import de.derpvpclient.lostchapters.roots.RootTags;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** Weg des Maulwurfs zum nächsten Erz: durch Erde und Stein, nie durch Gebautes und nie an Wasser oder Lava vorbei. */
public record MolePath(Deque<BlockPos> steps, BlockPos ore) {
	private static final int REACH = 24, HEIGHT = 14, LIMIT = 24000;

	private record Node(BlockPos pos, int cost) {}

	public static @Nullable MolePath find(ServerLevel level, BlockPos from) {
		PriorityQueue<Node> open = new PriorityQueue<>((a, b) -> Integer.compare(a.cost, b.cost));
		Map<BlockPos, BlockPos> before = new HashMap<>();
		Map<BlockPos, Integer> costs = new HashMap<>();
		open.add(new Node(from, 0));
		costs.put(from, 0);
		int seen = 0;
		while (!open.isEmpty() && seen++ < LIMIT) {
			Node at = open.poll();
			if (at.cost > costs.get(at.pos)) continue;
			for (Direction d : Direction.values()) {
				BlockPos next = at.pos.relative(d);
				if (!level.isLoaded(next)) continue;
				BlockState state = level.getBlockState(next);
				if (state.is(RootTags.MOLE_ORES)) return new MolePath(back(before, at.pos, from), next);
				if (Math.abs(next.getX() - from.getX()) > REACH || Math.abs(next.getZ() - from.getZ()) > REACH || Math.abs(next.getY() - from.getY()) > HEIGHT) continue;
				int cost = at.cost + cost(level, next, state) + (d.getAxis() == Direction.Axis.Y ? 2 : 0);
				if (cost > 200 || cost >= costs.getOrDefault(next, Integer.MAX_VALUE)) continue;
				costs.put(next, cost);
				before.put(next, at.pos);
				open.add(new Node(next, cost));
			}
		}
		return null;
	}

	private static Deque<BlockPos> back(Map<BlockPos, BlockPos> before, BlockPos end, BlockPos from) {
		List<BlockPos> way = new ArrayList<>();
		for (BlockPos p = end; p != null && !p.equals(from); p = before.get(p)) way.add(p);
		Collections.reverse(way);
		return new ArrayDeque<>(way);
	}

	private static int cost(ServerLevel level, BlockPos pos, BlockState state) {
		if (!state.getFluidState().isEmpty()) return 1000;
		boolean open = state.getCollisionShape(level, pos).isEmpty();
		if (!open && !state.is(RootTags.MOLE_DIGGABLE)) return 1000;
		for (Direction d : Direction.values()) if (!level.getFluidState(pos.relative(d)).isEmpty()) return 1000;
		// Durch die Luft geht es nur über festem Boden.
		return open && level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty() ? 1000 : 2;
	}
}
