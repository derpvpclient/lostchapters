package de.derpvpclient.lostchapters.coast;

import de.derpvpclient.lostchapters.coast.entity.Seat;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Strandkorb: ein Korbsessel mit Haube gegen den Wind. Rechtsklick setzt dich hinein. */
public class BeachChairBlock extends HorizontalDirectionalBlock {
	/** Sitz unten, Rückwand und Haube hinten (Modell schaut nach Norden). */
	private static final Map<Direction, VoxelShape> SHAPES = Shapes.rotateHorizontal(
		Shapes.or(Block.box(1.0, 0.0, 1.0, 15.0, 7.0, 15.0), Block.box(1.0, 6.0, 11.0, 15.0, 24.0, 15.0)));

	public BeachChairBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES.get(state.getValue(FACING));
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (player.isPassenger() || player.isSecondaryUseActive()) return InteractionResult.PASS;
		if (!level.getEntitiesOfClass(Seat.class, new AABB(pos)).isEmpty()) return InteractionResult.FAIL;
		if (!level.isClientSide()) {
			Seat seat = CoastEntities.SEAT.create(level, EntitySpawnReason.TRIGGERED);
			if (seat == null) return InteractionResult.FAIL;
			Direction facing = state.getValue(FACING);
			// Etwas nach vorn, weg von der Rückwand.
			seat.snapTo(pos.getX() + 0.5 + facing.getStepX() * 0.1, pos.getY() + 0.3, pos.getZ() + 0.5 + facing.getStepZ() * 0.1, facing.toYRot(), 0.0F);
			level.addFreshEntity(seat);
			player.startRiding(seat);
			// Man setzt sich mit Blick aufs Meer, nicht auf die Rückwand.
			player.forceSetRotation(facing.toYRot(), false, 0.0F, false);
		}
		return InteractionResult.SUCCESS;
	}
}
