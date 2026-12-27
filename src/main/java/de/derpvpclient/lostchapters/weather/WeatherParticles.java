package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.Ids;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

/** Partikel des Wetter-Updates, gezeichnet in client/weather/WeatherParticleLooks. */
public final class WeatherParticles {
	private WeatherParticles() {}

	/** Hagelkorn, prallt vom Boden ab. */
	public static final SimpleParticleType HAIL = register("hail");
	/** Große, langsam fallende Schneeflocke. */
	public static final SimpleParticleType BIG_FLAKE = register("big_flake");
	/** Waagerecht ziehender Sand oder Schnee im Sturm. */
	public static final SimpleParticleType SAND_GUST = register("sand_gust");
	public static final SimpleParticleType SNOW_GUST = register("snow_gust");
	/** Nebelschwaden über Wasser. */
	public static final SimpleParticleType MIST = register("mist");
	/** Atemwolke von Tieren bei Kälte. */
	public static final SimpleParticleType BREATH = register("breath");
	/** Glitzern im dünnen Eisnebel. */
	public static final SimpleParticleType ICE_GLINT = register("ice_glint");

	private static SimpleParticleType register(String name) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, Ids.of(name), FabricParticleTypes.simple());
	}

	static void init() {}
}
