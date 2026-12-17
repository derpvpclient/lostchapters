package de.derpvpclient.lostchapters.block;

import de.derpvpclient.lostchapters.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Grundlage für Moorpflanzen: wachsen auf Böden aus dem Tag lostchapters:bog_plantable und auf allem, was Gras trägt. */
public abstract class BogPlantBlock extends VegetationBlock {
	private final VoxelShape shape;

	protected BogPlantBlock(Properties properties, double width, double height) {
		super(properties);
		this.shape = Block.column(width, 0.0, height);
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return state.is(ModTags.BOG_PLANTABLE) || super.mayPlaceOn(state, level, pos);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return shape.move(state.getOffset(pos));
	}
}
