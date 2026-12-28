package de.derpvpclient.lostchapters.caravan.world;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

/**
 * Teilt die Wüste nach Feuchte auf: ganz trocken liegt das Dünenmeer, am feuchten Rand die Felsenschlucht,
 * dazwischen bleibt die normale Wüste. An der Küste ändert sich nichts.
 */
public final class CaravanBiomes {
	private CaravanBiomes() {}

	private static final long INLAND = Climate.quantizeCoord(-0.11F), DRY = Climate.quantizeCoord(-0.1F), MOIST = Climate.quantizeCoord(0.3F);

	/** Gibt true zurück, wenn der Eintrag ersetzt wurde. */
	public static boolean split(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		if (biome != Biomes.DESERT || continentalness.min() < INLAND) return false;
		ResourceKey<Biome> now = humidity.max() <= DRY ? CaravanTags.DUNE_SEA : humidity.min() >= MOIST ? CaravanTags.PAINTED_GORGE : null;
		if (now == null) return false;
		for (float depth : new float[] {0.0F, 1.0F})
			out.accept(Pair.of(new Climate.ParameterPoint(temperature, humidity, continentalness, erosion, Climate.Parameter.point(depth), weirdness, Climate.quantizeCoord(offset)), now));
		return true;
	}
}
