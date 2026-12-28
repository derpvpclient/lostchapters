package de.derpvpclient.lostchapters.storm.block;

import de.derpvpclient.lostchapters.storm.DrumColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Schrein-Trommel am Pilgerpfad. Geschlagen spielt sie zwei Takte und zeigt beim dritten den Angriff des Donnergottes,
 * der zu ihrer Farbe gehört, nur abgeschwächt. So lernt man vor dem Kampf, was welcher Ton bedeutet.
 */
public class ShrineDrumBlock extends Block {
	public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	/** 0 = Ruhe, 1 bis 3 = welcher Schlag als Nächstes kommt. */
	public static final IntegerProperty BEAT = IntegerProperty.create("beat", 0, 3);
	private static final int BEAT_TICKS = 12;
	public final DrumColor color;

	public ShrineDrumBlock(DrumColor color, Properties properties) {
		super(properties);
		this.color = color;
		registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false).setValue(BEAT, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, LIT, BEAT);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (state.getValue(BEAT) != 0) return InteractionResult.PASS;
		if (level instanceof ServerLevel server) start(state, server, pos);
		return InteractionResult.SUCCESS;
	}

	@Override
	protected void onProjectileHit(Level level, BlockState state, BlockHitResult hit, Projectile projectile) {
		if (level instanceof ServerLevel server && state.getValue(BEAT) == 0) start(state, server, hit.getBlockPos());
	}

	private void start(BlockState state, ServerLevel level, BlockPos pos) {
		level.setBlock(pos, state.setValue(BEAT, 1), Block.UPDATE_ALL);
		level.scheduleTick(pos, this, 1);
	}

	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		int beat = state.getValue(BEAT);
		if (beat == 0) return;
		if (state.getValue(LIT)) {
			// Zwischen den Schlägen wird es kurz dunkel, damit man den Takt auch sieht.
			level.setBlock(pos, state.setValue(LIT, false).setValue(BEAT, (beat + 1) % 4), Block.UPDATE_ALL);
			if (beat < 3) level.scheduleTick(pos, this, BEAT_TICKS / 2);
			return;
		}
		level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
		level.playSound(null, pos, color.sound(), SoundSource.BLOCKS, 1.5F, 1.0F);
		if (beat == 3) ShrineShow.play(level, pos, state.getValue(FACING), color);
		level.scheduleTick(pos, this, beat == 3 ? 20 : BEAT_TICKS / 2);
	}
}
