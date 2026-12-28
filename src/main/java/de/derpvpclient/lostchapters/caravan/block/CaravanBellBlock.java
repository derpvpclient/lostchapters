package de.derpvpclient.lostchapters.caravan.block;

import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import de.derpvpclient.lostchapters.caravan.world.CaravanRoutes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Karawanenglocke: neben Wasser und einem brennenden Lagerfeuer wird der Ort zur Station, dann kommt die Karawane alle paar Tage vorbei. */
public class CaravanBellBlock extends Block {
	public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
	public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
	private static final int RANGE = 6;

	public CaravanBellBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.X).setValue(ACTIVE, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(AXIS, ACTIVE);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(AXIS) == Direction.Axis.X ? Block.box(0, 0, 3, 16, 16, 13) : Block.box(3, 0, 0, 13, 16, 16);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(AXIS, context.getHorizontalDirection().getClockWise().getAxis());
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90 ? state.cycle(AXIS) : state;
	}

	/** Wasser und ein brennendes Lagerfeuer im Umkreis. */
	public static boolean isCamp(Level level, BlockPos pos) {
		boolean water = false, fire = false;
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-RANGE, -3, -RANGE), pos.offset(RANGE, 2, RANGE))) {
			BlockState s = level.getBlockState(p);
			water |= s.getFluidState().is(FluidTags.WATER);
			fire |= CampfireBlock.isLitCampfire(s);
			if (water && fire) return true;
		}
		return false;
	}

	public static void ring(ServerLevel level, BlockPos pos) {
		level.playSound(null, pos, CaravanSounds.BELL, SoundSource.BLOCKS, 3.0F, 1.0F);
		level.sendParticles(ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 3, 0.3, 0.1, 0.3, 1.0);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (level instanceof ServerLevel server) {
			boolean camp = server.dimension() == Level.OVERWORLD && isCamp(server, pos);
			ring(server, pos);
			if (camp != state.getValue(ACTIVE)) server.setBlock(pos, state.setValue(ACTIVE, camp), Block.UPDATE_CLIENTS);
			CaravanRoutes routes = CaravanRoutes.of(server);
			if (camp) routes.addBell(server, pos);
			else routes.removeBell(pos);
			player.sendOverlayMessage(Component.translatable("block.lostchapters.caravan_bell." + (camp ? "station" : "needs")));
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
		CaravanRoutes.of(level).removeBell(pos);
	}
}
