package de.derpvpclient.lostchapters.beaver.block;

import de.derpvpclient.lostchapters.beaver.BeaverBlocks;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Stauwasser: eine Schicht Wasser über dem Fluss. Es merkt sich wie Laub seinen Abstand zum Damm: nah am Damm steht es hoch, weiter weg läuft es flach aus.
 * Anders als echtes Wasser fließt es nirgends hinunter und spült nichts weg. Fehlt der Damm, wachsen die Abstände, und der Spiegel sinkt von allein.
 */
public class PondWaterBlock extends Block implements BucketPickup {
	public static final int REACH = 20;
	private static final int HIGH = 7, SPEED = 4, OVER_LAND = 4;
	public static final IntegerProperty DISTANCE = IntegerProperty.create("distance", 1, REACH);

	public PondWaterBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(DISTANCE, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(DISTANCE);
	}

	@Override
	protected FluidState getFluidState(BlockState state) {
		return Fluids.WATER.getFlowing(Math.min(HIGH, REACH + 1 - state.getValue(DISTANCE)));
	}

	private static boolean overWater(LevelReader level, BlockPos pos) {
		return level.getFluidState(pos.below()).is(FluidTags.WATER);
	}

	/** Über Wasser kostet ein Schritt 1, ans Ufer 4. Dort endet es: Sonst liefe der Teich an den Dammenden vorbei wieder in den Fluss. */
	private static int step(LevelReader level, BlockPos pos) {
		return overWater(level, pos) ? 1 : OVER_LAND;
	}

	public static boolean canFill(LevelReader level, BlockPos pos) {
		BlockState at = level.getBlockState(pos), below = level.getBlockState(pos.below());
		boolean free = at.isAir() || at.is(Blocks.SHORT_GRASS) || at.is(Blocks.FERN) || at.is(Blocks.LEAF_LITTER);
		return free && (below.getFluidState().is(FluidTags.WATER) || below.isFaceSturdy(level, pos.below(), Direction.UP));
	}

	/** Abstand, den das Wasser hier haben müsste; über REACH heißt: kein Damm mehr. */
	private static int wanted(LevelReader level, BlockPos pos) {
		int best = REACH + 1;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockState beside = level.getBlockState(pos.relative(d));
			if (beside.getBlock() instanceof DamBlock && beside.getValue(DamBlock.HOLDS)) return 1;
			if (beside.is(BeaverBlocks.POND_WATER) && overWater(level, pos.relative(d))) best = Math.min(best, beside.getValue(DISTANCE) + step(level, pos));
		}
		return best;
	}

	@Override
	protected void onPlace(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, BlockState old, boolean movedByPiston) {
		level.scheduleTick(pos, this, SPEED);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos besidePos, BlockState beside, RandomSource random) {
		ticks.scheduleTick(pos, this, SPEED);
		return state;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int now = wanted(level, pos);
		if (now > REACH) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			return;
		}
		if (now != state.getValue(DISTANCE)) {
			level.setBlock(pos, state.setValue(DISTANCE, now), Block.UPDATE_ALL);
			return;
		}
		if (!overWater(level, pos)) return;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos next = pos.relative(d);
			if (!level.isLoaded(next) || !canFill(level, next)) continue;
			int far = now + step(level, next);
			if (far <= REACH) level.setBlock(next, state.setValue(DISTANCE, far), Block.UPDATE_ALL);
		}
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected RenderShape getRenderShape(BlockState state) {
		return RenderShape.INVISIBLE;
	}

	/** Der Teich bleibt voll, solange der Damm hält. */
	@Override
	public ItemStack pickupBlock(LivingEntity user, LevelAccessor level, BlockPos pos, BlockState state) {
		return new ItemStack(Items.WATER_BUCKET);
	}

	@Override
	public Optional<SoundEvent> getPickupSound() {
		return Fluids.WATER.getPickupSound();
	}
}
