package de.derpvpclient.lostchapters.crow.block;

import de.derpvpclient.lostchapters.crow.CrowBlocks;
import de.derpvpclient.lostchapters.crow.CrowSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Windspiel: klingt im Wind und beim Anstoßen. Schleicht ein Strohmann heran, klingelt es auch ohne Wind und gibt ein Redstone-Signal. */
public class WindChimeBlock extends BaseEntityBlock {
	public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
	private static final VoxelShape SHAPE = Block.column(8, 1, 16);
	/** bamboo, copper oder amethyst: davon hängen Klang und Aussehen ab. */
	public final String material;

	public WindChimeBlock(String material, Properties properties) {
		super(properties);
		this.material = material;
		this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
	}

	public SoundEvent sound() {
		return switch (this.material) {
			case "copper" -> CrowSounds.COPPER_CHIME;
			case "amethyst" -> CrowSounds.AMETHYST_CHIME;
			default -> CrowSounds.BAMBOO_CHIME;
		};
	}

	/** Kräftig anstoßen: alle hören und sehen es. */
	public void ring(Level level, BlockPos pos) {
		if (level.isClientSide()) return;
		level.blockEvent(pos, this, 1, 0);
		level.playSound(null, pos, this.sound(), SoundSource.BLOCKS, 1.0F, 0.94F + level.getRandom().nextFloat() * 0.12F);
	}

	/** Warnung vor einem Strohmann: klingelt und schaltet Redstone für eine Sekunde. */
	void warn(ServerLevel level, BlockPos pos, BlockState state) {
		this.ring(level, pos);
		if (state.getValue(POWERED)) return;
		level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_ALL);
		this.notifyAbove(level, pos);
		level.scheduleTick(pos, this, 20);
	}

	private void notifyAbove(Level level, BlockPos pos) {
		level.updateNeighborsAt(pos.above(), this);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(POWERED)) return;
		level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_ALL);
		this.notifyAbove(level, pos);
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		if (state.getValue(POWERED)) this.notifyAbove(level, pos);
	}

	@Override
	protected boolean isSignalSource(BlockState state) {
		return true;
	}

	@Override
	protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		return state.getValue(POWERED) ? 15 : 0;
	}

	/** Schaltet auch den Block, an dem es hängt. */
	@Override
	protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
		return state.getValue(POWERED) && direction == Direction.DOWN ? 15 : 0;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		this.ring(level, pos);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
		this.ring(level, hit.getBlockPos());
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(POWERED);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return Block.canSupportCenter(level, pos.above(), Direction.DOWN);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		return side == Direction.UP && !this.canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, ticks, pos, side, neighbourPos, neighbour, random);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new WindChimeBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return createTickerHelper(type, CrowBlocks.CHIME_ENTITY, level.isClientSide() ? WindChimeBlockEntity::swing : WindChimeBlockEntity::listen);
	}
}
