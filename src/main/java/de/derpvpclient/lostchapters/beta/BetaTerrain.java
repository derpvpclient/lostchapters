package de.derpvpclient.lostchapters.beta;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.derpvpclient.lostchapters.Ids;
import java.util.List;
import net.minecraft.util.Interval;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;

/**
 * Geländeform von damals: im Beta-Land ersetzt sie die heutige, zum Rand hin gehen beide ineinander über. So steigt die Insel aus dem Meer. Alle anderen Biome bleiben, wie sie sind.
 * Der Aufbau folgt der Beta: zwei grobe Rauschfelder, ein drittes wählt zwischen ihnen, dazu Höhe und Steilheit je Säule.
 * Wirkt nur beim Erzeugen neuer Chunks. Eingehängt über die Daten overworld/sloped_cheese und overworld/preliminary_surface_level (tools/beta-worldgen.js).
 * Mit surface = true liefert sie die Höhe der Oberfläche statt der Dichte.
 */
public record BetaTerrain(DensityFunction input, List<DensityFunction> climate, boolean surface) implements DensityFunction {
	/** climate: Temperatur, Feuchte, Kontinent, Erosion, Verwitterung. Daraus ergibt sich, wo das Biom liegt. */
	public static final MapCodec<BetaTerrain> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		DensityFunction.CODEC.fieldOf("input").forGetter(BetaTerrain::input),
		DensityFunction.CODEC.listOf(5, 5).fieldOf("climate").forGetter(BetaTerrain::climate),
		Codec.BOOL.optionalFieldOf("surface", false).forGetter(BetaTerrain::surface)).apply(i, BetaTerrain::new));
	private static final int GRID = 8, REACH = 5;
	/** Damals waren Wasser und Land auf denselben Höhen wie heute: Meeresspiegel bei 63, oberste Zelle bei 128. */
	private static final int CELL_Y = 8;

	@Override
	public DensitySampler compileSampler(CompileContext context) {
		List<Climate.ParameterPoint> land = MultiNoiseBiomeSourceParameterList.knownPresets().get(MultiNoiseBiomeSourceParameterList.Preset.OVERWORLD).values()
			.stream().filter(p -> p.getSecond() == BetaBiomes.BETA_LAND).map(p -> p.getFirst()).toList();
		return new Sampler(this.input.compileSampler(context), this.climate.stream().map(c -> c.compileSampler(context)).toArray(DensitySampler[]::new),
			land, new Shape(context.createRandom(Ids.of("beta_terrain"))), this.surface);
	}

	@Override
	public DensityFunction rewriteChildren(DfRewriteRule rule) {
		return new BetaTerrain(rule.rewrite(this.input), this.climate.stream().map(rule::rewrite).toList(), this.surface);
	}

	@Override
	public Interval range() {
		Interval in = this.input.range();
		return this.surface ? Interval.of(Math.min(in.min(), 0), Math.max(in.max(), 128)) : Interval.of(Math.min(in.min(), -Shape.LIMIT), Math.max(in.max(), Shape.LIMIT));
	}

	@Override
	public int domainAxes() {
		return this.surface ? AXIS_X | AXIS_Z : ALL_AXES;
	}

	@Override
	public MapCodec<BetaTerrain> codec() {
		return CODEC;
	}

	private record Sampler(DensitySampler input, DensitySampler[] climate, List<Climate.ParameterPoint> land, Shape shape, boolean surface) implements DensitySampler {
		@Override
		public void sampleVolume(SamplerContext context, DensityBuffer out, DensityVolume v) {
			this.input.sampleVolume(context, out, v);
			int x0 = Math.floorDiv(v.minBlockX(), GRID) - REACH, z0 = Math.floorDiv(v.minBlockZ(), GRID) - REACH;
			int nx = Math.floorDiv(v.maxBlockX(), GRID) + REACH + 2 - x0, nz = Math.floorDiv(v.maxBlockZ(), GRID) + REACH + 2 - z0;
			boolean[] here = new boolean[nx * nz];
			boolean any = false;
			for (int i = 0; i < nx; i++) for (int j = 0; j < nz; j++) any |= here[i * nz + j] = this.inLand(context, (x0 + i) * GRID, (z0 + j) * GRID);
			if (!any) return;
			double[] column = new double[Shape.LEVELS];
			for (int x = 0; x < v.sizeX(); x++) for (int z = 0; z < v.sizeZ(); z++) {
				int bx = v.blockX(x), bz = v.blockZ(z);
				float part = part(bx, bz, x0, z0, nz, here);
				if (part <= 0) continue;
				this.shape.column(bx, bz, column);
				for (int y = 0; y < v.sizeY(); y++) {
					int index = v.indexUnchecked(x, y, z);
					out.set(index, this.mix(part, out.get(index), column, v.blockY(y)));
				}
			}
		}

		@Override
		public float sampleValue(SamplerContext context, int x, int y, int z) {
			float today = this.input.sampleValue(context, x, y, z);
			int x0 = Math.floorDiv(x, GRID) - REACH, z0 = Math.floorDiv(z, GRID) - REACH, n = 2 * REACH + 2;
			boolean[] here = new boolean[n * n];
			boolean any = false;
			for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) any |= here[i * n + j] = this.inLand(context, (x0 + i) * GRID, (z0 + j) * GRID);
			float part = any ? part(x, z, x0, z0, n, here) : 0;
			if (part <= 0) return today;
			double[] column = new double[Shape.LEVELS];
			this.shape.column(x, z, column);
			return this.mix(part, today, column, y);
		}

		private float mix(float part, float today, double[] column, int y) {
			// Der Boden darf nie über der Oberfläche beginnen, sonst fehlt in Senken das Gras. Darum hier die tiefere der beiden Höhen.
			if (this.surface) return Math.min(Mth.lerp(part, today, Shape.top(column) - 10), Shape.top(column) - 10);
			return Mth.lerp(part, today, Shape.at(column, y));
		}

		/** Anteil der Beta-Form: 0 ab dem Rand des Bioms, 1 im Inneren. */
		private static float part(int x, int z, int x0, int z0, int nz, boolean[] here) {
			int cx = Math.floorDiv(x, GRID), cz = Math.floorDiv(z, GRID);
			float sum = 0, all = 0, reach = REACH * GRID;
			for (int i = cx - REACH; i <= cx + REACH + 1; i++) for (int j = cz - REACH; j <= cz + REACH + 1; j++) {
				float w = 1 - Mth.length(i * GRID - x, j * GRID - z) / reach;
				if (w <= 0) continue;
				all += w;
				if (here[(i - x0) * nz + j - z0]) sum += w;
			}
			return Mth.smoothstep(Math.clamp((sum / all - 0.45F) / 0.5F, 0.0F, 1.0F));
		}

		/** Ausreißer über 1 zählen als 1, sonst fehlte mitten in der Insel das Land. */
		private long climate(int i, SamplerContext context, int x, int z) {
			return Climate.quantizeCoord(Math.clamp(this.climate[i].sampleValue(context, x, 0, z), -1.0F, 1.0F));
		}

		private boolean inLand(SamplerContext context, int x, int z) {
			// Die Verwitterung zuerst: sie schließt fast überall schon alles aus.
			long w = this.climate(4, context, x, z);
			if (w < Climate.quantizeCoord(BetaBiomes.THRESHOLD)) return false;
			long t = 0, h = 0, c = 0, e = 0;
			boolean read = false;
			for (Climate.ParameterPoint p : this.land) {
				if (p.weirdness().distance(w) > 0) continue;
				if (!read) {
					t = this.climate(0, context, x, z);
					h = this.climate(1, context, x, z);
					c = this.climate(2, context, x, z);
					e = this.climate(3, context, x, z);
					read = true;
				}
				if (p.temperature().distance(t) <= 0 && p.humidity().distance(h) <= 0 && p.continentalness().distance(c) <= 0 && p.erosion().distance(e) <= 0) return true;
			}
			return false;
		}
	}

	/** Dichte je Säule in 17 Stufen zu 8 Blöcken, positiv ist Stein. */
	static final class Shape {
		static final int LEVELS = 17;
		static final float LIMIT = 4;
		private static final double SCALE = 684.412;
		private final PerlinNoise[] low, high, choose, steep, height;

		Shape(RandomSource random) {
			this.low = octaves(random, 16);
			this.high = octaves(random, 16);
			this.choose = octaves(random, 8);
			this.steep = octaves(random, 10);
			this.height = octaves(random, 16);
		}

		private static PerlinNoise[] octaves(RandomSource random, int count) {
			PerlinNoise[] out = new PerlinNoise[count];
			for (int i = 0; i < count; i++) out[i] = new PerlinNoise(random);
			return out;
		}

		private static double sum(PerlinNoise[] noise, double x, double y, double z) {
			double out = 0, f = 1;
			for (PerlinNoise n : noise) {
				out += n.get(x * f, y * f, z * f) / f;
				f /= 2;
			}
			return out;
		}

		void column(int blockX, int blockZ, double[] out) {
			double x = blockX / 4.0, z = blockZ / 4.0;
			double steepness = Math.clamp((sum(this.steep, x * 1.121, 0, z * 1.121) + 256) / 512, 0.0, 1.0);
			double h = sum(this.height, x * 200, 0, z * 200) / 8000;
			if (h < 0) h *= -0.3;
			h = h * 3 - 2;
			if (h < 0) {
				// Damals wurde hier Meer daraus. Das Biom liegt im Land, darum bleiben Buchten und flache Ufer.
				h = Math.max(h / 2, -1) / 1.4 / 2 * 0.3;
				steepness = 0;
			} else h = Math.min(h, 1) / 8;
			steepness += 0.5;
			double middle = LEVELS / 2.0 + h * LEVELS / 16 * 4;
			for (int y = 0; y < LEVELS; y++) {
				double fall = (y - middle) * 12 / steepness;
				if (fall < 0) fall *= 4;
				double pick = (sum(this.choose, x * SCALE / 80, y * SCALE / 160, z * SCALE / 80) / 10 + 1) / 2, value;
				if (pick <= 0) value = this.big(this.low, x, y, z);
				else if (pick >= 1) value = this.big(this.high, x, y, z);
				else value = Mth.lerp(pick, this.big(this.low, x, y, z), this.big(this.high, x, y, z));
				value -= fall;
				if (y > LEVELS - 4) value = Mth.lerp((y - (LEVELS - 4)) / 3.0, value, -10);
				out[y] = Math.clamp(value / 32, (double) -LIMIT, (double) LIMIT);
			}
		}

		private double big(PerlinNoise[] noise, double x, double y, double z) {
			return sum(noise, x * SCALE, y * SCALE, z * SCALE) / 512;
		}

		static float at(double[] column, int blockY) {
			double y = Math.clamp(blockY / (double) CELL_Y, 0.0, LEVELS - 1.001);
			int i = (int) y;
			return (float) Mth.lerp(y - i, column[i], column[i + 1]);
		}

		static int top(double[] column) {
			for (int y = LEVELS * CELL_Y - 9; y > 0; y--) if (at(column, y) > 0) return y;
			return 0;
		}
	}
}
