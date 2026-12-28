package de.derpvpclient.lostchapters.roots.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Wurzelstrang: hängt von der Decke, man kann daran klettern. Mit weiteren Strängen in der Hand wird er unten länger. */
public class RootStrandBlock extends Block {
	public static final BooleanProperty TIP = BlockStateProperties.TIP;
	private static final VoxelShape BASE = Block.column(8.0, 0.0, 16.0), END = Block.column(8.0, 3.0, 16.0);

	public RootStrandBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(TIP, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(TIP);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return state.getValue(TIP) ? END : BASE;
	}

	@Override
	protected boolean propagatesSkylightDown(BlockState state) {
		return true;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		BlockPos up = pos.above();
		BlockState s = level.getBlockState(up);
		return s.is(this) || Block.isFaceFull(s.getCollisionShape(level, up), Direction.DOWN) || Block.canSupportCenter(level, up, Direction.DOWN);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos otherPos, BlockState other, RandomSource random) {
		if (side == Direction.UP && !state.canSurvive(level, pos)) ticks.scheduleTick(pos, this, 1);
		return side == Direction.DOWN ? state.setValue(TIP, !other.is(this)) : state;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.canSurvive(level, pos)) level.destroyBlock(pos, true);
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!stack.is(this.asItem()) || !player.mayBuild()) return super.useItemOn(stack, state, level, pos, player, hand, hit);
		BlockPos end = pos;
		while (level.getBlockState(end).is(this)) end = end.below();
		if (!level.isInsideBuildHeight(end) || !level.getBlockState(end).isAir()) return InteractionResult.PASS;
		if (!level.isClientSide()) {
			level.setBlockAndUpdate(end, this.defaultBlockState());
			level.playSound(null, end, SoundEvents.LEAD_TIED, SoundSource.BLOCKS, 0.6F, 0.8F);
			stack.consume(1, player);
		}
		return InteractionResult.SUCCESS;
	}
}
