package de.derpvpclient.lostchapters.client.weather;

import de.derpvpclient.lostchapters.weather.WeatherEntities;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

/** Client-Teil des Wetter-Updates. Wird aus LostChaptersClient aufgerufen. */
public final class WeatherClient {
	private WeatherClient() {}

	public static void init() {
		ClientWeather.init();
		WeatherParticleLooks.init();
		WeatherSkyDrawing.init();
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, WeatherEntities.HAILSTONE, ThrownItemRenderer::new);
	}
}
