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
	public static final TreeGrower TAMARISK_GROWER = new TreeGrower(WeightedList.of(TAMARISK), WeightedList.of(), WeightedList.of(), TAMARISK);
}
