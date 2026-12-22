package de.derpvpclient.lostchapters.beta;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Letzter Schritt der Welterzeugung im Beta-Land: tauscht im eigenen Chunk alle heutigen Blöcke gegen die von damals. */
public record BetaConvertFeature() implements Feature {
	public static final MapCodec<BetaConvertFeature> CODEC = MapCodec.unit(BetaConvertFeature::new);

	@Override
	public MapCodec<BetaConvertFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		ChunkAccess chunk = level.getChunk(origin);
		int minX = chunk.getPos().getMinBlockX(), minZ = chunk.getPos().getMinBlockZ();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int i = 0; i < chunk.getSectionsCount(); i++) {
			LevelChunkSection section = chunk.getSection(i);
			if (section.hasOnlyAir() || !section.maybeHas(s -> BetaSetup.OLD.containsKey(s.getBlock()))) continue;
			int minY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
			for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
				BlockState state = section.getBlockState(x, y, z);
				Block old = BetaSetup.OLD.get(state.getBlock());
				if (old == null || !level.getBiome(pos.set(minX + x, minY + y, minZ + z)).is(BetaBiomes.BETA_LAND)) continue;
				// Direkt in den Abschnitt: Form und Lichtdurchlass bleiben gleich, Höhenkarten und Licht müssen nicht neu berechnet werden.
				section.setBlockState(x, y, z, old.withPropertiesOf(state), false);
			}
		}
		return true;
	}
}
