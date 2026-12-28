package de.derpvpclient.lostchapters.meteor;

import com.mojang.serialization.Codec;
import de.derpvpclient.lostchapters.Ids;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

/** Merkt sich, wo Meteoriten liegen, damit der Sternenkompass hinzeigen kann. Ausgeräumte Brocken werden vergessen. */
public final class MeteorImpacts extends SavedData {
	private static final int MAX = 64;
	private static final Codec<MeteorImpacts> CODEC = BlockPos.CODEC.listOf().xmap(MeteorImpacts::new, data -> data.impacts);
	private static final SavedDataType<MeteorImpacts> TYPE = new SavedDataType<>(Ids.of("meteor_impacts"), MeteorImpacts::new, CODEC, DataFixTypes.SAVED_DATA_STOPWATCHES);

	private final List<BlockPos> impacts;

	private MeteorImpacts() {
		this(List.of());
	}

	private MeteorImpacts(List<BlockPos> impacts) {
		this.impacts = new ArrayList<>(impacts);
	}

	static MeteorImpacts of(ServerLevel overworld) {
		return overworld.getDataStorage().computeIfAbsent(TYPE);
	}

	void add(BlockPos center) {
		this.impacts.add(center.immutable());
		if (this.impacts.size() > MAX) this.impacts.removeFirst();
		this.setDirty();
	}

	/** Der nächste Brocken, in dem noch Sternensplitter stecken. Nachgesehen wird nur, wo die Welt gerade geladen ist. */
	public @Nullable BlockPos nearest(ServerLevel overworld, BlockPos from) {
		while (true) {
			BlockPos best = null;
			for (BlockPos p : this.impacts) if (best == null || p.distSqr(from) < best.distSqr(from)) best = p;
			if (best == null || !overworld.isLoaded(best) || best.distSqr(from) > 48 * 48 || hasShards(overworld, best)) return best;
			this.impacts.remove(best);
			this.setDirty();
		}
	}

	private static boolean hasShards(ServerLevel level, BlockPos center) {
		for (BlockPos p : BlockPos.betweenClosed(center.offset(-2, -2, -2), center.offset(2, 2, 2))) {
			BlockState s = level.getBlockState(p);
			if (s.is(Meteors.STAR_METEORITE) || s.is(Meteors.PURPLE_STAR_METEORITE)) return true;
		}
		return false;
	}
}
