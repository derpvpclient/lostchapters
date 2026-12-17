package de.derpvpclient.lostchapters.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Wollgras: weiße Puschel, gibt Faden. Bei Wind fliegen kleine Flocken davon. */
public class CottonGrassBlock extends BogPlantBlock {
	public CottonGrassBlock(Properties properties) {
		super(properties, 12.0, 13.0);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(40) == 0 && level.canSeeSky(pos.above())) {
			level.addParticle(ParticleTypes.WHITE_ASH, pos.getX() + random.nextDouble(), pos.getY() + 0.8, pos.getZ() + random.nextDouble(), 0.05, 0.01, 0.0);
		}
	}
}
