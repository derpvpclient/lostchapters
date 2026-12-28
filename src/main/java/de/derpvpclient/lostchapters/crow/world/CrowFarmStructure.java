package de.derpvpclient.lostchapters.crow.world;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.crow.entity.CrowEntities;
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

/** Verlassener Hof: Haus, Scheune, Brunnen und zwei Weizenfelder an einem Weg. Gebaut nach FarmPlan, Chunk für Chunk. */
public class CrowFarmStructure extends Structure {
	public static final MapCodec<CrowFarmStructure> CODEC = simpleCodec(CrowFarmStructure::new);
	public static StructureType<CrowFarmStructure> TYPE;
	public static StructurePieceType PIECE;
	private static final int FADE = 10;

	public CrowFarmStructure(StructureSettings settings) {
		super(settings);
	}

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("abandoned_farm"), () -> CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("abandoned_farm"), (StructurePieceType) (context, tag) -> new Farm(tag));
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ();
		int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE, sum = 0;
		for (int i = 0; i <= 8; i++) {
			double a = i * Math.PI / 4;
			int d = i == 8 ? 0 : FarmPlan.RADIUS;
			int y = context.chunkGenerator().getFirstOccupiedHeight(x + (int) (Math.cos(a) * d), z + (int) (Math.sin(a) * d), Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
			low = Math.min(low, y);
			high = Math.max(high, y);
			sum += y;
		}
		if (low < 62 || high - low > 11) return Optional.empty();
		int y = Math.round(sum / 9.0F);
		long seed = context.random().nextLong();
		return Optional.of(new GenerationStub(new BlockPos(x, y, z), builder -> builder.addPiece(new Farm(x, y, z, seed))));
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}

	static class Farm extends StructurePiece {
		private static final ResourceKey<LootTable> CHEST = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/abandoned_farm"));
		private final int cx, y, cz;
		private final long seed;

		Farm(int cx, int y, int cz, long seed) {
			super(PIECE, 0, new BoundingBox(cx - FarmPlan.RADIUS - FADE, y - 12, cz - FarmPlan.RADIUS - FADE, cx + FarmPlan.RADIUS + FADE, y + 16, cz + FarmPlan.RADIUS + FADE));
			this.cx = cx;
			this.y = y;
			this.cz = cz;
			this.seed = seed;
		}

		Farm(CompoundTag tag) {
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

		/** Hofplatz auf eine Höhe bringen, außen läuft er ins alte Gelände aus. Abstand als abgerundetes Quadrat, weil der Hof eckig ist. */
		private void level(WorldGenLevel level, BoundingBox bb) {
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (int x = bb.minX(); x <= bb.maxX(); x++) for (int z = bb.minZ(); z <= bb.maxZ(); z++) {
				double dx = Math.max(0, Math.abs(x - this.cx) - FarmPlan.RADIUS), dz = Math.max(0, Math.abs(z - this.cz) - FarmPlan.RADIUS);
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
			FarmPlan plan = FarmPlan.of(this.seed);
			BlockPos zero = new BlockPos(this.cx, this.y, this.cz);
			plan.blocks.forEach((p, state) -> {
				BlockPos at = p.offset(zero);
				if (!bb.isInside(at)) return;
				CrowFeature.setTree(level, at, state);
				if (state.getBlock() instanceof CrossCollisionBlock) level.getChunk(at).markPosForPostProcessing(at);
			});
			for (BlockPos p : plan.chests) {
				BlockPos at = p.offset(zero);
				if (bb.isInside(at) && level.getBlockEntity(at) instanceof RandomizableContainerBlockEntity c) c.setLootTable(CHEST, this.seed ^ p.asLong());
			}
			for (FarmPlan.Figure f : plan.figures) {
				BlockPos at = f.at().offset(zero);
				if (bb.isInside(at)) CrowFeature.spawn(level, f.living() ? CrowEntities.STRAWMAN : CrowEntities.SCARECROW, at, f.turn());
			}
			for (BlockPos p : plan.crows) if (bb.isInside(p.offset(zero))) CrowFeature.spawn(level, CrowEntities.CROW, p.offset(zero), random.nextInt(360));
		}
	}
}
