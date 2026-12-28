package de.derpvpclient.lostchapters.caravan.block;

import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.CaravanItems;
import de.derpvpclient.lostchapters.caravan.CaravanSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Schleusenrad unter der versunkenen Stadt. Jedes ist anders versperrt: frei zugänglich, erst nach dem Kanalrätsel oder nur mit Kurbel. */
public class SluiceWheelBlock extends HorizontalDirectionalBlock {
	public enum Lock implements StringRepresentable {
		NONE("none"), CANAL("canal"), CRANK("crank");

		private final String name;

		Lock(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}

	public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
	public static final EnumProperty<Lock> LOCK = EnumProperty.create("lock", Lock.class);

	public SluiceWheelBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false).setValue(LOCK, Lock.NONE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, OPEN, LOCK);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return switch (state.getValue(FACING)) {
			case NORTH -> Block.box(0, 0, 11, 16, 16, 16);
			case SOUTH -> Block.box(0, 0, 0, 16, 16, 5);
			case WEST -> Block.box(11, 0, 0, 16, 16, 16);
			default -> Block.box(0, 0, 0, 5, 16, 16);
		};
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		Direction d = context.getClickedFace();
		return this.defaultBlockState().setValue(FACING, d.getAxis().isHorizontal() ? d : context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (state.getValue(OPEN) || state.getValue(LOCK) != Lock.CRANK || !stack.is(CaravanItems.SLUICE_CRANK)) return InteractionResult.TRY_WITH_EMPTY_HAND;
		if (level instanceof ServerLevel server && this.open(server, pos, state, player)) stack.consume(1, player);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (state.getValue(OPEN)) return InteractionResult.PASS;
		if (level instanceof ServerLevel server) {
			Lock lock = state.getValue(LOCK);
			if (lock == Lock.NONE || lock == Lock.CANAL && canalReached(server, pos)) this.open(server, pos, state, player);
			else {
				server.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0F, 0.7F);
				player.sendOverlayMessage(Component.translatable("block.lostchapters.sluice_wheel." + lock.getSerializedName()));
			}
		}
		return InteractionResult.SUCCESS;
	}

	/** Das Endstück des Kanals neben dem Rad steht unter Wasser. */
	private static boolean canalReached(ServerLevel level, BlockPos pos) {
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-3, -4, -3), pos.offset(3, 1, 3))) {
			BlockState s = level.getBlockState(p);
			if (s.is(CaravanBlocks.CANAL_TILE) && s.getValue(CanalTileBlock.SHAPE) == CanalTileBlock.Shape.END && s.getValue(CanalTileBlock.FILLED)) return true;
		}
		return false;
	}

	private boolean open(ServerLevel level, BlockPos pos, BlockState state, Player player) {
		CityWellBlockEntity well = CityWellBlockEntity.near(level, pos);
		if (well != null && well.isBusy()) {
			player.sendOverlayMessage(Component.translatable("block.lostchapters.sluice_wheel.busy"));
			return false;
		}
		level.setBlock(pos, state.setValue(OPEN, true), Block.UPDATE_CLIENTS);
		level.playSound(null, pos, CaravanSounds.SLUICE, SoundSource.BLOCKS, 1.5F, 1.0F);
		level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 40, 0.5, 0.5, 0.5, 0.1);
		if (well != null) well.advance(level, (ServerPlayer) player);
		return true;
	}
}
