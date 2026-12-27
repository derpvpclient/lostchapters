package de.derpvpclient.lostchapters.weather;

import net.minecraft.core.Direction;

/** Die drei Wetterfronten. Eine Front gilt für die ganze Oberwelt, was unten ankommt, entscheidet das Biom ({@link Fronts#skyAt}). */
public enum Front {
	/** Aus Westen: Regen, im Schneeland leichter Schneefall. */
	RAIN(Direction.WEST),
	/** Aus Norden: ruhiger Schneefall auch auf Wiesen und in Wäldern. */
	COLD(Direction.NORTH),
	/** Aus Süden: Hagel, Sandsturm oder Schneesturm. */
	STORM(Direction.SOUTH);

	/** Woher die Front kommt. Dorthin zeigt der Wetterhahn. */
	public final Direction from;

	Front(Direction from) {
		this.from = from;
	}

	static Front byId(int id) {
		return values()[Math.floorMod(id, values().length)];
	}
}
