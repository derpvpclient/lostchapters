package de.derpvpclient.lostchapters.storm;

import net.minecraft.sounds.SoundEvent;

/** Die vier Trommeln des Donnergottes. Jede steht für einen Angriff, hat eine Farbe und eine eigene Tonhöhe. */
public enum DrumColor {
	/** Bodenring: springen. */
	BLUE("blue", 0x3f74c9),
	/** Geladener Spieler: zum Kupfermast laufen. */
	YELLOW("yellow", 0xe0a51c),
	/** Geworfener Keil, danach ein Blitz entlang der Linie: von der Linie weg. */
	RED("red", 0xb02f2c),
	/** Sturmböe: hinter Säulen stellen. */
	GREEN("green", 0x259066);

	public final String id;
	public final int color;

	DrumColor(String id, int color) {
		this.id = id;
		this.color = color;
	}

	public SoundEvent sound() {
		return StormSounds.DRUMS[ordinal()];
	}
}
