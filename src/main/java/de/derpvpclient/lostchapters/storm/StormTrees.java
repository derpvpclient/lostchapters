package de.derpvpclient.lostchapters.storm;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Blitzkiefer: Baumformen liegen als Daten vor (tools/storm-worldgen.js). */
public final class StormTrees {
	private StormTrees() {}

	public static final ResourceKey<Feature> LIGHTNING_PINE = ResourceKey.create(Registries.FEATURE, Ids.of("lightning_pine"));
	private static final ResourceKey<Feature> SLENDER_LIGHTNING_PINE = ResourceKey.create(Registries.FEATURE, Ids.of("slender_lightning_pine"));
	private static final ResourceKey<Feature> WIND_BENT_LIGHTNING_PINE = ResourceKey.create(Registries.FEATURE, Ids.of("wind_bent_lightning_pine"));
	/** Aus Setzlingen wachsen auch krumme und breite Formen. */
	public static final TreeGrower GROWER = new TreeGrower(WeightedList.<ResourceKey<Feature>>builder().add(LIGHTNING_PINE, 6).add(SLENDER_LIGHTNING_PINE, 2).add(WIND_BENT_LIGHTNING_PINE, 2).build(),
		WeightedList.of(), WeightedList.of(), LIGHTNING_PINE);
}
