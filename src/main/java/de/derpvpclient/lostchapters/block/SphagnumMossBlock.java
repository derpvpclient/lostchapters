package de.derpvpclient.lostchapters.block;

import de.derpvpclient.lostchapters.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

/**
 * Torfmoos saugt Wasser auf wie ein Schwamm (etwas weniger weit) und wird dabei nass.
 * Neben Wasser wächst es langsam auf benachbarten Torf über, so ist es nachwachsend.
 */
public class SphagnumMossBlock extends Block {
	public SphagnumMossBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (!oldState.is(state.getBlock())) absorb(level, pos);
	}

	@Override
	protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {
		absorb(level, pos);
		super.neighborChanged(state, level, pos, block, orientation, movedByPiston);
	}

	private void absorb(Level level, BlockPos start) {
		int removed = BlockPos.breadthFirstTraversal(start, 4, 33, (pos, consumer) -> {
			for (Direction d : Direction.values()) consumer.accept(pos.relative(d));
		}, pos -> {
			if (pos.equals(start)) return BlockPos.TraversalNodeStatus.ACCEPT;
			if (!level.getFluidState(pos).is(FluidTags.WATER)) return BlockPos.TraversalNodeStatus.SKIP;
			BlockState s = level.getBlockState(pos);
			if (s.getBlock() instanceof BucketPickup pickup && !pickup.pickupBlock(null, level, pos, s).isEmpty()) {
				return BlockPos.TraversalNodeStatus.ACCEPT;
			}
			if (s.getBlock() instanceof LiquidBlock) {
				level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
				return BlockPos.TraversalNodeStatus.ACCEPT;
			}
			return BlockPos.TraversalNodeStatus.SKIP;
		});
		if (removed > 1) {
			level.setBlock(start, ModBlocks.WET_SPHAGNUM_MOSS.defaultBlockState(), Block.UPDATE_CLIENTS);
			level.playSound(null, start, SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS, 1.0f, 1.3f);
		}
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		WetSphagnumMossBlock.spread(level, pos, random);
	}
}
