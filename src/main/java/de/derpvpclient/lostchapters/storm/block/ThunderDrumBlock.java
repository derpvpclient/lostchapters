package de.derpvpclient.lostchapters.storm.block;

import de.derpvpclient.lostchapters.storm.DrumColor;
import de.derpvpclient.lostchapters.storm.StormItems;
import de.derpvpclient.lostchapters.storm.StormSounds;
import de.derpvpclient.lostchapters.storm.StormWeather;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Die große Donnertrommel. Mit einem Funkenkern geladen, zieht sie im Gewitter einen Blitz an:
 * schlägt er in ihrer Nähe ein, kommt der Donnergott. Das geht beliebig oft.
 */
public class ThunderDrumBlock extends Block {
	public static final BooleanProperty CHARGED = BooleanProperty.create("charged");
	private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 14.0);

	public ThunderDrumBlock(Properties properties) {
		super(properties);
		registerDefaultState(stateDefinition.any().setValue(CHARGED, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(CHARGED);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (state.getValue(CHARGED) || !stack.is(StormItems.SPARK_CORE)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
		if (!level.isClientSide()) {
			level.setBlock(pos, state.setValue(CHARGED, true), Block.UPDATE_ALL);
			level.playSound(null, pos, StormSounds.CRACKLE, SoundSource.BLOCKS, 1.2F, 0.7F);
			stack.consume(1, player);
			level.scheduleTick(pos, this, 60);
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		level.playSound(player, pos, DrumColor.BLUE.sound(), SoundSource.BLOCKS, 1.5F, 0.6F);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(CHARGED)) return;
		if (StormWeather.isStormAt(level, pos) && level.canSeeSky(pos.above())) StormWeather.announce(level, pos.above());
		level.scheduleTick(pos, this, 100);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (state.getValue(CHARGED)) {
			level.addParticle(ParticleTypes.ELECTRIC_SPARK, pos.getX() + random.nextDouble(), pos.getY() + 0.95, pos.getZ() + random.nextDouble(), 0, 0.15, 0);
		}
	}
}
