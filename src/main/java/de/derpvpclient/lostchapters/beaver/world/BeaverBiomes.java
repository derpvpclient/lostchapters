package de.derpvpclient.lostchapters.beaver.world;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.beaver.BeaverTags;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

/** Macht Flüsse in kühlem, feuchtem Land zum Biberfluss. An der Küste, in der Wärme und in trockenem Land bleibt der Fluss, wie er ist. */
public final class BeaverBiomes {
	private BeaverBiomes() {}

	private static final long INLAND = Climate.quantizeCoord(-0.12F), WARM = Climate.quantizeCoord(0.2F), DAMP = Climate.quantizeCoord(-0.1F);

	/** Gibt true zurück, wenn der Eintrag ersetzt wurde. */
	public static boolean split(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		if (biome != Biomes.RIVER || continentalness.min() < INLAND || temperature.min() >= WARM || temperature.max() <= WARM || humidity.max() <= DAMP || humidity.min() >= DAMP) return false;
		Climate.Parameter cool = new Climate.Parameter(temperature.min(), WARM);
		add(out, new Climate.Parameter(WARM, temperature.max()), humidity, continentalness, erosion, weirdness, offset, biome);
		add(out, cool, new Climate.Parameter(humidity.min(), DAMP), continentalness, erosion, weirdness, offset, biome);
		add(out, cool, new Climate.Parameter(DAMP, humidity.max()), continentalness, erosion, weirdness, offset, BeaverTags.BEAVER_RIVER);
		return true;
	}

	private static void add(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		for (float depth : new float[] {0.0F, 1.0F})
			out.accept(Pair.of(new Climate.ParameterPoint(temperature, humidity, continentalness, erosion, Climate.Parameter.point(depth), weirdness, Climate.quantizeCoord(offset)), biome));
	}
}
