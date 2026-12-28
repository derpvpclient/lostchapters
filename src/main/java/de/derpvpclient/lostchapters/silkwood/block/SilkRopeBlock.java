package de.derpvpclient.lostchapters.silkwood.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Seidenseil: unter einen Block gehängt rollt es sich nach unten ab. Reißt es oben, fällt alles darunter mit. */
public class SilkRopeBlock extends Block {
	/** So viele Blöcke hängen an einem Seil unter dem Knoten. */
	public static final int LENGTH = 24;
	/** Der Knoten oben ist das eigentliche Item, nur er gibt das Seil zurück. */
	public static final BooleanProperty KNOT = BooleanProperty.create("knot");
	public static final BooleanProperty TIP = BlockStateProperties.TIP;
	/** Wie viel noch aufgerollt ist. */
	public static final IntegerProperty COIL = IntegerProperty.create("coil", 0, LENGTH);
	private static final VoxelShape SHAPE = Block.column(4.0, 0.0, 16.0);

	public SilkRopeBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(KNOT, true).setValue(TIP, true).setValue(COIL, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(KNOT, TIP, COIL);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return true;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return level.getBlockState(pos.above()).is(this) || SilkStrandsBlock.hangs(level, pos) || Block.canSupportCenter(level, pos.above(), Direction.DOWN);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(COIL, LENGTH);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
		if (state.getValue(COIL) > 0 && !old.is(this)) level.scheduleTick(pos, this, 2);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos otherPos, BlockState other, RandomSource random) {
		if (!state.canSurvive(level, pos)) ticks.scheduleTick(pos, this, 1);
		return side == Direction.DOWN ? state.setValue(TIP, !other.is(this)) : state;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.canSurvive(level, pos)) {
			level.destroyBlock(pos, state.getValue(KNOT));
			return;
		}
		int coil = state.getValue(COIL);
		if (coil == 0) return;
		BlockPos below = pos.below();
		boolean free = level.isInsideBuildHeight(below) && level.getBlockState(below).isAir();
		level.setBlock(pos, state.setValue(COIL, 0).setValue(TIP, !free), Block.UPDATE_CLIENTS);
		if (!free) return;
		level.setBlock(below, state.setValue(KNOT, false).setValue(TIP, true).setValue(COIL, coil - 1), Block.UPDATE_ALL);
		if (coil % 3 == 0) level.playSound(null, below, SoundEvents.LEAD_TIED, SoundSource.BLOCKS, 0.5F, 1.3F);
	}
}
