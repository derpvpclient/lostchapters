package de.derpvpclient.lostchapters.crow.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Wildkorn: verwildertes Getreide, das die Krähenfelder golden macht. Gibt Weizenkörner und manchmal Weizen. */
public class WildGrainBlock extends VegetationBlock {
	private static final VoxelShape SHAPE = Block.column(14, 0, 14);

	public WildGrainBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE.move(state.getOffset(pos));
	}
}
