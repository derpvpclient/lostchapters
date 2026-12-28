package de.derpvpclient.lostchapters.beaver.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.beaver.BeaverBlocks;
import de.derpvpclient.lostchapters.beaver.BeaverTags;
import de.derpvpclient.lostchapters.beaver.block.MusselBedBlock;
import de.derpvpclient.lostchapters.beaver.block.RapidsBlock;
import de.derpvpclient.lostchapters.beaver.block.ReedsBlock;
import de.derpvpclient.lostchapters.storm.world.SmoothNoise;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.phys.Vec3;

/** Flussbett und Bewuchs des Biberflusses. Je Chunk einmal: das Bett ist breit und an ruhigen Stellen tief, in den Stromschnellen flach und voller Steine. */
public record BeaverFeature(Kind kind) implements Feature {
	public static final MapCodec<BeaverFeature> CODEC = Kind.CODEC.fieldOf("kind").xmap(BeaverFeature::new, BeaverFeature::kind);

	public enum Kind implements StringRepresentable {
		BED("bed"), PLANTS("plants");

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

	private static final int UPDATE = Block.UPDATE_CLIENTS, WATER = 62;
	/** Ab hier ist der Fluss vorbei, im Maß von RiverFlow.offCentre. */
	static final double BANK = 0.05;
	/** So weit läuft das Bett zu einem anderen Fluss hin aus (in Vierteln, also mal 4 Blöcke). */
	private static final int EDGE = 5;
	private static final int ROCKS = 7;

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("beaver_river"), CODEC);
	}

	@Override
	public MapCodec<BeaverFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		int x0 = origin.getX() & ~15, z0 = origin.getZ() & ~15;
		return this.kind == Kind.BED ? bed(level, generator, x0, z0) : plants(level, random, x0, z0);
	}

	/** Anteil Stromschnelle, 0 bis 1. */
	private static double rapids(SmoothNoise noise, double x, double z) {
		double t = Math.clamp((noise.at(x, z, 75) - 0.56) / 0.09, 0.0, 1.0);
		return t * t * (3 - 2 * t);
	}

	// ---------- Flussbett ----------

	private static boolean bed(WorldGenLevel level, ChunkGenerator generator, int x0, int z0) {
		float[][] inside = share(level, generator, x0, z0);
		if (inside == null) return false;
		RiverFlow river = new RiverFlow(level.getLevel().getChunkSource().randomState());
		var ponds = BeaverPondStructure.sites(level, new BlockPos(x0 + 8, 64, z0 + 8));
		SmoothNoise noise = new SmoothNoise(level.getSeed() ^ 0xB1BE5L);
		double[][] centre = new double[5][5];
		for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) centre[i][j] = river.across(x0 + i * 4, z0 + j * 4);
		Vec3 flow = river.at(x0 + 8, z0 + 8);
		int along = RapidsBlock.flow(flow.x, flow.z);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
			int x = x0 + dx, z = z0 + dz, ix = dx >> 2, iz = dz >> 2;
			double tx = (dx & 3) / 4.0, tz = (dz & 3) / 4.0;
			double fade = Mth.lerp(tz, Mth.lerp(tx, inside[ix][iz], inside[ix + 1][iz]), Mth.lerp(tx, inside[ix][iz + 1], inside[ix + 1][iz + 1]));
			double c = Math.abs(Mth.lerp(tz, Mth.lerp(tx, centre[ix][iz], centre[ix + 1][iz]), Mth.lerp(tx, centre[ix][iz + 1], centre[ix + 1][iz + 1]))) / BANK + (noise.at(x, z, 9) - 0.5) * 0.25;
			if (fade < 0.03 || c >= 1) continue;
			int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
			if (ground < WATER - 30) continue;
			double wild = rapids(noise, x, z) * fade;
			for (var pond : ponds) wild *= pond.wild(x, z);
			double deep = Mth.lerp(wild, 6.5, 2.6) * Math.sqrt(1 - c * c);
			// Zu tiefe Stellen werden aufgefüllt, sonst reicht kein Damm bis zum Grund.
			int bed = (int) Math.round(Mth.lerp(fade, ground, WATER + 1 - deep));
			if (bed > ground && bed > WATER) bed = ground;
			column(level, pos, noise, x, z, ground, bed, wild, c);
			if (wild <= 0.35) continue;
			boolean rock = rocks(level, pos, noise, x, z, bed);
			if (!rock && wild > 0.55 && bed < WATER) level.setBlock(pos.set(x, WATER, z), BeaverBlocks.RAPIDS.defaultBlockState().setValue(RapidsBlock.FLOW, along), UPDATE);
		}
		return true;
	}

	private static void column(WorldGenLevel level, BlockPos.MutableBlockPos pos, SmoothNoise noise, int x, int z, int ground, int bed, double wild, double c) {
		int top = Math.max(ground, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1);
		for (int y = bed + 1; y <= top; y++) level.setBlock(pos.set(x, y, z), (y <= WATER ? Blocks.WATER : Blocks.AIR).defaultBlockState(), UPDATE);
		BlockState floor = floor(noise, x, z, bed, wild, c), under = bed >= WATER ? Blocks.DIRT.defaultBlockState() : floor;
		level.setBlock(pos.set(x, bed, z), floor, UPDATE);
		for (int y = bed - 1; y > Math.min(ground, bed - 3); y--) level.setBlock(pos.set(x, y, z), under, UPDATE);
	}

	/** In den Stromschnellen Kies, in der ruhigen Mitte Schlamm und Lehm, am Ufer Sand und Gras. */
	private static BlockState floor(SmoothNoise noise, int x, int z, int bed, double wild, double c) {
		double patch = noise.at(x, z, 11), fine = noise.at(x + 500, z, 4);
		if (bed >= WATER) return (bed == WATER && patch > 0.72 ? Blocks.SAND : Blocks.GRASS_BLOCK).defaultBlockState();
		if (wild > 0.4) return (fine > 0.68 ? Blocks.STONE : fine < 0.22 ? Blocks.COBBLESTONE : Blocks.GRAVEL).defaultBlockState();
		if (c > 0.72) return (patch > 0.55 ? Blocks.SAND : Blocks.DIRT).defaultBlockState();
		return (patch > 0.7 ? Blocks.CLAY : patch > 0.45 ? Blocks.MUD : patch > 0.25 ? Blocks.SAND : Blocks.GRAVEL).defaultBlockState();
	}

	/** Runde Felsen, höchstens einer je Feld von 7x7 Blöcken. */
	private static boolean rocks(WorldGenLevel level, BlockPos.MutableBlockPos pos, SmoothNoise noise, int x, int z, int bed) {
		int cx = Math.floorDiv(x, ROCKS), cz = Math.floorDiv(z, ROCKS), top = bed;
		boolean moss = false;
		for (int i = cx - 1; i <= cx + 1; i++) for (int j = cz - 1; j <= cz + 1; j++) {
			RandomSource r = RandomSource.create(noise.seed() ^ i * 341873128712L ^ j * 132897987541L);
			r.nextInt();
			double px = (i + 0.2 + r.nextDouble() * 0.6) * ROCKS, pz = (j + 0.2 + r.nextDouble() * 0.6) * ROCKS, size = 0.9 + r.nextDouble() * 1.7, high = r.nextDouble() * 1.6 - 0.4;
			if (r.nextInt(3) == 0) continue;
			double d = Math.hypot(x + 0.5 - px, z + 0.5 - pz);
			if (d > size) continue;
			int y = WATER + (int) Math.round(high + Math.sqrt(size * size - d * d) * 0.8);
			if (y > top) {
				top = y;
				moss = r.nextInt(3) > 0;
			}
		}
		for (int y = bed + 1; y <= top; y++) level.setBlock(pos.set(x, y, z), (moss && y == top && noise.at(x, z, 3) > 0.4 ? Blocks.MOSSY_COBBLESTONE : noise.at(x + 90, z, 5) > 0.62 ? Blocks.ANDESITE : Blocks.STONE).defaultBlockState(), UPDATE);
		return top >= WATER;
	}

	/** Wie weit das Bett hier ausgeprägt ist, an den Ecken der 4x4-Felder. Null, wenn der Chunk den Biberfluss gar nicht berührt. */
	private static float[][] share(WorldGenLevel level, ChunkGenerator generator, int x0, int z0) {
		int n = 5 + EDGE * 2;
		boolean[][] here = new boolean[n][n], other = new boolean[n][n];
		boolean any = false;
		var resolver = generator.getBiomeSource().createUncachedResolver(level.getLevel().getChunkSource().randomState());
		for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
			var biome = resolver.getNoiseBiome((x0 >> 2) + i - EDGE, WATER >> 2, (z0 >> 2) + j - EDGE);
			any |= here[i][j] = biome.is(BeaverTags.BEAVER_RIVER);
			other[i][j] = !here[i][j] && (biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_OCEAN));
		}
		if (!any) return null;
		float[][] out = new float[5][5];
		for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) {
			double river = EDGE + 0.5, land = 2.5;
			for (int a = -EDGE; a <= EDGE; a++) for (int b = -EDGE; b <= EDGE; b++) {
				double d = Math.sqrt(a * a + b * b);
				if (other[i + EDGE + a][j + EDGE + b]) river = Math.min(river, d);
				else if (!here[i + EDGE + a][j + EDGE + b]) land = Math.min(land, d);
			}
			double t = Math.min(Math.clamp((river - 0.5) / EDGE, 0.0, 1.0), Math.clamp(land / 1.5, 0.0, 1.0));
			out[i][j] = (float) (t * t * (3 - 2 * t));
		}
		return out;
	}

	// ---------- Bewuchs ----------

	/** Schilfgürtel am Ufer, Muschelbänke am Grund, Seegras und ein paar Seerosen im ruhigen Wasser. */
	private static boolean plants(WorldGenLevel level, RandomSource random, int x0, int z0) {
		SmoothNoise noise = new SmoothNoise(level.getSeed() ^ 0xB1BE5L);
		for (int dx = 0; dx < 16; dx++) for (int dz = 0; dz < 16; dz++) {
			int x = x0 + dx, z = z0 + dz;
			int floor = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z), depth = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - floor;
			BlockPos at = new BlockPos(x, floor, z);
			if (floor < WATER - 9 || floor > WATER + 2 || !level.getBiome(at).is(BeaverTags.BEAVER_RIVER) || !level.getBlockState(at).is(depth > 0 ? Blocks.WATER : Blocks.AIR)) continue;
			double patch = noise.at(x + 3000, z, 13);
			BlockState below = level.getBlockState(at.below());
			if (depth <= 1 && patch > 0.52 && random.nextInt(5) < 3 && below.is(BeaverTags.REED_GROUND) && (depth == 1 || wet(level, at.below()))) {
				BlockState reeds = BeaverBlocks.REEDS.defaultBlockState();
				if (!level.getBlockState(at.above()).isAir()) continue;
				level.setBlock(at, reeds.setValue(ReedsBlock.WATERLOGGED, depth == 1), UPDATE);
				level.setBlock(at.above(), reeds.setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER), UPDATE);
			} else if (depth >= 2 && noise.at(x, z + 3000, 8) > 0.7 && random.nextInt(3) == 0 && below.isFaceSturdy(level, at.below(), Direction.UP)) {
				level.setBlock(at, BeaverBlocks.MUSSEL_BED.defaultBlockState().setValue(MusselBedBlock.MUSSELS, 1 + random.nextInt(4)), UPDATE);
			} else if (depth >= 2 && patch < 0.45 && random.nextInt(4) == 0 && !below.is(Blocks.CLAY) && below.isFaceSturdy(level, at.below(), Direction.UP)) {
				level.setBlock(at, Blocks.SEAGRASS.defaultBlockState(), UPDATE);
			} else if (depth >= 1 && depth <= 4 && patch > 0.42 && random.nextInt(9) == 0 && level.getBlockState(at.above(depth - 1)).is(Blocks.WATER)) {
				level.setBlock(at.above(depth), Blocks.LILY_PAD.defaultBlockState(), UPDATE);
			}
		}
		return true;
	}

	static boolean wet(WorldGenLevel level, BlockPos pos) {
		for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(pos.relative(d)).getFluidState().is(FluidTags.WATER)) return true;
		return false;
	}
}
