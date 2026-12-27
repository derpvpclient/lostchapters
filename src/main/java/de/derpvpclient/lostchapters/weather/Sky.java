package de.derpvpclient.lostchapters.weather;

/** Was an einer Stelle gerade vom Himmel kommt. */
public enum Sky {
	CLEAR, CLOUDS, RAIN, SNOW, HAIL, SANDSTORM, BLIZZARD;

	/** Stürme mit waagerechtem Wind, die Sicht und Schritt behindern. */
	public boolean isGale() {
		return this == SANDSTORM || this == BLIZZARD;
	}
}
