package de.derpvpclient.lostchapters.fjord.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.derpvpclient.lostchapters.Ids;
import java.util.List;
import net.minecraft.util.Interval;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

/**
 * Geländeform des Fjords: schneidet entlang der Talmitte (Verwitterung 0) eine tiefe Rinne ins kalte Bergland und stellt ihr steile Wände zur Seite.
 * Wo die Rinne unter dem Meeresspiegel liegt, füllt Minecraft sie von selbst mit Wasser. Zum Rand des Bioms hin läuft beides ins alte Gelände aus.
 * Eingehängt wie BetaTerrain über overworld/sloped_cheese und overworld/preliminary_surface_level (tools/fjord-worldgen.js). Mit surface = true liefert sie die Höhe statt der Dichte.
 */
public record FjordTerrain(DensityFunction input, List<DensityFunction> climate, boolean surface) implements DensityFunction {
	/** climate: Temperatur, Kontinent, Erosion, Verwitterung. */
	public static final MapCodec<FjordTerrain> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		DensityFunction.CODEC.fieldOf("input").forGetter(FjordTerrain::input),
		DensityFunction.CODEC.listOf(4, 4).fieldOf("climate").forGetter(FjordTerrain::climate),
		Codec.BOOL.optionalFieldOf("surface", false).forGetter(FjordTerrain::surface)).apply(i, FjordTerrain::new));
	private static final int GRID = 8;
	private static final float SEA = 62.5F, STEEP = 0.12F, NEVER = 400;

	@Override
	public DensitySampler compileSampler(CompileContext context) {
		RandomSource random = context.createRandom(Ids.of("fjord_terrain"));
		PerlinNoise[] noise = {new PerlinNoise(random), new PerlinNoise(random), new PerlinNoise(random)};
		return new Sampler(this.input.compileSampler(context), this.climate.stream().map(c -> c.compileSampler(context)).toArray(DensitySampler[]::new), noise, this.surface);
	}

	@Override
	public DensityFunction rewriteChildren(DfRewriteRule rule) {
		return new FjordTerrain(rule.rewrite(this.input), this.climate.stream().map(rule::rewrite).toList(), this.surface);
	}

	@Override
	public Interval range() {
		Interval in = this.input.range();
		return this.surface ? Interval.of(Math.min(in.min(), -64), Math.max(in.max(), 320)) : Interval.of(Math.min(in.min(), -NEVER), Math.max(in.max(), NEVER));
	}

	@Override
	public int domainAxes() {
		return this.surface ? AXIS_X | AXIS_Z : ALL_AXES;
	}

	@Override
	public MapCodec<FjordTerrain> codec() {
		return CODEC;
	}

	/** Höhen an einer Stelle: über cut ist Luft, unter fill ist Fels, dazwischen bleibt das alte Gelände. */
	private record Column(float cut, float fill) {}

	/** Werte an einem Gitterpunkt: Verwitterung, Anteil des Fjords, Anteil der aufgeschütteten Wände. */
	private record Node(float ridge, float part, float raise) {
		static final Node NONE = new Node(1, 0, 0);
	}

	private record Sampler(DensitySampler input, DensitySampler[] climate, PerlinNoise[] noise, boolean surface) implements DensitySampler {
		@Override
		public void sampleVolume(SamplerContext context, DensityBuffer out, DensityVolume v) {
			this.input.sampleVolume(context, out, v);
			int x0 = Math.floorDiv(v.minBlockX(), GRID), z0 = Math.floorDiv(v.minBlockZ(), GRID);
			int nx = Math.floorDiv(v.maxBlockX(), GRID) + 2 - x0, nz = Math.floorDiv(v.maxBlockZ(), GRID) + 2 - z0;
			Node[] nodes = this.nodes(context, x0, z0, nx, nz);
			if (nodes == null) return;
			for (int x = 0; x < v.sizeX(); x++) for (int z = 0; z < v.sizeZ(); z++) {
				Column c = this.column(v.blockX(x), v.blockZ(z), nodes, x0, z0, nz);
				if (c == null) continue;
				for (int y = 0; y < v.sizeY(); y++) {
					int index = v.indexUnchecked(x, y, z);
					out.set(index, this.mix(c, out.get(index), v.blockY(y)));
				}
			}
		}

		@Override
		public float sampleValue(SamplerContext context, int x, int y, int z) {
			float today = this.input.sampleValue(context, x, y, z);
			int x0 = Math.floorDiv(x, GRID), z0 = Math.floorDiv(z, GRID);
			Node[] nodes = this.nodes(context, x0, z0, 2, 2);
			Column c = nodes == null ? null : this.column(x, z, nodes, x0, z0, 2);
			return c == null ? today : this.mix(c, today, y);
		}

		private float mix(Column c, float today, int y) {
			// Die geschätzte Höhe liegt etwas unter der wahren, sonst fehlt in Senken das Gras.
			if (this.surface) return Math.max(Math.min(today, c.cut - 10), c.fill - 12);
			return Math.max(Math.min(today, (c.cut - y) * STEEP), Math.min((c.fill - y) * STEEP, 1.4F));
		}

		private Node @org.jspecify.annotations.Nullable [] nodes(SamplerContext context, int x0, int z0, int nx, int nz) {
			Node[] out = new Node[nx * nz];
			boolean any = false;
			for (int i = 0; i < nx; i++) for (int j = 0; j < nz; j++) any |= (out[i * nz + j] = this.node(context, (x0 + i) * GRID, (z0 + j) * GRID)).part > 0;
			return any ? out : null;
		}

		private Node node(SamplerContext context, int x, int z) {
			float cold = 1 - rise(this.climate[0].sampleValue(context, x, 0, z), FjordBiomes.COLD - 0.08F, FjordBiomes.COLD);
			if (cold <= 0) return Node.NONE;
			float hills = 1 - rise(this.climate[2].sampleValue(context, x, 0, z), FjordBiomes.HILLY - 0.12F, FjordBiomes.HILLY);
			if (hills <= 0) return Node.NONE;
			float land = this.climate[1].sampleValue(context, x, 0, z);
			float open = rise(land, -0.4F, -0.3F) * (1 - rise(land, FjordBiomes.INLAND - 0.1F, FjordBiomes.INLAND));
			return new Node(this.climate[3].sampleValue(context, x, 0, z), cold * hills * open, rise(land, FjordBiomes.SHORE, FjordBiomes.SHORE + 0.06F));
		}

		private static float rise(float v, float from, float to) {
			return Mth.smoothstep(Math.clamp((v - from) / (to - from), 0.0F, 1.0F));
		}

		private float noise(int i, int x, int z, double size) {
			return (float) this.noise[i].get(x / size, 0.5, z / size);
		}

		private Column column(int x, int z, Node[] nodes, int x0, int z0, int nz) {
			int i = Math.floorDiv(x, GRID) - x0, j = Math.floorDiv(z, GRID) - z0;
			float fx = Math.floorMod(x, GRID) / (float) GRID, fz = Math.floorMod(z, GRID) / (float) GRID;
			Node a = nodes[i * nz + j], b = nodes[(i + 1) * nz + j], c = nodes[i * nz + j + 1], d = nodes[(i + 1) * nz + j + 1];
			float part = Mth.lerp2(fx, fz, a.part, b.part, c.part, d.part);
			if (part <= 0.01F || a == Node.NONE || b == Node.NONE || c == Node.NONE || d == Node.NONE) return null;
			float ridge = Math.abs(Mth.lerp2(fx, fz, a.ridge, b.ridge, c.ridge, d.ridge));
			if (ridge > FjordBiomes.VALLEY) return null;
			float raise = Mth.lerp2(fx, fz, a.raise, b.raise, c.raise, d.raise);
			// Abstand zur Talmitte in Blöcken, geschätzt aus der Steigung.
			float gx = Mth.lerp(fz, b.ridge - a.ridge, d.ridge - c.ridge) / GRID, gz = Mth.lerp(fx, c.ridge - a.ridge, d.ridge - b.ridge) / GRID;
			float away = ridge / Math.max(0.0022F, Mth.sqrt(gx * gx + gz * gz));

			float half = 17 + 9 * this.noise(0, x, z, 90) + 3 * this.noise(1, x, z, 21);
			float bank = Math.max(0, 7 + 26 * this.noise(1, x, z, 70)), height = 64 + 40 * this.noise(2, x, z, 80);
			float bed = SEA - 3 - 33 * Mth.sqrt(Math.max(0, 1 - Mth.square(away / half)));
			float cut, over = away - half;
			if (over < 0) cut = Math.min(bed, SEA - 1.5F);
			else if (over < bank) cut = SEA + 1.2F + over * 0.22F;
			else {
				// Die Wand steigt in Stufen: steile Stücke wechseln mit schmalen Absätzen.
				float up = (over - bank) * (3.4F + 1.2F * this.noise(2, x, z, 24));
				cut = SEA + 1.2F + bank * 0.22F + up + 3.5F * Mth.sin(up * 0.28F + 4 * this.noise(0, x, z, 34));
			}
			float edge = rise(ridge, FjordBiomes.VALLEY * 0.72F, FjordBiomes.VALLEY);
			float fill = Math.min(cut - 2, SEA + height) - 190 * (1 - Math.min(part, Math.min(raise, 1 - edge)));
			if (over < 0) fill = Math.min(cut - 1, SEA - 200 * (1 - Math.min(1, part * 1.5F)));
			return new Column(cut + 170 * (1 - part) + 200 * edge, fill);
		}
	}
}
