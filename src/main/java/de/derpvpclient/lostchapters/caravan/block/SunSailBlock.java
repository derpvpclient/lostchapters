package de.derpvpclient.lostchapters.caravan.block;

import de.derpvpclient.lostchapters.caravan.CaravanTags;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Sonnensegel: gestreiftes Stoffdach. Segel jeder Farbe verbinden sich, am freien Rand hängt ein kleiner Volant. */
public class SunSailBlock extends Block {
	public static final Map<Direction, BooleanProperty> SIDES = PipeBlock.PROPERTY_BY_DIRECTION;
	private static final VoxelShape SHAPE = Block.column(16.0, 12.0, 14.0);

	public SunSailBlock(Properties properties) {
		super(properties);
		BlockState s = this.stateDefinition.any();
		for (Direction d : Direction.Plane.HORIZONTAL) s = s.setValue(SIDES.get(d), false);
		this.registerDefaultState(s);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		for (Direction d : Direction.Plane.HORIZONTAL) builder.add(SIDES.get(d));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	/** Zustand passend zu den Nachbarn, auch für Bauwerke. */
	public static BlockState connected(BlockState state, BlockGetter level, BlockPos pos) {
		for (Direction d : Direction.Plane.HORIZONTAL) state = state.setValue(SIDES.get(d), level.getBlockState(pos.relative(d)).is(CaravanTags.SUN_SAILS));
		return state;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return connected(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		return direction.getAxis().isHorizontal() ? state.setValue(SIDES.get(direction), neighbour.is(CaravanTags.SUN_SAILS)) : state;
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		BlockState r = state;
		for (Direction d : Direction.Plane.HORIZONTAL) r = r.setValue(SIDES.get(rotation.rotate(d)), state.getValue(SIDES.get(d)));
		return r;
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		BlockState r = state;
		for (Direction d : Direction.Plane.HORIZONTAL) r = r.setValue(SIDES.get(mirror.mirror(d)), state.getValue(SIDES.get(d)));
		return r;
	}
}
