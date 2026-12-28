package de.derpvpclient.lostchapters.storm.world;

import net.minecraft.util.Mth;

/** Glattes Rauschen aus einem Startwert: gleiche Stelle, gleicher Wert, egal welcher Chunk gerade gebaut wird. */
public record SmoothNoise(long seed) {
	/** Wert zwischen 0 und 1; scale = Größe der Flecken in Blöcken. */
	public double at(double x, double z, double scale) {
		double fx = x / scale, fz = z / scale;
		int ix = Mth.floor(fx), iz = Mth.floor(fz);
		double tx = smooth(fx - ix), tz = smooth(fz - iz);
		return Mth.lerp(tz, Mth.lerp(tx, hash(ix, iz), hash(ix + 1, iz)), Mth.lerp(tx, hash(ix, iz + 1), hash(ix + 1, iz + 1)));
	}

	private static double smooth(double t) {
		return t * t * (3 - 2 * t);
	}

	private double hash(int x, int z) {
		long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL);
		h ^= h >>> 31;
		h *= 0xBF58476D1CE4E5B9L;
		h ^= h >>> 29;
		return (h >>> 11) * 0x1.0p-53;
	}
}
