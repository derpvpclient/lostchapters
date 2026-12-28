package de.derpvpclient.lostchapters.fjord.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Trollmoos: flacher Bewuchs wie ein Moosteppich, hält aber nur auf festem Grund. Mit Knochenmehl breitet es sich auf Nachbarn aus. */
public class TrollMossBlock extends CarpetBlock implements BonemealableBlock {
	public TrollMossBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return BonemealableBlock.hasSpreadableNeighbourPos(level, pos, state);
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		BonemealableBlock.findSpreadableNeighbourPos(level, pos, state).ifPresent(p -> level.setBlockAndUpdate(p, this.defaultBlockState()));
	}
}
