package de.derpvpclient.lostchapters.roots.world;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.roots.RootTags;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;

/**
 * Wurzelhöhlen liegen unter den feuchten, gemäßigten Wäldern im Landesinneren, zwischen Tropfsteinhöhlen und üppigen Höhlen. Weil unter der Erde
 * immer das nächstgelegene Biom gewinnt, hält erst der Abstand (OFFSET) sie klein: gemessen etwa 6 % des Untergrunds, wie die üppigen Höhlen.
 */
public final class RootBiomes {
	private RootBiomes() {}

	private static final float OFFSET = 0.3F;

	public static void add(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> out) {
		Climate.Parameter full = Climate.Parameter.span(-1.0F, 1.0F);
		out.accept(Pair.of(Climate.parameters(Climate.Parameter.span(-0.15F, 0.2F), Climate.Parameter.span(0.35F, 0.55F), Climate.Parameter.span(0.03F, 0.6F), Climate.Parameter.span(-0.4F, 0.45F),
			Climate.Parameter.span(0.2F, 0.9F), full, OFFSET), RootTags.ROOT_CAVES));
	}
}
