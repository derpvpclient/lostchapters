package de.derpvpclient.lostchapters.weather.block;

import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.WeatherAdvancements;
import de.derpvpclient.lostchapters.weather.WeatherItems;
import de.derpvpclient.lostchapters.weather.WeatherSounds;
import de.derpvpclient.lostchapters.weather.entity.TreeFrog;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Wetterglas: Der Laubfrosch sitzt oben auf der Leiter, solange es schön bleibt, und steigt hinab, je näher die nächste Front ist. */
public class WeatherGlassBlock extends Block {
	public static final BooleanProperty FROG = BooleanProperty.create("frog");
	/** 3 = ganz oben, 0 = im Wasser. */
	public static final IntegerProperty STEP = IntegerProperty.create("step", 0, 3);
	/** Dorthin schaut der Frosch, zum Spieler hin. */
	public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
	private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);
	private static final int PAUSE = 40;

	public WeatherGlassBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FROG, false).setValue(STEP, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, FROG, STEP);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	/** Sprosse für die Zeit bis zur nächsten Front. */
	public static int stepFor(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD) return 3;
		int ticks = Fronts.ticksUntilNext(level);
		return ticks == 0 ? 0 : ticks < 3000 ? 1 : ticks < 9000 ? 2 : 3;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		boolean frog = state.getValue(FROG);
		if (!stack.is(frog ? Items.GLASS_BOTTLE : WeatherItems.TREE_FROG_BOTTLE)) return super.useItemOn(stack, state, world, pos, player, hand, hit);
		if (world instanceof ServerLevel level) {
			player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(frog ? WeatherItems.TREE_FROG_BOTTLE : Items.GLASS_BOTTLE)));
			level.setBlockAndUpdate(pos, state.setValue(FROG, !frog).setValue(STEP, frog ? 0 : stepFor(level)));
			level.playSound(null, pos, WeatherSounds.TREE_FROG_CROAK, SoundSource.BLOCKS, 0.7F, 1.0F);
			level.scheduleTick(pos, this, PAUSE);
			if (!frog && player instanceof ServerPlayer server) WeatherAdvancements.award(server, "croak_ahead");
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(FROG)) return;
		int goal = stepFor(level), step = state.getValue(STEP);
		if (goal != step) {
			// Immer nur eine Sprosse auf einmal, man sieht ihn also klettern.
			level.setBlockAndUpdate(pos, state.setValue(STEP, step + Integer.signum(goal - step)));
			level.playSound(null, pos, WeatherSounds.TREE_FROG_HOP, SoundSource.BLOCKS, 0.6F, 0.9F + random.nextFloat() * 0.3F);
		} else if (goal < 2 && random.nextInt(8) == 0) level.playSound(null, pos, WeatherSounds.TREE_FROG_CROAK, SoundSource.BLOCKS, 0.5F, 0.9F + random.nextFloat() * 0.2F);
		level.scheduleTick(pos, this, PAUSE);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
		if (state.getValue(FROG) && !oldState.is(this)) level.scheduleTick(pos, this, PAUSE);
	}

	/** Zerbricht das Glas, hüpft der Frosch davon. */
	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
		if (state.getValue(FROG) && !movedByPiston && !level.getBlockState(pos).is(this)) TreeFrog.release(level, pos, ItemStack.EMPTY, EntitySpawnReason.TRIGGERED);
	}

	@Override
	protected boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	/** Mit Frosch 3, 7, 11 oder 15, ohne Frosch nichts. */
	@Override
	protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
		return state.getValue(FROG) ? state.getValue(STEP) * 4 + 3 : 0;
	}
}
