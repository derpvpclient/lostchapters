package de.derpvpclient.lostchapters.deadsea.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks;
import de.derpvpclient.lostchapters.deadsea.DeadSeaTags;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Alles, was auf dem Grund des toten Meers steht: Laugenbecken, Kristallnadeln, Gerippe, Korallenbäume und Bögen. */
public record DeadSeaFeature(Kind kind) implements Feature {
	public static final MapCodec<DeadSeaFeature> CODEC = Kind.CODEC.fieldOf("kind").xmap(DeadSeaFeature::new, DeadSeaFeature::kind);

	public enum Kind implements StringRepresentable {
		POOL("pool"), SPIRE("spire"), RIBS("ribs"), ARCH("arch"), TREE("tree"), CRYSTALS("crystals"), SPROUTS("sprouts"), CEILING("ceiling");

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

	private static final int SCAN_TOP = 66, UPDATE = 2;

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("dead_sea"), CODEC);
	}

	@Override
	public MapCodec<DeadSeaFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		// Aus einem Setzling gewachsen: genau hier. Bei der Weltgenerierung liegt der Startpunkt ganz unten, der Boden wird gesucht.
		if (this.kind == Kind.TREE && origin.getY() > level.getMinY() + 1) return tree(level, random, origin, false);
		if (this.kind == Kind.CEILING) return ceiling(level, random, origin);
		if (insideStructure(level, origin)) return false;
		int floor = floor(level, origin.getX(), origin.getZ());
		if (floor < 0) return false;
		BlockPos ground = origin.atY(floor);
		return switch (this.kind) {
			case POOL -> pool(level, random, ground);
			case SPIRE -> spire(level, random, ground);
			case RIBS -> ribs(level, random, ground);
			case ARCH -> arch(level, random, ground);
			case CRYSTALS -> crystals(level, random, ground);
			case SPROUTS -> sprouts(level, random, ground);
			default -> tree(level, random, ground.above(), true);
		};
	}

	/** Bauwerke des toten Meers bleiben frei. */
	private static boolean insideStructure(WorldGenLevel level, BlockPos pos) {
		return level.getChunk(pos).getAllReferences().entrySet().stream().anyMatch(e -> e.getKey() instanceof DeadSeaStructure && !e.getValue().isEmpty());
	}

	/** Höhe des obersten Meeresbodens unter der Halle, -1 ohne. */
	private static int floor(WorldGenLevel level, int x, int z) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, SCAN_TOP, z);
		if (!level.getBlockState(pos).isAir()) return -1;
		for (int y = SCAN_TOP; y > 32; y--) {
			BlockState s = level.getBlockState(pos.setY(y));
			if (!s.isAir()) return s.is(DeadSeaTags.SEABED) ? y : -1;
		}
		return -1;
	}

	private static boolean set(WorldGenLevel level, BlockPos pos, BlockState state) {
		BlockState old = level.getBlockState(pos);
		if (!old.isAir() && !old.canBeReplaced() && !old.is(DeadSeaTags.SEABED)) return false;
		level.setBlock(pos, state, UPDATE);
		return true;
	}

	/** Flaches Becken in Form von drei überlappenden Kreisen, die Lauge steht so hoch wie die niedrigste Stelle am Rand. */
	private static boolean pool(WorldGenLevel level, RandomSource random, BlockPos ground) {
		double[][] blobs = new double[3][];
		double turn = random.nextDouble() * Mth.TWO_PI;
		for (int i = 0; i < 3; i++) {
			double r = 2.4 + random.nextDouble() * 2.8, off = i == 0 ? 0 : 2.0 + random.nextDouble() * 2.5, a = turn + i * 2.4;
			blobs[i] = new double[] {Math.cos(a) * off, Math.sin(a) * off, r};
		}
		Map<BlockPos, Double> inside = new HashMap<>();
		int surface = Integer.MAX_VALUE;
		for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) {
			double deep = -9;
			for (double[] b : blobs) deep = Math.max(deep, b[2] - Math.hypot(x - b[0], z - b[1]));
			if (deep < -1.5) continue;
			int y = floor(level, ground.getX() + x, ground.getZ() + z);
			if (y < 0 || Math.abs(y - ground.getY()) > 3) return false;
			surface = Math.min(surface, y);
			if (deep > 0) inside.put(new BlockPos(ground.getX() + x, y, ground.getZ() + z), deep);
		}
		if (surface < 34) return false;
		BlockState brine = DeadSeaBlocks.BRINE.defaultBlockState(), salt = DeadSeaBlocks.SALT_BLOCK.defaultBlockState();
		for (var e : inside.entrySet()) {
			BlockPos top = e.getKey();
			int depth = 1 + (int) Math.min(3, e.getValue() * 0.8);
			for (int y = top.getY(); y > surface; y--) level.setBlock(top.atY(y), Blocks.AIR.defaultBlockState(), UPDATE);
			for (int y = surface; y > surface - depth; y--) level.setBlock(top.atY(y), brine, UPDATE);
			level.setBlock(top.atY(surface - depth), salt, UPDATE);
		}
		// Salzrand mit einzelnen Kristallen.
		for (BlockPos p : inside.keySet()) for (Direction d : Direction.Plane.HORIZONTAL) {
			BlockPos rim = p.relative(d).atY(surface);
			if (!level.getBlockState(rim).is(DeadSeaTags.SEABED)) continue;
			level.setBlock(rim, salt, UPDATE);
			if (random.nextInt(11) == 0) crystal(level, rim.above(), Direction.UP);
		}
		return true;
	}

	private static void crystal(WorldGenLevel level, BlockPos pos, Direction facing) {
		BlockState state = DeadSeaBlocks.SALT_CRYSTAL.defaultBlockState().setValue(net.minecraft.world.level.block.AbstractCrystalClusterBlock.FACING, facing);
		if (level.getBlockState(pos).isAir() && state.canSurvive(level, pos)) level.setBlock(pos, state, UPDATE);
	}

	/** Gruppe schräger Kristallnadeln, die mittlere am höchsten. */
	private static boolean spire(WorldGenLevel level, RandomSource random, BlockPos ground) {
		int needles = 1 + random.nextInt(3);
		double turn = random.nextDouble() * Mth.TWO_PI;
		for (int n = 0; n < needles; n++) {
			double a = turn + n * 2.2, lean = 0.12 + random.nextDouble() * 0.16;
			int height = n == 0 ? 7 + random.nextInt(8) : 3 + random.nextInt(4);
			double wide = n == 0 ? 1.7 + height * 0.05 : 1.2;
			double x0 = ground.getX() + 0.5 + (n == 0 ? 0 : Math.cos(a) * 2.4), z0 = ground.getZ() + 0.5 + (n == 0 ? 0 : Math.sin(a) * 2.4);
			for (int y = -2; y <= height; y++) {
				double r = wide * (1 - Math.max(0, y) / (height + 0.6)), cx = x0 + Math.cos(a) * lean * y, cz = z0 + Math.sin(a) * lean * y;
				for (int x = Mth.floor(cx - r); x <= Mth.floor(cx + r); x++) for (int z = Mth.floor(cz - r); z <= Mth.floor(cz + r); z++) {
					double d = Math.abs(x + 0.5 - cx) + Math.abs(z + 0.5 - cz);
					if (d > r + 0.35) continue;
					BlockPos p = new BlockPos(x, ground.getY() + y, z);
					// Unten milchiges Salz, nach oben klarer Kristall.
					set(level, p, (y < height * 0.3 && random.nextInt(3) > 0 ? DeadSeaBlocks.SALT_BLOCK : DeadSeaBlocks.SALT_CRYSTAL_BLOCK).defaultBlockState());
				}
			}
			BlockPos tip = BlockPos.containing(x0 + Math.cos(a) * lean * height, ground.getY() + height + 1, z0 + Math.sin(a) * lean * height);
			crystal(level, tip, Direction.UP);
		}
		scatterCrystals(level, random, ground, 5, 8);
		return true;
	}

	private static void scatterCrystals(WorldGenLevel level, RandomSource random, BlockPos ground, int radius, int count) {
		for (int i = 0; i < count; i++) {
			int x = ground.getX() + random.nextInt(radius * 2 + 1) - radius, z = ground.getZ() + random.nextInt(radius * 2 + 1) - radius;
			int y = floor(level, x, z);
			if (y > 0) crystal(level, new BlockPos(x, y + 1, z), Direction.UP);
		}
	}

	private static boolean crystals(WorldGenLevel level, RandomSource random, BlockPos ground) {
		scatterCrystals(level, random, ground, 3, 3 + random.nextInt(5));
		if (random.nextInt(3) == 0) set(level, ground.above(), DeadSeaBlocks.SALT_CRYSTAL_BLOCK.defaultBlockState());
		return true;
	}

	/** Halb versunkener Brustkorb eines Wals: gebogene Rippenpaare mit Rückgrat. */
	private static boolean ribs(WorldGenLevel level, RandomSource random, BlockPos ground) {
		Direction along = Direction.Plane.HORIZONTAL.getRandomDirection(random), side = along.getClockWise();
		int pairs = 3 + random.nextInt(3);
		for (int i = 0; i < pairs; i++) {
			int height = 6 - Math.abs(i - pairs / 2);
			BlockPos base = ground.relative(along, i * 3 - pairs * 3 / 2);
			for (int s = -1; s <= 1; s += 2) {
				if (random.nextInt(6) == 0) continue;
				BlockPos last = null;
				for (int step = 0; step <= height * 4; step++) {
					double t = step / (height * 4.0);
					int out = (int) Math.round(Math.sin(t * 2.5 + 0.5) * (height * 0.75)), up = (int) Math.round(t * height);
					BlockPos p = base.relative(side, s * out).above(up);
					if (p.equals(last)) continue;
					last = p;
					BlockState bone = Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, t > 0.7 ? side.getAxis() : Direction.Axis.Y);
					set(level, p, bone);
					if (step == 0) for (int d = 1; d <= 3; d++) set(level, p.below(d), bone);
				}
			}
		}
		for (int i = -2; i <= pairs * 3; i++) if (random.nextInt(7) > 0) {
			BlockPos p = ground.relative(along, i - pairs * 3 / 2);
			int y = floor(level, p.getX(), p.getZ());
			if (y > 0) level.setBlock(p.atY(y), Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, along.getAxis()), UPDATE);
		}
		scatterCrystals(level, random, ground, 5, 6);
		return true;
	}

	/** Verwitterter Riffbogen. */
	private static boolean arch(WorldGenLevel level, RandomSource random, BlockPos ground) {
		double turn = random.nextDouble() * Math.PI, dx = Math.cos(turn), dz = Math.sin(turn);
		double half = 4 + random.nextInt(4), high = 4 + random.nextInt(5);
		BlockState rock = DeadSeaBlocks.REEF_ROCK.defaultBlockState();
		for (double t = 0; t <= 1; t += 0.03) {
			double a = Math.PI * t, r = 1.7 - Math.sin(a) * 0.7;
			double cx = ground.getX() + 0.5 - Math.cos(a) * half * dx, cz = ground.getZ() + 0.5 - Math.cos(a) * half * dz, cy = ground.getY() - 0.5 + Math.sin(a) * high;
			for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(cx - r, cy - r, cz - r), BlockPos.containing(cx + r, cy + r, cz + r)))
				if (p.distToCenterSqr(cx, cy, cz) < r * r) set(level, p, rock);
		}
		// Polypen und Kristalle unter und auf dem Bogen.
		for (int i = 0; i < 10; i++) {
			double a = Math.PI * random.nextDouble();
			BlockPos p = BlockPos.containing(ground.getX() + 0.5 - Math.cos(a) * half * dx, ground.getY() + 1 + Math.sin(a) * high, ground.getZ() + 0.5 - Math.cos(a) * half * dz);
			while (!level.getBlockState(p).isAir() && p.getY() < SCAN_TOP) p = p.above();
			if (level.getBlockState(p.below()).is(DeadSeaBlocks.REEF_ROCK)) {
				if (random.nextBoolean()) level.setBlock(p, DeadSeaBlocks.REEF_POLYPS.defaultBlockState(), UPDATE);
				else crystal(level, p, Direction.UP);
			}
		}
		return true;
	}

	/** Korallenbaum: kurzer Stamm, drei bis fünf Arme, die erst nach außen und dann nach oben wachsen, jeder mit einem Polypenkissen. */
	private static boolean tree(WorldGenLevel level, RandomSource random, BlockPos at, boolean natural) {
		int trunk = 2 + random.nextInt(3), arms = 3 + random.nextInt(3);
		if (!level.getBlockState(at.below()).is(DeadSeaTags.SEABED) && natural) return false;
		if (at.getY() + trunk + 9 > level.getMinY() + 126 && level.dimensionType().hasCeiling()) return false;
		for (int y = 1; y <= trunk + 4; y++) if (!level.getBlockState(at.above(y)).isAir()) return false;
		BlockState log = DeadSeaBlocks.REEFWOOD.log.defaultBlockState();
		for (int y = 0; y <= trunk; y++) put(level, at.above(y), log);
		int tall = trunk + 3 + random.nextInt(3);
		for (int y = trunk; y < tall; y++) put(level, at.above(y), log);
		cushion(level, random, at.above(tall), 1 + random.nextInt(2));
		int first = random.nextInt(4);
		for (int i = 0; i < arms; i++) {
			Direction d = Direction.from2DDataValue(first + i);
			BlockPos p = at.above(i < 4 ? trunk - random.nextInt(2) + i % 2 : trunk + 2);
			int out = 2 + random.nextInt(2), up = 1 + random.nextInt(4);
			for (int s = 1; s <= out; s++) put(level, p = p.relative(d), log.setValue(RotatedPillarBlock.AXIS, d.getAxis()));
			// Knick zur Seite, damit der Baum nicht wie ein Kreuz aussieht.
			if (random.nextBoolean()) put(level, p = p.relative(random.nextBoolean() ? d.getClockWise() : d.getCounterClockWise()), log.setValue(RotatedPillarBlock.AXIS, d.getClockWise().getAxis()));
			for (int s = 1; s <= up; s++) put(level, p = p.above(), log);
			cushion(level, random, p.above(), random.nextInt(3) == 0 ? 2 : 1);
		}
		return true;
	}

	private static void put(WorldGenLevel level, BlockPos pos, BlockState state) {
		BlockState old = level.getBlockState(pos);
		if (old.isAir() || old.canBeReplaced() || old.is(DeadSeaBlocks.REEF_POLYPS) || old.is(DeadSeaBlocks.REEF_SPROUT)) level.setBlock(pos, state, 3);
	}

	private static void cushion(WorldGenLevel level, RandomSource random, BlockPos c, int r) {
		BlockState cap = DeadSeaBlocks.REEF_POLYPS.defaultBlockState();
		for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
			if (Math.abs(x) == r && Math.abs(z) == r && (r > 1 || random.nextBoolean())) continue;
			BlockPos p = c.offset(x, 0, z);
			if (level.getBlockState(p).isAir()) level.setBlock(p, cap, 3);
			if (r > 1 && Math.abs(x) + Math.abs(z) <= 1 && level.getBlockState(p.above()).isAir()) level.setBlock(p.above(), cap, 3);
		}
	}

	private static boolean sprouts(WorldGenLevel level, RandomSource random, BlockPos ground) {
		for (int i = 0; i < 6; i++) {
			int x = ground.getX() + random.nextInt(7) - 3, z = ground.getZ() + random.nextInt(7) - 3, y = floor(level, x, z);
			if (y < 0 || !level.getBlockState(new BlockPos(x, y + 1, z)).isAir()) continue;
			level.setBlock(new BlockPos(x, y + 1, z), (random.nextInt(5) == 0 ? DeadSeaBlocks.REEF_POLYPS : DeadSeaBlocks.REEF_SPROUT).defaultBlockState(), UPDATE);
		}
		return true;
	}

	/** Salzzapfen mit leuchtenden Kristallen unter der Decke. */
	private static boolean ceiling(WorldGenLevel level, RandomSource random, BlockPos origin) {
		BlockPos.MutableBlockPos pos = origin.atY(70).mutable();
		if (!level.getBlockState(pos).isAir()) return false;
		while (pos.getY() < 120 && level.getBlockState(pos).isAir()) pos.move(Direction.UP);
		if (pos.getY() >= 120) return false;
		BlockPos roof = pos.immutable();
		int length = 2 + random.nextInt(5);
		for (int y = -1; y <= length; y++) {
			double r = 1.8 * (1 - Math.max(0, y) / (length + 0.5));
			for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
				if (Math.abs(x) + Math.abs(z) > r + 0.3) continue;
				BlockPos p = roof.offset(x, -y, z);
				BlockState old = level.getBlockState(p);
				if (old.isAir() || old.is(Blocks.NETHERRACK)) level.setBlock(p, (y > length / 2 ? DeadSeaBlocks.SALT_CRYSTAL_BLOCK : DeadSeaBlocks.SALT_BLOCK).defaultBlockState(), UPDATE);
			}
		}
		crystal(level, roof.below(length + 1), Direction.DOWN);
		return true;
	}
}
