package de.derpvpclient.lostchapters;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Bäume. Die Baumformen selbst liegen als Daten unter data/lostchapters/worldgen/feature. */
public final class ModTrees {
	private ModTrees() {}

	public static final ResourceKey<Feature> ALDER = ResourceKey.create(Registries.FEATURE, Ids.of("alder"));
	public static final ResourceKey<Feature> ALDER_BOG = ResourceKey.create(Registries.FEATURE, Ids.of("alder_bog"));

	private static final ResourceKey<Feature> CROOKED_ALDER = ResourceKey.create(Registries.FEATURE, Ids.of("crooked_alder"));
	private static final ResourceKey<Feature> BROAD_ALDER = ResourceKey.create(Registries.FEATURE, Ids.of("broad_alder"));
	/** Aus Setzlingen wachsen auch krumme und breite Formen. */
	public static final TreeGrower ALDER_GROWER = new TreeGrower(WeightedList.<ResourceKey<Feature>>builder().add(ALDER, 6).add(CROOKED_ALDER, 2).add(BROAD_ALDER, 2).build(),
		WeightedList.of(), WeightedList.of(), ALDER);
}
