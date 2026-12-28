package de.derpvpclient.lostchapters.beaver.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Muschelbank: eine bis vier Flussmuscheln am Grund. Unter Wasser wächst sie langsam nach. */
public class MusselBedBlock extends Block implements SimpleWaterloggedBlock {
	public static final IntegerProperty MUSSELS = IntegerProperty.create("mussels", 1, 4);
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	private static final VoxelShape ONE = Block.column(7, 0, 4), MORE = Block.column(14, 0, 5);

	public MusselBedBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(MUSSELS, 1).setValue(WATERLOGGED, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(MUSSELS, WATERLOGGED);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState at = context.getLevel().getBlockState(context.getClickedPos());
		if (at.is(this)) return at.setValue(MUSSELS, Math.min(4, at.getValue(MUSSELS) + 1));
		// An Land wird die Muschel gegessen statt gesetzt.
		return context.getLevel().getFluidState(context.getClickedPos()).is(Fluids.WATER) ? this.defaultBlockState() : null;
	}

	@Override
	protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
		return !context.isSecondaryUseActive() && context.getItemInHand().is(this.asItem()) && state.getValue(MUSSELS) < 4 || super.canBeReplaced(state, context);
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (state.getValue(WATERLOGGED) && state.getValue(MUSSELS) < 4 && random.nextInt(8) == 0) level.setBlock(pos, state.setValue(MUSSELS, state.getValue(MUSSELS) + 1), Block.UPDATE_CLIENTS);
	}

	/** Eine Muschel weniger, zum Beispiel vom Otter. Ist es die letzte, bleibt nur Wasser. */
	public static void takeOne(ServerLevel level, BlockPos pos, BlockState state) {
		int n = state.getValue(MUSSELS);
		level.setBlock(pos, n > 1 ? state.setValue(MUSSELS, n - 1) : (state.getValue(WATERLOGGED) ? Blocks.WATER : Blocks.AIR).defaultBlockState(), Block.UPDATE_ALL);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos besidePos, BlockState beside, RandomSource random) {
		if (state.getValue(WATERLOGGED)) ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		return state.canSurvive(level, pos) ? state : (state.getValue(WATERLOGGED) ? Blocks.WATER : Blocks.AIR).defaultBlockState();
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource() : super.getFluidState(state);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(MUSSELS) == 1 ? ONE : MORE;
	}
}
