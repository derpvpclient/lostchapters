package de.derpvpclient.lostchapters.roots.world;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.roots.RootTags;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;

/** Wurzelhöhlen liegen unter feuchten Wäldern der kühlen und gemäßigten Gegenden, neben den üppigen Höhlen (feuchter) und Tropfsteinhöhlen (weiter im Land). */
public final class RootBiomes {
	private RootBiomes() {}

	public static void add(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out) {
		Climate.Parameter full = Climate.Parameter.span(-1.0F, 1.0F);
		out.accept(Pair.of(Climate.parameters(Climate.Parameter.span(-0.45F, 0.3F), Climate.Parameter.span(0.25F, 0.7F), Climate.Parameter.span(-0.11F, 0.8F), full,
			Climate.Parameter.span(0.2F, 0.9F), full, 0.0F), RootTags.ROOT_CAVES));
	}
}
