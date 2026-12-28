package de.derpvpclient.lostchapters.springs.world;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.springs.SpringTags;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

/** Macht den Wald im warmen Land zwischen Savanne und Dschungel zum Bambustal. Der Wald der gemäßigten und kühlen Gegenden bleibt. */
public final class SpringBiomes {
	private SpringBiomes() {}

	private static final long WARM = Climate.quantizeCoord(0.2F), INLAND = Climate.quantizeCoord(-0.11F);

	/** Gibt true zurück, wenn der Eintrag ersetzt wurde. */
	public static boolean split(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		if (biome != Biomes.FOREST || temperature.min() < WARM || continentalness.max() <= INLAND) return false;
		for (float depth : new float[] {0.0F, 1.0F})
			out.accept(Pair.of(new Climate.ParameterPoint(temperature, humidity, continentalness, erosion, Climate.Parameter.point(depth), weirdness, Climate.quantizeCoord(offset)), SpringTags.HOT_SPRINGS));
		return true;
	}
}
