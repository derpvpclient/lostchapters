package de.derpvpclient.lostchapters.silkwood;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Mondbaum: gebaut in SilkwoodFeature. */
public final class SilkTrees {
	private SilkTrees() {}

	public static final ResourceKey<Feature> MOON_TREE = ResourceKey.create(Registries.FEATURE, Ids.of("moon_tree"));
	public static final TreeGrower GROWER = new TreeGrower(WeightedList.of(MOON_TREE), WeightedList.of(), WeightedList.of(), MOON_TREE);
}
