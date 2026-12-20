package de.derpvpclient.lostchapters.mixin;

import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Leuchtturm und Schmugglerhöhle gehören aufs trockene Land: Steht an ihrem Platz Wasser über dem Boden,
 * wird das Bauwerk in diesem Chunk nicht gebaut (sonst stünde der Turm im Meer und die Höhle liefe voll).
 */
@Mixin(JigsawStructure.class)
abstract class CoastStructureLandMixin {
	private static final Set<String> LAND_ONLY = Set.of("lostchapters:lighthouse", "lostchapters:smugglers_cave");

	@Shadow
	@Final
	private Holder<StructureTemplatePool> startPool;

	@Inject(method = "findGenerationPoint", at = @At("HEAD"), cancellable = true)
	private void lostchapters$requireLand(Structure.GenerationContext context, CallbackInfoReturnable<Optional<Structure.GenerationStub>> cir) {
		if (!this.startPool.unwrapKey().map(k -> LAND_ONLY.contains(k.identifier().toString())).orElse(false)) return;
		int x0 = context.chunkPos().getMinBlockX(), z0 = context.chunkPos().getMinBlockZ();
		// Die Vorlage kann gedreht sein, darum wird rundherum geprüft. Der Startpunkt muss trocken sein, ringsum darf ein Rand im Wasser stehen.
		int wet = 0;
		for (int[] o : new int[][] {{0, 0}, {10, 0}, {0, 10}, {10, 10}, {-10, 0}, {0, -10}, {-10, -10}, {10, -10}, {-10, 10}}) {
			int x = x0 + o[0], z = z0 + o[1];
			int surface = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
			int floor = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
			if (surface != floor || surface <= context.chunkGenerator().getSeaLevel()) {
				if (o[0] == 0 && o[1] == 0 || ++wet > 3) {
					cir.setReturnValue(Optional.empty());
					return;
				}
			}
		}
	}
}
