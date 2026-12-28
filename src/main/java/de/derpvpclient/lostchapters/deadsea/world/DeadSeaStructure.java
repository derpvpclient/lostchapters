package de.derpvpclient.lostchapters.deadsea.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.deadsea.DeadSeaBlocks;
import de.derpvpclient.lostchapters.deadsea.DeadSeaEntities;
import de.derpvpclient.lostchapters.deadsea.entity.PickledPiglin;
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
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Die drei Orte des toten Meers: ein Hafen, dem das Meer abhandengekommen ist, das große Gerippe mit dem versteinerten Herzen und ein Salzwerk der Piglins.
 * Alle werden Chunk für Chunk aus Formeln gebaut. Wo sie stehen: tools/deadsea-worldgen.js.
 */
public class DeadSeaStructure extends Structure {
	public enum Kind implements StringRepresentable {
		HARBOR("harbor", 30), CARCASS("carcass", 40), SALTWORKS("saltworks", 24);

		static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
		final String name;
		/** Halbmesser des Bauplatzes. */
		final int reach;

		Kind(String name, int reach) {
			this.name = name;
			this.reach = reach;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}

	public static final MapCodec<DeadSeaStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i), Kind.CODEC.fieldOf("kind").forGetter(s -> s.kind)).apply(i, DeadSeaStructure::new));
	public static StructureType<DeadSeaStructure> TYPE;
	public static StructurePieceType PIECE;
	private final Kind kind;

	public DeadSeaStructure(StructureSettings settings, Kind kind) {
		super(settings);
		this.kind = kind;
	}

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("dead_sea"), () -> CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("dead_sea"), (StructurePieceType) (context, tag) -> new Piece(tag));
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}

	/** Erste Luft über dem Meeresboden, -1 ohne Halle. */
	private static int floor(GenerationContext context, int x, int z) {
		NoiseColumn column = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
		if (!column.isEmpty(66)) return -1;
		for (int y = 65; y > 32; y--) if (!column.isEmpty(y)) return column.isSolid(y) ? y + 1 : -1;
		return -1;
	}

	/** Nur mitten im Meer, wo der Boden ringsum fast eben ist. */
	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ(), sum = 0, low = 999, high = 0;
		for (int i = 0; i <= 8; i++) {
			double a = i * Math.PI / 4;
			int r = i == 8 ? 0 : this.kind.reach - 6, px = x + (int) (Math.cos(a) * r), pz = z + (int) (Math.sin(a) * r), y = floor(context, px, pz);
			if (y < 0 || !context.couldStructureExistInColumn(px, pz, y, y)) return Optional.empty();
			sum += y;
			low = Math.min(low, y);
			high = Math.max(high, y);
		}
		if (high - low > 9) return Optional.empty();
		int base = Math.round(sum / 9.0F), turn = context.random().nextInt(4);
		long seed = context.random().nextLong();
		return Optional.of(new GenerationStub(new BlockPos(x, base, z), builder -> builder.addPiece(new Piece(this.kind, x, base, z, turn, seed))));
	}

	/** Gebaut wird in eigenen Koordinaten um die Mitte (y 0 = erste Luft über dem Boden), dann gedreht. */
	public static class Piece extends StructurePiece {
		private static final int EDGE = 7;
		private final Kind kind;
		private final int cx, cy, cz, turn;
		private final long seed;
		private WorldGenLevel level;
		private BoundingBox bounds;
		private RandomSource random;

		Piece(Kind kind, int cx, int cy, int cz, int turn, long seed) {
			super(PIECE, 0, new BoundingBox(cx - kind.reach - EDGE, cy - 18, cz - kind.reach - EDGE, cx + kind.reach + EDGE, cy + 34, cz + kind.reach + EDGE));
			this.kind = kind;
			this.cx = cx;
			this.cy = cy;
			this.cz = cz;
			this.turn = turn;
			this.seed = seed;
		}

		Piece(CompoundTag tag) {
			super(PIECE, tag);
			this.kind = Kind.values()[Math.clamp(tag.getIntOr("kind", 0), 0, 2)];
			this.cx = tag.getIntOr("cx", 0);
			this.cy = tag.getIntOr("cy", 40);
			this.cz = tag.getIntOr("cz", 0);
			this.turn = tag.getIntOr("turn", 0);
			this.seed = tag.getLongOr("seed", 0L);
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			tag.putInt("kind", this.kind.ordinal());
			tag.putInt("cx", this.cx);
			tag.putInt("cy", this.cy);
			tag.putInt("cz", this.cz);
			tag.putInt("turn", this.turn);
			tag.putLong("seed", this.seed);
		}

		// ---------- Werkzeug ----------
		private BlockPos at(int x, int y, int z) {
			return switch (this.turn) {
				case 1 -> new BlockPos(this.cx - z, this.cy + y, this.cz + x);
				case 2 -> new BlockPos(this.cx - x, this.cy + y, this.cz - z);
				case 3 -> new BlockPos(this.cx + z, this.cy + y, this.cz - x);
				default -> new BlockPos(this.cx + x, this.cy + y, this.cz + z);
			};
		}

		private Rotation rotation() {
			return Rotation.values()[this.turn];
		}

		private void put(int x, int y, int z, BlockState state) {
			BlockPos pos = this.at(x, y, z);
			if (this.bounds.isInside(pos)) this.level.setBlock(pos, state.rotate(this.rotation()), Block.UPDATE_CLIENTS);
		}

		private void put(int x, int y, int z, Block block) {
			this.put(x, y, z, block.defaultBlockState());
		}

		private void fill(int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
			for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
				BlockPos p = this.at(x, 0, z);
				if (p.getX() >= this.bounds.minX() && p.getX() <= this.bounds.maxX() && p.getZ() >= this.bounds.minZ() && p.getZ() <= this.bounds.maxZ())
					for (int y = y0; y <= y1; y++) this.put(x, y, z, block);
			}
		}

		/** Fester Zufall je Stelle, damit benachbarte Chunks dasselbe bauen. */
		private double rnd(int x, int y, int z) {
			long h = this.seed ^ x * 374761393L ^ z * 668265263L ^ y * 2246822519L;
			h = (h ^ (h >>> 29)) * 0xbf58476d1ce4e5b9L;
			return ((h ^ (h >>> 32)) & 0xffffff) / (double) 0x1000000;
		}

		private void chest(int x, int y, int z, Direction facing, String table) {
			this.createChest(this.level, this.bounds, this.random, this.at(x, y, z), ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/" + table)),
				Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing).rotate(this.rotation()));
		}

		private void piglin(int x, int y, int z, float yaw) {
			BlockPos pos = this.at(x, y, z);
			if (!this.bounds.isInside(pos)) return;
			PickledPiglin p = DeadSeaEntities.PICKLED_PIGLIN.create(this.level.getLevel(), EntitySpawnReason.STRUCTURE);
			if (p == null) return;
			float turned = yaw + this.turn * 90;
			p.setPersistenceRequired();
			p.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, turned, 0);
			p.setYBodyRot(turned);
			p.setYHeadRot(turned);
			p.finalizeSpawn(this.level, this.level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
			this.level.addFreshEntityWithPassengers(p);
		}

		private static BlockState axis(Block block, Direction.Axis axis) {
			return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
		}

		private static BlockState stair(Block block, Direction facing) {
			return block.defaultBlockState().setValue(StairBlock.FACING, facing);
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunkBB, ChunkPos chunkPos, BlockPos reference) {
			this.level = level;
			this.bounds = chunkBB;
			this.random = random;
			int clear = this.kind == Kind.HARBOR ? 9 : this.kind == Kind.CARCASS ? 18 : 10, flat = this.kind.reach - (this.kind == Kind.CARCASS ? 13 : 5);
			for (int x = Math.max(chunkBB.minX(), this.boundingBox.minX()); x <= Math.min(chunkBB.maxX(), this.boundingBox.maxX()); x++)
				for (int z = Math.max(chunkBB.minZ(), this.boundingBox.minZ()); z <= Math.min(chunkBB.maxZ(), this.boundingBox.maxZ()); z++) this.level(x, z, flat, clear);
			switch (this.kind) {
				case HARBOR -> this.harbor();
				case CARCASS -> this.carcass();
				default -> this.saltworks();
			}
		}

		/** Ebnet den Bauplatz und lässt ihn am Rand weich ins Gelände auslaufen. */
		private void level(int x, int z, int flat, int clear) {
			double d = Math.sqrt((x - this.cx) * (x - this.cx) + (z - this.cz) * (z - this.cz)) - flat;
			if (d > EDGE) return;
			int slope = (int) Math.ceil(Math.max(0, d)), low = this.cy - 1 - slope, high = this.cy - 1 + slope;
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, 0, z);
			int ground = this.cy + 14;
			while (ground > this.cy - 16 && this.level.getBlockState(p.setY(ground)).isAir()) ground--;
			int top = Math.clamp(ground, low, high);
			for (int y = ground + 1; y <= top; y++) this.level.setBlock(p.setY(y), (y > top - 3 ? DeadSeaBlocks.SALT_CRUST : DeadSeaBlocks.SALT_BLOCK).defaultBlockState(), Block.UPDATE_CLIENTS);
			for (int y = top + 1; y <= this.cy + Math.max(2, clear - slope); y++) this.level.setBlock(p.setY(y), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
			// Unter dem Platz ist alles dicht, damit kein Becken ausläuft.
			for (int y = top; y > top - 5; y--) {
				BlockState s = this.level.getBlockState(p.setY(y));
				if (y == top || s.isAir() || !s.getFluidState().isEmpty()) this.level.setBlock(p, DeadSeaBlocks.SALT_CRUST.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
		}

		// ---------- Hafen ohne Meer ----------
		/** Kai an der Landseite (z klein), zwei Molen ragen in das leere Salzbecken, am Ende der langen steht der Leuchtturm. Sein Licht brennt noch. */
		private void harbor() {
			Block bricks = Blocks.POLISHED_BLACKSTONE_BRICKS;
			int deck = 4;
			for (int x = -20; x <= 20; x++) for (int z = -20; z <= -12; z++) this.stone(x, z, deck, x == -20 || x == 20 || z == -20 || z == -12);
			for (int z = -11; z <= 12; z++) for (int x = -14; x <= -10; x++) this.pier(x, z, deck, x == -14 || x == -10);
			for (int z = -11; z <= 4; z++) for (int x = 10; x <= 14; x++) this.pier(x, z, deck, x == 10 || x == 14);
			// Treppe vom Kai auf den Meeresboden
			for (int i = 0; i <= deck; i++) for (int x = -2; x <= 2; x++) {
				this.put(x, deck - i, -12 + i, stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Direction.NORTH));
				for (int y = 0; y < deck - i; y++) this.put(x, y, -12 + i, bricks);
				for (int y = deck - i + 1; y <= deck + 2; y++) this.put(x, y, -12 + i, Blocks.AIR);
			}
			// Poller mit Ketten, die nichts mehr halten
			for (int[] p : new int[][] {{-10, -4}, {-10, 3}, {-14, 0}, {10, -6}, {10, 0}, {14, -3}}) {
				this.put(p[0], deck + 1, p[1], Blocks.POLISHED_BLACKSTONE_WALL);
				int out = p[0] == -14 || p[0] == 14 ? Integer.signum(p[0]) : -Integer.signum(p[0]);
				this.put(p[0] + out, deck, p[1], axis(Blocks.IRON_CHAIN, Direction.Axis.Y));
				for (int y = 1; y < deck; y++) this.put(p[0] + out, y, p[1], axis(Blocks.IRON_CHAIN, Direction.Axis.Y));
				this.put(p[0] + out, 0, p[1], axis(Blocks.IRON_CHAIN, Direction.Axis.X));
				this.put(p[0] + 2 * out, 0, p[1], axis(Blocks.IRON_CHAIN, Direction.Axis.X));
			}
			this.lighthouse(-12, 17, deck);
			this.boat(1, 6);
			// Lagerhaus auf dem Kai
			for (int x = 5; x <= 12; x++) for (int z = -19; z <= -14; z++) {
				boolean wall = x == 5 || x == 12 || z == -19 || z == -14, corner = (x == 5 || x == 12) && (z == -19 || z == -14);
				for (int y = 1; y <= 4; y++) if (wall) {
					if (z == -14 && (x == 8 || x == 9) && y < 4) continue;
					boolean window = y == 2 && (x == 5 || x == 12) && (z == -17 || z == -16);
					this.put(x, deck + y, z, corner ? Blocks.CRIMSON_STEM : window ? Blocks.IRON_BARS : y == 1 ? bricks : Blocks.CRIMSON_PLANKS);
				}
			}
			for (int x = 4; x <= 13; x++) for (int k = 0; k < 4; k++) {
				// Dach mit Löchern
				if (this.rnd(x, k, 7) > 0.16) this.put(x, deck + 5 + k, -20 + k, stair(Blocks.CRIMSON_STAIRS, Direction.SOUTH));
				if (this.rnd(x, k, 8) > 0.16) this.put(x, deck + 5 + k, -13 - k, stair(Blocks.CRIMSON_STAIRS, Direction.NORTH));
				if (k < 3 && (x == 5 || x == 12)) for (int z = -19 + k; z <= -14 - k; z++) this.put(x, deck + 5 + k, z, Blocks.CRIMSON_PLANKS);
			}
			this.chest(7, deck + 1, -18, Direction.SOUTH, "salt_harbor");
			this.put(10, deck + 1, -18, Blocks.BARREL);
			this.put(11, deck + 1, -18, DeadSeaBlocks.SALT_BLOCK);
			this.put(11, deck + 2, -18, DeadSeaBlocks.SALT_CRYSTAL);
			this.put(11, deck + 1, -17, Blocks.BARREL);
			this.put(6, deck + 1, -15, Blocks.BARREL);
			// Salz ist gegen die Mauern geweht
			for (int x = -19; x <= 19; x++) if (Math.abs(x) > 3 && this.rnd(x, 1, 1) > 0.35) {
				this.put(x, 0, -11, this.rnd(x, 1, 2) > 0.5 ? DeadSeaBlocks.SALT_BLOCK : DeadSeaBlocks.SALT_SLAB);
				if (this.rnd(x, 1, 3) > 0.6) this.put(x, 0, -10, DeadSeaBlocks.SALT_SLAB);
			}
			// Drei warten noch auf das Schiff
			this.piglin(-12, deck + 1, 8, 0);
			this.piglin(12, deck + 1, 2, 0);
			this.piglin(-5, deck + 1, -14, 20);
		}

		private void stone(int x, int z, int deck, boolean rim) {
			for (int y = -2; y < deck; y++) this.put(x, y, z, this.rnd(x, y, z) > 0.82 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : rim || y > 1 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.BLACKSTONE);
			this.put(x, deck, z, rim ? Blocks.POLISHED_BLACKSTONE : this.rnd(x, 9, z) > 0.86 ? Blocks.BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
		}

		/** Mole auf Pfeilern, der Belag hat Lücken. */
		private void pier(int x, int z, int deck, boolean rim) {
			boolean pillar = rim && Math.floorMod(z, 5) == 0;
			if (pillar) for (int y = -2; y < deck; y++) this.put(x, y, z, Blocks.POLISHED_BLACKSTONE_BRICKS);
			else if (rim && Math.floorMod(z, 5) != 2) this.put(x, deck - 1, z, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
			if (rim) this.put(x, deck, z, Blocks.POLISHED_BLACKSTONE);
			else if (this.rnd(x, deck, z) > 0.08) this.put(x, deck, z, Blocks.CRIMSON_PLANKS);
		}

		private void lighthouse(int mx, int mz, int deck) {
			int height = 21;
			for (int y = -3; y <= height; y++) {
				double r = y <= deck ? 5.4 : 4.2 - y * 0.055;
				for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) {
					double d = Math.sqrt(x * x + z * z);
					if (d > r) continue;
					boolean wall = d > r - 1.25 || y <= deck;
					if (!wall) {
						this.put(mx + x, y, mz + z, y == height ? Blocks.POLISHED_BLACKSTONE : Blocks.AIR);
						continue;
					}
					// Helle Ringe aus Salzziegeln, wie bei einem alten Leuchtturm
					Block b = y > deck && (y - deck) % 7 >= 5 ? DeadSeaBlocks.SALT_BRICKS : this.rnd(x, y, z) > 0.86 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS;
					this.put(mx + x, y, mz + z, b);
				}
			}
			// Tür zur Mole, Fenster, Leiter bis nach oben
			for (int y = 1; y <= 2; y++) for (int z = -5; z <= -3; z++) this.put(mx, deck + y, mz + z, Blocks.AIR);
			for (int y : new int[] {deck + 6, deck + 12}) for (int s : new int[] {-1, 1}) for (int d = 2; d <= 4; d++) this.put(mx + s * d, y, mz, d == 3 ? Blocks.IRON_BARS : Blocks.AIR);
			for (int y = deck + 1; y <= height; y++) {
				this.put(mx, y, mz + 3, Blocks.POLISHED_BLACKSTONE_BRICKS);
				this.put(mx, y, mz + 2, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
			}
			// Laternenraum
			for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
				double d = Math.sqrt(x * x + z * z);
				if (d > 4.4) continue;
				if (d > 2.9 && !(x == 0 && z == 2)) this.put(mx + x, height, mz + z, Blocks.POLISHED_BLACKSTONE);
				if (d > 3.4) this.put(mx + x, height + 1, mz + z, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
				if (d < 3.4) {
					this.put(mx + x, height + 6, mz + z, Blocks.POLISHED_BLACKSTONE_BRICKS);
					if (d < 2.3) this.put(mx + x, height + 7, mz + z, d < 1.2 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
				}
			}
			for (int x : new int[] {-2, 2}) for (int z : new int[] {-2, 2}) for (int y = 1; y <= 5; y++) this.put(mx + x, height + y, mz + z, Blocks.POLISHED_BLACKSTONE_WALL);
			this.put(mx, height + 1, mz, Blocks.CHISELED_POLISHED_BLACKSTONE);
			this.fill(mx - 1, height + 2, mz - 1, mx + 1, height + 4, mz + 1, DeadSeaBlocks.SALT_CRYSTAL_BLOCK);
			this.fill(mx, height + 2, mz, mx, height + 5, mz, Blocks.SHROOMLIGHT);
			for (Direction d : Direction.Plane.HORIZONTAL) this.put(mx + d.getStepX(), height + 3, mz + d.getStepZ(), Blocks.SHROOMLIGHT);
			this.put(mx, height + 1, mz + 2, Blocks.AIR);
			this.chest(mx + 2, height + 1, mz - 1, Direction.WEST, "salt_harbor");
			this.piglin(mx - 1, height + 1, mz + 2, 0);
		}

		/** Ein Fischerboot liegt auf der Seite im Trockenen. */
		private void boat(int mx, int mz) {
			for (int x = -5; x <= 5; x++) {
				int half = x > 3 ? 1 : x < -4 ? 1 : 2;
				for (int z = -half; z <= half; z++) {
					this.put(mx + x, 0, mz + z, Math.abs(z) == half ? stair(Blocks.WARPED_STAIRS, z < 0 ? Direction.SOUTH : Direction.NORTH) : Blocks.WARPED_PLANKS.defaultBlockState());
					if (Math.abs(z) == half && (z < 0 || this.rnd(x, 1, z) > 0.5)) this.put(mx + x, 1, mz + z, Blocks.WARPED_PLANKS);
				}
			}
			this.put(mx + 6, 0, mz, Blocks.WARPED_PLANKS);
			this.put(mx + 6, 1, mz, Blocks.WARPED_PLANKS);
			// Der Mast ist umgeknickt.
			this.put(mx, 1, mz, axis(Blocks.WARPED_STEM, Direction.Axis.Y));
			this.put(mx, 2, mz, axis(Blocks.WARPED_STEM, Direction.Axis.Y));
			for (int z = 3; z <= 7; z++) this.put(mx, 0, mz + z, axis(Blocks.WARPED_STEM, Direction.Axis.Z));
			this.put(mx + 3, 1, mz, Blocks.BARREL);
			this.put(mx - 3, 1, mz, DeadSeaBlocks.SALT_BLOCK);
			this.put(mx - 3, 1, mz + 1, DeadSeaBlocks.SALT_SLAB);
		}

		// ---------- Großes Gerippe ----------
		/** Rippen wölben sich über die Arena, durch das offene Maul geht es hinein. In der Mitte steht das versteinerte Herz. */
		private void carcass() {
			for (int rib = 0; rib < 7; rib++) {
				int x = -18 + rib * 6;
				double wide = 23 - Math.pow(Math.abs(rib - 3.4), 2) * 0.55, high = 14.5 - Math.abs(rib - 3.6) * 0.6;
				boolean broken = this.rnd(rib, 3, 3) > 0.72;
				for (int side : new int[] {-1, 1}) {
					double end = broken && side == (this.rnd(rib, 4, 4) > 0.5 ? 1 : -1) ? 0.62 : 1.03;
					for (double t = 0; t <= end; t += 0.015) {
						double a = t * Math.PI / 2;
						int z = (int) Math.round(Math.sin(a) * wide * side), y = (int) Math.round(Math.cos(a) * high) - (t > 1 ? 1 : 0);
						Direction.Axis axis = t < 0.45 ? Direction.Axis.Z : Direction.Axis.Y;
						for (int dx = 0; dx < 2; dx++) {
							this.put(x + dx, y, z, axis(Blocks.BONE_BLOCK, axis));
							this.put(x + dx, y + (t < 0.6 ? -1 : 0), z + (t < 0.6 ? 0 : side), axis(Blocks.BONE_BLOCK, axis));
						}
					}
				}
			}
			// Wirbelsäule mit Dornen, zum Schwanz hin sinkt sie ab.
			for (int x = -34; x <= 26; x++) {
				double drop = x < -14 ? Math.pow((-14 - x) / 20.0, 1.6) * 13 : 0;
				int y = (int) Math.round(14 - drop - Math.max(0, x - 14) * 0.45), thick = x < -26 ? 0 : 1;
				if (y < 0) continue;
				boolean gap = Math.floorMod(x, 6) == 4;
				for (int dy = -thick; dy <= thick; dy++) for (int dz = -thick; dz <= thick; dz++) if (!gap || dy == 0 && dz == 0) this.put(x, y + dy, dz, axis(Blocks.BONE_BLOCK, Direction.Axis.X));
				if (Math.floorMod(x, 6) == 1 && thick == 1) for (int k = 2; k <= 4; k++) this.put(x, y + k, 0, axis(Blocks.BONE_BLOCK, Direction.Axis.Y));
			}
			this.skull(24);
			// Das Herz auf einer kleinen Stufe, vier Laugenbecken, Felsen als Deckung
			this.put(0, 0, 0, DeadSeaBlocks.PETRIFIED_HEART);
			for (int sx : new int[] {-1, 1}) for (int sz : new int[] {-1, 1}) {
				int px = sx * 11, pz = sz * 10;
				for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
					double d = Math.sqrt(x * x + z * z) + this.rnd(px + x, 0, pz + z) * 0.7;
					if (d > 3.4) continue;
					this.put(px + x, -1, pz + z, DeadSeaBlocks.BRINE);
					this.put(px + x, -2, pz + z, d < 2.6 ? DeadSeaBlocks.BRINE : DeadSeaBlocks.SALT_BLOCK);
					this.put(px + x, -3, pz + z, DeadSeaBlocks.SALT_BLOCK);
				}
				this.put(px + sx * 4, 0, pz + sz * 2, DeadSeaBlocks.SALT_CRYSTAL);
			}
			for (int[] p : new int[][] {{0, 13}, {1, -14}, {-15, 1}, {15, -2}, {-4, 7}, {5, -6}}) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
				int h = (x == 0 && z == 0 ? 3 : Math.abs(x) + Math.abs(z) == 1 ? 1 : 0) + (int) (this.rnd(p[0] + x, 5, p[1] + z) * 2);
				for (int y = -1; y < h; y++) this.put(p[0] + x, y, p[1] + z, DeadSeaBlocks.REEF_ROCK);
			}
			this.chest(-20, 0, 0, Direction.EAST, "great_carcass");
		}

		/** Schädel mit offenem Maul nach +x: innen hohl, der Eingang zur Arena. */
		private void skull(int from) {
			int length = 14;
			for (int k = 0; k <= length; k++) {
				double f = k / (double) length;
				int half = (int) Math.round(6.5 - f * f * 3.5), top = (int) Math.round(9.5 - f * 4.2), roof = top - (k < 9 ? 1 : 2);
				for (int z = -half; z <= half; z++) for (int y = 0; y <= top; y++) {
					boolean side = Math.abs(z) == half, above = y >= roof, corner = side && y == top;
					if (corner) continue;
					// Augenhöhlen
					if (side && k >= 3 && k <= 5 && y >= 5 && y <= 6) {
						this.put(from + k, y, z, Blocks.AIR);
						continue;
					}
					// Zwischen Oberkiefer und Unterkiefer ist vorn alles offen.
					boolean jaw = side && y == 0 && k > 6, cheek = side && k <= 6;
					if (above || cheek || jaw) this.put(from + k, y, z, axis(Blocks.BONE_BLOCK, y >= roof ? Direction.Axis.X : Direction.Axis.Y));
					else this.put(from + k, y, z, Blocks.AIR);
				}
				// Zähne
				if (k > 6 && k % 2 == 1) for (int s : new int[] {-1, 1}) {
					this.put(from + k, roof - 1, s * half, axis(Blocks.BONE_BLOCK, Direction.Axis.Y));
					this.put(from + k, roof - 2, s * half, DeadSeaBlocks.SALT_BRICK_WALL);
					this.put(from + k, 1, s * half, DeadSeaBlocks.SALT_BRICK_WALL);
				}
			}
			this.put(from + 2, 0, 4, DeadSeaBlocks.SALT_LAMP);
			this.put(from + 2, 0, -4, DeadSeaBlocks.SALT_LAMP);
		}

		// ---------- Salzwerk ----------
		/** Sechs Siedebecken, ein Lagerschuppen, Salzhaufen und die Stufengrube, in der bis zuletzt gearbeitet wurde. */
		private void saltworks() {
			for (int i = 0; i < 6; i++) {
				int px = -15 + i % 3 * 8, pz = -13 + i / 3 * 8;
				boolean dry = this.rnd(i, 6, 6) > 0.6;
				for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
					boolean rim = Math.abs(x) == 3 || Math.abs(z) == 3, corner = Math.abs(x) == 3 && Math.abs(z) == 3;
					this.put(px + x, -2, pz + z, DeadSeaBlocks.SALT_BRICKS);
					this.put(px + x, -1, pz + z, rim ? Blocks.POLISHED_BLACKSTONE_BRICKS : dry ? DeadSeaBlocks.SALT_BLOCK : DeadSeaBlocks.BRINE);
					if (corner) this.put(px + x, 0, pz + z, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
					else if (rim) this.put(px + x, 0, pz + z, Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
					else if (dry && this.rnd(px + x, 2, pz + z) > 0.7) this.put(px + x, 0, pz + z, DeadSeaBlocks.SALT_SLAB);
				}
				if (dry) this.put(px + 1, 0, pz - 1, DeadSeaBlocks.SALT_CRYSTAL);
			}
			// Schuppen: Pfosten aus Karmesinstämmen, offene Seite zu den Becken
			for (int x = 8; x <= 16; x++) for (int z = -16; z <= -9; z++) {
				boolean post = (x == 8 || x == 12 || x == 16) && (z == -16 || z == -9);
				this.put(x, -1, z, Blocks.CRIMSON_PLANKS);
				for (int y = 0; y <= 3; y++) {
					if (post) this.put(x, y, z, axis(Blocks.CRIMSON_STEM, Direction.Axis.Y));
					else if (z == -16 || x == 16 && y < 3) this.put(x, y, z, y == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.CRIMSON_PLANKS);
				}
			}
			for (int x = 7; x <= 17; x++) for (int z = -17; z <= -8; z++) this.put(x, 4 + (z + 17) / 5, z, Blocks.CRIMSON_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, (z + 17) % 5 > 2 ? SlabType.TOP : SlabType.BOTTOM));
			this.chest(14, 0, -15, Direction.SOUTH, "saltworks");
			this.put(10, 0, -15, Blocks.BARREL);
			this.put(11, 0, -15, Blocks.BARREL);
			this.put(10, 1, -15, DeadSeaBlocks.SALT_LAMP);
			this.put(15, 0, -11, Blocks.GOLD_BLOCK);
			this.put(15, 0, -12, Blocks.STONECUTTER);
			// Salzhaufen
			for (int[] p : new int[][] {{12, -3, 4}, {6, 4, 3}, {-18, 4, 3}}) for (int x = -p[2]; x <= p[2]; x++) for (int z = -p[2]; z <= p[2]; z++) {
				double h = p[2] - Math.sqrt(x * x + z * z) + this.rnd(p[0] + x, 1, p[1] + z) * 0.8 - 0.4;
				for (int y = 0; y < h; y++) this.put(p[0] + x, y, p[1] + z, h - y < 0.6 ? DeadSeaBlocks.SALT_SLAB : DeadSeaBlocks.SALT_BLOCK);
			}
			// Stufengrube
			int mx = -5, mz = 11;
			for (int x = -7; x <= 7; x++) for (int z = -7; z <= 7; z++) {
				int ring = Math.max(Math.abs(x), Math.abs(z)), depth = Math.min(8, (8 - ring) * 2 - 1);
				for (int y = -1; y >= -depth; y--) this.put(mx + x, y, mz + z, Blocks.AIR);
				double v = this.rnd(mx + x, 9, mz + z);
				for (int y = -depth - 1; y > -depth - 4; y--) this.put(mx + x, y, mz + z, v > 0.93 ? DeadSeaBlocks.SALT_CRYSTAL_BLOCK : DeadSeaBlocks.SALT_BLOCK);
				if (ring <= 3 && v < 0.08) this.put(mx + x, -depth, mz + z, DeadSeaBlocks.SALT_CRYSTAL);
			}
			// Treppe an der Nordseite der Grube: zwei Blöcke je Stufe, darum abwechselnd Treppe und Absatz
			for (int s = 0; s < 8; s++) for (int x = -1; x <= 1; x++) {
				int z = mz - 7 + s;
				for (int y = -s; y <= 0; y++) this.put(mx + x, y, z, Blocks.AIR);
				this.put(mx + x, -s - 1, z, stair(DeadSeaBlocks.SALT_BRICK_STAIRS, Direction.NORTH));
				for (int y = -s - 2; y >= -9; y--) this.put(mx + x, y, z, DeadSeaBlocks.SALT_BLOCK);
			}
			this.chest(mx + 3, -8, mz + 3, Direction.NORTH, "saltworks");
			this.piglin(mx - 2, -8, mz + 2, 40);
			this.piglin(mx + 3, -8, mz + 1, 190);
			this.piglin(mx - 5, -5, mz + 1, 90);
			this.piglin(-11, 0, -9, 0);
			this.piglin(-3, 0, -5, 60);
			this.piglin(12, 0, -12, 90);
			this.piglin(9, 0, 2, 200);
		}
	}
}
