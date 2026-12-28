package de.derpvpclient.lostchapters.caravan.block;

import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Felszeichnung in rotem Sandstein. Pfeile zeigen in der Schlucht zur versunkenen Stadt. */
public class PetroglyphBlock extends HorizontalDirectionalBlock {
	public enum Sign implements StringRepresentable {
		GIANT("giant"), LEFT("left"), RIGHT("right"), CITY("city");

		private final String name;

		Sign(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}

	public static final EnumProperty<Sign> SIGN = EnumProperty.create("sign", Sign.class);

	public PetroglyphBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SIGN, Sign.GIANT));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, SIGN);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}
}
