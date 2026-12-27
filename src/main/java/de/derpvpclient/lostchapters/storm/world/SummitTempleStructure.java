package de.derpvpclient.lostchapters.storm.world;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.storm.StormBlocks;
import de.derpvpclient.lostchapters.storm.StormEntities;
import de.derpvpclient.lostchapters.storm.block.ShrineDrumBlock;
import de.derpvpclient.lostchapters.storm.entity.TempleGuard;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Der Gipfeltempel: ein Berg aus Schiefer, um den sich der Pilgerpfad in zwei Windungen nach oben zieht.
 * Am Pfad stehen vier Schreine, oben liegt die offene Plattform mit der großen Donnertrommel.
 * Wie der Vulkan wird er Chunk für Chunk aus einer Formel gebaut. Wo er steht: tools/storm-worldgen.js.
 */
public class SummitTempleStructure extends Structure {
	public static final MapCodec<SummitTempleStructure> CODEC = simpleCodec(SummitTempleStructure::new);
	public static StructureType<SummitTempleStructure> TYPE;
	public static StructurePieceType PIECE;

	public SummitTempleStructure(Structure.StructureSettings settings) {
		super(settings);
	}

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("summit_temple"), () -> CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("summit_temple"), (StructurePieceType) (context, tag) -> new Piece(tag));
	}

	@Override
	public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
		int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ();
		int sum = 0, low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
		for (int i = 0; i <= 8; i++) {
			double a = i * Math.PI / 4;
			int r = i == 8 ? 0 : 48;
			int y = context.chunkGenerator().getFirstOccupiedHeight(x + (int) (Math.cos(a) * r), z + (int) (Math.sin(a) * r), Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
			sum += y;
			low = Math.min(low, y);
			high = Math.max(high, y);
		}
		// Nicht ins Meer und nicht an Steilwände, dort hinge der Fuß des Berges in der Luft.
		if (low < 62 || high - low > 45) return Optional.empty();
		int base = sum / 9;
		return Optional.of(new Structure.GenerationStub(new BlockPos(x, base, z), builder ->
			builder.addPiece(new Piece(x, base, z, 36 + context.random().nextInt(9), context.random().nextLong()))));
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}

	public static class Piece extends StructurePiece {
		private static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/summit_temple"));
		/** Halbmesser der Plattform und des Absatzes darunter, der Gestürzte auffängt. */
		private static final int PLATFORM = 15, LEDGE = 21;
		/** So viel höher als der Absatz liegt die Plattform. */
		private static final int WALL = 4;
		/** So tief reicht der Hang unter die Grundhöhe, falls das Gelände abfällt. */
		private static final int SKIRT = 24;
		private static final double PATH_WIDTH = 2.3;
		private static final double TURNS = 2;
		/** Stellen der vier Schreine auf dem Pfad (0 = unten, 1 = oben). Dort zeigt der Pfad genau in eine Himmelsrichtung. */
		private static final double[] SHRINES = {0.125, 0.375, 0.625, 0.875};

		private final int cx, cz, baseY, height;
		private final long seed;
		/** Halbmesser des Berges auf Grundhöhe. */
		private final int radius;
		private final SmoothNoise noise;

		Piece(int cx, int baseY, int cz, int height, long seed) {
			super(PIECE, 0, box(cx, baseY, cz, height));
			this.cx = cx;
			this.cz = cz;
			this.baseY = baseY;
			this.height = height;
			this.seed = seed;
			this.radius = footRadius(height);
			this.noise = new SmoothNoise(seed);
		}

		Piece(CompoundTag tag) {
			super(PIECE, tag);
			cx = tag.getIntOr("cx", 0);
			cz = tag.getIntOr("cz", 0);
			baseY = tag.getIntOr("y", 64);
			height = tag.getIntOr("h", 40);
			seed = tag.getLongOr("seed", 0L);
			radius = footRadius(height);
			noise = new SmoothNoise(seed);
		}

		private static int footRadius(int height) {
			return LEDGE + Math.round(height * 0.85F);
		}

		private static BoundingBox box(int cx, int baseY, int cz, int height) {
			int r = footRadius(height) + SKIRT;
			return new BoundingBox(cx - r, baseY - SKIRT - 8, cz - r, cx + r, baseY + height + WALL + 16, cz + r);
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			tag.putInt("cx", cx);
			tag.putInt("cz", cz);
			tag.putInt("y", baseY);
			tag.putInt("h", height);
			tag.putLong("seed", seed);
		}

		// ---------- Form ----------

		private double slope(double d) {
			return height * (radius - d) / (radius - LEDGE);
		}

		private double startAngle() {
			return (seed & 3) * Math.PI / 2;
		}

		private double pathRadius(double u) {
			return Mth.lerp(u, radius, LEDGE);
		}

		/** Stelle des Pfads, auf der (x, z) liegt, oder NaN. Kleiner als 0 ist der Auslauf am Fuß. */
		private double pathAt(double dx, double dz, double d) {
			double turn = (Math.atan2(dz, dx) - startAngle()) / Mth.TWO_PI;
			turn -= Math.floor(turn);
			for (int k = -1; k < TURNS; k++) {
				double u = (turn + k) / TURNS;
				if (u >= -0.3 && Math.abs(d - pathRadius(u)) <= PATH_WIDTH) return u;
			}
			return Double.NaN;
		}

		private Direction shrineSide(int i) {
			double a = startAngle() + SHRINES[i] * TURNS * Mth.TWO_PI;
			return Direction.getApproximateNearest(Math.cos(a), 0, Math.sin(a));
		}

		/** Nische hinter dem Pfad, in der der Schrein steht: welcher Schrein, oder -1. */
		private int nicheAt(int dx, int dz) {
			for (int i = 0; i < SHRINES.length; i++) {
				Direction out = shrineSide(i);
				int along = dx * out.getStepX() + dz * out.getStepZ(), across = dx * out.getStepZ() + dz * out.getStepX();
				int r = (int) pathRadius(SHRINES[i]);
				if (Math.abs(across) <= 2 && along >= r - 5 && along <= r) return i;
			}
			return -1;
		}

		private int shrineFloor(int i) {
			return baseY + Mth.floor(height * SHRINES[i]);
		}

		// ---------- Bauen ----------

		@Override
		public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random,
			BoundingBox chunkBB, ChunkPos chunkPos, BlockPos referencePos) {
			for (int x = Math.max(chunkBB.minX(), boundingBox.minX()); x <= Math.min(chunkBB.maxX(), boundingBox.maxX()); x++) {
				for (int z = Math.max(chunkBB.minZ(), boundingBox.minZ()); z <= Math.min(chunkBB.maxZ(), boundingBox.maxZ()); z++) column(level, x, z);
			}
			for (int i = 0; i < SHRINES.length; i++) shrine(level, chunkBB, i);
			temple(level, chunkBB, random);
		}

		private void column(WorldGenLevel level, int x, int z) {
			int dx = x - cx, dz = z - cz;
			double d = Math.sqrt(dx * dx + dz * dz);
			if (d > radius + SKIRT) return;
			int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
			double rough = (noise.at(x, z, 9) - 0.5) * 5 + (noise.at(x, z, 3.5) - 0.5) * 2.5;
			double h = slope(d) + rough;
			boolean carve = false, slab = false, built = false;
			double u = pathAt(dx, dz, d);
			int niche = nicheAt(dx, dz);
			if (d <= PLATFORM + 0.4) {
				h = height + WALL;
				carve = built = true;
			} else if (niche >= 0) {
				h = shrineFloor(niche) - baseY;
				carve = built = true;
			} else if (d <= LEDGE + 0.4) {
				h = height;
				carve = built = true;
			} else if (!Double.isNaN(u) && (u >= 0 || ground <= baseY + height * u + 3)) {
				double exact = height * u;
				h = Math.floor(exact);
				slab = exact - h >= 0.5;
				carve = built = true;
			} else {
				h = Math.min(h, height + 0.5);
			}
			int top = baseY + (int) Math.floor(h);
			if (!carve && top <= ground) return;
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			boolean steep = noise.at(x, z, 7) > 0.35 + 0.8 * (1 - Math.clamp(h / (height * 0.55), 0.0, 1.0));
			for (int y = Math.min(ground, top) - 2; y <= top; y++) {
				int depth = top - y;
				BlockState state;
				if (built) state = depth == 0 ? floor(x, z, d) : depth < WALL && d <= PLATFORM + 0.4 && d > PLATFORM - 1.5 ? StormBlocks.SCHIST_BRICKS.defaultBlockState() : rock(x, y, z);
				else if (steep) state = rock(x, y, z);
				else state = depth == 0 ? Blocks.GRASS_BLOCK.defaultBlockState() : depth < 3 ? Blocks.DIRT.defaultBlockState() : rock(x, y, z);
				level.setBlock(pos.set(x, y, z), state, Block.UPDATE_CLIENTS);
			}
			if (carve) for (int y = top + 1; y <= Math.max(ground + 1, top + 1); y++) level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
			if (slab) level.setBlock(pos.set(x, top + 1, z), StormBlocks.SCHIST_BRICK_SLAB.defaultBlockState(), Block.UPDATE_CLIENTS);
		}

		private BlockState rock(int x, int y, int z) {
			double v = noise.at(x * 2 + y, z * 2 - y, 4);
			return (v > 0.8 ? Blocks.TUFF : v < 0.16 ? Blocks.ANDESITE : StormBlocks.SCHIST).defaultBlockState();
		}

		private BlockState floor(int x, int z, double d) {
			if (d <= 5.4) return Blocks.DEEPSLATE_TILES.defaultBlockState();
			if (d <= 6.5 || d > PLATFORM - 0.6 && d <= PLATFORM + 0.4) return patina();
			if (d <= PLATFORM) return StormBlocks.SCHIST_BRICKS.defaultBlockState();
			// Absatz und Pfad sind vom Wetter mitgenommen.
			double v = noise.at(x, z, 2.5);
			return (v > 0.72 ? Blocks.GRAVEL : v < 0.22 ? Blocks.COARSE_DIRT : v < 0.32 ? StormBlocks.SCHIST : StormBlocks.SCHIST_BRICKS).defaultBlockState();
		}

		private static BlockState patina() {
			return Blocks.CUT_COPPER.weathering().oxidized().defaultBlockState();
		}

		private static BlockState rod() {
			return Blocks.LIGHTNING_ROD.weathering().oxidized().defaultBlockState();
		}

		private static void put(WorldGenLevel level, BoundingBox bb, int x, int y, int z, BlockState state) {
			BlockPos pos = new BlockPos(x, y, z);
			if (bb.isInside(pos)) level.setBlock(pos, state, Block.UPDATE_CLIENTS);
		}

		private void shrine(WorldGenLevel level, BoundingBox bb, int i) {
			Direction out = shrineSide(i);
			int r = (int) pathRadius(SHRINES[i]) - 4, y = shrineFloor(i);
			int x = cx + out.getStepX() * r, z = cz + out.getStepZ() * r;
			put(level, bb, x, y + 1, z, StormBlocks.CHISELED_SCHIST_BRICKS.defaultBlockState());
			put(level, bb, x, y + 2, z, StormBlocks.SHRINE_DRUMS[i].defaultBlockState().setValue(ShrineDrumBlock.FACING, out));
			put(level, bb, x, y + 3, z, patina());
			put(level, bb, x, y + 4, z, rod());
			for (int side : new int[] {-1, 1}) {
				int sx = x + out.getStepZ() * side, sz = z + out.getStepX() * side;
				put(level, bb, sx, y + 1, sz, StormBlocks.SCHIST_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, out.getOpposite()));
			}
		}

		private void temple(WorldGenLevel level, BoundingBox bb, RandomSource random) {
			int floor = baseY + height + WALL;
			BlockState bricks = StormBlocks.SCHIST_BRICKS.defaultBlockState();
			// Trommel auf einem niedrigen Sockel.
			for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) put(level, bb, cx + x, floor + 1, cz + z, StormBlocks.SCHIST_BRICK_SLAB.defaultBlockState());
			put(level, bb, cx, floor + 1, cz, StormBlocks.CHISELED_SCHIST_BRICKS.defaultBlockState());
			put(level, bb, cx, floor + 2, cz, StormBlocks.THUNDER_DRUM.defaultBlockState());
			// Acht Säulen mit Kapitellen aus Patina.
			for (int i = 0; i < 8; i++) {
				double a = Math.PI / 8 + i * Math.PI / 4;
				int x = cx + (int) Math.round(Math.cos(a) * 12), z = cz + (int) Math.round(Math.sin(a) * 12);
				for (Direction d : Direction.Plane.HORIZONTAL) {
					put(level, bb, x + d.getStepX(), floor + 1, z + d.getStepZ(), StormBlocks.SCHIST_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, d.getOpposite()));
					put(level, bb, x + d.getStepX(), floor + 10, z + d.getStepZ(), Blocks.CUT_COPPER_SLAB.weathering().oxidized().defaultBlockState());
				}
				for (int y = 1; y <= 9; y++) put(level, bb, x, floor + y, z, y == 4 ? StormBlocks.CHISELED_SCHIST_BRICKS.defaultBlockState() : bricks);
				put(level, bb, x, floor + 10, z, patina());
				put(level, bb, x, floor + 11, z, rod());
			}
			// Kupfermasten für den Kampf.
			for (int x : new int[] {-7, 7}) for (int z : new int[] {-7, 7}) {
				put(level, bb, cx + x, floor + 1, cz + z, patina());
				put(level, bb, cx + x, floor + 2, cz + z, rod());
			}
			// Treppe vom Absatz zur Plattform.
			for (int step = 0; step < WALL; step++) for (int z = -1; z <= 1; z++) {
				int x = cx + PLATFORM + WALL - step;
				for (int y = 1; y <= step; y++) put(level, bb, x, floor - WALL + y, cz + z, bricks);
				put(level, bb, x, floor - WALL + step + 1, cz + z, StormBlocks.SCHIST_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST));
			}
			// Brüstung am Absatz, mit Lücken und offen, wo der Pfad ankommt.
			for (int dx = -LEDGE; dx <= LEDGE; dx++) for (int dz = -LEDGE; dz <= LEDGE; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				double end = Mth.wrapDegrees((Math.atan2(dz, dx) - startAngle()) * Mth.RAD_TO_DEG);
				if (d > LEDGE + 0.4 || d <= LEDGE - 0.6 || Math.abs(end) < 26 || nicheAt(dx, dz) >= 0 || noise.at(cx + dx, cz + dz, 2) > 0.62) continue;
				put(level, bb, cx + dx, floor - WALL + 1, cz + dz, StormBlocks.SCHIST_BRICK_SLAB.defaultBlockState());
			}
			// Die Opfergabe liegt auf der Rückseite, wo nur sucht, wer einmal ganz herumgeht.
			createChest(level, bb, random, new BlockPos(cx - PLATFORM - 2, floor - WALL + 1, cz), LOOT, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
			guard(level, bb, cx, floor + 1, cz - 9);
			guard(level, bb, cx, floor + 1, cz + 9);
			guard(level, bb, cx - 9, floor + 1, cz);
			guard(level, bb, cx + 10, floor + 1, cz + 3);
		}

		private void guard(WorldGenLevel level, BoundingBox bb, int x, int y, int z) {
			BlockPos pos = new BlockPos(x, y, z);
			if (!bb.isInside(pos)) return;
			TempleGuard guard = StormEntities.TEMPLE_GUARD.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
			if (guard == null) return;
			float yaw = Direction.getApproximateNearest(x - cx, 0, z - cz).toYRot();
			guard.setPersistenceRequired();
			guard.snapTo(x + 0.5, y, z + 0.5, yaw, 0);
			guard.setYBodyRot(yaw);
			guard.setYHeadRot(yaw);
			guard.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
			level.addFreshEntityWithPassengers(guard);
		}
	}
}
