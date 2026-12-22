package de.derpvpclient.lostchapters.coast;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * Kreideklippen: Land, das in den Kreideklippen nah am Meer liegt, bricht senkrecht ab.
 * Davor bleibt ein schmaler Kiesstrand auf Meereshöhe, dahinter steht die weiße Wand mit der Grasnarbe oben.
 * Einmal pro Chunk, deckt den ganzen Chunk ab.
 */
public record ChalkCliff() implements Feature {
	public static final MapCodec<ChalkCliff> CODEC = MapCodec.unit(ChalkCliff::new);
	private static SimplexNoise noise;
	private static long noiseSeed;

	@Override
	public MapCodec<ChalkCliff> codec() {
		return CODEC;
	}

	private static synchronized SimplexNoise noise(long seed) {
		if (noise == null || noiseSeed != seed) {
			noise = new SimplexNoise(new LegacyRandomSource(seed ^ 0xC4A1_CC1FL));
			noiseSeed = seed;
		}
		return noise;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		SimplexNoise n = noise(level.getSeed());
		int sea = level.getSeaLevel();
		BlockState air = Blocks.AIR.defaultBlockState(), gravel = Blocks.GRAVEL.defaultBlockState(), chalk = CoastBlocks.CHALK.defaultBlockState();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean changed = false;
		int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
		for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
			int x = cx + dx, z = cz + dz;
			int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
			if (top <= sea || !level.getBiome(pos.set(x, top, z)).is(CoastBiomes.CHALK_CLIFFS)) continue;
			// Abstand des Strandes von der Wand schwankt zwischen 1 und 4 Blöcken, damit die Kante nicht gerade läuft.
			int reach = 1 + (int) Math.round((n.get(x / 18.0, z / 18.0) + 1) * 1.5);
			if (!seaWithin(level, pos, x, z, sea, reach)) continue;
			for (int y = top; y >= sea; y--) level.setBlock(pos.set(x, y, z), air, 2);
			level.setBlock(pos.set(x, sea - 1, z), gravel, 2);
			if (!level.getBlockState(pos.set(x, sea - 2, z)).isAir()) level.setBlock(pos, chalk, 2);
			changed = true;
		}
		return changed;
	}

	private static boolean seaWithin(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int sea, int reach) {
		for (int ox = -reach; ox <= reach; ox++) for (int oz = -reach; oz <= reach; oz++) {
			if (ox * ox + oz * oz > reach * reach) continue;
			if (level.getFluidState(pos.set(x + ox, sea - 1, z + oz)).is(FluidTags.WATER)) return true;
		}
		return false;
	}
}
