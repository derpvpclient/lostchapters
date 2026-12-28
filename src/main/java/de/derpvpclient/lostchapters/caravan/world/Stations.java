package de.derpvpclient.lostchapters.caravan.world;

import de.derpvpclient.lostchapters.caravan.CaravanTags;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import org.jspecify.annotations.Nullable;

/**
 * Rechnet aus, wo Oasen und versunkene Städte liegen, ohne dafür Chunks zu laden. Das Raster steht im Bauwerk,
 * ob an der Stelle wirklich etwas entsteht, sagt das Bauwerk selbst.
 */
public final class Stations {
	private Stations() {}

	/** Schon berechnete Rasterplätze. Leer = dort entsteht nichts. */
	private static final Map<Key, Optional<BlockPos>> KNOWN = new ConcurrentHashMap<>();

	private record Key(long seed, ResourceKey<Structure> structure, ChunkPos chunk) {}

	/** Rastplätze der Karawane: bei der Oase neben dem Lager, bei der Stadt vor dem Sandhügel. */
	public static List<BlockPos> rests(ServerLevel level, BlockPos at, int range) {
		List<BlockPos> found = new ArrayList<>();
		for (BlockPos p : around(level, CaravanTags.OASIS, at, range)) found.add(p.east(26));
		for (BlockPos p : around(level, CaravanTags.CITY, at, range)) found.add(p.south(City.RADIUS + 6));
		found.sort(Comparator.comparingDouble(p -> flat(p, at)));
		return found;
	}

	public static @Nullable BlockPos nearest(ServerLevel level, ResourceKey<Structure> key, BlockPos at, int range) {
		return around(level, key, at, range).stream().min(Comparator.comparingDouble(p -> flat(p, at))).orElse(null);
	}

	public static double flat(BlockPos a, BlockPos b) {
		double x = a.getX() - b.getX(), z = a.getZ() - b.getZ();
		return x * x + z * z;
	}

	private static List<BlockPos> around(ServerLevel level, ResourceKey<Structure> key, BlockPos at, int range) {
		List<BlockPos> found = new ArrayList<>();
		if (!level.getServer().getWorldGenSettings().options().generateStructures()) return found;
		var sets = level.registryAccess().lookupOrThrow(Registries.STRUCTURE_SET);
		// Der Bauwerksatz heißt wie das Bauwerk.
		Holder<StructureSet> set = sets.get(ResourceKey.create(Registries.STRUCTURE_SET, key.identifier())).orElse(null);
		if (set == null || !(set.value().placement() instanceof RandomSpreadStructurePlacement grid)) return found;
		Structure structure = set.value().structures().getFirst().structure().value();
		int cx = at.getX() >> 4, cz = at.getZ() >> 4, step = grid.spacing(), n = (range >> 4) / step + 1;
		for (int x = -n; x <= n; x++) for (int z = -n; z <= n; z++) {
			ChunkPos chunk = grid.getPotentialStructureChunk(level.getSeed(), cx + x * step, cz + z * step);
			BlockPos middle = chunk.getMiddleBlockPosition(64);
			if (flat(middle, at) > (double) range * range) continue;
			KNOWN.computeIfAbsent(new Key(level.getSeed(), key, chunk), k -> grid.isStructureChunk(level.getChunkSource().getGeneratorState(), chunk.x(), chunk.z()) ? find(level, structure, chunk) : Optional.<BlockPos>empty()).ifPresent(found::add);
		}
		return found;
	}

	private static Optional<BlockPos> find(ServerLevel level, Structure structure, ChunkPos chunk) {
		var source = level.getChunkSource();
		var context = new Structure.GenerationContext(level.registryAccess(), source.getGenerator(), source.getGenerator().getBiomeSource(), source.randomState().createClimateSampler(net.minecraft.world.level.levelgen.densityfunction.SamplerContext.EMPTY_UNCACHED), source.randomState(),
			level.getStructureTemplateManager(), level.getSeed(), chunk, level, structure.biomes()::contains);
		return structure.findValidGenerationPoint(context).map(Structure.GenerationStub::position);
	}
}
