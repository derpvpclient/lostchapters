package de.derpvpclient.lostchapters.client.silkwood;

/** Darstellung des End-Updates. */
public final class SilkwoodClient {
	private SilkwoodClient() {}

	public static void init() {
		SilkWorldClient.init();
		SilkMobClient.init();
		QueenClient.init();
	}
}
