package de.derpvpclient.lostchapters;

/** Grösser als 0, solange nur die reinen Vanilla-Register gebaut werden (ohne Moor-Biome). */
public final class VanillaRegistryGuard {
	public static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

	private VanillaRegistryGuard() {
	}

	public static boolean active() {
		return DEPTH.get() > 0;
	}
}
