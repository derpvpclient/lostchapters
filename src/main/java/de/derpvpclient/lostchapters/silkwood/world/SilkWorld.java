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
		// Zusammen etwa ein Drittel des Hochlands, das Mittelland ringsum gehört dazu. Fabric wählt nach dem Betrag eines Rauschens,
		// der meist nahe 0 liegt: Vanilla (Gewicht 1) bekommt alles bis 0,26, der Wald bis 0,39, die Wiese den Rest als Lichtung mitten im Wald.
		TheEndBiomes.addHighlandsBiome(SilkTags.SILKWOOD, 0.5);
		TheEndBiomes.addHighlandsBiome(SilkTags.MOTH_MEADOW, 2.35);
		TheEndBiomes.addMidlandsBiome(SilkTags.SILKWOOD, SilkTags.SILKWOOD, 1.0);
		TheEndBiomes.addMidlandsBiome(SilkTags.MOTH_MEADOW, SilkTags.MOTH_MEADOW, 1.0);
	}
}
