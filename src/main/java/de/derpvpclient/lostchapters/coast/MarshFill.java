package de.derpvpclient.lostchapters.coast;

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

/**
 * Salzwiese: Flaches Wasser an der Küste wird zu Weide knapp über dem Meer.
 * Schmale, gewundene Priele bleiben offen, ihr Grund und ihre Ufer sind Wattboden.
 * Einmal pro Chunk, deckt den ganzen Chunk ab.
 */
public record MarshFill() implements Feature {
	public static final MapCodec<MarshFill> CODEC = MapCodec.unit(MarshFill::new);
	private static SimplexNoise noise;
	private static long noiseSeed;

	@Override
	public MapCodec<MarshFill> codec() {
		return CODEC;
	}

	private static synchronized SimplexNoise noise(long seed) {
		if (noise == null || noiseSeed != seed) {
			noise = new SimplexNoise(new LegacyRandomSource(seed ^ 0x5A17_3A25L));
			noiseSeed = seed;
		}
		return noise;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		SimplexNoise n = noise(level.getSeed());
		int top = level.getSeaLevel() - 1;
		BlockState grass = Blocks.GRASS_BLOCK.defaultBlockState(), mud = CoastBlocks.TIDAL_MUD.defaultBlockState();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean changed = false;
		int cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
		for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
			int x = cx + dx, z = cz + dz;
			if (!level.getBiome(pos.set(x, top, z)).is(CoastBiomes.SALT_MARSH)) continue;
			int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
			if (floor > top || floor < top - 3 || !level.getFluidState(pos.set(x, top, z)).isSource()) continue;
			// Zwei Rauschlagen ergeben verzweigte Priele: dort, wo eine der beiden nahe null ist.
			double a = n.get(x / 56.0, z / 56.0), b = n.get(x / 23.0 + 100, z / 23.0);
			boolean creek = Math.abs(a) < 0.07 || Math.abs(b) < 0.05 && Math.abs(a) < 0.35;
			boolean bank = !creek && (Math.abs(a) < 0.13 || Math.abs(b) < 0.09 && Math.abs(a) < 0.35);
			if (creek) {
				level.setBlock(pos.set(x, floor - 1, z), mud, 2);
				continue;
			}
			for (int y = floor; y < top; y++) level.setBlock(pos.set(x, y, z), mud, 2);
			level.setBlock(pos.set(x, top, z), bank ? mud : grass, 2);
			changed = true;
		}
		return changed;
	}
}
