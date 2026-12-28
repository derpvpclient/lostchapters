package de.derpvpclient.lostchapters.springs;

import de.derpvpclient.lostchapters.Ids;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class SpringParticles {
	private SpringParticles() {}

	/** Dampf über heißem Wasser. */
	public static final SimpleParticleType STEAM = Registry.register(BuiltInRegistries.PARTICLE_TYPE, Ids.of("steam"), FabricParticleTypes.simple());

	static void init() {}
}
