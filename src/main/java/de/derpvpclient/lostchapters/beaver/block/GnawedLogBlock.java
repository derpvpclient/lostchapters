package de.derpvpclient.lostchapters.beaver.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Angenagter Stamm: in der Mitte schmal wie eine Sanduhr. Der Baum darüber bleibt stehen. */
public class GnawedLogBlock extends Block {
	private static final VoxelShape SHAPE = Shapes.or(Block.column(16, 0, 4), Block.column(12, 4, 6), Block.column(8, 6, 10), Block.column(12, 10, 12), Block.column(16, 12, 16));

	public GnawedLogBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}
}
