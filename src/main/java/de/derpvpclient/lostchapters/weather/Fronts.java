package de.derpvpclient.lostchapters.weather;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.derpvpclient.lostchapters.Ids;
import java.util.Optional;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.WeatherData;
import net.minecraft.world.phys.Vec3;

/**
 * Die Wetterfronten. Grundlage bleibt das Vanilla-Wetter: Solange es „regnet“, zieht eine Front durch, und die Art der Front
 * entscheidet zusammen mit dem Biom, was ankommt. So funktionieren /weather, Schlafen, Spielregeln und andere Mods weiter.
 * Der Zustand hängt gespeichert und mit den Spielern geteilt an der Oberwelt.
 */
public final class Fronts {
	private Fronts() {}

	private static final int DAY = 24000;
	/** So lange kündigt sich eine Sturmfront an, bevor etwas herunterkommt. */
	public static final int ANNOUNCE = 600;
	/** Nach dem Ende blendet der Himmel noch so lange aus. */
	private static final int FADE = 160;

	/**
	 * @param front       die laufende oder zuletzt durchgezogene Front
	 * @param active      zieht sie gerade durch?
	 * @param next        die nächste Front, steht schon vorher fest
	 * @param start       Spielzeit, zu der die Front begann
	 * @param end         Spielzeit, zu der sie aufhörte
	 * @param hailEnd     Spielzeit, zu der aus Hagel wieder Regen wird
	 * @param rainbowEnd  bis zu dieser Spielzeit steht ein Regenbogen
	 * @param mistDay     an diesem Tag gibt es Morgennebel
	 * @param coldDay     Tag, an dem zuletzt eine Kältefront durchzog
	 */
	public record State(Front front, boolean active, Front next, long start, long end, long hailEnd, long rainbowEnd, long mistDay, long coldDay) {
		static final Codec<State> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.INT.xmap(Front::byId, Front::ordinal).fieldOf("front").forGetter(State::front),
			Codec.BOOL.fieldOf("active").forGetter(State::active),
			Codec.INT.xmap(Front::byId, Front::ordinal).fieldOf("next").forGetter(State::next),
			Codec.LONG.fieldOf("start").forGetter(State::start),
			Codec.LONG.fieldOf("end").forGetter(State::end),
			Codec.LONG.fieldOf("hail_end").forGetter(State::hailEnd),
			Codec.LONG.fieldOf("rainbow_end").forGetter(State::rainbowEnd),
			Codec.LONG.fieldOf("mist_day").forGetter(State::mistDay),
			Codec.LONG.fieldOf("cold_day").forGetter(State::coldDay)).apply(i, State::new));
		static final StreamCodec<io.netty.buffer.ByteBuf, State> STREAM_CODEC = ByteBufCodecs.fromCodecTrusted(CODEC);

		State begin(Front type, long now, long hail) {
			return new State(type, true, next, now, end, hail, 0, mistDay, coldDay);
		}

		State finish(Front next, long now, long rainbow, long cold) {
			return new State(front, false, next, start, now, hailEnd, rainbow, mistDay, cold);
		}

		State withMist(long day) {
			return new State(front, active, next, start, end, hailEnd, rainbowEnd, day, coldDay);
		}

		State withRainbow(long until) {
			return new State(front, active, next, start, end, hailEnd, until, mistDay, coldDay);
		}
	}

	/** Nur auf dem Server: für welchen Tag schon über Nebel entschieden ist und wann es zuletzt geregnet hat (Tageszeituhr). */
	private record Diary(long mistDecided, long lastRain) {
		static final Codec<Diary> CODEC = RecordCodecBuilder.create(i -> i.group(
			Codec.LONG.fieldOf("mist_decided").forGetter(Diary::mistDecided),
			Codec.LONG.fieldOf("last_rain").forGetter(Diary::lastRain)).apply(i, Diary::new));
	}

	private static final State NONE = new State(Front.RAIN, false, Front.RAIN, 0, -100000, 0, 0, -1, -10);
	public static final AttachmentType<State> STATE = AttachmentRegistry.create(Ids.of("fronts"),
		b -> b.persistent(State.CODEC).syncWith(State.STREAM_CODEC, AttachmentSyncPredicate.all()));
	private static final AttachmentType<Diary> DIARY = AttachmentRegistry.createPersistent(Ids.of("front_diary"), Diary.CODEC);

	static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(Fronts::tick);
	}

	public static State state(Level level) {
		return level.getAttachedOrElse(STATE, NONE);
	}

	// ---------- Was ist wo? ----------

	/** Gebiete mit eigenem Wetter (Gewitterhochland, Beta-Land) und andere Welten bleiben, wie sie sind. */
	public static boolean hasFronts(Level level, BlockPos pos) {
		return level.dimension() == Level.OVERWORLD && !level.getBiome(pos).is(WeatherTags.OWN_WEATHER);
	}

	/** Die Front, die den Himmel gerade bestimmt, auch noch beim Ausblenden danach. */
	private static Optional<Front> ruling(State s, long now) {
		return s.active || now < s.end + FADE ? Optional.of(s.front) : Optional.empty();
	}

	/** Was an dieser Stelle vom Himmel kommt. Ob ein Dach darüber ist, spielt hier keine Rolle. */
	public static Sky skyAt(Level level, BlockPos pos) {
		State s = state(level);
		if (!s.active || !hasFronts(level, pos)) return Sky.CLEAR;
		Biome biome = level.getBiome(pos).value();
		return arriving(level, pos, s, s.front, biome.getPrecipitationAt(pos, level.getSeaLevel()));
	}

	private static Sky arriving(Level level, BlockPos pos, State s, Front front, Precipitation usual) {
		long now = level.getGameTime();
		if (front == Front.STORM && now < s.start + ANNOUNCE) return Sky.CLOUDS;
		return switch (usual) {
			case NONE -> front == Front.STORM && level.getBiome(pos).is(WeatherTags.SANDSTORMS) ? Sky.SANDSTORM : Sky.CLOUDS;
			case SNOW -> front == Front.STORM ? Sky.BLIZZARD : Sky.SNOW;
			case RAIN -> switch (front) {
				case RAIN -> Sky.RAIN;
				// Im Dschungel ist es für Schnee zu warm.
				case COLD -> level.getBiome(pos).value().getBaseTemperature() > 0.9F ? Sky.RAIN : Sky.SNOW;
				case STORM -> now < s.hailEnd ? Sky.HAIL : Sky.RAIN;
			};
		};
	}

	/** Welcher Sturm sich an dieser Stelle ankündigt oder schon tobt: Hagel, Sandsturm, Schneesturm oder nur Wolken. */
	public static Sky stormAt(Level level, BlockPos pos) {
		State s = state(level);
		if (!s.active || s.front != Front.STORM || !hasFronts(level, pos)) return Sky.CLEAR;
		return switch (level.getBiome(pos).value().getPrecipitationAt(pos, level.getSeaLevel())) {
			case NONE -> level.getBiome(pos).is(WeatherTags.SANDSTORMS) ? Sky.SANDSTORM : Sky.CLOUDS;
			case SNOW -> Sky.BLIZZARD;
			case RAIN -> level.getGameTime() < s.hailEnd ? Sky.HAIL : Sky.RAIN;
		};
	}

	/** Passt den Vanilla-Niederschlag an die Front an. Wird von den Mixins für Server und Spieler benutzt. */
	public static Precipitation adjust(Level level, BlockPos pos, Precipitation usual) {
		if (usual == Precipitation.NONE || level.dimension() != Level.OVERWORLD) return usual;
		State s = state(level);
		Optional<Front> front = ruling(s, level.getGameTime());
		if (front.isEmpty() || front.get() == Front.RAIN || !hasFronts(level, pos)) return usual;
		return switch (arriving(level, pos, s, front.get(), usual)) {
			case SNOW, BLIZZARD -> Precipitation.SNOW;
			case RAIN -> Precipitation.RAIN;
			default -> Precipitation.NONE;
		};
	}

	/** Steht die Stelle offen unter dem Himmel? Blätter und Glas zählen als Dach. */
	public static boolean isExposed(Level level, BlockPos pos) {
		return level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY();
	}

	/** Wie weit der Sturm schon da ist: 0 am Anfang der Ankündigung, 1 wenn er da ist. */
	public static float approach(Level level, float partial) {
		State s = state(level);
		return s.active && s.front == Front.STORM ? Math.clamp((level.getGameTime() - s.start + partial) / ANNOUNCE, 0.0F, 1.0F) : 0;
	}

	/** Windrichtung der laufenden Front, weg von der Himmelsrichtung, aus der sie kommt. */
	public static Vec3 wind(Level level) {
		State s = state(level);
		double sway = Math.sin(level.getGameTime() * 0.003) * 0.35, a = Math.atan2(-s.front.from.getStepZ(), -s.front.from.getStepX()) + sway;
		return new Vec3(Math.cos(a), 0, Math.sin(a));
	}

	/** Windstärke von 0 (fast still) bis 1 (Sturm). Treibt Windmühlen an und trägt den Regenschirm. */
	public static float windStrength(Level level, BlockPos pos) {
		if (level.dimension() != Level.OVERWORLD) return 0.1F;
		if (de.derpvpclient.lostchapters.storm.StormWeather.isStormAt(level, pos) || de.derpvpclient.lostchapters.storm.StormWeather.isWarningAt(level, pos)) return 0.9F;
		State s = state(level);
		if (!s.active || !hasFronts(level, pos)) return 0.25F;
		return switch (s.front) {
			case RAIN -> 0.5F;
			case COLD -> 0.15F;
			case STORM -> 0.4F + 0.6F * approach(level, 0);
		};
	}

	// ---------- Morgennebel und Regenbogen ----------

	/** Verlauf über den Morgen: ab 4 Uhr nachts dichter, am Vormittag lichtet er sich. */
	private static float mistCurve(State s, long clock) {
		long day = Math.floorDiv(clock, (long) DAY), time = Math.floorMod(clock, (long) DAY);
		if (day == s.mistDay - 1 && time > 21500) return Math.clamp((time - 21500) / 1800F, 0.0F, 1.0F);
		if (day == s.mistDay && time < 4200) return Math.clamp((4200 - time) / 1800F, 0.0F, 1.0F);
		return 0;
	}

	/** Zieht in dieser Nacht Nebel auf (für die Schwaden über den Teichen)? */
	public static boolean isMistComing(Level level) {
		long clock = level.getOverworldClockTime(), time = Math.floorMod(clock, (long) DAY);
		return Math.floorDiv(clock, (long) DAY) == state(level).mistDay - 1 && time > 18500;
	}

	/** Dichte des Morgennebels an dieser Stelle, 0 bis 1. In der Wüste ist es zu trocken, im Schneeland bleibt er dünn. */
	public static float mistAt(Level level, BlockPos pos) {
		if (level.dimension() != Level.OVERWORLD) return 0;
		State s = state(level);
		float curve = mistCurve(s, level.getOverworldClockTime());
		if (curve == 0 || s.active && s.front == Front.STORM || !hasFronts(level, pos)) return 0;
		float share = switch (level.getBiome(pos).value().getPrecipitationAt(pos, level.getSeaLevel())) {
			case NONE -> 0;
			case SNOW -> 0.4F;
			case RAIN -> 1;
		};
		// Hohe Berge ragen aus dem Nebel heraus.
		float height = Math.clamp(1 - (pos.getY() - level.getSeaLevel() - 30) / 60F, 0.0F, 1.0F);
		return curve * share * height;
	}

	public static boolean isRainbow(Level level) {
		return level.dimension() == Level.OVERWORLD && level.getGameTime() < state(level).rainbowEnd && isDay(level);
	}

	public static boolean isRainbowAt(Level level, BlockPos pos) {
		return isRainbow(level) && hasFronts(level, pos) && level.getBiome(pos).value().getPrecipitationAt(pos, level.getSeaLevel()) == Precipitation.RAIN;
	}

	private static boolean isDay(Level level) {
		long time = Math.floorMod(level.getOverworldClockTime(), (long) DAY);
		return time > 600 && time < 11800;
	}

	/** Taut der Neuschnee? Er bleibt bis zum Tag nach der Kältefront liegen. */
	public static boolean isThawing(Level level) {
		State s = state(level);
		if (s.active && s.front == Front.COLD) return false;
		long clock = level.getOverworldClockTime();
		return Math.floorDiv(clock, (long) DAY) > s.coldDay && Math.floorMod(clock, (long) DAY) < 12000;
	}

	// ---------- Ablauf auf dem Server ----------

	/** Spielticks bis zur nächsten Front, 0 wenn gerade eine durchzieht. */
	public static int ticksUntilNext(ServerLevel level) {
		WeatherData data = level.getWeatherData();
		return state(level).active || data.isRaining() ? 0 : Math.max(data.getClearWeatherTime(), data.getRainTime());
	}

	private static Front roll(RandomSource random) {
		int n = random.nextInt(100);
		return n < 70 ? Front.RAIN : n < 85 ? Front.COLD : Front.STORM;
	}

	private static int pause(RandomSource random) {
		return (int) ((DAY / 2 + random.nextInt(DAY * 2)) * 100L / WeatherConfig.frequency());
	}

	private static int duration(Front front, RandomSource random) {
		return front == Front.STORM ? ANNOUNCE + 4200 + random.nextInt(3600) : DAY / 4 + random.nextInt(DAY / 2);
	}

	/** Lässt eine Front sofort aufziehen (Wolkenrakete, Befehl). */
	public static void summon(ServerLevel level, Front front) {
		int time = duration(front, level.getRandom());
		level.getServer().setWeatherParameters(0, time, true, false);
		start(level, front);
	}

	/** Für Tests: eine Front, die schon seit einigen Ticks durchzieht. */
	public static void force(ServerLevel level, Front front, int age) {
		summon(level, front);
		long now = level.getGameTime();
		level.setAttached(STATE, state(level).begin(front, now - age, front == Front.STORM ? now - age + ANNOUNCE + 1800 : 0));
	}

	/** Macht den Himmel klar, mit einer normalen Pause bis zur nächsten Front. */
	public static void clear(ServerLevel level) {
		level.getServer().setWeatherParameters(pause(level.getRandom()), 0, false, false);
	}

	/** /weather rain und /weather thunder meinen immer die Regenfront. Aufgerufen aus WeatherServerMixin. */
	public static void onWeatherSet(MinecraftServer server, boolean raining) {
		ServerLevel level = server.overworld();
		if (level != null && raining) start(level, Front.RAIN);
	}

	private static void start(ServerLevel level, Front front) {
		long now = level.getGameTime();
		level.setAttached(STATE, state(level).begin(front, now, front == Front.STORM ? now + ANNOUNCE + 1200 + level.getRandom().nextInt(1200) : 0));
	}

	/** Für Tests und den Befehl: Nebel am laufenden oder nächsten Morgen, oder ein Regenbogen jetzt gleich. */
	public static void forceMist(ServerLevel level) {
		long day = Math.floorDiv(level.getOverworldClockTime() + 12000, (long) DAY);
		level.setAttached(DIARY, new Diary(day, level.getAttachedOrElse(DIARY, new Diary(-1, -DAY)).lastRain));
		level.setAttached(STATE, state(level).withMist(day));
	}

	public static void forceRainbow(ServerLevel level) {
		level.setAttached(STATE, state(level).withRainbow(level.getGameTime() + 3000));
	}

	private static void tick(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD) return;
		RandomSource random = level.getRandom();
		WeatherData data = level.getWeatherData();
		boolean advance = level.getGameRules().get(GameRules.ADVANCE_WEATHER);
		long now = level.getGameTime(), clock = level.getOverworldClockTime();
		if (level.getAttached(STATE) == null) {
			// Neue Welt oder zum ersten Mal mit diesem Update geöffnet: die lange Vanilla-Pause kürzen.
			level.setAttached(STATE, new State(Front.RAIN, data.isRaining(), roll(random), now, now - DAY, 0, 0, -1, -10));
			if (!data.isRaining() && data.getClearWeatherTime() == 0) data.setRainTime(pause(random));
		}
		State s = state(level);
		if (data.isRaining() && !s.active) {
			start(level, s.next);
			if (advance) data.setRainTime(duration(s.next, random));
		} else if (!data.isRaining() && s.active) {
			boolean wet = s.front != Front.COLD && now - s.start > ANNOUNCE;
			long rainbow = wet && isDay(level) && random.nextInt(5) < 3 ? now + 2400 + random.nextInt(1800) : 0;
			level.setAttached(STATE, s.finish(roll(random), now, rainbow, s.front == Front.COLD ? Math.floorDiv(clock, (long) DAY) : s.coldDay));
			if (advance && data.getClearWeatherTime() == 0) data.setRainTime(pause(random));
		}
		// Blitz und Donner gehören zur Regenfront. Zu Schnee und Hagel kommen keine dazu.
		if (s.active && s.front != Front.RAIN && data.isThundering()) {
			data.setThundering(false);
			data.setThunderTime(12000 + random.nextInt(168000));
		}
		if (now % 20 == 0) diary(level, clock, random);
	}

	/** Entscheidet nachts (oder nach dem Schlafen am frühen Morgen), ob es Nebel gibt: nach Regen sicher, sonst etwa jeden vierten Tag. */
	private static void diary(ServerLevel level, long clock, RandomSource random) {
		Diary d = level.getAttachedOrElse(DIARY, new Diary(Math.floorDiv(clock, (long) DAY), -DAY));
		State s = state(level);
		if (s.active && s.front == Front.RAIN) d = new Diary(d.mistDecided, clock);
		long time = Math.floorMod(clock, (long) DAY), day = Math.floorDiv(clock, (long) DAY) + (time > 18000 ? 1 : 0);
		if ((time > 18000 || time < 1000) && d.mistDecided != day) {
			boolean mist = d.lastRain > (day - 1) * DAY + 12000 && d.lastRain <= clock || random.nextInt(4) == 0;
			d = new Diary(day, d.lastRain);
			if (mist) level.setAttached(STATE, s.withMist(day));
		}
		level.setAttached(DIARY, d);
	}
}
