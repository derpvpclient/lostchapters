package de.derpvpclient.lostchapters.beta;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.Ids;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

/**
 * Wo das Beta-Land liegt: in den Ebenen, aber nur bei sehr hoher Verwitterung (weirdness), also selten und in einzelnen Flecken.
 * Biom und Pflanzen liegen als Daten vor (tools/beta-worldgen.js).
 */
public final class BetaBiomes {
	private BetaBiomes() {}

	public static final ResourceKey<Biome> BETA_LAND = ResourceKey.create(Registries.BIOME, Ids.of("beta_land"));
	static final float THRESHOLD = 0.7F;
	private static final long RARE = Climate.quantizeCoord(THRESHOLD);

	/** Gibt true zurück, wenn der Eintrag ersetzt wurde. */
	public static boolean split(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		if (biome != Biomes.PLAINS || weirdness.max() <= RARE) return false;
		if (weirdness.min() < RARE) add(out, temperature, humidity, continentalness, erosion, new Climate.Parameter(weirdness.min(), RARE), offset, biome);
		add(out, temperature, humidity, continentalness, erosion, new Climate.Parameter(Math.max(RARE, weirdness.min()), weirdness.max()), offset, BETA_LAND);
		return true;
	}

	private static void add(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		out.accept(Pair.of(new Climate.ParameterPoint(temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0F), weirdness,
			Climate.quantizeCoord(offset)), biome));
		out.accept(Pair.of(new Climate.ParameterPoint(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0F), weirdness,
			Climate.quantizeCoord(offset)), biome));
	}
}
