package de.derpvpclient.lostchapters;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;

/** Brennzeiten, die als Daten unter data/lostchapters/context_int_provider/cooking liegen. */
public final class ModFuels {
	private ModFuels() {}
	public static final ResourceKey<ContextIntProvider> DRIED_PEAT = ResourceKey.create(Registries.CONTEXT_INT_PROVIDER, Ids.of("cooking/time_dried_peat"));
}
