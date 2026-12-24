package de.derpvpclient.lostchapters.beta;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/** Strände wie damals: auf Höhe des Wassers liegt fleckenweise Sand, seltener Kies, auch weit ins flache Land hinein. */
public record BetaBeachFeature() implements Feature {
	public static final MapCodec<BetaBeachFeature> CODEC = MapCodec.unit(BetaBeachFeature::new);

	@Override
	public MapCodec<BetaBeachFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		SimplexNoise sand = new SimplexNoise(new LegacyRandomSource(level.getSeed() ^ 0xBE7AL)), gravel = new SimplexNoise(new LegacyRandomSource(level.getSeed() ^ 0xBE7BL));
		int sea = level.getSeaLevel(), cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean changed = false;
		for (int x = cx; x < cx + 16; x++) for (int z = cz; z < cz + 16; z++) {
			int top = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
			if (top < sea - 5 || top > sea || !level.getBiome(pos.set(x, top, z)).is(BetaBiomes.BETA_LAND)) continue;
			double jitter = random.nextDouble() * 0.15;
			boolean isSand = noise(sand, x, z) + jitter > 0.1, isGravel = noise(gravel, x, z) + jitter > 0.5;
			if (!isSand && !isGravel) continue;
			BlockState beach = (isSand ? Blocks.SAND : Blocks.GRAVEL).defaultBlockState();
			for (int y = top; y > top - 4; y--) {
				BlockState ground = level.getBlockState(pos.set(x, y, z));
				if (!ground.is(Blocks.GRASS_BLOCK) && !ground.is(Blocks.DIRT)) break;
				// Darunter ein Hohlraum: Sand würde fallen.
				if (level.getBlockState(pos.set(x, y - 1, z)).isAir()) break;
				level.setBlock(pos.set(x, y, z), beach, 2);
				changed = true;
			}
		}
		return changed;
	}

	private static double noise(SimplexNoise n, int x, int z) {
		return n.get(x / 90.0, z / 90.0) * 0.7 + n.get(x / 32.0, z / 32.0) * 0.3;
	}
}
