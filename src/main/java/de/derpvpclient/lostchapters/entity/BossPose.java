package de.derpvpclient.lostchapters.entity;

/** Körperhaltungen der Bosse. Jeder Angriff hat eine eigene, damit man ihn schon beim Ausholen erkennt. */
public enum BossPose {
	NONE(0, 0),
	/** Beide Arme über den Kopf, dann auf den Boden. */
	SLAM(14, 28),
	/** In die Hocke, dann in die Luft. */
	LEAP(14, 44),
	/** Rechter Arm weit nach hinten, dann nach vorn. */
	THROW(12, 26),
	/** Arme weit zur Seite, dann nach vorn zusammen. */
	SPREAD(18, 34),
	/** Arme zitternd zum Himmel. */
	RAISE(24, 38),
	/** Dreht sich mit ausgestreckten Armen um sich selbst. */
	SPIN(20, 44),
	/** Kopf in den Nacken, dann nach vorn. */
	SPIT(12, 26),
	/** Tief geduckt nach vorn. */
	CHARGE(18, 42),
	/** Benommen zusammengesackt. */
	STUNNED(0, 50);

	/** Ticks bis zum Treffer. */
	public final int windup;
	public final int length;

	BossPose(int windup, int length) {
		this.windup = windup;
		this.length = length;
	}
}
