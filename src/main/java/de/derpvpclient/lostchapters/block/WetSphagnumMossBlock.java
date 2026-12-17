package de.derpvpclient.lostchapters.block;

import de.derpvpclient.lostchapters.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Nasses Torfmoos trocknet von selbst wieder, wenn kein Wasser in der Nähe ist, und ist dann wieder einsetzbar. */
public class WetSphagnumMossBlock extends Block {
	public WetSphagnumMossBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (level.environmentAttributes().getValue(EnvironmentAttributes.WATER_EVAPORATES, pos) || (!nearWater(level, pos) && random.nextInt(4) == 0)) {
			level.setBlock(pos, ModBlocks.SPHAGNUM_MOSS.defaultBlockState(), Block.UPDATE_ALL);
			return;
		}
		spread(level, pos, random);
	}

	static boolean nearWater(Level level, BlockPos pos) {
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, 1, 2))) {
			if (level.getFluidState(p).is(FluidTags.WATER)) return true;
		}
		return false;
	}

	/** Moos wächst neben Wasser langsam auf Torf über. */
	static void spread(ServerLevel level, BlockPos pos, RandomSource random) {
		if (random.nextInt(8) != 0 || !nearWater(level, pos)) return;
		BlockPos target = pos.relative(Direction.getRandom(random));
		if (level.getBlockState(target).is(ModBlocks.PEAT) && level.getBlockState(target.above()).isAir()) {
			level.setBlock(target, ModBlocks.SPHAGNUM_MOSS.defaultBlockState(), Block.UPDATE_ALL);
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(5) == 0) {
			Direction d = Direction.getRandom(random);
			if (d != Direction.UP && !level.getBlockState(pos.relative(d)).canOcclude()) {
				double x = pos.getX() + 0.5 + d.getStepX() * 0.55 + (d.getStepX() == 0 ? random.nextDouble() - 0.5 : 0);
				double y = pos.getY() + (d == Direction.DOWN ? -0.05 : random.nextDouble());
				double z = pos.getZ() + 0.5 + d.getStepZ() * 0.55 + (d.getStepZ() == 0 ? random.nextDouble() - 0.5 : 0);
				level.addParticle(ParticleTypes.DRIPPING_WATER, x, y, z, 0, 0, 0);
			}
		}
	}
}
