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
	public static final TreeGrower GROWER = new TreeGrower(WeightedList.of(LIGHTNING_PINE), WeightedList.of(), WeightedList.of(), LIGHTNING_PINE);
}
