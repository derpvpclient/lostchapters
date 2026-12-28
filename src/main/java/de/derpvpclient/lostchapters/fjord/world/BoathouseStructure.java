package de.derpvpclient.lostchapters.fjord.world;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.fjord.entity.FjordEntities;
import de.derpvpclient.lostchapters.fjord.entity.Longship;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/** Bootshaus am Ufer des Fjords. Gebaut nach BoathousePlan, manchmal liegt am Steg noch ein Langboot. */
public class BoathouseStructure extends Structure {
	public static final MapCodec<BoathouseStructure> CODEC = simpleCodec(BoathouseStructure::new);
	public static StructureType<BoathouseStructure> TYPE;
	public static StructurePieceType PIECE;
	private static final int REACH = 18;

	public BoathouseStructure(StructureSettings settings) {
		super(settings);
	}

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("boathouse"), () -> CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("boathouse"), (StructurePieceType) (context, tag) -> new Boathouse(tag));
	}

	private static int height(GenerationContext c, int x, int z) {
		return c.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState());
	}

	/** Billige Vorprüfung, denn Höhen auszurechnen ist teuer und die meisten Chunks liegen nicht am Fjord. */
	private static boolean fjord(GenerationContext c, int x, int z) {
		int sea = c.chunkGenerator().getSeaLevel();
		return c.couldStructureExistInColumn(x, z, sea, sea);
	}

	/** Sucht von der Chunkmitte aus in alle vier Richtungen das nächste Ufer, hinter dem es rasch tief wird. */
	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		int mx = context.chunkPos().getMiddleBlockX(), mz = context.chunkPos().getMiddleBlockZ(), sea = context.chunkGenerator().getSeaLevel();
		if (!fjord(context, mx, mz) && Direction.Plane.HORIZONTAL.stream().noneMatch(d -> fjord(context, mx + d.getStepX() * 20, mz + d.getStepZ() * 20))) return Optional.empty();
		if (height(context, mx, mz) < sea - 1) return Optional.empty();
		Direction first = Direction.from2DDataValue(context.random().nextInt(4));
		for (Direction water = first; ; ) {
			for (int k = 1; k <= 20; k++) {
				int x = mx + water.getStepX() * k, z = mz + water.getStepZ() * k;
				if (height(context, x, z) >= sea - 1) continue;
				if (this.fits(context, x, z, water, sea)) {
					Rotation turn = switch (water) {
						case WEST -> Rotation.CLOCKWISE_90;
						case NORTH -> Rotation.CLOCKWISE_180;
						case EAST -> Rotation.COUNTERCLOCKWISE_90;
						default -> Rotation.NONE;
					};
					long seed = context.random().nextLong();
					return Optional.of(new GenerationStub(new BlockPos(x, sea, z), builder -> builder.addPiece(new Boathouse(x, sea, z, turn, seed))));
				}
				break;
			}
			water = water.getClockWise();
			if (water == first) return Optional.empty();
		}
	}

	private boolean fits(GenerationContext c, int x, int z, Direction water, int sea) {
		Direction side = water.getClockWise();
		for (int s = -3; s <= 3; s += 3) {
			for (int back : new int[] {3, 6, 10}) {
				int h = height(c, x - water.getStepX() * back + side.getStepX() * s, z - water.getStepZ() * back + side.getStepZ() * s);
				if (h < sea - 3 || h > sea + 6) return false;
			}
		}
		for (int s : new int[] {0, 5}) for (int out : new int[] {5, 9, 13}) if (height(c, x + water.getStepX() * out - side.getStepX() * s, z + water.getStepZ() * out - side.getStepZ() * s) > sea - 4) return false;
		return true;
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}

	static class Boathouse extends StructurePiece {
		private static final ResourceKey<LootTable> CHEST = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/boathouse"));
		private final int cx, y, cz;
		private final Rotation turn;
		private final long seed;

		Boathouse(int cx, int y, int cz, Rotation turn, long seed) {
			super(PIECE, 0, new BoundingBox(cx - REACH, y - 34, cz - REACH, cx + REACH, y + 16, cz + REACH));
			this.cx = cx;
			this.y = y;
			this.cz = cz;
			this.turn = turn;
			this.seed = seed;
		}

		Boathouse(CompoundTag tag) {
			super(PIECE, tag);
			this.cx = tag.getIntOr("cx", 0);
			this.y = tag.getIntOr("y", 63);
			this.cz = tag.getIntOr("cz", 0);
			this.turn = Rotation.values()[Math.clamp(tag.getIntOr("turn", 0), 0, 3)];
			this.seed = tag.getLongOr("seed", 0L);
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			tag.putInt("cx", this.cx);
			tag.putInt("y", this.y);
			tag.putInt("cz", this.cz);
			tag.putInt("turn", this.turn.ordinal());
			tag.putLong("seed", this.seed);
		}

		/** Gräbt den Hang rund um die Hütte frei, nach außen steigt er in Stufen wieder an. */
		private void dig(WorldGenLevel level, BoundingBox bb, BlockPos zero) {
			Rotation back = this.turn == Rotation.CLOCKWISE_90 ? Rotation.COUNTERCLOCKWISE_90 : this.turn == Rotation.COUNTERCLOCKWISE_90 ? Rotation.CLOCKWISE_90 : this.turn;
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (int x = bb.minX(); x <= bb.maxX(); x++) for (int z = bb.minZ(); z <= bb.maxZ(); z++) {
				BlockPos p = new BlockPos(x - zero.getX(), 0, z - zero.getZ()).rotate(back);
				int dx = Math.max(0, Math.abs(p.getX()) - BoathousePlan.HALF - 1), dz = Math.max(0, Math.max(BoathousePlan.BACK - 1 - p.getZ(), p.getZ() - BoathousePlan.FRONT - 1)), d = Math.max(dx, dz);
				if (d > 4) continue;
				int top = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), want = this.y - 1 + d * 2;
				if (top - 1 <= want) continue;
				for (int y = want + 1; y < top; y++) level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
				if (level.getBlockState(pos.set(x, want, z)).is(BlockTags.SUBSTRATE_OVERWORLD)) level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox bb, ChunkPos chunk, BlockPos reference) {
			BlockPos zero = new BlockPos(this.cx, this.y, this.cz);
			this.dig(level, bb, zero);
			BoathousePlan plan = BoathousePlan.of(this.seed, this.turn);
			for (BlockPos p : plan.posts) {
				BlockPos.MutableBlockPos at = p.offset(zero).mutable();
				if (!bb.isInside(at)) continue;
				boolean wood = plan.blocks.get(p).is(Blocks.SPRUCE_LOG);
				for (at.move(Direction.DOWN); at.getY() > this.y - 34 && !level.getBlockState(at).isSolidRender(); at.move(Direction.DOWN)) level.setBlock(at, (wood ? Blocks.SPRUCE_LOG : Blocks.COBBLESTONE).defaultBlockState(), Block.UPDATE_CLIENTS);
			}
			plan.blocks.forEach((p, state) -> {
				BlockPos at = p.offset(zero);
				if (!bb.isInside(at)) return;
				level.setBlock(at, state, Block.UPDATE_CLIENTS);
				if (state.getBlock() instanceof CrossCollisionBlock) level.getChunk(at).markPosForPostProcessing(at);
			});
			BlockPos chest = plan.chest.offset(zero);
			if (bb.isInside(chest) && level.getBlockEntity(chest) instanceof RandomizableContainerBlockEntity c) c.setLootTable(CHEST, this.seed);
			BlockPos berth = plan.ship.offset(zero);
			if ((this.seed & 1) == 0 && bb.isInside(berth)) {
				Longship ship = FjordEntities.LONGSHIP.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
				if (ship == null) return;
				ship.setInitialPos(berth.getX() + 0.5, this.y - 0.5, berth.getZ() + 0.5);
				ship.setYRot(this.turn.rotate(Direction.SOUTH).toYRot());
				ship.sail(DyeColor.byId(RandomSource.create(this.seed).nextInt(16)));
				level.addFreshEntity(ship);
			}
		}
	}
}
