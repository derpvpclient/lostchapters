package de.derpvpclient.lostchapters.fjord.world;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.fjord.FjordTags;
import de.derpvpclient.lostchapters.storm.world.SmoothNoise;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Oberfläche des Fjords: blanker Fels an den Wänden, Gras nur auf Wiesen und Absätzen, Kies am Ufer und dunkler Grund unter Wasser. Einmal pro Chunk, deckt den ganzen Chunk ab. */
public record FjordRock() implements Feature {
	public static final MapCodec<FjordRock> CODEC = MapCodec.unit(new FjordRock());
	/** So tief reicht die Erde unter dem Gras. */
	private static final int SOIL = 5;

	@Override
	public MapCodec<FjordRock> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		SmoothNoise noise = new SmoothNoise(level.getSeed() ^ 0xF70DL);
		int sea = level.getSeaLevel(), cx = origin.getX() & ~15, cz = origin.getZ() & ~15;
		int[][] top = new int[20][20];
		for (int x = 0; x < 20; x++) for (int z = 0; z < 20; z++) top[x][z] = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, cx + x - 2, cz + z - 2) - 1;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean changed = false;
		for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
			int x = cx + dx, z = cz + dz, y = top[dx + 2][dz + 2];
			if (!level.getBiome(pos.set(x, y, z)).is(FjordTags.FJORD)) continue;
			int low = y, near = 0;
			for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) {
				low = Math.min(low, top[dx + 2 + i][dz + 2 + j]);
				if (top[dx + 2 + i][dz + 2 + j] < sea - 1) near++;
			}
			int fall = Math.min(SOIL, y - low);
			double patch = noise.at(x, z, 13);
			if (y < sea - 1) {
				// Unter Wasser: tief unten Schlick, sonst Kies und Fels.
				BlockState bed = (y < sea - 24 ? patch > 0.55 ? Blocks.MUD : Blocks.GRAVEL : patch > 0.6 ? Blocks.STONE : patch > 0.45 ? Blocks.ANDESITE : Blocks.GRAVEL).defaultBlockState();
				this.strip(level, pos, x, y, z, y - low >= 3 ? null : bed, noise);
			} else if (near > 0 && y <= sea + 1 && patch < 0.75) {
				this.strip(level, pos, x, y, z, Blocks.GRAVEL.defaultBlockState(), noise);
			} else if (fall >= 3 || y > sea + 6 && patch > 0.72) {
				this.strip(level, pos, x, y, z, null, noise);
			} else continue;
			changed = true;
		}
		return changed;
	}

	/** Ersetzt Gras und Erde durch Fels; cover ist der oberste Block, null heißt auch dort Fels. */
	private void strip(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z, BlockState cover, SmoothNoise noise) {
		for (int i = 0; i <= SOIL; i++) {
			BlockState old = level.getBlockState(pos.set(x, y - i, z));
			if (old.isAir() || !old.getFluidState().isEmpty()) return;
			if (i > 0 && !old.is(BlockTags.SUBSTRATE_OVERWORLD) && !old.is(Blocks.GRAVEL) && !old.is(Blocks.SNOW_BLOCK) && !old.is(Blocks.SAND)) return;
			level.setBlock(pos, i == 0 && cover != null ? cover : rock(noise, x, y - i, z), Block.UPDATE_CLIENTS);
		}
	}

	/** Fels in flach geneigten Schichten. */
	static BlockState rock(SmoothNoise noise, int x, int y, int z) {
		double layer = noise.at(x + 900, z, 60) * 14 + y * 0.45 + noise.at(x, z + 500, 9) * 2;
		int k = Math.floorMod((int) layer, 9);
		return (k == 0 || k == 1 ? Blocks.ANDESITE : k == 5 && noise.at(x, z, 23) > 0.5 ? Blocks.TUFF : Blocks.STONE).defaultBlockState();
	}
}
