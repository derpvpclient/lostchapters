package de.derpvpclient.lostchapters.meteor;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;

/** Sternenfliese: Der Stern leuchtet auf, sobald jemand darüberläuft, und verlischt kurz danach wieder. */
public class StarTileBlock extends Block {
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	private static final int GLOW_TICKS = 30;

	public StarTileBlock(BlockBehaviour.Properties props) {
		super(props);
		this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (!level.isClientSide() && !state.getValue(LIT)) {
			level.setBlockAndUpdate(pos, state.setValue(LIT, true));
			level.scheduleTick(pos, this, GLOW_TICKS);
		}
		super.stepOn(level, pos, state, entity);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) return;
		// Solange noch jemand daraufsteht, bleibt der Stern an.
		boolean occupied = !level.getEntitiesOfClass(Entity.class, new AABB(pos.above()).contract(0, 0.8, 0), e -> !e.isSpectator() && e.onGround()).isEmpty();
		if (occupied) level.scheduleTick(pos, this, GLOW_TICKS);
		else level.setBlockAndUpdate(pos, state.setValue(LIT, false));
	}
}
