package de.derpvpclient.lostchapters.storm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.mixin.ServerLevelAccess;
import de.derpvpclient.lostchapters.storm.block.ThunderDrumBlock;
import de.derpvpclient.lostchapters.storm.entity.StormBison;
import de.derpvpclient.lostchapters.storm.entity.TempleGuard;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Das örtliche Gewitter: zieht nur im Gewitterhochland und im Blitzwald auf und lässt das normale Weltwetter in Ruhe.
 * Es hängt als gespeicherter und mit den Spielern geteilter Zustand an der Welt. Ob es an einer Stelle gewittert,
 * beantwortet {@link #isStormAt}, das auch ein normales Weltgewitter mitzählt.
 */
public final class StormWeather {
	private StormWeather() {}

	public enum Phase { CALM, WARNING, STORM }

	/** Aktuelle Phase und die Spielzeit, zu der sie endet. */
	public record State(Phase phase, long until) {
		static final Codec<State> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.INT.xmap(n -> Phase.values()[Math.floorMod(n, 3)], Phase::ordinal).fieldOf("phase").forGetter(State::phase),
			Codec.LONG.fieldOf("until").forGetter(State::until)).apply(i, State::new));
		static final StreamCodec<io.netty.buffer.ByteBuf, State> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT.map(n -> Phase.values()[Math.floorMod(n, 3)], Phase::ordinal), State::phase, ByteBufCodecs.VAR_LONG, State::until, State::new);
	}

	private static final State NONE = new State(Phase.CALM, 0);
	public static final AttachmentType<State> STATE = AttachmentRegistry.create(Ids.of("storm"),
		b -> b.persistent(State.CODEC).syncWith(State.STREAM_CODEC, AttachmentSyncPredicate.all()));

	/** So lange knistert die Stelle, bevor der Blitz kommt. */
	public static final int CRACKLE = 35;
	private static final int STRIKE_RADIUS = 48;

	private record Strike(BlockPos pos, long time) {}

	private static final Map<ServerLevel, List<Strike>> STRIKES = new WeakHashMap<>();

	static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(StormWeather::tick);
	}

	public static Phase phase(Level level) {
		return level.getAttachedOrElse(STATE, NONE).phase();
	}

	public static boolean isStormBiome(Level level, BlockPos pos) {
		return level.getBiome(pos).is(StormTags.IS_STORMY);
	}

	/** Regnet es hier wegen des örtlichen Gewitters? */
	public static boolean isLocalRain(Level level, BlockPos pos) {
		return phase(level) == Phase.STORM && isStormBiome(level, pos);
	}

	/** Gewittert es an dieser Stelle, egal ob örtlich oder weltweit? */
	public static boolean isStormAt(Level level, BlockPos pos) {
		return isLocalRain(level, pos) || level.isThundering();
	}

	/** Zieht gerade ein Gewitter auf (Wind, Tiere werden unruhig)? */
	public static boolean isWarningAt(Level level, BlockPos pos) {
		return phase(level) == Phase.WARNING && isStormBiome(level, pos);
	}

	/** Setzt eine Phase von Hand, für Tests und das Herbeirufen des Donnergottes. */
	public static void force(ServerLevel level, Phase phase, int ticks) {
		level.setAttached(STATE, new State(phase, level.getGameTime() + ticks));
	}

	/** Wie nah ein Gewitter ist: 0 weit und breit keines, 3 direkt hier. Für die Sturmlampe. */
	public static int nearness(Level level, BlockPos pos) {
		if (level.isThundering()) return 3;
		Phase phase = phase(level);
		if (phase == Phase.CALM) return level.isRaining() ? 1 : 0;
		int near = 0;
		if (isStormBiome(level, pos)) near = 3;
		else {
			for (int ring = 0; ring < 2 && near == 0; ring++) {
				int r = ring == 0 ? 48 : 128;
				for (int a = 0; a < 8; a++) {
					BlockPos p = pos.offset((int) (Math.cos(a * Math.PI / 4) * r), 0, (int) (Math.sin(a * Math.PI / 4) * r));
					if (isStormBiome(level, p)) {
						near = 2 - ring;
						break;
					}
				}
			}
		}
		return phase == Phase.WARNING ? Math.max(0, near - 1) : near;
	}

	private static void tick(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD) return;
		long now = level.getGameTime();
		State state = level.getAttached(STATE);
		var random = level.getRandom();
		if (state == null) {
			level.setAttached(STATE, new State(Phase.CALM, now + 2400 + random.nextInt(3600)));
			return;
		}
		if (now >= state.until() && level.getGameRules().get(GameRules.ADVANCE_WEATHER)) {
			state = switch (state.phase()) {
				case CALM -> new State(Phase.WARNING, now + 400);
				case WARNING -> new State(Phase.STORM, now + 2400 + random.nextInt(2400));
				case STORM -> new State(Phase.CALM, now + 3600 + random.nextInt(6000));
			};
			level.setAttached(STATE, state);
		}
		if (state.phase() == Phase.STORM) {
			for (ServerPlayer player : level.players()) {
				if (random.nextInt(130) != 0 || player.isSpectator()) continue;
				BlockPos spot = player.blockPosition().offset(random.nextInt(STRIKE_RADIUS * 2 + 1) - STRIKE_RADIUS, 0, random.nextInt(STRIKE_RADIUS * 2 + 1) - STRIKE_RADIUS);
				if (level.isLoaded(spot) && isStormBiome(level, level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, spot))) announce(level, spot);
			}
		}
		tickStrikes(level, now);
	}

	/** Kündigt einen Blitz an. Blitzableiter in der Nähe ziehen ihn an. Gibt die Einschlagstelle zurück. */
	public static BlockPos announce(ServerLevel level, BlockPos around) {
		BlockPos target = ((ServerLevelAccess) level).lostchapters$findLightningTarget(around);
		STRIKES.computeIfAbsent(level, l -> new ArrayList<>()).add(new Strike(target, level.getGameTime() + CRACKLE));
		level.playSound(null, target, StormSounds.CRACKLE, SoundSource.WEATHER, 1.6F, 0.9F + level.getRandom().nextFloat() * 0.2F);
		return target;
	}

	private static void tickStrikes(ServerLevel level, long now) {
		List<Strike> strikes = STRIKES.get(level);
		if (strikes == null || strikes.isEmpty()) return;
		strikes.removeIf(s -> {
			if (now < s.time()) {
				Vec3 at = Vec3.atBottomCenterOf(s.pos());
				double spread = 0.2 + 0.9 * (s.time() - now) / CRACKLE;
				level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.2, at.z, 4, spread, 0.15, spread, 0.02);
				return false;
			}
			bolt(level, Vec3.atBottomCenterOf(s.pos()));
			return true;
		});
	}

	public static LightningBolt bolt(ServerLevel level, Vec3 pos) {
		LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
		if (bolt != null) {
			bolt.snapTo(pos);
			level.addFreshEntity(bolt);
		}
		return bolt;
	}

	/** Beim Einschlag: Sand wird zu Blitzglas. Aufgerufen aus LightningBoltMixin, einmal je Blitz und nur auf dem Server. */
	public static void onStrike(ServerLevel level, BlockPos struck) {
		TempleGuard.onThunder(level, Vec3.atCenterOf(struck));
		ThunderDrumBlock.onStrike(level, struck);
		// Bisons in der Nähe laden sich auf, auch ohne direkten Treffer.
		for (StormBison bison : level.getEntitiesOfClass(StormBison.class, new AABB(struck).inflate(20))) if (level.getRandom().nextInt(3) != 0) bison.setCharged(true);
		if (level.getBlockState(struck).is(BlockTags.SAND)) {
			var random = level.getRandom();
			level.setBlockAndUpdate(struck, StormBlocks.LIGHTNING_GLASS.defaultBlockState());
			// Der Blitz läuft im Sand weiter und schmilzt eine kleine Röhre.
			BlockPos.MutableBlockPos p = struck.mutable();
			for (int i = 0; i < 2 + random.nextInt(2); i++) {
				p.move(random.nextInt(3) == 0 ? net.minecraft.core.Direction.getRandom(random) : net.minecraft.core.Direction.DOWN);
				if (level.getBlockState(p).is(BlockTags.SAND)) level.setBlockAndUpdate(p, StormBlocks.LIGHTNING_GLASS.defaultBlockState());
			}
		}
	}
}
