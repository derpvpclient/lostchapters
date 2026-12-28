package de.derpvpclient.lostchapters.caravan.world;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.CaravanAdvancements;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.Sky;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Fata Morgana: an heißen Mittagen flimmert über den Dünen das Bild einer Oase. Wer hinläuft, sieht sie verschwinden,
 * aber sie steht immer in der Richtung, in der die nächste echte Oase liegt.
 */
public final class Mirages {
	private Mirages() {}

	/** Ab hier löst sie sich auf. */
	public static final double GONE = 34;
	private static final int DISTANCE = 105, LIFE = 2400;

	/** Zeigt eine Fata Morgana an dieser Stelle. */
	public record MiragePayload(BlockPos pos, int ticks) implements CustomPacketPayload {
		public static final Type<MiragePayload> TYPE = new Type<>(Ids.of("mirage"));
		public static final StreamCodec<RegistryFriendlyByteBuf, MiragePayload> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, MiragePayload::pos,
			net.minecraft.network.codec.ByteBufCodecs.VAR_INT, MiragePayload::ticks, MiragePayload::new);

		@Override
		public Type<MiragePayload> type() {
			return TYPE;
		}
	}

	private record Seen(BlockPos pos, long until) {}

	private static final Map<UUID, Seen> SEEN = new HashMap<>();
	private static final Map<UUID, Long> PAUSE = new HashMap<>();

	public static void init() {
		PayloadTypeRegistry.clientboundPlay().register(MiragePayload.TYPE, MiragePayload.CODEC);
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.dimension() == Level.OVERWORLD && level.getGameTime() % 20 == 0) for (ServerPlayer p : level.players()) tick(level, p);
		});
	}

	private static boolean isHot(ServerLevel level, BlockPos pos) {
		long time = level.getOverworldClockTime() % 24000L;
		return time > 3500 && time < 8500 && Fronts.skyAt(level, pos) == Sky.CLEAR && level.getBiome(pos).is(CaravanTags.CARAVAN_LAND) && level.canSeeSky(pos.above());
	}

	private static void tick(ServerLevel level, ServerPlayer player) {
		Seen seen = SEEN.get(player.getUUID());
		long now = level.getGameTime();
		if (seen != null) {
			double d = Math.hypot(player.getX() - seen.pos.getX(), player.getZ() - seen.pos.getZ());
			if (d < GONE) CaravanAdvancements.award(player, "looked_closer");
			if (d < GONE || d > 260 || now > seen.until) {
				SEEN.remove(player.getUUID());
				PAUSE.put(player.getUUID(), now + 1200);
			}
			return;
		}
		if (now < PAUSE.getOrDefault(player.getUUID(), 0L) || level.getRandom().nextInt(40) != 0 || !isHot(level, player.blockPosition())) return;
		show(level, player);
	}

	/** Setzt die Fata Morgana vor den Spieler, in Richtung der nächsten echten Oase. */
	public static boolean show(ServerLevel level, ServerPlayer player) {
		BlockPos oasis = Stations.nearest(level, CaravanTags.OASIS, player.blockPosition(), 2000);
		if (oasis == null) return false;
		double dx = oasis.getX() - player.getX(), dz = oasis.getZ() - player.getZ(), d = Math.hypot(dx, dz);
		if (d < 220) return false;
		int x = (int) (player.getX() + dx / d * DISTANCE), z = (int) (player.getZ() + dz / d * DISTANCE);
		BlockPos at = new BlockPos(x, Math.max(level.getSeaLevel(), level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z)), z);
		SEEN.put(player.getUUID(), new Seen(at, level.getGameTime() + LIFE));
		ServerPlayNetworking.send(player, new MiragePayload(at, LIFE));
		return true;
	}
}
