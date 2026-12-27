package de.derpvpclient.lostchapters.client.weather;

import de.derpvpclient.lostchapters.weather.item.Umbrellas;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

/** Client-Teil des Wetter-Updates. Wird aus LostChaptersClient aufgerufen. */
public final class WeatherClient {
	private WeatherClient() {}

	public static void init() {
		ClientWeather.init();
		WeatherParticleLooks.init();
		WeatherSkyDrawing.init();
		WeatherRenderers.init();
		WindRenderers.init();
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player != null && !client.isPaused()) Umbrellas.glide(client.player);
		});
	}
}
