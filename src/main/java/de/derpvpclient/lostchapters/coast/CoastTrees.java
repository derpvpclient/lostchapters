package de.derpvpclient.lostchapters.coast;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Tamariske: Baumform liegt als Daten unter data/lostchapters/worldgen/feature/tamarisk.json (tools/coast-worldgen.js). */
public final class CoastTrees {
	private CoastTrees() {}

	public static final ResourceKey<Feature> TAMARISK = ResourceKey.create(Registries.FEATURE, Ids.of("tamarisk"));
	private static final ResourceKey<Feature> CROOKED_TAMARISK = ResourceKey.create(Registries.FEATURE, Ids.of("crooked_tamarisk"));
	private static final ResourceKey<Feature> BROAD_TAMARISK = ResourceKey.create(Registries.FEATURE, Ids.of("broad_tamarisk"));
	/** Aus Setzlingen wachsen auch krumme und breite Formen. */
	public static final TreeGrower TAMARISK_GROWER = new TreeGrower(WeightedList.<ResourceKey<Feature>>builder().add(TAMARISK, 6).add(CROOKED_TAMARISK, 2).add(BROAD_TAMARISK, 2).build(),
		WeightedList.of(), WeightedList.of(), TAMARISK);
}
