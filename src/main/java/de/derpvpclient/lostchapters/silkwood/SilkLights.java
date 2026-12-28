package de.derpvpclient.lostchapters.silkwood;

import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.jspecify.annotations.Nullable;

/** Die Regel des ganzen Updates: Licht lockt an. Findet die hellste Lichtquelle in der Nähe. */
public final class SilkLights {
	private SilkLights() {}

	/** So stark lockt ein Block: seine Helligkeit, die Kokonlaterne schlägt alles andere. */
	public static int pull(BlockState state) {
		return state.is(de.derpvpclient.lostchapters.silkwood.queen.QueenBlocks.COCOON_LANTERN) ? 24 : state.getLightEmission();
	}

	/** Hellste Quelle im Umkreis, bei Gleichstand die nähere. Abschnitte ohne Licht werden übersprungen, trotzdem höchstens alle paar Sekunden je Wesen aufrufen. */
	public static @Nullable BlockPos brightest(ServerLevel level, BlockPos from, int radius, int height, BiPredicate<BlockPos, BlockState> allowed) {
		BlockPos best = null;
		double most = 0;
		int minY = Math.max(level.getMinY(), from.getY() - height), maxY = Math.min(level.getMaxY(), from.getY() + height);
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
		for (int cx = SectionPos.blockToSectionCoord(from.getX() - radius); cx <= SectionPos.blockToSectionCoord(from.getX() + radius); cx++)
			for (int cz = SectionPos.blockToSectionCoord(from.getZ() - radius); cz <= SectionPos.blockToSectionCoord(from.getZ() + radius); cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				if (chunk == null) continue;
				for (int sy = SectionPos.blockToSectionCoord(minY); sy <= SectionPos.blockToSectionCoord(maxY); sy++) {
					LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(sy));
					if (section.hasOnlyAir() || !section.maybeHas(s -> pull(s) > 4)) continue;
					for (int i = 0; i < 4096; i++) {
						BlockState state = section.getBlockState(i & 15, i >> 8, i >> 4 & 15);
						int pull = pull(state);
						if (pull <= 4) continue;
						at.set((cx << 4) + (i & 15), (sy << 4) + (i >> 8), (cz << 4) + (i >> 4 & 15));
						double d = Math.sqrt(at.distSqr(from));
						if (d > radius || at.getY() < minY || at.getY() > maxY) continue;
						double score = pull - d * 0.2;
						if (score <= most || !allowed.test(at, state)) continue;
						most = score;
						best = at.immutable();
					}
				}
			}
		return best;
	}

	/** Hält dieses Wesen eine Lichtquelle in der Hand (Fackel, Laterne)? */
	public static boolean carriesLight(LivingEntity e) {
		return glows(e.getMainHandItem().getItem()) || glows(e.getOffhandItem().getItem());
	}

	private static boolean glows(net.minecraft.world.item.Item item) {
		return item instanceof BlockItem b && b.getBlock().defaultBlockState().getLightEmission() > 9;
	}
}
