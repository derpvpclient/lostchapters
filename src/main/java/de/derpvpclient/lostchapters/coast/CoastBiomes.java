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
 * oder Salzwiese (feucht), die Mitte bleibt Strand. Milde Steinküsten (und Hügel direkt dahinter) werden zu Kreideklippen.
 * Dazu wird ein Streifen Land direkt hinter der Küste zu Küsten-Biom, damit sie breit genug sind.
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
	/** Landstreifen hinter dem Strand, der zur Küste gehört (Kontinentalität -0.11 bis -0.06). */
	private static final long NEAR_INLAND_MIN = Climate.quantizeCoord(-0.11F);
	private static final long NEAR_INLAND_MAX = Climate.quantizeCoord(0.03F);
	private static final long COAST_BELT = Climate.quantizeCoord(-0.06F);
	private static final long FLAT_MIN = Climate.quantizeCoord(-0.2225F);
	private static final long HILLY_MAX = Climate.quantizeCoord(-0.375F);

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
		if (biome == Biomes.STONY_SHORE && temperature.min() < MILD_MIN && temperature.max() > MILD_MAX) {
			// Steinküste gilt für alle Temperaturen: mild wird Kreide, Rest bleibt Stein.
			add(out, new Climate.Parameter(temperature.min(), MILD_MIN), humidity, continentalness, erosion, weirdness, offset, biome);
			add(out, new Climate.Parameter(MILD_MIN, MILD_MAX), humidity, continentalness, erosion, weirdness, offset, CHALK_CLIFFS);
			add(out, new Climate.Parameter(MILD_MAX, temperature.max()), humidity, continentalness, erosion, weirdness, offset, biome);
			return true;
		}
		if (continentalness.min() == NEAR_INLAND_MIN && continentalness.max() == NEAR_INLAND_MAX && temperature.min() >= COOL_MIN && temperature.max() <= WARM_MAX
			&& biome != Biomes.RIVER && biome != Biomes.FROZEN_RIVER && biome != Biomes.SWAMP && biome != Biomes.MANGROVE_SWAMP) {
			// Das Land direkt hinter der Küste: flaches Land wird zu Watt oder Salzwiese, hügeliges zu Kreideklippen.
			ResourceKey<Biome> coast = null;
			boolean flat = erosion.min() >= FLAT_MIN;
			boolean mildOrCool = temperature.max() <= MILD_MAX;
			if (flat && mildOrCool && humidity.max() <= Climate.quantizeCoord(-0.1F)) coast = TIDAL_FLATS;
			else if (flat && mildOrCool && humidity.min() >= Climate.quantizeCoord(0.1F)) coast = SALT_MARSH;
			else if (erosion.max() <= HILLY_MAX && temperature.min() >= MILD_MIN && temperature.max() <= MILD_MAX) coast = CHALK_CLIFFS;
			if (coast == null) return false;
			add(out, temperature, humidity, new Climate.Parameter(NEAR_INLAND_MIN, COAST_BELT), erosion, weirdness, offset, coast);
			add(out, temperature, humidity, new Climate.Parameter(COAST_BELT, NEAR_INLAND_MAX), erosion, weirdness, offset, biome);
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
