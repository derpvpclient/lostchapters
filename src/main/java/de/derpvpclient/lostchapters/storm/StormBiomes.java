package de.derpvpclient.lostchapters.storm;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.Ids;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

/**
 * Wo das Gewitter-Gebiet liegt: im kühlen Bergland landeinwärts, aber nur bei negativer Verwitterung (weirdness).
 * Offenes Land wird Gewitterhochland, Wälder und Täler daneben werden Blitzwald. Die normalen Wiesen, Wälder und
 * Taigen gibt es mit positiver Verwitterung unverändert weiter.
 */
public final class StormBiomes {
	private StormBiomes() {}

	public static final ResourceKey<Biome> STORM_HIGHLANDS = key("storm_highlands");
	public static final ResourceKey<Biome> LIGHTNING_FOREST = key("lightning_forest");

	private static final long COOL_MIN = Climate.quantizeCoord(-0.45F);
	private static final long COOL_MAX = Climate.quantizeCoord(-0.15F);
	private static final long INLAND = Climate.quantizeCoord(-0.11F);
	private static final long HILLY = Climate.quantizeCoord(0.05F);
	private static final Set<ResourceKey<Biome>> OPEN = Set.of(Biomes.MEADOW, Biomes.PLAINS, Biomes.SNOWY_SLOPES, Biomes.JAGGED_PEAKS, Biomes.FROZEN_PEAKS, Biomes.CHERRY_GROVE);
	private static final Set<ResourceKey<Biome>> WOODED = Set.of(Biomes.FOREST, Biomes.TAIGA, Biomes.OLD_GROWTH_SPRUCE_TAIGA, Biomes.OLD_GROWTH_PINE_TAIGA, Biomes.GROVE);

	private static ResourceKey<Biome> key(String name) {
		return ResourceKey.create(Registries.BIOME, Ids.of(name));
	}

	/** Gibt true zurück, wenn der Eintrag ersetzt wurde. */
	public static boolean split(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		if (temperature.min() < COOL_MIN || temperature.max() > COOL_MAX || weirdness.max() > 0 || erosion.max() > HILLY || continentalness.min() < INLAND) return false;
		ResourceKey<Biome> now = OPEN.contains(biome) ? STORM_HIGHLANDS : WOODED.contains(biome) ? LIGHTNING_FOREST : null;
		if (now == null) return false;
		for (float depth : new float[] {0.0F, 1.0F}) {
			out.accept(Pair.of(new Climate.ParameterPoint(temperature, humidity, continentalness, erosion, Climate.Parameter.point(depth), weirdness,
				Climate.quantizeCoord(offset)), now));
		}
		return true;
	}
}
