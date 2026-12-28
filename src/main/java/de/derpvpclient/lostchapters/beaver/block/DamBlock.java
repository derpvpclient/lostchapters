package de.derpvpclient.lostchapters.beaver.block;

import de.derpvpclient.lostchapters.beaver.world.Pond;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Biberdamm. Hat ein Biber ihn fertig gebaut, hält die oberste Reihe das Wasser zurück (HOLDS). Ein Loch genügt, und der Teich läuft leer. */
public class DamBlock extends RotatedPillarBlock {
	public static final BooleanProperty HOLDS = BooleanProperty.create("holds");

	public DamBlock(Properties properties) {
		super(properties);
		this.registerDefaultState(this.defaultBlockState().setValue(HOLDS, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(HOLDS);
	}

	/** Dämme aus der Weltgenerierung stauen erst, wenn rundherum alles geladen ist. */
	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!state.getValue(HOLDS) && !Pond.start(level, pos)) level.scheduleTick(pos, this, 40);
	}

	@Override
	protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
		super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
		if (state.getValue(HOLDS) && !(level.getBlockState(pos).getBlock() instanceof DamBlock)) Pond.release(level, pos);
	}

	/** An der trockenen Seite sickert immer etwas durch. */
	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(HOLDS) || random.nextInt(3) != 0) return;
		Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		BlockState beside = level.getBlockState(pos.relative(side));
		if (!beside.isAir()) return;
		double along = random.nextDouble() - 0.5;
		level.addParticle(ParticleTypes.FALLING_WATER, pos.getX() + 0.5 + side.getStepX() * 0.55 + side.getStepZ() * along, pos.getY() + 0.2 + random.nextDouble() * 0.5,
			pos.getZ() + 0.5 + side.getStepZ() * 0.55 + side.getStepX() * along, 0, 0, 0);
	}
}
