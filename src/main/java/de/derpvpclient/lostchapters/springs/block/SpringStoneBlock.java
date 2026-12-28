package de.derpvpclient.lostchapters.springs.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Quellstein: macht aus dem Wasser um sich herum heißes Quellwasser, auch zu Hause. */
public class SpringStoneBlock extends Block {
	private static final int DELAY = 10;

	public SpringStoneBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean movedByPiston) {
		level.scheduleTick(pos, this, DELAY);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos besidePos, BlockState beside, RandomSource random) {
		if (!beside.getFluidState().isEmpty()) ticks.scheduleTick(pos, this, DELAY);
		return state;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		HotSprings.warmAround(level, pos);
	}
}
