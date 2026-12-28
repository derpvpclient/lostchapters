package de.derpvpclient.lostchapters.silkwood.block;

import de.derpvpclient.lostchapters.silkwood.SilkTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Kleine Pflanze des Seidenwalds, wächst auf Mondrasen und Endstein. */
public class MoonPlantBlock extends VegetationBlock {
	private final VoxelShape shape;

	public MoonPlantBlock(Properties properties, double width, double height) {
		super(properties);
		this.shape = Block.column(width, 0.0, height);
	}

	@Override
	protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
		return state.is(SilkTags.SILK_GROUND) || super.mayPlaceOn(state, level, pos);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return this.shape;
	}
}
