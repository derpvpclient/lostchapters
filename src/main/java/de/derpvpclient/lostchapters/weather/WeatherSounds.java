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

	public static final SoundEvent DEER_AMBIENT = register("entity.deer.ambient");
	public static final SoundEvent DEER_ALARM = register("entity.deer.alarm");
	public static final SoundEvent DEER_HURT = register("entity.deer.hurt");
	public static final SoundEvent DEER_DEATH = register("entity.deer.death");
	public static final SoundEvent TREE_FROG_CROAK = register("entity.tree_frog.croak");
	public static final SoundEvent TREE_FROG_HURT = register("entity.tree_frog.hurt");
	public static final SoundEvent TREE_FROG_DEATH = register("entity.tree_frog.death");
	public static final SoundEvent TREE_FROG_HOP = register("entity.tree_frog.stick");
	public static final SoundEvent DUST_DEVIL_WHIRL = register("entity.dust_devil.whirl");
	public static final SoundEvent DUST_DEVIL_LAUNCH = register("entity.dust_devil.launch");
	public static final SoundEvent DUST_DEVIL_HURT = register("entity.dust_devil.hurt");
	public static final SoundEvent DUST_DEVIL_DEATH = register("entity.dust_devil.death");

	public static final SoundEvent VANE_CREAK = register("block.weather_vane.creak");
	public static final SoundEvent UMBRELLA_OPEN = register("item.umbrella.open");
	public static final SoundEvent ROCKET_LAUNCH = register("item.cloud_rocket.launch");
	public static final SoundEvent ROCKET_BURST = register("item.cloud_rocket.burst");

	static SoundEvent register(String name) {
		var id = Ids.of(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	static void init() {}
}
