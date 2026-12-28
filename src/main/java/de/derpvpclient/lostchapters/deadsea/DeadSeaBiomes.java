package de.derpvpclient.lostchapters.deadsea;

import de.derpvpclient.lostchapters.Ids;
import net.fabricmc.fabric.api.biome.v1.NetherBiomes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;

/** Salzmeer und Knochenriff. Dieselben Klimapunkte stehen in tools/deadsea-worldgen.js, dort formen sie das Gelände. */
public final class DeadSeaBiomes {
	private DeadSeaBiomes() {}

	public static final ResourceKey<Biome> SALT_SEA = ResourceKey.create(Registries.BIOME, Ids.of("salt_sea"));
	public static final ResourceKey<Biome> BONE_REEF = ResourceKey.create(Registries.BIOME, Ids.of("bone_reef"));

	static void init() {
		if (System.getProperty("fabric-api.datagen") != null) return;
		NetherBiomes.addNetherBiome(SALT_SEA, Climate.parameters(0.35F, 0.33F, 0, 0, 0, 0, 0));
		NetherBiomes.addNetherBiome(BONE_REEF, Climate.parameters(0.3F, 0.58F, 0, 0, 0, 0, 0));
	}
}
