package de.derpvpclient.lostchapters.caravan.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import de.derpvpclient.lostchapters.caravan.block.OstrichEggBlock;
import de.derpvpclient.lostchapters.caravan.block.PetroglyphBlock;
import de.derpvpclient.lostchapters.storm.world.SmoothNoise;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Gelände und Bewuchs der Karawanen-Landschaften: Dünen, rote Tafelfelsen mit Schluchten, Dattelpalmen, Straußennester und Felszeichnungen. */
public record CaravanFeature(Kind kind) implements Feature {
	public static final MapCodec<CaravanFeature> CODEC = Kind.CODEC.fieldOf("kind").xmap(CaravanFeature::new, CaravanFeature::kind);

	public enum Kind implements StringRepresentable {
		DUNES("dunes"), GORGE("gorge"), PALM("palm"), NEST("nest"), PETROGLYPHS("petroglyphs");

		public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
		private final String name;

		Kind(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}

	private static final int UPDATE = Block.UPDATE_CLIENTS;
	/** Bis so weit vom Rand der Landschaft laufen Dünen und Felsen aus (in Vierteln, also mal 4 Blöcke). */
	private static final int EDGE = 5;

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("caravan"), CODEC);
	}

	@Override
	public MapCodec<CaravanFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		return switch (this.kind) {
			case DUNES -> terrain(level, generator, origin, CaravanTags.DUNE_SEA);
			case GORGE -> terrain(level, generator, origin, CaravanTags.PAINTED_GORGE);
			case PALM -> palm(level, random, origin);
			case NEST -> nest(level, random, origin);
			case PETROGLYPHS -> petroglyphs(level, random, origin);
		};
	}

	// ---------- Gelände ----------

	/** Setzt die Landschaft eines Chunks auf das vorhandene Gelände. Am Rand der Landschaft und um Bauwerke läuft sie sanft aus. */
	private static boolean terrain(WorldGenLevel level, ChunkGenerator generator, BlockPos origin, ResourceKey<Biome> biome) {
		int x0 = origin.getX() & ~15, z0 = origin.getZ() & ~15;
		float[][] inside = share(level, generator, x0, z0, biome);
		if (inside == null) return false;
		var sites = CaravanStructure.sites(level, new BlockPos(x0 + 8, 64, z0 + 8));
		SmoothNoise noise = new SmoothNoise(level.getSeed() ^ 0x5A4D);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
			int x = x0 + dx, z = z0 + dz;
			float fx = (dx + 0.5F) / 4, fz = (dz + 0.5F) / 4;
			int ix = (int) fx, iz = (int) fz;
			double fade = Mth.lerp(fz - iz, Mth.lerp(fx - ix, inside[ix][iz], inside[ix + 1][iz]), Mth.lerp(fx - ix, inside[ix][iz + 1], inside[ix + 1][iz + 1]));
			for (var site : sites) fade *= site.open(x, z);
			if (fade <= 0.02) continue;
			int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
			if (level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1 > ground) continue; // Fluss oder Teich
			if (biome == CaravanTags.DUNE_SEA) dune(level, pos, x, z, ground, dune(noise, x, z) * fade);
			else mesa(level, pos, noise, x, z, ground, mesa(noise, x, z, fade));
		}
		return true;
	}

	/** Anteil der Landschaft im Umkreis, an den Ecken der 4x4-Felder. Null, wenn sie den Chunk gar nicht berührt. */
	private static float[][] share(WorldGenLevel level, ChunkGenerator generator, int x0, int z0, ResourceKey<Biome> biome) {
		int n = 5 + EDGE * 2;
		boolean[][] hit = new boolean[n][n];
		boolean any = false;
		var source = level.getLevel().getChunkSource();
		var resolver = generator.getBiomeSource().createUncachedResolver(source.randomState());
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x0 + 8, z0 + 8) >> 2;
		for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) any |= hit[i][j] = resolver.getNoiseBiome((x0 >> 2) + i - EDGE, y, (z0 >> 2) + j - EDGE).is(biome);
		if (!any) return null;
		float[][] out = new float[5][5];
		for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) {
			// Abstand zum nächsten fremden Feld bestimmt, wie hoch es hier werden darf.
			double nearest = EDGE + 0.5;
			for (int a = -EDGE; a <= EDGE; a++) for (int b = -EDGE; b <= EDGE; b++) if (!hit[i + EDGE + a][j + EDGE + b]) nearest = Math.min(nearest, Math.sqrt(a * a + b * b));
			double t = Math.clamp((nearest - 0.5) / EDGE, 0.0, 1.0);
			out[i][j] = (float) (t * t * (3 - 2 * t));
		}
		return out;
	}

	/** Dünenhöhe: flach auf der Windseite, steil auf der anderen, mit scharfem Kamm. */
	private static double dune(SmoothNoise n, int x, int z) {
		double warp = n.at(x, z, 70) * 1.6 + n.at(x + 900, z, 26) * 0.35;
		double u = (x * 0.86 + z * 0.5) / 52 + warp, f = u - Math.floor(u);
		double shape = f < 0.7 ? f / 0.7 : 1 - (f - 0.7) / 0.3;
		shape = f < 0.7 ? shape * shape * (3 - 2 * shape) * 0.6 + shape * 0.4 : shape;
		double size = 5 + 17 * n.at(x, z + 5000, 95);
		return shape * size + n.at(x, z, 12) * 1.5;
	}

	private static void dune(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, int ground, double height) {
		int top = ground + (int) Math.round(height);
		if (top <= ground) return;
		for (int y = ground + 1; y <= top; y++) level.setBlock(pos.set(x, y, z), (y > top - 5 ? Blocks.SAND : Blocks.SANDSTONE).defaultBlockState(), UPDATE);
	}

	/** Tafelfelsen: ein Netz enger Schluchten schneidet durch eine Hochfläche. Wert = Höhe über dem Boden, 0 in der Schlucht. */
	private static double mesa(SmoothNoise n, int x, int z, double fade) {
		double wx = x + (n.at(x, z, 19) - 0.5) * 16, wz = z + (n.at(x + 700, z, 19) - 0.5) * 16;
		double a = Math.abs(n.at(wx, wz, 58) - 0.5), b = Math.abs(n.at(wx + 3000, wz - 1500, 74) - 0.5);
		double open = Math.min(a, b * 1.2);
		if (open < 0.045) return 0;
		// Zwei Absätze, dann die Hochfläche.
		double high = 13 + 11 * n.at(x, z + 9000, 85), step = open < 0.062 ? 0.42 : open < 0.082 ? 0.75 : 1;
		return Math.floor(high * step * Math.min(1, fade * 1.15) + n.at(x, z, 7) * 1.4);
	}

	private static void mesa(WorldGenLevel level, BlockPos.MutableBlockPos pos, SmoothNoise n, int x, int z, int ground, double height) {
		int top = ground + (int) height;
		int shift = (int) Math.round(n.at(x, z, 40) * 3);
		for (int y = ground - 2; y <= top; y++) {
			boolean soil = y > top - 1;
			BlockState s = soil ? Blocks.RED_SAND.defaultBlockState() : layer(y + shift);
			level.setBlock(pos.set(x, y, z), s, UPDATE);
		}
	}

	/** Gesteinsbänder: ruhiger roter Sandstein mit einzelnen hellen Streifen. */
	private static BlockState layer(int y) {
		return (switch (Math.floorMod(y, 13)) {
			case 3 -> Blocks.SMOOTH_SANDSTONE;
			case 7, 8 -> Blocks.DYED_TERRACOTTA.orange();
			case 11 -> Blocks.SMOOTH_RED_SANDSTONE;
			default -> Blocks.RED_SANDSTONE;
		}).defaultBlockState();
	}

	// ---------- Bewuchs und Funde ----------

	private static boolean palm(WorldGenLevel level, RandomSource random, BlockPos at) {
		BlockState below = level.getBlockState(at.below());
		if (!below.is(CaravanTags.DUNE_GROUND) && !below.is(Blocks.GRASS_BLOCK)) return false;
		for (int y = 1; y < 10; y++) if (!free(level, at.above(y))) return false;
		DatePalm.build(random, at, (pos, state) -> {
			boolean log = state.is(CaravanBlocks.DATE_PALM.log);
			if (free(level, pos) || log && pos.equals(at)) level.setBlock(pos, state, Block.UPDATE_ALL);
		});
		return true;
	}

	private static boolean free(WorldGenLevel level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty();
	}

	/** Flache Mulde mit ein bis zwei Eiern. */
	private static boolean nest(WorldGenLevel level, RandomSource random, BlockPos at) {
		BlockPos ground = at.below();
		if (!level.getBlockState(ground).is(Blocks.SAND) || !level.getBlockState(at).isAir()) return false;
		for (Direction d : Direction.Plane.HORIZONTAL) if (!level.getBlockState(ground.relative(d)).is(Blocks.SAND) || !level.getBlockState(at.relative(d)).isAir()) return false;
		for (Direction d : Direction.Plane.HORIZONTAL) {
			level.setBlock(ground.relative(d).relative(d.getClockWise()), Blocks.COARSE_DIRT.defaultBlockState(), UPDATE);
			if (random.nextBoolean()) level.setBlock(at.relative(d, 1).relative(d.getClockWise()), Blocks.DEAD_BUSH.defaultBlockState(), UPDATE);
		}
		level.setBlock(at, CaravanBlocks.OSTRICH_EGG.defaultBlockState().setValue(OstrichEggBlock.HATCH, 0), UPDATE);
		if (random.nextInt(3) == 0) level.setBlock(at.relative(Direction.Plane.HORIZONTAL.getRandomDirection(random)), CaravanBlocks.OSTRICH_EGG.defaultBlockState(), UPDATE);
		return true;
	}

	/** Sucht eine Felswand an der Schlucht und malt einen Lastriesen und einen Pfeil zur nächsten Stadt darauf. */
	private static boolean petroglyphs(WorldGenLevel level, RandomSource random, BlockPos at) {
		for (int tries = 0; tries < 24; tries++) {
			int x = at.getX() + random.nextInt(12) - 6, z = at.getZ() + random.nextInt(12) - 6;
			int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) + 1;
			for (Direction out : Direction.Plane.HORIZONTAL) {
				BlockPos wall = new BlockPos(x, y, z).relative(out.getOpposite());
				Direction side = out.getClockWise();
				if (!rock(level, wall) || !rock(level, wall.above()) || !rock(level, wall.relative(side)) || !rock(level, wall.relative(side.getOpposite())) || !level.getBlockState(wall.relative(side).relative(out)).isAir()) continue;
				BlockPos city = Stations.nearest(level.getLevel(), CaravanTags.CITY, wall, 3000);
				PetroglyphBlock.Sign arrow = PetroglyphBlock.Sign.GIANT;
				if (city != null) {
					// Betrachter schaut gegen "out": rechts von ihm ist die Seite gegen den Uhrzeigersinn.
					Direction right = out.getCounterClockWise();
					double turn = (city.getX() - x) * right.getStepX() + (city.getZ() - z) * right.getStepZ();
					arrow = turn > 0 ? PetroglyphBlock.Sign.RIGHT : PetroglyphBlock.Sign.LEFT;
				}
				BlockState s = CaravanBlocks.PETROGLYPH.defaultBlockState().setValue(PetroglyphBlock.FACING, out);
				level.setBlock(wall.relative(side), s.setValue(PetroglyphBlock.SIGN, PetroglyphBlock.Sign.GIANT), UPDATE);
				level.setBlock(wall, s.setValue(PetroglyphBlock.SIGN, arrow), UPDATE);
				level.setBlock(wall.relative(side.getOpposite()), s.setValue(PetroglyphBlock.SIGN, city != null ? PetroglyphBlock.Sign.CITY : PetroglyphBlock.Sign.GIANT), UPDATE);
				return true;
			}
		}
		return false;
	}

	private static boolean rock(WorldGenLevel level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		return s.is(Blocks.RED_SANDSTONE) || s.is(Blocks.SMOOTH_RED_SANDSTONE) || s.is(Blocks.DYED_TERRACOTTA.orange()) || s.is(Blocks.SMOOTH_SANDSTONE);
	}
}
