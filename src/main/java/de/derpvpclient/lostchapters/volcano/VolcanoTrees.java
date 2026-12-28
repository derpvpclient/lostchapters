package de.derpvpclient.lostchapters.volcano;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Glutbaum: Baumform liegt als Daten unter data/lostchapters/worldgen/feature/ember_tree.json (tools/volcano-worldgen.js). */
public final class VolcanoTrees {
	private VolcanoTrees() {}

	public static final ResourceKey<Feature> EMBER = ResourceKey.create(Registries.FEATURE, Ids.of("ember_tree"));
	private static final ResourceKey<Feature> CROOKED_EMBER = ResourceKey.create(Registries.FEATURE, Ids.of("crooked_ember_tree"));
	private static final ResourceKey<Feature> BROAD_EMBER = ResourceKey.create(Registries.FEATURE, Ids.of("broad_ember_tree"));
	/** Aus Setzlingen wachsen auch krumme und breite Formen. */
	public static final TreeGrower EMBER_GROWER = new TreeGrower(WeightedList.<ResourceKey<Feature>>builder().add(EMBER, 6).add(CROOKED_EMBER, 2).add(BROAD_EMBER, 2).build(),
		WeightedList.of(), WeightedList.of(), EMBER);
}
