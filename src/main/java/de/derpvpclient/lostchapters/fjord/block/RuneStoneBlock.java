package de.derpvpclient.lostchapters.fjord.block;

import de.derpvpclient.lostchapters.fjord.FjordAdvancements;
import de.derpvpclient.lostchapters.fjord.FjordBlocks;
import de.derpvpclient.lostchapters.fjord.FjordSounds;
import de.derpvpclient.lostchapters.fjord.entity.Troll;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/**
 * Runenstein, zwei Blöcke hoch. Seine Runen glühen und geben ein Redstone-Signal, solange im Umkreis ein Troll wach ist.
 * In seiner Nähe greifen Trolle niemanden an.
 */
public class RuneStoneBlock extends Block {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	/** So weit spürt er wache Trolle, und so weit hält er sie ab. */
	public static final int SENSES = 32, GUARDS = 12;
	private static final VoxelShape LOWER_Z = Block.box(1, 0, 4, 15, 16, 12), LOWER_X = Block.box(4, 0, 1, 12, 16, 15);
	private static final VoxelShape UPPER_Z = Block.box(2, 0, 4, 14, 13, 12), UPPER_X = Block.box(4, 0, 2, 12, 13, 14);

	public RuneStoneBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER).setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, HALF, LIT);
	}

	/** Steht in Reichweite ein Runenstein, der diese Stelle schützt? */
	public static boolean guards(ServerLevel level, BlockPos pos) {
		return stones(level, pos, GUARDS).findAny().isPresent();
	}

	/** Ein wacher Troll meldet sich bei allen Steinen in der Nähe. */
	public static void sense(ServerLevel level, BlockPos troll) {
		for (BlockPos p : stones(level, troll, SENSES).toList()) {
			BlockState state = level.getBlockState(p);
			if (!(state.getBlock() instanceof RuneStoneBlock block)) continue;
			if (!state.getValue(LIT)) {
				block.light(level, p, state, true);
				level.playSound(null, p, FjordSounds.RUNE_STONE_GLOW, SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			level.scheduleTick(p, block, 60);
			if (troll.distSqr(p) < 24 * 24) FjordAdvancements.awardNear(level, Vec3.atCenterOf(p), 10, "runes");
		}
	}

	private static Stream<BlockPos> stones(ServerLevel level, BlockPos pos, int reach) {
		return level.getPoiManager().getInRange(t -> t.is(FjordBlocks.RUNE_STONE_POI), pos, reach, PoiManager.Occupancy.ANY).map(PoiRecord::getPos);
	}

	private void light(ServerLevel level, BlockPos lower, BlockState state, boolean lit) {
		level.setBlock(lower, state.setValue(LIT, lit), Block.UPDATE_ALL);
		BlockState upper = level.getBlockState(lower.above());
		if (upper.is(this)) level.setBlock(lower.above(), upper.setValue(LIT, lit), Block.UPDATE_ALL);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT) || state.getValue(HALF) == DoubleBlockHalf.UPPER) return;
		if (!level.getEntitiesOfClass(Troll.class, new AABB(pos).inflate(SENSES), t -> t.isAlive() && t.isAwake()).isEmpty()) {
			level.scheduleTick(pos, this, 60);
			return;
		}
		this.light(level, pos, state, false);
		level.playSound(null, pos, FjordSounds.RUNE_STONE_FADE, SoundSource.BLOCKS, 0.8F, 1.0F);
	}

	@Override
	protected boolean isSignalSource(BlockState state) {
		return true;
	}

	@Override
	protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		return state.getValue(LIT) ? 15 : 0;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		boolean x = state.getValue(FACING).getAxis() == Direction.Axis.X;
		return state.getValue(HALF) == DoubleBlockHalf.LOWER ? x ? LOWER_X : LOWER_Z : x ? UPPER_X : UPPER_Z;
	}

	@Override
	public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockPos pos = context.getClickedPos();
		Level level = context.getLevel();
		if (pos.getY() >= level.getMaxY() || !level.getBlockState(pos.above()).canBeReplaced(context)) return null;
		return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
		level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction to, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		Direction other = state.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN;
		if (to == other && !(neighbour.is(this) && neighbour.getValue(HALF) != state.getValue(HALF))) return Blocks.AIR.defaultBlockState();
		return super.updateShape(state, level, ticks, pos, to, neighbourPos, neighbour, random);
	}

	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		// Im Kreativmodus darf die untere Hälfte nichts fallen lassen, wenn man die obere abbaut.
		if (!level.isClientSide() && player.preventsBlockDrops() && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
			BlockPos below = pos.below();
			if (level.getBlockState(below).is(this)) level.setBlock(below, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
		}
		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	protected BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	protected BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}
}
