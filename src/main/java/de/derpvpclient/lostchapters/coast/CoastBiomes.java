package de.derpvpclient.lostchapters.coast;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.Ids;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

/**
 * Wo die Küsten-Biome liegen. Kühle bis milde Strände werden je nach Feuchte zu Wattenmeer (trocken)
 * oder Salzwiese (feucht), die Mitte bleibt Strand. Milde bis warme Steinküsten werden zu Kreideklippen.
 * Biome, Pflanzen und Oberfläche liegen als Daten vor (tools/coast-worldgen.js).
 */
public final class CoastBiomes {
	private CoastBiomes() {}

	public static final ResourceKey<Biome> TIDAL_FLATS = key("tidal_flats");
	public static final ResourceKey<Biome> SALT_MARSH = key("salt_marsh");
	public static final ResourceKey<Biome> CHALK_CLIFFS = key("chalk_cliffs");

	private static final long COOL_MIN = Climate.quantizeCoord(-0.45F);
	private static final long MILD_MIN = Climate.quantizeCoord(-0.15F);
	private static final long MILD_MAX = Climate.quantizeCoord(0.2F);
	private static final long WARM_MAX = Climate.quantizeCoord(0.55F);

	private static ResourceKey<Biome> key(String name) {
		return ResourceKey.create(Registries.BIOME, Ids.of(name));
	}

	/** Gibt true zurück, wenn der Eintrag ersetzt wurde. */
	public static boolean split(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		if (biome == Biomes.BEACH && temperature.min() >= COOL_MIN && temperature.max() <= MILD_MAX) {
			// Strand hat hier genau eine Feuchte-Stufe: trocken = Watt, feucht = Salzwiese, Mitte = Strand.
			ResourceKey<Biome> pick = humidity.max() <= Climate.quantizeCoord(-0.1F) ? TIDAL_FLATS
				: humidity.min() >= Climate.quantizeCoord(0.1F) ? SALT_MARSH : biome;
			add(out, temperature, humidity, continentalness, erosion, weirdness, offset, pick);
			return true;
		}
		if (biome == Biomes.STONY_SHORE && temperature.min() < MILD_MIN && temperature.max() > WARM_MAX) {
			// Steinküste gilt für alle Temperaturen: mild bis warm wird Kreide, Rest bleibt Stein.
			add(out, new Climate.Parameter(temperature.min(), MILD_MIN), humidity, continentalness, erosion, weirdness, offset, biome);
			add(out, new Climate.Parameter(MILD_MIN, WARM_MAX), humidity, continentalness, erosion, weirdness, offset, CHALK_CLIFFS);
			add(out, new Climate.Parameter(WARM_MAX, temperature.max()), humidity, continentalness, erosion, weirdness, offset, biome);
			return true;
		}
		return false;
	}

	private static void add(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		out.accept(Pair.of(new Climate.ParameterPoint(temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0F), weirdness,
			Climate.quantizeCoord(offset)), biome));
		out.accept(Pair.of(new Climate.ParameterPoint(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0F), weirdness,
			Climate.quantizeCoord(offset)), biome));
	}
}
