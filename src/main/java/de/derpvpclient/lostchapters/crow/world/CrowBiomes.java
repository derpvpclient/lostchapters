package de.derpvpclient.lostchapters.crow.world;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.crow.CrowTags;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

/** Macht trockene Ebenen in kühlem Land zu Krähenfeldern. Die Ebenen der gemäßigten Gegend bleiben, wie sie sind. */
public final class CrowBiomes {
	private CrowBiomes() {}

	private static final long COOL_MIN = Climate.quantizeCoord(-0.45F), COOL_MAX = Climate.quantizeCoord(-0.15F), INLAND = Climate.quantizeCoord(-0.11F), DRY = Climate.quantizeCoord(-0.35F);

	/** Gibt true zurück, wenn der Eintrag ersetzt wurde. */
	public static boolean split(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		if (biome != Biomes.PLAINS || temperature.min() < COOL_MIN || temperature.max() > COOL_MAX || humidity.max() > DRY || continentalness.min() < INLAND) return false;
		for (float depth : new float[] {0.0F, 1.0F})
			out.accept(Pair.of(new Climate.ParameterPoint(temperature, humidity, continentalness, erosion, Climate.Parameter.point(depth), weirdness, Climate.quantizeCoord(offset)), CrowTags.CROW_FIELDS));
		return true;
	}
}
