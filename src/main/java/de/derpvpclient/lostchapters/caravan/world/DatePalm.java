package de.derpvpclient.lostchapters.caravan.world;

import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.block.DateClusterBlock;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Form der Dattelpalme: leicht geschwungener Stamm, acht Wedel, die nach außen durchhängen, darunter die Datteln. */
public final class DatePalm {
	private DatePalm() {}

	public static int build(RandomSource random, BlockPos at, BiConsumer<BlockPos, BlockState> out) {
		int height = 6 + random.nextInt(4);
		double lean = random.nextDouble() * Mth.TWO_PI, bend = 0.6 + random.nextDouble() * 1.6;
		BlockState log = CaravanBlocks.DATE_PALM.log.defaultBlockState();
		BlockPos top = at;
		BlockPos before = null;
		for (int y = 0; y < height; y++) {
			double t = (double) y / height;
			BlockPos p = at.offset((int) Math.round(Math.cos(lean) * bend * t * t), y, (int) Math.round(Math.sin(lean) * bend * t * t));
			// Im Knick ein Block doppelt, damit der Stamm nicht nur über Ecken hängt.
			if (before != null && (p.getX() != before.getX() || p.getZ() != before.getZ())) out.accept(new BlockPos(p.getX(), p.getY() - 1, p.getZ()), log);
			out.accept(p, log);
			before = top = p;
		}
		BlockPos crown = top.above();
		leaf(out, crown, 1);
		leaf(out, crown.above(), 2);
		for (Direction d : Direction.Plane.HORIZONTAL) {
			leaf(out, crown.relative(d), 1);
			// Gerade Wedel: steigen kurz an und hängen dann durch.
			leaf(out, crown.relative(d, 2), 2);
			leaf(out, crown.relative(d, 3), 3);
			leaf(out, crown.relative(d, 3).below(), 4);
			if (random.nextInt(3) > 0) leaf(out, crown.relative(d, 4).below(), 5);
			// Schräge Wedel, eine Lage höher.
			Direction s = d.getClockWise();
			leaf(out, crown.relative(d).relative(s), 2);
			leaf(out, crown.relative(d, 2).relative(s, 2), 4);
			leaf(out, crown.relative(d, 2).relative(s, 1), 3);
			if (random.nextInt(4) > 0) leaf(out, crown.relative(d, 3).relative(s, 3).below(), 6);
			leaf(out, crown.relative(d, 2).relative(s, 3).below(), 5);
			if (random.nextInt(5) < 3) out.accept(crown.relative(d).below(), CaravanBlocks.DATE_CLUSTER.defaultBlockState().setValue(DateClusterBlock.AGE, random.nextInt(3)));
		}
		return height;
	}

	private static void leaf(BiConsumer<BlockPos, BlockState> out, BlockPos pos, int distance) {
		out.accept(pos, CaravanBlocks.DATE_PALM_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, distance));
	}
}
