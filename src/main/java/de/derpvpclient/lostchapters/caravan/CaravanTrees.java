package de.derpvpclient.lostchapters.caravan;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Dattelpalme: gebaut in CaravanFeature. */
public final class CaravanTrees {
	private CaravanTrees() {}

	public static final ResourceKey<Feature> DATE_PALM = ResourceKey.create(Registries.FEATURE, Ids.of("date_palm"));
	public static final TreeGrower GROWER = new TreeGrower(WeightedList.of(DATE_PALM), WeightedList.of(), WeightedList.of(), DATE_PALM);
}
