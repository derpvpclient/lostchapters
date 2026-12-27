package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/** Klänge des Wetter-Updates. Die Dateien erzeugt tools/weather-sounds.py, die Untertitel stehen in WeatherLang. */
public final class WeatherSounds {
	private WeatherSounds() {}

	public static final SoundEvent HAIL = register("weather.hail");
	public static final SoundEvent HAIL_HIT = register("weather.hail.hit");
	public static final SoundEvent HAIL_HELMET = register("weather.hail.helmet");
	public static final SoundEvent SANDSTORM = register("weather.sandstorm");
	public static final SoundEvent BLIZZARD = register("weather.blizzard");
	public static final SoundEvent RUMBLE = register("weather.storm.approach");

	static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}
