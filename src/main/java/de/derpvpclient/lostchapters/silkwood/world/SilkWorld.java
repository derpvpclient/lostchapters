package de.derpvpclient.lostchapters.silkwood.world;

import de.derpvpclient.lostchapters.silkwood.SilkTags;
import net.fabricmc.fabric.api.biome.v1.TheEndBiomes;

/** Biome, Bäume und Orte des Seidenwalds. */
public final class SilkWorld {
	private SilkWorld() {}

	public static void init() {
		SilkwoodFeature.init();
		SilkwoodStructure.init();
		if (System.getProperty("fabric-api.datagen") != null) return;
		// Zusammen etwa ein Drittel des Hochlands (Vanilla zählt 1), das Mittelland ringsum gehört dazu.
		TheEndBiomes.addHighlandsBiome(SilkTags.SILKWOOD, 0.4);
		TheEndBiomes.addHighlandsBiome(SilkTags.MOTH_MEADOW, 0.22);
		TheEndBiomes.addMidlandsBiome(SilkTags.SILKWOOD, SilkTags.SILKWOOD, 1.0);
		TheEndBiomes.addMidlandsBiome(SilkTags.MOTH_MEADOW, SilkTags.MOTH_MEADOW, 1.0);
	}
}
