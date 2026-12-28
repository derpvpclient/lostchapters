package de.derpvpclient.lostchapters.silkwood.queen;

/** Königin der Nacht, Flügelfächer, Mondbrosche, Kokonlaterne. */
public final class QueenSetup {
	private QueenSetup() {}

	public static void init() {
		QueenSounds.init();
		QueenBlocks.init();
		QueenItems.init();
		QueenEntities.init();
	}
}
