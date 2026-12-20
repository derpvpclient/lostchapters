package de.derpvpclient.lostchapters.volcano;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/**
 * Der Vulkan: ein Kegel aus Basalt und Asche mit Lava im Krater und Lavaströmen an den Hängen.
 * Er ist zu groß für eine Vorlage, darum baut ihn ein eigenes Bauwerk Chunk für Chunk aus einer Formel.
 * Wo er steht, sagt data/lostchapters/worldgen/structure/volcano.json (tools/volcano-worldgen.js).
 */
public class VolcanoStructure extends Structure {
	public static final MapCodec<VolcanoStructure> CODEC = simpleCodec(VolcanoStructure::new);
	public static StructureType<VolcanoStructure> TYPE;
	public static StructurePieceType PIECE;

	public VolcanoStructure(Structure.StructureSettings settings) {
		super(settings);
	}

	static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("volcano"), () -> CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("volcano"), (StructurePieceType) (context, tag) -> new Piece(tag));
	}

	@Override
	public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
		return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, builder -> {
			ChunkPos chunk = context.chunkPos();
			int x = chunk.getMiddleBlockX(), z = chunk.getMiddleBlockZ();
			int y = Math.max(62, context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState()));
			RandomSource random = context.random();
			int radius = 34 + random.nextInt(19);
			int height = 36 + random.nextInt(21);
			builder.addPiece(new Piece(x, y, z, radius, height, random.nextLong()));
		});
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}

	public static class Piece extends StructurePiece {
		private final int cx, cz, baseY, radius, height;
		private final long seed;

		Piece(int cx, int baseY, int cz, int radius, int height, long seed) {
			super(PIECE, 0, new BoundingBox(cx - radius, baseY - 24, cz - radius, cx + radius, baseY + height + 2, cz + radius));
			this.cx = cx;
			this.cz = cz;
			this.baseY = baseY;
			this.radius = radius;
			this.height = height;
			this.seed = seed;
		}

		Piece(CompoundTag tag) {
			super(PIECE, tag);
			cx = tag.getIntOr("cx", 0);
			cz = tag.getIntOr("cz", 0);
			baseY = tag.getIntOr("y", 64);
			radius = tag.getIntOr("r", 40);
			height = tag.getIntOr("h", 40);
			seed = tag.getLongOr("seed", 0L);
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			tag.putInt("cx", cx);
			tag.putInt("cz", cz);
			tag.putInt("y", baseY);
			tag.putInt("r", radius);
			tag.putInt("h", height);
			tag.putLong("seed", seed);
		}

		/** Oberkante des Kegels über (x, z), relativ zur Grundhöhe; negativ = kein Kegel. */
		double surface(int x, int z) {
			double d = Math.sqrt((double) (x - cx) * (x - cx) + (double) (z - cz) * (z - cz));
			double bumpy = d + 5.0 * (noise(x, z, 11.0) - 0.5) + 3.0 * (noise(x, z, 5.0) - 0.5);
			if (bumpy >= radius) return -1.0;
			double t = 1.0 - bumpy / radius;
			double h = height * Math.pow(t, 1.6) + 2.0 * (noise(x, z, 4.0) - 0.5) * t;
			double crater = radius * 0.2;
			// Schüssel im Gipfel: Boden liegt craterDepth unter dem Rand.
			if (d < crater) h = rim() - craterDepth() * (1.0 - (d / crater) * (d / crater));
			return h;
		}

		double rim() {
			return height * Math.pow(0.8, 1.6);
		}

		int craterDepth() {
			return 6 + (int) (seed & 3);
		}

		/** Ist (x, z) Teil eines Lavastroms? Drei bis vier Ströme laufen vom Krater den Hang hinab. */
		boolean inStream(int x, int z) {
			double d = Math.sqrt((double) (x - cx) * (x - cx) + (double) (z - cz) * (z - cz));
			if (d < radius * 0.22) return false;
			double angle = Math.atan2(z - cz, x - cx);
			int streams = 3 + (int) ((seed >>> 8) & 1);
			for (int i = 0; i < streams; i++) {
				double a = ((seed >>> (12 + i * 7)) & 127) / 127.0 * Mth.TWO_PI + Math.sin(d / 7.0 + i) * 0.12;
				double length = radius * (0.55 + ((seed >>> (40 + i * 5)) & 15) / 15.0 * 0.35);
				double diff = Math.abs(Mth.wrapDegrees((angle - a) * Mth.RAD_TO_DEG)) * Mth.DEG_TO_RAD;
				if (d < length && diff * d < 1.1) return true;
			}
			return false;
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator, RandomSource random,
			BoundingBox chunkBB, ChunkPos chunkPos, BlockPos referencePos) {
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			BlockState basalt = Blocks.BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, net.minecraft.core.Direction.Axis.Y);
			BlockState ash = VolcanoBlocks.VOLCANIC_ASH.defaultBlockState();
			double crater = radius * 0.2;
			int lavaTop = baseY + (int) rim() - 2;
			for (int x = chunkBB.minX(); x <= chunkBB.maxX(); x++) {
				for (int z = chunkBB.minZ(); z <= chunkBB.maxZ(); z++) {
					double h = surface(x, z);
					if (h < 0) continue;
					int top = baseY + (int) Math.round(h);
					int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
					double d = Math.sqrt((double) (x - cx) * (x - cx) + (double) (z - cz) * (z - cz));
					boolean stream = inStream(x, z);
					boolean steep = Math.abs(surface(x + 1, z) - surface(x - 1, z)) + Math.abs(surface(x, z + 1) - surface(x, z - 1)) > 3.2;
					double patch = noise(x, z, 6.0);
					for (int y = Math.min(ground, top) - 3; y <= top; y++) {
						pos.set(x, y, z);
						if (y <= ground && !level.getBlockState(pos).isAir() && !level.getBlockState(pos).liquid()) continue;
						int depth = top - y;
						BlockState s;
						if (depth == 0) {
							if (d < crater + 2.5) s = patch > 0.45 ? Blocks.MAGMA_BLOCK.defaultBlockState() : basalt;
							// Lavaströme als glühende Magmabahnen: echte Lava würde den ganzen Hang fluten.
							else if (stream) s = Blocks.MAGMA_BLOCK.defaultBlockState();
							else if (steep || patch > 0.72) s = basalt;
							else if (patch < 0.18) s = VolcanoBlocks.PUMICE.defaultBlockState();
							else s = ash;
						} else if (depth == 1 && stream) {
							s = Blocks.MAGMA_BLOCK.defaultBlockState();
						} else if (depth < 3 && !steep && patch >= 0.18 && patch <= 0.72 && d >= crater + 2.5) {
							s = ash;
						} else {
							s = noise(x * 3 + y, z * 3 - y, 3.0) > 0.85 ? Blocks.TUFF.defaultBlockState() : basalt;
						}
						level.setBlock(pos, s, 2);
					}
					// Lava im Krater.
					if (d < crater - 0.5) {
						for (int y = top + 1; y <= lavaTop; y++) level.setBlock(pos.set(x, y, z), Blocks.LAVA.defaultBlockState(), 2);
					}
				}
			}
		}

		/** Glatter Wert zwischen 0 und 1, gleich für alle Chunks. */
		private double noise(double x, double z, double scale) {
			double fx = x / scale, fz = z / scale;
			int ix = Mth.floor(fx), iz = Mth.floor(fz);
			double tx = smooth(fx - ix), tz = smooth(fz - iz);
			double a = hash(ix, iz), b = hash(ix + 1, iz), c = hash(ix, iz + 1), e = hash(ix + 1, iz + 1);
			return Mth.lerp(tz, Mth.lerp(tx, a, b), Mth.lerp(tx, c, e));
		}

		private static double smooth(double t) {
			return t * t * (3 - 2 * t);
		}

		private double hash(int x, int z) {
			long h = seed ^ (x * 0x9E3779B97F4A7C15L) ^ (z * 0xC2B2AE3D27D4EB4FL);
			h ^= h >>> 31;
			h *= 0xBF58476D1CE4E5B9L;
			h ^= h >>> 29;
			return (h >>> 11) * 0x1.0p-53;
		}
	}
}
