package de.derpvpclient.lostchapters.shroom;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.Ids;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

/**
 * Wo der Riesenpilzwald liegt: im Dunkelwald, aber nur bei sehr niedriger Verwitterung (weirdness), also selten.
 * Biom und Pflanzen liegen als Daten vor (tools/shroom-worldgen.js).
 */
public final class ShroomBiomes {
	private ShroomBiomes() {}

	public static final ResourceKey<Biome> GIANT_MUSHROOM_FOREST = ResourceKey.create(Registries.BIOME, Ids.of("giant_mushroom_forest"));
	private static final long RARE = Climate.quantizeCoord(-0.5F);

	/** Gibt true zurück, wenn der Eintrag ersetzt wurde. */
	public static boolean split(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		if (biome != Biomes.DARK_FOREST || weirdness.min() >= RARE) return false;
		if (weirdness.max() > RARE) add(out, temperature, humidity, continentalness, erosion, new Climate.Parameter(RARE, weirdness.max()), offset, biome);
		add(out, temperature, humidity, continentalness, erosion, new Climate.Parameter(weirdness.min(), Math.min(RARE, weirdness.max())), offset, GIANT_MUSHROOM_FOREST);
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
