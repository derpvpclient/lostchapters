package de.derpvpclient.lostchapters.meteor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Sternennebel: Ein Bild über 4x4x4 Blöcke. Jeder Block zeigt den Ausschnitt, der zu seiner Position gehört. */
public class NebulaBlock extends Block {
	public static final int SIZE = 4;
	public static final IntegerProperty X = IntegerProperty.create("x", 0, SIZE - 1);
	public static final IntegerProperty Y = IntegerProperty.create("y", 0, SIZE - 1);
	public static final IntegerProperty Z = IntegerProperty.create("z", 0, SIZE - 1);

	public NebulaBlock(BlockBehaviour.Properties props) {
		super(props);
		this.registerDefaultState(at(this.stateDefinition.any(), BlockPos.ZERO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(X, Y, Z);
	}

	public static BlockState at(BlockState state, BlockPos pos) {
		return state.setValue(X, Math.floorMod(pos.getX(), SIZE)).setValue(Y, Math.floorMod(pos.getY(), SIZE)).setValue(Z, Math.floorMod(pos.getZ(), SIZE));
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return at(this.defaultBlockState(), context.getClickedPos());
	}

	/** Auch nach Kolben, Befehlen und Bauplänen soll das Bild weiterlaufen. */
	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		BlockState right = at(state, pos);
		if (right != state) level.setBlock(pos, right, Block.UPDATE_CLIENTS);
	}
}
