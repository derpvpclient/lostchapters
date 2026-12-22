package de.derpvpclient.lostchapters.shroom.entity;

/** Was der Renderer von einem Pilzwesen wissen muss: in welcher Phase es ist und wie weit die Bewegung dorthin schon ist (0 bis 1). */
public interface Phased {
	int phase();

	float pose(float partialTicks);

	/** Aussehen, falls es mehrere gibt. */
	default int look() {
		return 0;
	}
}
