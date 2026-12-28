package de.derpvpclient.lostchapters.roots.world;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.roots.RootBlocks;
import de.derpvpclient.lostchapters.roots.entity.RootEntities;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/** Uralter Baum über den Wurzelhöhlen. Sein hohler Stamm führt hinunter in eine Halle. Gebaut nach AncientTree, Chunk für Chunk. */
public class AncientTreeStructure extends Structure {
	public static final MapCodec<AncientTreeStructure> CODEC = simpleCodec(AncientTreeStructure::new);
	public static StructureType<AncientTreeStructure> TYPE;
	public static StructurePieceType PIECE;

	public AncientTreeStructure(StructureSettings settings) {
		super(settings);
	}

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("ancient_tree"), () -> CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("ancient_tree"), (StructurePieceType) (context, tag) -> new Tree(tag));
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ();
		int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
		for (int i = 0; i <= 8; i++) {
			double a = i * Math.PI / 4;
			int d = i == 8 ? 0 : 7;
			int y = context.chunkGenerator().getFirstOccupiedHeight(x + (int) (Math.cos(a) * d), z + (int) (Math.sin(a) * d), Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
			low = Math.min(low, y);
			high = Math.max(high, y);
		}
		if (low < 63 || high - low > 9) return Optional.empty();
		int y = context.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
		int depth = 32 + context.random().nextInt(9);
		long seed = context.random().nextLong();
		// Der Ort zählt in der Halle: dort muss das Höhlen-Biom sein.
		return Optional.of(new GenerationStub(new BlockPos(x, y - depth, z), builder -> builder.addPiece(new Tree(x, y, z, depth, seed))));
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}

	static class Tree extends StructurePiece {
		private final int cx, y, cz, depth;
		private final long seed;
		private AncientTree plan;

		Tree(int cx, int y, int cz, int depth, long seed) {
			super(PIECE, 0, new BoundingBox(cx - AncientTree.RADIUS, y - depth - 12, cz - AncientTree.RADIUS, cx + AncientTree.RADIUS, y + AncientTree.TOP, cz + AncientTree.RADIUS));
			this.cx = cx;
			this.y = y;
			this.cz = cz;
			this.depth = depth;
			this.seed = seed;
		}

		Tree(CompoundTag tag) {
			super(PIECE, tag);
			this.cx = tag.getIntOr("cx", 0);
			this.y = tag.getIntOr("y", 64);
			this.cz = tag.getIntOr("cz", 0);
			this.depth = tag.getIntOr("depth", 34);
			this.seed = tag.getLongOr("seed", 0L);
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			tag.putInt("cx", this.cx);
			tag.putInt("y", this.y);
			tag.putInt("cz", this.cz);
			tag.putInt("depth", this.depth);
			tag.putLong("seed", this.seed);
		}

		private synchronized AncientTree plan() {
			if (this.plan == null) this.plan = new AncientTree(this.seed, this.depth);
			return this.plan;
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox bb, ChunkPos chunk, BlockPos reference) {
			AncientTree plan = this.plan();
			BlockPos zero = new BlockPos(this.cx, this.y, this.cz);
			plan.blocks.forEach((p, state) -> {
				BlockPos at = p.offset(zero);
				if (!bb.isInside(at) || at.getY() <= level.getMinY() + 5) return;
				BlockState old = level.getBlockState(at);
				if (old.is(BlockTags.FEATURES_CANNOT_REPLACE)) return;
				if (state.getBlock() instanceof LeavesBlock && !old.canBeReplaced()) return;
				level.setBlock(at, state, Block.UPDATE_CLIENTS);
				// Unter Stammfuß und Wurzeln am Hang den Boden auffüllen.
				if (p.getY() == -1 || p.getY() == 0 && Math.abs(p.getX()) <= 4 && Math.abs(p.getZ()) <= 4 && !state.isAir())
					for (BlockPos q = at.below(); q.getY() > at.getY() - 6 && level.getBlockState(q).canBeReplaced() && !plan.blocks.containsKey(q.subtract(zero)); q = q.below()) level.setBlock(q, RootBlocks.ROOT.wood.defaultBlockState(), Block.UPDATE_CLIENTS);
			});
			this.path(level, bb);
			for (BlockPos p : plan.hills) {
				BlockPos at = this.surface(level, p);
				if (bb.isInside(at) && level.getBlockState(at.below()).is(Blocks.GRASS_BLOCK) && level.getBlockState(at).canBeReplaced() && level.getFluidState(at).isEmpty()) level.setBlock(at, RootBlocks.MOLEHILL.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
			for (BlockPos p : plan.moles) if (bb.isInside(p.offset(zero))) spawn(level, RootEntities.MOLE, p.offset(zero), random);
			for (BlockPos p : plan.beetles) if (bb.isInside(p.offset(zero))) spawn(level, RootEntities.EMBER_BEETLE, p.offset(zero), random);
			for (BlockPos p : plan.spiders) if (bb.isInside(p.offset(zero))) spawn(level, RootEntities.ROOT_SPIDER, p.offset(zero), random);
		}

		private BlockPos surface(WorldGenLevel level, BlockPos p) {
			int x = p.getX() + this.cx, z = p.getZ() + this.cz;
			return level.hasChunk(x >> 4, z >> 4) ? new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z), z) : new BlockPos(x, level.getMinY() - 1, z);
		}

		/** Vor dem Eingang im Süden: Hang abtragen oder auffüllen, damit man hineinkommt. */
		private void path(WorldGenLevel level, BoundingBox bb) {
			for (int dx = -1; dx <= 2; dx++) for (int dz = 3; dz <= 10; dz++) {
				BlockPos at = new BlockPos(this.cx + dx, this.y, this.cz + dz);
				if (!bb.isInside(at) || dz < 5 && (dx < 0 || dx > 1)) continue;
				int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, at.getX(), at.getZ()) - 1, slope = Math.max(0, dz - 5);
				int want = Math.clamp(ground, this.y - slope, this.y + slope);
				for (int h = want + 1; h <= Math.max(ground, want + 3); h++) level.setBlock(at.atY(h), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
				for (int h = Math.min(ground, want); h <= want; h++) level.setBlock(at.atY(h), (h == want ? dz < 5 ? RootBlocks.HUMUS : Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}

		private static void spawn(WorldGenLevel level, EntityType<? extends Mob> type, BlockPos at, RandomSource random) {
			Entity entity = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
			if (!(entity instanceof Mob mob)) return;
			mob.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, random.nextInt(360), 0.0F);
			mob.setPersistenceRequired();
			mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.STRUCTURE, null);
			level.addFreshEntityWithPassengers(mob);
		}
	}
}
