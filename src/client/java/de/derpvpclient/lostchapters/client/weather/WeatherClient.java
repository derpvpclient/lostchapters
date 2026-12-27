package de.derpvpclient.lostchapters.client.weather;

/** Client-Teil des Wetter-Updates. Wird aus LostChaptersClient aufgerufen. */
public final class WeatherClient {
	private WeatherClient() {}

	public static void init() {
		ClientWeather.init();
		WeatherParticleLooks.init();
		WeatherSkyDrawing.init();
		WeatherRenderers.init();
	}
}
