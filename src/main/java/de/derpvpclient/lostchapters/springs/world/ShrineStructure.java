package de.derpvpclient.lostchapters.springs.world;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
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

/** Kleiner Schrein im Bambustal. Gebaut nach ShrinePlan, Chunk für Chunk. */
public class ShrineStructure extends Structure {
	public static final MapCodec<ShrineStructure> CODEC = simpleCodec(ShrineStructure::new);
	public static StructureType<ShrineStructure> TYPE;
	public static StructurePieceType PIECE;
	private static final int FADE = 6;

	public ShrineStructure(StructureSettings settings) {
		super(settings);
	}

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("hot_spring_shrine"), () -> CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("hot_spring_shrine"), (StructurePieceType) (context, tag) -> new Shrine(tag));
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ();
		int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE, sum = 0;
		for (int i = 0; i <= 8; i++) {
			double a = i * Math.PI / 4;
			int d = i == 8 ? 0 : ShrinePlan.RADIUS;
			int y = context.chunkGenerator().getFirstOccupiedHeight(x + (int) (Math.cos(a) * d), z + (int) (Math.sin(a) * d), Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
			low = Math.min(low, y);
			high = Math.max(high, y);
			sum += y;
		}
		if (low < 62 || high - low > 7) return Optional.empty();
		int y = Math.round(sum / 9.0F);
		long seed = context.random().nextLong();
		return Optional.of(new GenerationStub(new BlockPos(x, y, z), builder -> builder.addPiece(new Shrine(x, y, z, seed))));
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}

	static class Shrine extends StructurePiece {
		private static final ResourceKey<LootTable> CHEST = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/hot_spring_shrine"));
		private final int cx, y, cz;
		private final long seed;

		Shrine(int cx, int y, int cz, long seed) {
			super(PIECE, 0, new BoundingBox(cx - ShrinePlan.RADIUS - FADE, y - 12, cz - ShrinePlan.RADIUS - FADE, cx + ShrinePlan.RADIUS + FADE, y + 16, cz + ShrinePlan.RADIUS + FADE));
			this.cx = cx;
			this.y = y;
			this.cz = cz;
			this.seed = seed;
		}

		Shrine(CompoundTag tag) {
			super(PIECE, tag);
			this.cx = tag.getIntOr("cx", 0);
			this.y = tag.getIntOr("y", 64);
			this.cz = tag.getIntOr("cz", 0);
			this.seed = tag.getLongOr("seed", 0L);
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			tag.putInt("cx", this.cx);
			tag.putInt("y", this.y);
			tag.putInt("cz", this.cz);
			tag.putLong("seed", this.seed);
		}

		/** Platz auf eine Höhe bringen, außen läuft er ins alte Gelände aus. Abstand als abgerundetes Quadrat. */
		private void level(WorldGenLevel level, BoundingBox bb) {
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (int x = bb.minX(); x <= bb.maxX(); x++) for (int z = bb.minZ(); z <= bb.maxZ(); z++) {
				double dx = Math.max(0, Math.abs(x - this.cx) - ShrinePlan.RADIUS), dz = Math.max(0, Math.abs(z - this.cz) - ShrinePlan.RADIUS);
				double t = Math.clamp(Math.sqrt(dx * dx + dz * dz) / FADE, 0.0, 1.0);
				if (t >= 1) continue;
				int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
				int want = (int) Math.round(this.y + (ground - this.y) * t * t * (3 - 2 * t));
				for (int y = want + 1; y <= Math.max(ground, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z)); y++) level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
				for (int y = Math.min(ground, want) - 2; y <= want; y++) level.setBlock(pos.set(x, y, z), (y == want ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox bb, ChunkPos chunk, BlockPos reference) {
			this.level(level, bb);
			ShrinePlan plan = ShrinePlan.of(this.seed);
			BlockPos zero = new BlockPos(this.cx, this.y, this.cz);
			plan.blocks.forEach((p, state) -> {
				BlockPos at = p.offset(zero);
				if (!bb.isInside(at)) return;
				level.setBlock(at, state, Block.UPDATE_CLIENTS);
				if (state.getBlock() instanceof CrossCollisionBlock) level.getChunk(at).markPosForPostProcessing(at);
			});
			for (BlockPos p : plan.chests) {
				BlockPos at = p.offset(zero);
				if (bb.isInside(at) && level.getBlockEntity(at) instanceof RandomizableContainerBlockEntity c) c.setLootTable(CHEST, this.seed ^ p.asLong());
			}
		}
	}
}
