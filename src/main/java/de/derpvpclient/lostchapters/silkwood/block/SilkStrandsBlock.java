package de.derpvpclient.lostchapters.silkwood.block;

import de.derpvpclient.lostchapters.silkwood.SilkBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Hängende Seidenfäden, beliebig lang. Das unterste Stück franst aus. */
public class SilkStrandsBlock extends Block implements BonemealableBlock {
	public static final BooleanProperty TIP = BlockStateProperties.TIP;
	private static final VoxelShape BASE = Block.column(14.0, 0.0, 16.0), END = Block.column(14.0, 3.0, 16.0);

	public SilkStrandsBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(TIP, true));
	}

	/** Trägt der Block darüber etwas Hängendes? Laub zählt mit. */
	static boolean hangs(LevelReader level, BlockPos pos) {
		BlockPos up = pos.above();
		BlockState s = level.getBlockState(up);
		return s.is(SilkBlocks.SILK_STRANDS) || Block.isFaceFull(s.getCollisionShape(level, up), Direction.DOWN) || s.isFaceSturdy(level, up, Direction.DOWN);
	}

	private static boolean goesOn(BlockState below) {
		return below.is(SilkBlocks.SILK_STRANDS) || below.is(SilkBlocks.COCOON);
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
		return hangs(level, pos);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos otherPos, BlockState other, RandomSource random) {
		if (!hangs(level, pos)) ticks.scheduleTick(pos, this, 1);
		return state.setValue(TIP, !goesOn(level.getBlockState(pos.below())));
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!hangs(level, pos)) level.destroyBlock(pos, true);
	}

	private BlockPos end(BlockGetter level, BlockPos pos) {
		while (level.getBlockState(pos.below()).is(this)) pos = pos.below();
		return pos.below();
	}

	@Override
	public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, BonemealSource source) {
		BlockPos end = this.end(level, pos);
		return level.isInsideBuildHeight(end) && level.getBlockState(end).isAir();
	}

	@Override
	public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		return true;
	}

	@Override
	public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, BonemealSource source) {
		BlockPos end = this.end(level, pos);
		if (level.getBlockState(end).isAir()) level.setBlockAndUpdate(end, this.defaultBlockState());
	}
}
