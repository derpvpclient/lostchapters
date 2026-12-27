package de.derpvpclient.lostchapters.weather.block;

import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Neuschnee aus einer Kältefront. Er taut am nächsten Tag von selbst, darum ist er ein eigener Block: Schnee, der schon da war
 * oder den jemand gelegt hat, bleibt unberührt. Wer darüberläuft, hinterlässt Spuren.
 */
public class FreshSnowBlock extends Block {
	public static final IntegerProperty LAYERS = IntegerProperty.create("layers", 1, 3);
	/** Lag hier vorher schon eine Schneeschicht? Dann sackt der Neuschnee nur auf sie zusammen. */
	public static final BooleanProperty SETTLED = BooleanProperty.create("settled");
	/** Spuren: 0 keine, 1 in Nord-Süd-Richtung, 2 in Ost-West-Richtung. */
	public static final IntegerProperty TRACKS = IntegerProperty.create("tracks", 0, 2);
	private static final VoxelShape[] SHAPES = Block.boxes(3, height -> Block.column(16.0, 0.0, height * 2));

	public FreshSnowBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(LAYERS, 1).setValue(SETTLED, false).setValue(TRACKS, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LAYERS, SETTLED, TRACKS);
	}

	/** Eine Flocke mehr an dieser Stelle. Ersetzt nur Luft oder eine einzelne natürliche Schneeschicht. */
	public static void snowOn(ServerLevel level, BlockPos pos, boolean coldLand) {
		if (!level.isInsideBuildHeight(pos.getY()) || level.getBrightness(LightLayer.BLOCK, pos) >= 10) return;
		BlockState state = level.getBlockState(pos), fresh = WeatherBlocks.FRESH_SNOW.defaultBlockState();
		BlockState next;
		if (state.is(WeatherBlocks.FRESH_SNOW)) {
			next = state.setValue(TRACKS, 0);
			if (coldLand && state.getValue(LAYERS) < 3) next = next.setValue(LAYERS, state.getValue(LAYERS) + 1);
			if (next == state) return;
		} else if (state.is(Blocks.SNOW) && state.getValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS) == 1 && coldLand) {
			next = fresh.setValue(LAYERS, 2).setValue(SETTLED, true);
		} else if ((state.isAir() || state.is(WeatherBlocks.PUDDLE)) && Blocks.SNOW.defaultBlockState().canSurvive(level, pos)) next = fresh;
		else return;
		Block.pushEntitiesUp(state, next, level, pos);
		level.setBlockAndUpdate(pos, next);
	}

	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		boolean warm = level.getBrightness(LightLayer.BLOCK, pos) > 11;
		if (!warm && !Fronts.isThawing(level)) return;
		int layers = state.getValue(LAYERS);
		if (layers > 1) level.setBlockAndUpdate(pos, layers == 2 && state.getValue(SETTLED) ? Blocks.SNOW.defaultBlockState() : state.setValue(LAYERS, layers - 1));
		else if (state.getValue(SETTLED)) level.setBlockAndUpdate(pos, Blocks.SNOW.defaultBlockState());
		else level.removeBlock(pos, false);
	}

	@Override
	protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity, InsideBlockEffectApplier effects, boolean precise) {
		if (level.isClientSide() || !(entity instanceof LivingEntity) || !entity.onGround() || !entity.blockPosition().equals(pos)) return;
		double x = entity.getX() - entity.xOld, z = entity.getZ() - entity.zOld;
		if (x * x + z * z < 1.0E-4 || entity.isSpectator()) return;
		int tracks = Math.abs(x) > Math.abs(z) ? 2 : 1;
		if (state.getValue(TRACKS) == 0) level.setBlock(pos, state.setValue(TRACKS, tracks), Block.UPDATE_CLIENTS);
	}

	@Override
	protected boolean isPathfindable(BlockState state, PathComputationType type) {
		return type == PathComputationType.LAND;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPES[state.getValue(LAYERS)];
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		int layers = state.getValue(LAYERS);
		return layers == 1 ? Shapes.empty() : SHAPES[layers - 1];
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return Blocks.SNOW.defaultBlockState().canSurvive(level, pos);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
		return state.canSurvive(level, pos) ? super.updateShape(state, level, ticks, pos, direction, neighbourPos, neighbour, random) : Blocks.AIR.defaultBlockState();
	}
}
