package de.derpvpclient.lostchapters;

import com.mojang.datafixers.util.Pair;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;

/**
 * Wo die Moor-Biome in der Oberwelt liegen. Sie teilen sich den Platz der kühlen Sümpfe:
 * trockenere Sümpfe werden zu Hochmoor (wärmer) und Moorsee (kühler), sehr feuchte zu Erlenbruch,
 * die Mitte bleibt normaler Sumpf. Biome, Pflanzen und Oberfläche liegen als Daten vor (tools/worldgen.js).
 */
public final class ModBiomes {
	private ModBiomes() {}

	public static final ResourceKey<Biome> RAISED_BOG = key("raised_bog");
	public static final ResourceKey<Biome> ALDER_CARR = key("alder_carr");
	public static final ResourceKey<Biome> BOG_LAKE = key("bog_lake");

	private static ResourceKey<Biome> key(String name) {
		return ResourceKey.create(Registries.BIOME, Ids.of(name));
	}

	/** Ersetzt einen Sumpf-Eintrag (Temperatur kühl bis mild, jede Feuchte) durch Sumpf + Moor-Biome. */
	public static void splitSwamp(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter continentalness,
		Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> swamp) {
		Climate.Parameter cool = Climate.Parameter.span(-0.45F, -0.15F);
		Climate.Parameter mild = Climate.Parameter.span(-0.15F, 0.2F);
		Climate.Parameter both = Climate.Parameter.span(-0.45F, 0.2F);
		Climate.Parameter dry = Climate.Parameter.span(-1.0F, -0.1F);
		Climate.Parameter middle = Climate.Parameter.span(-0.1F, 0.3F);
		Climate.Parameter wet = Climate.Parameter.span(0.3F, 1.0F);
		add(out, cool, dry, continentalness, erosion, weirdness, offset, BOG_LAKE);
		add(out, mild, dry, continentalness, erosion, weirdness, offset, RAISED_BOG);
		add(out, both, middle, continentalness, erosion, weirdness, offset, swamp);
		add(out, both, wet, continentalness, erosion, weirdness, offset, ALDER_CARR);
	}

	private static void add(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> biome) {
		// Wie Vanilla: einmal an der Oberfläche (Tiefe 0) und einmal darunter (Tiefe 1).
		out.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(0.0F), weirdness, offset), biome));
		out.accept(Pair.of(Climate.parameters(temperature, humidity, continentalness, erosion, Climate.Parameter.point(1.0F), weirdness, offset), biome));
	}
}
