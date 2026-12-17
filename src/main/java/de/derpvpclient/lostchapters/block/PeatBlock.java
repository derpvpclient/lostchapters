package de.derpvpclient.lostchapters.block;

import de.derpvpclient.lostchapters.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Torf trocknet langsam, wenn er bei schönem Wetter offen in der Sonne liegt und kein Wasser daneben ist. */
public class PeatBlock extends Block {
	public PeatBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(6) != 0 || !level.isBrightOutside() || level.isRaining()) return;
		BlockPos above = pos.above();
		if (!level.canSeeSky(above) || !level.getBlockState(above).isAir()) return;
		for (Direction d : Direction.values()) {
			if (level.getFluidState(pos.relative(d)).is(FluidTags.WATER)) return;
		}
		level.setBlock(pos, ModBlocks.DRIED_PEAT.defaultBlockState(), Block.UPDATE_ALL);
	}
}
