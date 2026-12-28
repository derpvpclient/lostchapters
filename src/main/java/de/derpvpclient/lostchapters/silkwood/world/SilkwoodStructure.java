package de.derpvpclient.lostchapters.silkwood.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.silkwood.SilkBlocks;
import de.derpvpclient.lostchapters.silkwood.SilkTags;
import de.derpvpclient.lostchapters.silkwood.block.SilkStrandsBlock;
import de.derpvpclient.lostchapters.silkwood.queen.QueenBlocks;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Die drei Orte des Seidenwalds: der Lichterkreis der Königin, ein eingesponnener Turm und ein Käferbau unter der Wiese.
 * Alle werden Chunk für Chunk aus Formeln gebaut. Wo sie stehen: tools/silkwood-worldgen.js.
 */
public class SilkwoodStructure extends Structure {
	public enum Kind implements StringRepresentable {
		RING("ring", 27, 18, 38), TOWER("tower", 16, 14, 44), BURROW("burrow", 26, 24, 14);

		static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
		final String name;
		/** Halbmesser, Tiefe und Höhe des Bauplatzes. */
		final int reach, deep, high;

		Kind(String name, int reach, int deep, int high) {
			this.name = name;
			this.reach = reach;
			this.deep = deep;
			this.high = high;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}

	public static final MapCodec<SilkwoodStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i), Kind.CODEC.fieldOf("kind").forGetter(s -> s.kind)).apply(i, SilkwoodStructure::new));
	public static StructureType<SilkwoodStructure> TYPE;
	public static StructurePieceType PIECE;
	private final Kind kind;

	public SilkwoodStructure(StructureSettings settings, Kind kind) {
		super(settings);
		this.kind = kind;
	}

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("silkwood"), () -> CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("silkwood"), (StructurePieceType) (context, tag) -> new Piece(tag));
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}

	/** Über dem Käferbau wächst die Wiese weiter, sonst bleibt der Platz frei. */
	public boolean keepsClear() {
		return this.kind != Kind.BURROW;
	}

	/** Erste Luft über der Insel, 0 über der Leere. */
	private static int surface(GenerationContext context, int x, int z) {
		return context.chunkGenerator().getFirstFreeHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
	}

	/** Höhe des Bauplatzes um diese Mitte, -1 wenn die Insel dort zu klein, zu steil oder zu dünn ist. */
	private int site(GenerationContext context, int x, int z) {
		int middle = surface(context, x, z);
		if (middle < 40) return -1;
		// Ringsum muss Seidenwald sein, und der Lichterkreis hängt höchstens ein kleines Stück über den Inselrand.
		int gaps = 0, wide = this.kind == Kind.BURROW ? 12 : 24;
		for (int i = 0; i < 8; i++) {
			int px = x + (int) (Math.cos(i * Math.PI / 4) * wide), pz = z + (int) (Math.sin(i * Math.PI / 4) * wide);
			if (!context.validBiome().test(context.noiseBiomeResolver().getNoiseBiome(px >> 2, middle >> 2, pz >> 2))) return -1;
			if (this.kind == Kind.RING && surface(context, px, pz) < 40 && ++gaps > 1) return -1;
		}
		int sum = middle, count = 1, low = middle, high = middle;
		int[] rings = this.kind == Kind.RING ? new int[] {10, 19} : this.kind == Kind.TOWER ? new int[] {7} : new int[] {12, 21};
		for (int r : rings) for (int i = 0; i < 8; i++) {
			int px = x + (int) (Math.cos(i * Math.PI / 4) * r), pz = z + (int) (Math.sin(i * Math.PI / 4) * r), y = surface(context, px, pz);
			if (y < 40) return -1;
			sum += y;
			count++;
			low = Math.min(low, y);
			high = Math.max(high, y);
			if (high - low > (this.kind == Kind.RING ? 13 : this.kind == Kind.TOWER ? 5 : 8)) return -1;
			if (this.kind == Kind.BURROW) {
				NoiseColumn column = context.chunkGenerator().getBaseColumn(px, pz, context.heightAccessor(), context.randomState());
				for (int d = 2; d <= 20; d += 3) if (!column.isSolid(y - d)) return -1;
			}
		}
		return this.kind == Kind.RING ? Math.round(sum / (float) count) : this.kind == Kind.BURROW ? low : middle;
	}

	/** Sucht im Umkreis der Chunkmitte den ersten passenden Bauplatz. */
	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		int mx = context.chunkPos().getMiddleBlockX(), mz = context.chunkPos().getMiddleBlockZ(), turn = context.random().nextInt(4);
		long seed = context.random().nextLong();
		for (int[] o : new int[][] {{0, 0}, {14, 6}, {-14, -6}, {-6, 14}, {6, -14}}) {
			int x = mx + o[0], z = mz + o[1], y = this.site(context, x, z);
			if (y > 0) return Optional.of(new GenerationStub(new BlockPos(x, y, z), builder -> builder.addPiece(new Piece(this.kind, x, y, z, turn, seed))));
		}
		return Optional.empty();
	}

	/** Gebaut wird in eigenen Koordinaten um die Mitte (y 0 = erste Luft über dem Boden), dann gedreht. */
	public static class Piece extends StructurePiece {
		private static final int EDGE = 8;
		private final Kind kind;
		private final int cx, cy, cz, turn;
		private final long seed;
		private WorldGenLevel level;
		private BoundingBox bounds;
		private RandomSource random;

		Piece(Kind kind, int cx, int cy, int cz, int turn, long seed) {
			super(PIECE, 0, new BoundingBox(cx - kind.reach - EDGE, cy - kind.deep, cz - kind.reach - EDGE, cx + kind.reach + EDGE, cy + kind.high, cz + kind.reach + EDGE));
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

		/** Weiche Flecken: zwischen den Gitterpunkten überblendeter Zufall. */
		private double smooth(double x, int y, double z) {
			int ix = Mth.floor(x), iz = Mth.floor(z);
			double fx = x - ix, fz = z - iz;
			return Mth.lerp(fz, Mth.lerp(fx, this.rnd(ix, y, iz), this.rnd(ix + 1, y, iz)), Mth.lerp(fx, this.rnd(ix, y, iz + 1), this.rnd(ix + 1, y, iz + 1)));
		}

		private void chest(int x, int y, int z, Direction facing, String table) {
			this.createChest(this.level, this.bounds, this.random, this.at(x, y, z), ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/" + table)),
				Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing).rotate(this.rotation()));
		}

		/** Setzt ein Wesen des Seidenwalds, wenn es das schon gibt (gesucht über den Namen). Es bleibt für immer. */
		private void guard(String name, int x, int y, int z, float yaw) {
			BlockPos pos = this.at(x, y, z);
			if (!this.bounds.isInside(pos)) return;
			BuiltInRegistries.ENTITY_TYPE.getOptional(Ids.of(name)).ifPresent(type -> {
				if (!(type.create(this.level.getLevel(), EntitySpawnReason.STRUCTURE) instanceof Mob mob)) return;
				float turned = yaw + this.turn * 90;
				mob.setPersistenceRequired();
				mob.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, turned, 0);
				mob.setYBodyRot(turned);
				mob.setYHeadRot(turned);
				mob.finalizeSpawn(this.level, this.level.getCurrentDifficultyAt(pos), EntitySpawnReason.STRUCTURE, null);
				this.level.addFreshEntityWithPassengers(mob);
			});
		}

		private static BlockState axis(Block block, Direction.Axis axis) {
			return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
		}

		private static BlockState stair(Block block, Direction facing) {
			return block.defaultBlockState().setValue(StairBlock.FACING, facing);
		}

		/** Fäden nach unten, unten ausgefranst oder mit einem Kokon. */
		private void strands(int x, int y, int z, int length, boolean cocoon) {
			for (int i = 0; i < length; i++) this.put(x, y - i, z, SilkBlocks.SILK_STRANDS.defaultBlockState().setValue(SilkStrandsBlock.TIP, i == length - 1 && !cocoon));
			if (cocoon) this.put(x, y - length, z, SilkBlocks.COCOON);
		}

		private void raw(BlockPos pos, BlockState state) {
			this.level.setBlock(pos, state, Block.UPDATE_CLIENTS);
		}

		/** Oberster Bodenblock der Säule, 0 über der Leere. Bäume, die aus dem Nachbarchunk herüberragen, zählen nicht. */
		private int ground(int x, int z) {
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, 0, z);
			for (int y = this.cy + 28; y > this.cy - 40 && y > 0; y--) if (this.level.getBlockState(p.setY(y)).is(SilkTags.SILK_GROUND)) return y;
			return 0;
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunkBB, ChunkPos chunkPos, BlockPos reference) {
			this.level = level;
			this.bounds = chunkBB;
			this.random = random;
			for (int x = Math.max(chunkBB.minX(), this.boundingBox.minX()); x <= Math.min(chunkBB.maxX(), this.boundingBox.maxX()); x++)
				for (int z = Math.max(chunkBB.minZ(), this.boundingBox.minZ()); z <= Math.min(chunkBB.maxZ(), this.boundingBox.maxZ()); z++) switch (this.kind) {
					case RING -> this.bowl(x, z);
					case TOWER -> this.plinth(x, z);
					default -> this.dig(x, z);
				}
			switch (this.kind) {
				case RING -> this.ring();
				case TOWER -> this.tower();
				default -> this.burrow();
			}
		}

		// ---------- Lichterkreis ----------
		/** Höhe der Schale über dem Boden der Mitte: innen eben, dann vier Stufen hinauf. */
		private static int step(double d) {
			return d <= 20.5 ? 0 : Math.min(4, (int) Math.ceil(d - 20.5));
		}

		/** Gräbt die Schale aus und füllt sie auf. Wo die Insel aufhört, trägt ein auslaufender Sockel den Rand. */
		private void bowl(int x, int z) {
			double d = Math.hypot(x - this.cx, z - this.cz);
			int ground = this.ground(x, z);
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, 0, z);
			BlockState stone = Blocks.END_STONE.defaultBlockState(), turf = SilkBlocks.MOON_TURF.defaultBlockState();
			if (d > 26.5) {
				// Außen läuft der Wall in das Gelände aus, aber nur dort, wo es welches gibt.
				if (ground == 0 || d > 35) return;
				double out = d - 26.5;
				int top = Math.clamp(ground, this.cy + 2 - (int) Math.ceil(out * 1.4), this.cy + 3 + (int) (out * 1.3));
				for (int y = ground; y > top; y--) this.raw(p.setY(y), Blocks.AIR.defaultBlockState());
				for (int y = ground; y < top; y++) this.raw(p.setY(y), stone);
				if (top != ground) this.raw(p.setY(top), this.rnd(x, 2, z) < 0.85 ? turf : stone);
				return;
			}
			int top = this.cy - 1 + step(d);
			for (int y = this.cy + 28; y > top; y--) if (!this.level.getBlockState(p.setY(y)).isAir()) this.raw(p, Blocks.AIR.defaultBlockState());
			int thick = 4 + (int) ((26.5 - d) * 0.45 + this.rnd(x / 2, 1, z / 2) * 2);
			for (int y = top; y > top - thick || y > ground && ground > 0 && y > this.cy - 14; y--) if (this.level.getBlockState(p.setY(y)).isAir() || y > top - 3) this.raw(p, stone);
			this.raw(p.setY(top), this.paving(x - this.cx, z - this.cz, d));
		}

		private BlockState paving(int x, int z, double d) {
			double line = Math.abs(Math.sin(Math.atan2(z, x) * 4)) * d;
			boolean worn = this.rnd(x, 4, z) < 0.12;
			if (d <= 20.5) {
				if (d < 2.6 || Math.abs(d - 6) < 0.6 || Math.abs(d - 12) < 0.8 || d > 19.2) return (worn && d > 3 ? Blocks.END_STONE_BRICKS : Blocks.PURPUR_BLOCK).defaultBlockState();
				if (line < 2.4 && d < 12) return (worn ? SilkBlocks.MOON_TURF : Blocks.END_STONE_BRICKS).defaultBlockState();
				return (this.smooth(x / 4.0, 5, z / 4.0) < 0.6 ? SilkBlocks.MOON_TURF : Blocks.END_STONE).defaultBlockState();
			}
			return (worn ? SilkBlocks.MOON_TURF : step(d) % 2 == 0 ? Blocks.PURPUR_BLOCK : Blocks.END_STONE_BRICKS).defaultBlockState();
		}

		private void ring() {
			this.put(0, 0, 0, QueenBlocks.MOON_DAIS);
			for (int[] p : new int[][] {{12, 0}, {8, 8}, {0, 12}, {-8, 8}, {-12, 0}, {-8, -8}, {0, -12}, {8, -8}}) {
				this.put(p[0], 0, p[1], Blocks.PURPUR_PILLAR);
				this.put(p[0], 1, p[1], SilkBlocks.MOONWOOD.log);
				this.put(p[0], 2, p[1], SilkBlocks.MOONWOOD.fence);
				this.put(p[0], 3, p[1], SilkBlocks.MOONWOOD.fence);
				this.put(p[0], 4, p[1], QueenBlocks.RING_LANTERN);
			}
			// Brüstung auf dem Wall, an den vier Seiten offen, wenn man dort auch heraustreten kann.
			for (int x = -27; x <= 27; x++) for (int z = -27; z <= 27; z++) {
				double d = Math.hypot(x, z);
				if (d <= 25.4 || d > 26.5) continue;
				BlockPos pos = this.at(x, 4, z);
				if (!this.bounds.isInside(pos)) continue;
				boolean gate = Math.min(Math.abs(x), Math.abs(z)) <= 1;
				if (gate) {
					BlockPos out = this.at(x + Integer.signum(x) * (Math.abs(x) > 3 ? 4 : 0), 0, z + Integer.signum(z) * (Math.abs(z) > 3 ? 4 : 0));
					if (this.ground(out.getX(), out.getZ()) > this.cy - 5) continue;
				}
				this.put(x, 4, z, Blocks.END_STONE_BRICK_WALL);
			}
			// Aufgänge
			for (int side = 0; side < 4; side++) for (int w = -1; w <= 1; w++) for (int i = 0; i < 4; i++) {
				int[] p = side(side, w, 21 + i);
				this.put(p[0], i, p[1], stair(Blocks.PURPUR_STAIRS, new Direction[] {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}[side]));
			}
			// Acht Pfeiler, vom Käfervolk mit Panzerkacheln gekrönt, manche abgebrochen.
			for (int i = 0; i < 8; i++) {
				double a = (i + 0.5) * Math.PI / 4;
				int x = (int) Math.round(Math.cos(a) * 24.5), z = (int) Math.round(Math.sin(a) * 24.5), high = this.rnd(i, 9, 3) < 0.35 ? 2 + (int) (this.rnd(i, 9, 4) * 2) : 6;
				for (int y = 4; y < 4 + high; y++) this.put(x, y, z, Blocks.PURPUR_PILLAR);
				if (high == 6) {
					this.put(x, 10, z, SilkBlocks.CHISELED_CHITIN_TILES);
					this.put(x, 11, z, SilkBlocks.CHITIN_TILE_SLAB);
				}
				for (Direction d : Direction.Plane.HORIZONTAL) this.put(x + d.getStepX(), 4, z + d.getStepZ(), stair(SilkBlocks.CHITIN_TILE_STAIRS, d.getOpposite()));
			}
		}

		/** Punkt an einer der vier Seiten: a läuft im Uhrzeigersinn an der Wand entlang, d ist der Abstand zur Mitte. */
		private static int[] side(int side, int a, int d) {
			return switch (side & 3) {
				case 0 -> new int[] {a, -d};
				case 1 -> new int[] {d, a};
				case 2 -> new int[] {-a, d};
				default -> new int[] {-d, -a};
			};
		}

		// ---------- Eingesponnener Turm ----------
		private static final int FLOOR = 6, FLOORS = 5, ROOF = FLOOR * FLOORS;

		/** Kleiner Hügel aus Rasen, damit der Turm nirgends schwebt. */
		private void plinth(int x, int z) {
			double d = Math.max(Math.abs(x - this.cx), Math.abs(z - this.cz)) * 0.6 + Math.hypot(x - this.cx, z - this.cz) * 0.4;
			if (d > 13) return;
			int ground = this.ground(x, z), out = (int) Math.max(0, Math.ceil((d - 7.5) * 0.9));
			if (ground == 0) return;
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, 0, z);
			int top = Math.clamp(ground, this.cy - 1 - out, this.cy - 1 + out);
			for (int y = ground; y > top; y--) this.raw(p.setY(y), Blocks.AIR.defaultBlockState());
			for (int y = ground; y < top; y++) this.raw(p.setY(y), Blocks.END_STONE.defaultBlockState());
			this.raw(p.setY(top), (this.rnd(x, 1, z) < 0.8 ? SilkBlocks.MOON_TURF : Blocks.END_STONE).defaultBlockState());
		}

		private static boolean doorway(int x, int y, int z) {
			return z > 3 && Math.abs(x) <= 1 && y >= 0 && y <= 3;
		}

		private void tower() {
			// Mauern: Ecken aus Säulen, an jedem Boden ein Band aus Endsteinziegeln, das oberste Stockwerk kragt aus.
			for (int y = -1; y <= ROOF; y++) {
				int floor = Math.floorDiv(y + 1, FLOOR), up = Math.floorMod(y + 1, FLOOR), half = floor >= FLOORS - 1 && y < ROOF ? 6 : 5;
				boolean deck = up == 0, roof = y == ROOF - 1;
				if (y == ROOF) break;
				if (deck && floor >= FLOORS - 1) half = 7;
				for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) {
					int edge = Math.max(Math.abs(x), Math.abs(z)), corner = Math.min(Math.abs(x), Math.abs(z));
					if (deck || roof) {
						if (edge == half && corner == half && half == 7) continue;
						this.put(x, y, z, edge == 7 ? Blocks.PURPUR_BLOCK : edge >= 5 ? Blocks.END_STONE_BRICKS : edge <= 1 && y > 0 ? SilkBlocks.CHITIN_TILES : (x + z) % 2 == 0 ? Blocks.PURPUR_BLOCK : Blocks.END_STONE_BRICKS);
					} else if (edge == half) {
						if (doorway(x, y, z)) this.put(x, y, z, Blocks.AIR);
						else if (corner == half) this.put(x, y, z, Blocks.PURPUR_PILLAR);
						else if (floor > 0 && (up == 2 || up == 3) && (corner == 2 || corner == 1) && half == 5) this.put(x, y, z, Blocks.STAINED_GLASS.magenta());
						else if (half == 6 && (up == 2 || up == 3 || up == 4) && corner <= 3 && corner != 0) this.put(x, y, z, Blocks.STAINED_GLASS.magenta());
						else this.put(x, y, z, Blocks.PURPUR_BLOCK);
					} else this.put(x, y, z, Blocks.AIR);
				}
			}
			// Fundament
			for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) for (int y = -2; y > -9; y--) if (Math.max(Math.abs(x), Math.abs(z)) == 5) {
				BlockPos pos = this.at(x, y, z);
				if (this.bounds.isInside(pos) && this.level.getBlockState(pos).isAir()) this.put(x, y, z, Blocks.END_STONE_BRICKS);
			}
			// Treppen laufen reihum an den Wänden hoch.
			for (int f = 0; f < FLOORS - 1; f++) {
				Direction up = new Direction[] {Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.NORTH}[f & 3];
				int base = f * FLOOR;
				for (int i = 0; i < 5; i++) for (int w = 3; w <= 4; w++) {
					int[] p = side(f, -3 + i, w);
					this.put(p[0], base + i, p[1], stair(Blocks.PURPUR_STAIRS, up));
					for (int y = 0; y < i; y++) if (y > i - 2) this.put(p[0], base + y, p[1], Blocks.PURPUR_BLOCK);
					if (i > 0) this.put(p[0], base + FLOOR - 1, p[1], Blocks.AIR);
				}
			}
			// Dach: Zinnen mit Endstäben, in der Mitte ein großer Seidenballen.
			for (int s = 0; s < 4; s++) {
				for (int a = -6; a <= 6; a += 2) {
					int[] p = side(s, a, 7);
					this.put(p[0], ROOF, p[1], Blocks.PURPUR_BLOCK);
				}
				int[] c = side(s, 6, 6);
				for (int y = 0; y < 3; y++) this.put(c[0], ROOF + y, c[1], Blocks.PURPUR_PILLAR);
				this.put(c[0], ROOF + 3, c[1], Blocks.END_ROD);
			}
			for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) for (int y = 0; y <= 5; y++) {
				double d = Math.sqrt(x * x + z * z + (y - 0.5) * (y - 0.5) * 0.75);
				if (d < 3.9 + this.rnd(x, y, z) * 0.6 && d > 2.6) this.put(x, ROOF + y, z, SilkBlocks.SILK_BLOCK);
			}
			this.silk();
			this.rooms();
		}

		/** Zwei gegenläufige Bänder um den Turm, Spannseile zum Boden und Fäden unter den Vorsprüngen. */
		private void silk() {
			for (int y = 0; y < ROOF - 1; y++) {
				int half = y >= ROOF - FLOOR - 1 ? 7 : 6;
				if (y == ROOF - FLOOR - 1) continue;
				for (int s = 0; s < 4; s++) for (int a = -half; a < half; a++) {
					int[] p = side(s, a, half);
					double run = s * 2 * half + a + half;
					boolean band = Math.floorMod((int) Math.floor(y - run * 0.32), 11) < 1 || Math.floorMod((int) Math.floor(y + run * 0.46 + 5), 17) < 1;
					if (band && !doorway(p[0], y, p[1] - 2) && this.rnd(p[0], y, p[1]) > 0.06) this.put(p[0], y, p[1], SilkBlocks.SILK_BLOCK);
					else if (this.rnd(p[0], y, p[1]) < 0.025 && !doorway(p[0], y, p[1] - 2)) this.put(p[0], y, p[1], SilkBlocks.SILK_BLOCK);
				}
			}
			for (int s = 0; s < 4; s++) for (int a = -7; a <= 7; a++) {
				int[] p = side(s, a, 7);
				if (Math.abs(a) < 7 && this.rnd(p[0], 60, p[1]) < 0.5) this.strands(p[0], ROOF - FLOOR - 2, p[1], 1 + (int) (this.rnd(p[0], 61, p[1]) * 5), this.rnd(p[0], 62, p[1]) < 0.18);
			}
			for (int s = 0; s < 4; s++) {
				int[] top = side(s, 7, 7), foot = side(s, 14, 14);
				for (int i = 0; i <= 60; i++) {
					double t = i / 60.0;
					int x = (int) Math.round(top[0] + (foot[0] - top[0]) * t), z = (int) Math.round(top[1] + (foot[1] - top[1]) * t);
					int y = (int) Math.round((ROOF - FLOOR - 1) * (1 - t) - Math.sin(t * Math.PI) * 3);
					this.put(x, y, z, SilkBlocks.SILK_BLOCK);
					if (i == 60) for (int k = 1; k < 10; k++) {
						BlockPos pos = this.at(x, y - k, z);
						if (this.bounds.isInside(pos) && this.level.getBlockState(pos).isAir()) this.put(x, y - k, z, SilkBlocks.SILK_BLOCK);
					}
				}
			}
			this.strands(-1, 3, 5, 2, false);
			this.strands(1, 3, 5, 1, false);
		}

		private void rooms() {
			for (int f = 0; f < FLOORS; f++) {
				int y = f * FLOOR, half = f == FLOORS - 1 ? 5 : 4;
				// Eingesponnene Ecken, Fäden und Kokons an der Decke; die Treppe bleibt frei.
				for (int x = -half; x <= half; x++) for (int z = -half; z <= half; z++) {
					int[] up = side(f + 3 & 3, 0, 1), here = side(f, 0, 1);
					boolean stairs = here[0] * x + here[1] * z >= 2 || f > 0 && up[0] * x + up[1] * z >= 2;
					if (stairs && f < FLOORS - 1 || doorway(x, 0, z + 1) && f == 0 || Math.max(Math.abs(x), Math.abs(z)) < 2) continue;
					double r = this.rnd(x, y, z);
					boolean corner = Math.abs(x) == half && Math.abs(z) == half;
					if (corner) for (int k = 0; k < 5; k++) this.put(x, y + k, z, SilkBlocks.SILK_BLOCK);
					else if (r < 0.10) this.strands(x, y + 4, z, 1 + (int) (r * 20), false);
					else if (r < 0.15) this.strands(x, y + 4, z, (int) (r * 40) - 4, true);
					else if (r > 0.94) this.put(x, y, z, SilkBlocks.SILK_BLOCK);
				}
				this.strands(0, y + 4, 0, f == FLOORS - 1 ? 0 : 1, true);
			}
			int[] low = side(1, -3, 0), mid = side(3, 3, 0);
			this.chest(-1 + low[0], FLOOR, low[1], Direction.SOUTH, "cocooned_tower");
			this.chest(mid[0] + 1, 3 * FLOOR, mid[1], Direction.NORTH, "cocooned_tower");
			this.guard("empty_husk", 1, 0, -1, 0);
			this.guard("empty_husk", 1, FLOOR, 1, 90);
			this.guard("empty_husk", -1, 2 * FLOOR, 1, 180);
			this.guard("empty_husk", 1, 3 * FLOOR, -1, 270);
			// Ganz oben liegt der Schatz auf einem Podest aus Panzerkacheln.
			int y = (FLOORS - 1) * FLOOR;
			for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) this.put(x, y, z, x == 0 && z == 0 ? SilkBlocks.CHISELED_CHITIN_TILES.defaultBlockState() : x == 0 || z == 0 ? stair(SilkBlocks.CHITIN_TILE_STAIRS, x == 0 ? z < 0 ? Direction.SOUTH : Direction.NORTH : x < 0 ? Direction.EAST : Direction.WEST) : SilkBlocks.CHITIN_TILE_SLAB.defaultBlockState());
			this.put(0, y + 1, 0, Blocks.AIR);
			this.chest(0, y + 1, 0, Direction.SOUTH, "cocooned_tower_top");
			this.guard("empty_husk", 3, y, 2, 90);
			this.guard("empty_husk", -3, y, 2, 270);
		}

		// ---------- Käferbau ----------
		/** Kammern: Mitte, Halbmesser und Halbhöhe. Die erste ist die Halle, die letzte die Kinderstube. */
		private static final double[][] ROOMS = {{0, -11, 0, 6.5, 4}, {13, -13, 6, 4.6, 2.8}, {-10, -14, 11, 4.8, 3}, {2, -15, -14, 4.6, 2.8}, {-14, -11, -6, 4.4, 2.8}};
		/** Truhen der Vorratskammern: Kammer, x, z. */
		private static final int[][] PANTRY_CHESTS = {{1, 14, 7}, {2, -11, 12}, {3, 2, -15}};
		/** Der Eingang steigt aus der Halle bis über die Wiese. */
		private static final double[] MOUTH = {22, 5, -14};

		private static double line(double x, double y, double z, double[] a, double[] b, double r) {
			double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2], t = Math.clamp(((x - a[0]) * dx + (y - a[1]) * dy + (z - a[2]) * dz) / (dx * dx + dy * dy + dz * dz), 0, 1);
			// Der Gang biegt sich quer zu seiner Richtung.
			double bend = Math.sin(t * Math.PI) * 1.6 / Math.hypot(dx, dz);
			return Math.sqrt(Mth.square(x - a[0] - dx * t + bend * dz) + Mth.square(y - a[1] - dy * t) * 1.2 + Mth.square(z - a[2] - dz * t - bend * dx)) - r;
		}

		/** Abstand zur nächsten Höhlenwand, innen negativ. */
		private double hollow(int x, int y, int z) {
			double best = 99, rough = (this.rnd(x / 2, y / 2, z / 2) - 0.5) * 0.7;
			for (int i = 0; i < ROOMS.length; i++) {
				double[] r = ROOMS[i];
				// Kuppel mit ebenem Boden, die Gänge münden auf derselben Höhe.
				double dome = (Math.sqrt((Mth.square(x - r[0]) + Mth.square(z - r[2])) / (r[3] * r[3]) + Mth.square(y - r[1]) / (r[4] * r[4])) - 1) * r[4];
				best = Math.min(best, Math.max(dome + rough, floor(r) - 1 - y));
				if (i > 0) best = Math.min(best, Math.max(tunnel(r, x, y, z, 2.3) + rough, floor(r) - 1 - y));
			}
			return Math.min(best, Math.max(line(x, y, z, new double[] {3, floor(ROOMS[0]) + 1.4, -2}, MOUTH, 2.2 + Math.max(0, y + 6) * 0.16) + rough, floor(ROOMS[0]) - 1 - y));
		}

		/** Gang aus der Halle in diese Kammer. */
		private static double tunnel(double[] room, double x, double y, double z, double radius) {
			return line(x, y, z, new double[] {0, floor(ROOMS[0]) + 1.2, 0}, new double[] {room[0], floor(room) + 1.2, room[2]}, radius);
		}

		/** Höhe der ersten Luft über dem Kammerboden. */
		private static double floor(double[] room) {
			return Math.ceil(room[1] - room[4] * 0.62) + 1;
		}

		/** Weltsäule in eigene Koordinaten, Umkehrung von at(). */
		private int[] local(int wx, int wz) {
			int x = wx - this.cx, z = wz - this.cz;
			return switch (this.turn) {
				case 1 -> new int[] {z, -x};
				case 2 -> new int[] {-x, -z};
				case 3 -> new int[] {-z, x};
				default -> new int[] {x, z};
			};
		}

		/** Gräbt eine Säule des Baus aus. Rundum bleibt immer eine Schale stehen, sodass kein Gang aus der Insel bricht. */
		private void dig(int wx, int wz) {
			int[] l = this.local(wx, wz);
			if (Math.hypot(l[0], l[1]) > 28) return;
			int ground = this.ground(wx, wz);
			if (ground == 0) return;
			BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(wx, 0, wz);
			for (int y = this.cy - 20; y <= ground; y++) {
				double d = this.hollow(l[0], y - this.cy, l[1]);
				if (d < 0) this.raw(p.setY(y), Blocks.AIR.defaultBlockState());
				else if (d < 1.6 && y < ground - 1) {
					if (this.level.getBlockState(p.setY(y)).isAir()) this.raw(p, Blocks.END_STONE.defaultBlockState());
				}
			}
			// Rand des Eingangs: ausgeworfener Endstein, Kacheln und ein paar Kugeln verraten den Bau von Weitem.
			double rim = this.hollow(l[0], ground - this.cy, l[1]);
			if (rim < 0 || rim > 2.2) return;
			double n = this.rnd(wx, 90, wz);
			this.raw(p.setY(ground), (n < 0.45 ? SilkBlocks.CHITIN_TILES : Blocks.END_STONE).defaultBlockState());
			if (rim > 0.8 && n > 0.72) this.raw(p.setY(ground + 1), SilkBlocks.BEETLE_BALL.defaultBlockState());
		}

		/** Boden einer Kammer an dieser Stelle (erste Luft), oder 99 wenn die Säule nicht in diesem Chunk liegt. */
		private int bottom(int x, int from, int z) {
			if (!this.bounds.isInside(this.at(x, from, z))) return 99;
			int y = from;
			while (y > -22 && this.level.getBlockState(this.at(x, y - 1, z)).isAir()) y--;
			return y;
		}

		private void burrow() {
			for (int i = 0; i < ROOMS.length; i++) {
				double[] r = ROOMS[i];
				int mx = (int) r[0], my = (int) r[1], mz = (int) r[2], reach = (int) r[3];
				for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) {
					double d = Math.hypot(x, z) / r[3];
					if (d > 0.92) continue;
					int y = this.bottom(mx + x, my, mz + z);
					if (y == 99) continue;
					double n = this.rnd(mx + x, 70, mz + z);
					// Vorratskammern sind voller Kugeln, die Halle hat einen gekachelten Boden.
					if (i == 0 && d < 0.62) this.put(mx + x, y - 1, mz + z, n < 0.8 ? SilkBlocks.CHITIN_TILES : Blocks.END_STONE);
					else if (n < 0.45) this.put(mx + x, y - 1, mz + z, SilkBlocks.MOON_TURF);
					if (i > 0 && i < 4 && d > 0.35 && n > 0.55 && tunnel(r, mx + x, y, mz + z, 2.2) > 0 && Math.max(Math.abs(mx + x - PANTRY_CHESTS[i - 1][1]), Math.abs(mz + z - PANTRY_CHESTS[i - 1][2])) > 1) {
						this.put(mx + x, y, mz + z, SilkBlocks.BEETLE_BALL);
						if (n > 0.8) this.put(mx + x, y + 1, mz + z, SilkBlocks.BEETLE_BALL);
					} else if (d > 0.3 && n < 0.12) this.put(mx + x, y, mz + z, SilkBlocks.MOON_GRASS);
					int top = my;
					while (top < my + 8 && this.level.getBlockState(this.at(mx + x, top, mz + z)).isAir()) top++;
					if (n > 0.3 && n < (i == 4 ? 0.42 : 0.35) && top - y > 3) this.strands(mx + x, top - 1, mz + z, 1, n < 0.325 || i == 4);
				}
				if (i == 0) {
					// Vier Pfeiler tragen die Halle.
					for (int[] q : new int[][] {{4, 3}, {-1, 5}, {-4, -3}, {3, -4}}) {
						int y = this.bottom(q[0], my, q[1]);
						if (y != 99) for (int k = y; k <= my + 5; k++) this.put(q[0], k, q[1], k == y + 2 ? SilkBlocks.CHISELED_CHITIN_TILES : SilkBlocks.CHITIN_TILES);
					}
					this.strands(0, my + 3, 0, 1, true);
				}
				else {
					int top = my;
					while (top < my + 8 && this.bounds.isInside(this.at(mx, my, mz)) && this.level.getBlockState(this.at(mx, top, mz)).isAir()) top++;
					this.strands(mx, top - 1, mz, 0, true);
				}
				this.guard("ball_beetle", mx + 1, (int) floor(r), mz, 0);
			}
			for (int[] c : PANTRY_CHESTS) {
				int y = this.bottom(c[1], (int) ROOMS[c[0]][1], c[2]);
				if (y == 99) continue;
				this.put(c[1], y - 1, c[2], SilkBlocks.CHISELED_CHITIN_TILES);
				this.put(c[1], y, c[2], Blocks.AIR);
				this.chest(c[1], y, c[2], Direction.SOUTH, "beetle_burrow");
			}
		}
	}
}
