package de.derpvpclient.lostchapters.volcano;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.Ids;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

/**
 * Wo die Vulkaninseln liegen: Sie teilen sich die Inseln draußen im Ozean mit den Pilzinseln.
 * Kalte Inseln bleiben Pilzinseln, warme werden Vulkaninseln. Auf ihnen entscheidet die Feuchte:
 * trocken = Aschefelder, mittel = Basaltküste, feucht = Dampfdschungel.
 * Biome, Pflanzen und Oberfläche liegen als Daten vor (tools/volcano-worldgen.js).
 */
public final class VolcanoBiomes {
	private VolcanoBiomes() {}

	public static final ResourceKey<Biome> ASH_FIELDS = key("ash_fields");
	public static final ResourceKey<Biome> BASALT_COAST = key("basalt_coast");
	public static final ResourceKey<Biome> STEAM_JUNGLE = key("steam_jungle");

	private static final long WARM = Climate.quantizeCoord(-0.15F);
	private static final long DRY = Climate.quantizeCoord(-0.25F);
	private static final long WET = Climate.quantizeCoord(0.1F);

	private static ResourceKey<Biome> key(String name) {
		return ResourceKey.create(Registries.BIOME, Ids.of(name));
	}

	/** Gibt true zurück, wenn der Eintrag ersetzt wurde. */
	public static boolean split(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		if (biome != Biomes.MUSHROOM_FIELDS || temperature.max() <= WARM) return false;
		add(out, new Climate.Parameter(temperature.min(), WARM), humidity, continentalness, erosion, weirdness, offset, biome);
		Climate.Parameter warm = new Climate.Parameter(WARM, temperature.max());
		add(out, warm, new Climate.Parameter(humidity.min(), DRY), continentalness, erosion, weirdness, offset, ASH_FIELDS);
		add(out, warm, new Climate.Parameter(DRY, WET), continentalness, erosion, weirdness, offset, BASALT_COAST);
		add(out, warm, new Climate.Parameter(WET, humidity.max()), continentalness, erosion, weirdness, offset, STEAM_JUNGLE);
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
