package de.derpvpclient.lostchapters.silkwood.block;

import de.derpvpclient.lostchapters.silkwood.SilkBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Mondrasen: verkümmert unter festen Blöcken zu Endstein, Knochenmehl lässt Gras und Mondblüten sprießen. */
public class MoonTurfBlock extends Block implements BonemealableBlock {
	public MoonTurfBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		BlockPos up = pos.above();
		if (level.getBlockState(up).isSolidRender()) level.setBlockAndUpdate(pos, Blocks.END_STONE.defaultBlockState());
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return level.getBlockState(pos.above()).isAir();
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		for (int i = 0; i < 24; i++) {
			BlockPos p = pos.offset(random.nextInt(4) - random.nextInt(4), 2, random.nextInt(4) - random.nextInt(4));
			for (int k = 0; k < 4 && level.getBlockState(p.below()).isAir(); k++) p = p.below();
			if (!level.getBlockState(p).isAir() || !level.getBlockState(p.below()).is(this)) continue;
			level.setBlockAndUpdate(p, (random.nextInt(6) == 0 ? SilkBlocks.MOONBLOOM : SilkBlocks.MOON_GRASS).defaultBlockState());
		}
	}

	@Override
	public BonemealableBlock.Type getType() {
		return BonemealableBlock.Type.NEIGHBOR_SPREADER;
	}
}
