package de.derpvpclient.lostchapters.client.storm;

/** Client-Teil des Gewitter-Updates: Wetter, Modelle und Renderer. Wird aus LostChaptersClient aufgerufen. */
public final class StormClient {
	private StormClient() {}

	public static void init() {
		ClientStorm.init();
		StormRenderers.init();
		StormEffects.init();
	}
}
