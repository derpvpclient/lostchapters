package de.derpvpclient.lostchapters.weather.block;

import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

/** Wetterhahn: Der Hahn oben dreht sich in die Richtung, aus der die nächste Front kommt. Kupfer, läuft also mit der Zeit an. */
public class WeatherVaneBlock extends BaseEntityBlock {
	private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);
	/** Farbe der Textur: 0 blank bis 3 oxidiert. */
	public final WeatheringCopper.WeatherState age;

	public WeatherVaneBlock(WeatheringCopper.WeatherState age, Properties properties) {
		super(properties);
		this.age = age;
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
		return Block.canSupportCenter(level, pos.below(), Direction.UP);
	}

	@Override
	protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side, BlockPos sidePos, BlockState sideState, RandomSource random) {
		return side == Direction.DOWN && !this.canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, ticks, pos, side, sidePos, sideState, random);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new WindBlockEntity(pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		return level.isClientSide() ? createTickerHelper(type, WeatherBlocks.WIND, WindBlockEntity::tickVane) : null;
	}

	/** Ohne Wachs: läuft an wie jeder andere Kupferblock. */
	public static class Weathering extends WeatherVaneBlock implements WeatheringCopper {
		public Weathering(WeatherState age, Properties properties) {
			super(age, properties);
		}

		@Override
		protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
			this.changeOverTime(state, level, pos, random);
		}

		@Override
		protected boolean isRandomlyTicking(BlockState state) {
			return WeatheringCopper.getNext(state.getBlock()).isPresent();
		}

		@Override
		public WeatherState getAge() {
			return this.age;
		}
	}
}
