package de.derpvpclient.lostchapters.fjord;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.fjord.world.FjordRock;
import de.derpvpclient.lostchapters.fjord.world.FjordTerrain;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

/** Einstieg für das Fjord-Update. Wird aus LostChapters.onInitialize aufgerufen. */
public final class FjordSetup {
	private FjordSetup() {}

	public static void init() {
		Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, Ids.of("fjord_terrain"), FjordTerrain.CODEC);
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("fjord_rock"), FjordRock.CODEC);
	}
}
