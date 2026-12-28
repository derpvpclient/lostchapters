package de.derpvpclient.lostchapters.deadsea.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Versteinertes Herz im großen Gerippe. Es schlägt, solange der Leviathan lebt. */
public class PetrifiedHeartBlock extends Block {
	public static final BooleanProperty BEATING = BooleanProperty.create("beating");

	public PetrifiedHeartBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(BEATING, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(BEATING);
	}
}
