package de.derpvpclient.lostchapters.storm.block;

import de.derpvpclient.lostchapters.storm.StormWeather;
import java.util.function.ToIntBiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** Block, der auf Gewitter reagiert: LEVEL 0 bis 3 folgt der Nähe des Gewitters. Sturmlampe und Blitzglas. */
public class StormLitBlock extends Block {
	public static final IntegerProperty LEVEL = IntegerProperty.create("storm", 0, 3);
	private final ToIntBiFunction<Level, BlockPos> brightness;

	public StormLitBlock(Properties properties, ToIntBiFunction<Level, BlockPos> brightness) {
		super(properties);
		this.brightness = brightness;
		registerDefaultState(stateDefinition.any().setValue(LEVEL, 0));
	}

	/** Blitzglas kennt nur aus und an (3): es leuchtet, wenn es genau hier gewittert. */
	public static int onlyHere(Level level, BlockPos pos) {
		return StormWeather.isStormAt(level, pos) ? 3 : 0;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LEVEL);
	}

	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
		if (!old.is(this)) level.scheduleTick(pos, this, 1);
	}

	/** In der Welt erzeugte Blöcke bekommen ihren ersten Tick über den Zufallstick. */
	@Override
	protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!level.getBlockTicks().hasScheduledTick(pos, this)) level.scheduleTick(pos, this, 1);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int now = brightness.applyAsInt(level, pos);
		if (now != state.getValue(LEVEL)) level.setBlock(pos, state.setValue(LEVEL, now), Block.UPDATE_ALL);
		level.scheduleTick(pos, this, 40 + random.nextInt(10));
	}
}
