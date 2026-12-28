package de.derpvpclient.lostchapters.silkwood.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Käferkugel: festgerollter Endstein, etwas kleiner als ein Block. */
public class BeetleBallBlock extends Block {
	private static final VoxelShape SHAPE = Block.column(14.0, 0.0, 14.0);

	public BeetleBallBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
