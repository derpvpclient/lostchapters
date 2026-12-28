package de.derpvpclient.lostchapters.silkwood.queen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Laterne des Lichterkreises: ein Rechtsklick zündet sie an. Löschen kann sie nur die Königin. */
public class RingLanternBlock extends Block {
	public static final BooleanProperty LIT = BlockStateProperties.LIT;
	private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 14, 15);

	public RingLanternBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(LIT);
	}

	@Override
	protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (state.getValue(LIT)) return InteractionResult.PASS;
		if (level instanceof ServerLevel server) {
			set(server, pos, true);
			NightQueen.lit(server, pos);
		}
		return InteractionResult.SUCCESS;
	}

	/** Zündet an oder löscht, mit Klang und Funken. */
	static void set(ServerLevel level, BlockPos pos, boolean lit) {
		BlockState state = level.getBlockState(pos);
		if (!state.is(QueenBlocks.RING_LANTERN) || state.getValue(LIT) == lit) return;
		level.setBlockAndUpdate(pos, state.setValue(LIT, lit));
		level.playSound(null, pos, lit ? QueenSounds.LANTERN_LIGHT : QueenSounds.LANTERN_FADE, SoundSource.BLOCKS, 1.6F, 1.0F);
		level.sendParticles(lit ? NightQueen.PALE_DUST : ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 14, 0.4, 0.4, 0.4, 0.01);
	}
}
