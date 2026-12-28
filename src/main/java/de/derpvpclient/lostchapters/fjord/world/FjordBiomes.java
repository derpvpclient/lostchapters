package de.derpvpclient.lostchapters.fjord.world;

import de.derpvpclient.lostchapters.fjord.FjordTags;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;

/** Wo der Fjord liegt: im Tal zwischen kalten, steilen Bergen, von der Küste bis ein Stück ins Land. */
public final class FjordBiomes {
	private FjordBiomes() {}

	/** Grenzen auf den Klimaachsen, auch die Geländeform (FjordTerrain) hält sich daran. */
	static final float COLD = -0.15F, HILLY = -0.2225F, SHORE = -0.11F, INLAND = 0.55F, VALLEY = 0.26666668F;
	private static final long WHOLE = Climate.quantizeCoord(2);

	public record Piece(Climate.Parameter temperature, Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, ResourceKey<Biome> biome) {}

	/** Zerlegt einen Eintrag in das Stück im Fjord und die Reste drumherum. Leer, wenn er den Fjord nicht berührt. */
	public static List<Piece> split(Climate.Parameter temperature, Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, ResourceKey<Biome> biome) {
		if (biome == FjordTags.FJORD) return List.of();
		long[][] box = {{temperature.min(), temperature.max()}, {continentalness.min(), continentalness.max()}, {erosion.min(), erosion.max()}, {weirdness.min(), weirdness.max()}};
		long valley = Climate.quantizeCoord(VALLEY);
		long[][] fjord = {{-WHOLE, Climate.quantizeCoord(COLD)}, {Climate.quantizeCoord(SHORE), Climate.quantizeCoord(INLAND)}, {-WHOLE, Climate.quantizeCoord(HILLY)}, {-valley, valley}};
		for (int i = 0; i < 4; i++) if (box[i][1] <= fjord[i][0] || box[i][0] >= fjord[i][1]) return List.of();
		List<Piece> out = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			if (box[i][0] < fjord[i][0]) out.add(piece(box, i, box[i][0], fjord[i][0], biome));
			if (box[i][1] > fjord[i][1]) out.add(piece(box, i, fjord[i][1], box[i][1], biome));
			box[i] = new long[] {Math.max(box[i][0], fjord[i][0]), Math.min(box[i][1], fjord[i][1])};
		}
		out.add(piece(box, 0, box[0][0], box[0][1], FjordTags.FJORD));
		return out;
	}

	private static Piece piece(long[][] box, int axis, long min, long max, ResourceKey<Biome> biome) {
		Climate.Parameter[] p = new Climate.Parameter[4];
		for (int i = 0; i < 4; i++) p[i] = i == axis ? new Climate.Parameter(min, max) : new Climate.Parameter(box[i][0], box[i][1]);
		return new Piece(p[0], p[1], p[2], p[3], biome);
	}
}
