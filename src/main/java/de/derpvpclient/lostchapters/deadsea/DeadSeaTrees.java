package de.derpvpclient.lostchapters.deadsea;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Riffkoralle: der Baum des Knochenriffs, gebaut in DeadSeaFeatures.ReefTree. */
public final class DeadSeaTrees {
	private DeadSeaTrees() {}

	public static final ResourceKey<Feature> REEF_TREE = ResourceKey.create(Registries.FEATURE, Ids.of("reef_tree"));
	public static final TreeGrower GROWER = new TreeGrower(WeightedList.of(REEF_TREE), WeightedList.of(), WeightedList.of(), REEF_TREE);
}
