package de.derpvpclient.lostchapters.volcano;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;

/**
 * Jigsaw-Bauwerk, das nur auf trockenem, flachem Land entsteht. Die Vulkaninseln liegen mitten im Meer,
 * ohne diese Prüfung standen Mine und Forscherstation im Wasser oder halb im Vulkanhang.
 */
public class DryJigsawStructure extends Structure {
	public static final MapCodec<DryJigsawStructure> CODEC = JigsawStructure.CODEC.xmap(DryJigsawStructure::new, s -> s.inner);
	public static StructureType<DryJigsawStructure> TYPE;
	private final JigsawStructure inner;

	public DryJigsawStructure(JigsawStructure inner) {
		super(new Structure.StructureSettings(inner.biomes(), inner.spawnOverrides(), inner.step(), inner.terrainAdaptation()));
		this.inner = inner;
	}

	static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("dry_jigsaw"), () -> CODEC);
	}

	@Override
	protected Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
		int x0 = context.chunkPos().getMinBlockX(), z0 = context.chunkPos().getMinBlockZ();
		int sea = context.chunkGenerator().getSeaLevel(), min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
		for (int dx = 0; dx <= 16; dx += 8) for (int dz = 0; dz <= 16; dz += 8) {
			int surface = context.chunkGenerator().getFirstOccupiedHeight(x0 + dx, z0 + dz, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
			int floor = context.chunkGenerator().getFirstOccupiedHeight(x0 + dx, z0 + dz, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
			if (surface != floor || surface <= sea) return Optional.empty(); // Wasser
			min = Math.min(min, surface);
			max = Math.max(max, surface);
		}
		if (max - min > 7) return Optional.empty(); // zu steil
		return this.inner.findValidGenerationPoint(context);
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}
}
