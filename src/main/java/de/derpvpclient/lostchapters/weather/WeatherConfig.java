package de.derpvpclient.lostchapters.weather;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import de.derpvpclient.lostchapters.LostChapters;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Einstellungen des Wetters in config/lostchapters.json. Es zählt die Datei des Rechners, auf dem die Welt läuft. */
public final class WeatherConfig {
	private WeatherConfig() {}

	public static final int MIN = 25, MAX = 300;

	private static final class Data {
		int weatherFrequency = 100;
		boolean hailDamage = true;
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lostchapters.json");
	private static volatile Data data = new Data();

	static void load() {
		if (!Files.exists(FILE)) return;
		try {
			Data read = GSON.fromJson(Files.readString(FILE), Data.class);
			if (read != null) data = read;
		} catch (IOException | JsonParseException e) {
			LostChapters.LOG.warn("Einstellungen nicht lesbar, es gelten die normalen Werte: {}", e.toString());
		}
	}

	private static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			Files.writeString(FILE, GSON.toJson(data));
		} catch (IOException e) {
			LostChapters.LOG.warn("Einstellungen nicht gespeichert: {}", e.toString());
		}
	}

	/** Wie oft Fronten kommen, in Prozent. */
	public static int frequency() {
		return Math.clamp(data.weatherFrequency, MIN, MAX);
	}

	public static boolean hailDamage() {
		return data.hailDamage;
	}

	public static void set(int frequency, boolean hailDamage) {
		Data next = new Data();
		next.weatherFrequency = Math.clamp(frequency, MIN, MAX);
		next.hailDamage = hailDamage;
		data = next;
		save();
	}
}
