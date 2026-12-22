package de.derpvpclient.lostchapters.beta;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.SpreadingSnowyBlock;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.state.BlockState;

/** Breitet sich auf Beta-Erde aus. Knochenmehl lässt Gras, Rosen und Löwenzahn von damals wachsen. */
public class BetaGrassBlock extends SpreadingSnowyBlock implements BonemealableBlock {
	public BetaGrassBlock(Properties properties) {
		super(properties, ResourceKey.create(Registries.BLOCK, Ids.of("beta_dirt")));
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		return level.getBlockState(pos.above()).isAir() && level.isInsideBuildHeight(pos.above());
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		for (int i = 0; i < 64; i++) {
			BlockPos target = pos.offset(random.nextInt(7) - 3, random.nextInt(3), random.nextInt(7) - 3);
			if (!level.isEmptyBlock(target) || !level.getBlockState(target.below()).is(this)) continue;
			Block plant = random.nextInt(10) > 0 ? BetaSetup.SHORT_GRASS : random.nextInt(3) > 0 ? BetaSetup.DANDELION : BetaSetup.ROSE;
			level.setBlock(target, plant.defaultBlockState(), Block.UPDATE_ALL);
		}
	}

	@Override
	public BonemealableBlock.Type getType() {
		return BonemealableBlock.Type.NEIGHBOR_SPREADER;
	}
}
