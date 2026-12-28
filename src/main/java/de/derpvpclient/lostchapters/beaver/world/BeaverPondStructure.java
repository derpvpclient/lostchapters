package de.derpvpclient.lostchapters.beaver.world;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.ModBlocks;
import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.beaver.BeaverBlocks;
import de.derpvpclient.lostchapters.beaver.BeaverTags;
import de.derpvpclient.lostchapters.entity.Beaver;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.Vec3;

/** Biberteich: ein geschwungener Damm quer über den Fluss, dahinter Burg, tote Bäume und Stümpfe. An jedem dritten arbeiten die Biber noch. */
public class BeaverPondStructure extends Structure {
	public static final MapCodec<BeaverPondStructure> CODEC = simpleCodec(BeaverPondStructure::new);
	public static StructureType<BeaverPondStructure> TYPE;
	public static StructurePieceType PIECE;
	private static final int RADIUS = 30, WATER = 62, UPDATE = Block.UPDATE_CLIENTS;

	public BeaverPondStructure(StructureSettings settings) {
		super(settings);
	}

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("beaver_pond"), () -> CODEC);
		PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("beaver_pond"), (StructurePieceType) (context, tag) -> new Piece(tag));
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		RiverFlow river = new RiverFlow(context.randomState());
		int mx = context.chunkPos().getMiddleBlockX(), mz = context.chunkPos().getMiddleBlockZ();
		int bx = 0, bz = 0;
		double best = 0.008;
		for (int dx = -36; dx <= 36; dx += 4) for (int dz = -36; dz <= 36; dz += 4) {
			double c = river.offCentre(mx + dx, mz + dz);
			if (c < best) {
				best = c;
				bx = mx + dx;
				bz = mz + dz;
			}
		}
		if (best == 0.008) return Optional.empty();
		Vec3 flow = river.at(bx, bz);
		// Beide Ufer müssen in Reichweite liegen, sonst wäre der Damm zu lang.
		int width = 0;
		for (int side : new int[] {-1, 1}) {
			int v = 0;
			while (v < RADIUS - 4 && river.offCentre(bx + (int) (-flow.z * v * side), bz + (int) (flow.x * v * side)) < BeaverFeature.BANK) v++;
			if (v >= RADIUS - 4) return Optional.empty();
			width += v;
		}
		if (width < 12) return Optional.empty();
		// Geht der Biberfluss hier in einen anderen Fluss über, passt das Bett nicht zum Damm.
		var biomes = context.biomeSource().createUncachedResolver(context.randomState());
		for (int u = -24; u <= 32; u += 8) for (int v = -24; v <= 24; v += 8) {
			var biome = biomes.getNoiseBiome((int) (bx + flow.x * u - flow.z * v) >> 2, WATER >> 2, (int) (bz + flow.z * u + flow.x * v) >> 2);
			if (!biome.is(BeaverTags.BEAVER_RIVER) && (biome.is(BiomeTags.IS_RIVER) || biome.is(BiomeTags.IS_OCEAN))) return Optional.empty();
		}
		float turn = (float) Math.atan2(flow.z, flow.x);
		long seed = context.random().nextLong();
		int x = bx, z = bz;
		return Optional.of(new GenerationStub(new BlockPos(x, WATER, z), builder -> builder.addPiece(new Piece(x, z, turn, seed))));
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}

	/** Um den Teich ist das Wasser ruhig. */
	record Site(int x, int z) {
		double wild(int px, int pz) {
			double d = Math.hypot(px - this.x, pz - this.z);
			return Math.clamp((d - 34) / 14, 0.0, 1.0);
		}
	}

	static List<Site> sites(WorldGenLevel level, BlockPos at) {
		List<Site> sites = new ArrayList<>();
		level.getChunk(at).getAllReferences().forEach((structure, starts) -> {
			if (!(structure instanceof BeaverPondStructure)) return;
			for (long packed : starts) {
				ChunkPos c = ChunkPos.unpack(packed);
				StructureStart start = level.getChunk(c.x(), c.z(), ChunkStatus.STRUCTURE_STARTS).getStartForStructure(structure);
				if (start != null && !start.getPieces().isEmpty() && start.getPieces().getFirst() instanceof Piece p) sites.add(new Site(p.cx, p.cz));
			}
		});
		return sites;
	}

	static class Piece extends StructurePiece {
		private static final ResourceKey<LootTable> STORE = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/beaver_lodge"));
		/** So weit liegt der Damm flussabwärts von der Mitte, die Burg flussaufwärts. */
		private static final int DAM = 10, LODGE = -8;
		final int cx, cz;
		private final float turn;
		private final long seed;

		Piece(int cx, int cz, float turn, long seed) {
			// Der Rand über den Damm hinaus hält die Stromschnellen fern.
			super(PIECE, 0, new BoundingBox(cx - RADIUS - 18, 46, cz - RADIUS - 18, cx + RADIUS + 18, 80, cz + RADIUS + 18));
			this.cx = cx;
			this.cz = cz;
			this.turn = turn;
			this.seed = seed;
		}

		Piece(CompoundTag tag) {
			super(PIECE, tag);
			this.cx = tag.getIntOr("cx", 0);
			this.cz = tag.getIntOr("cz", 0);
			this.turn = tag.getFloatOr("turn", 0);
			this.seed = tag.getLongOr("seed", 0L);
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			tag.putInt("cx", this.cx);
			tag.putInt("cz", this.cz);
			tag.putFloat("turn", this.turn);
			tag.putLong("seed", this.seed);
		}

		/** Punkt in Weltkoordinaten: u flussabwärts, v quer dazu. */
		private BlockPos at(double u, double v, int y) {
			double c = Math.cos(this.turn), s = Math.sin(this.turn);
			return BlockPos.containing(this.cx + 0.5 + u * c - v * s, y, this.cz + 0.5 + u * s + v * c);
		}

		/** Abstand zur Dammlinie. Der Damm wölbt sich gegen das Wasser und schlängelt etwas. */
		private double dam(int x, int z) {
			double dx = x - this.cx, dz = z - this.cz, c = Math.cos(this.turn), s = Math.sin(this.turn);
			double u = dx * c + dz * s, v = -dx * s + dz * c;
			return Math.abs(v) > RADIUS - 2 ? 99 : u - DAM - v * v * 0.012 - Math.sin(v * 0.35 + (this.seed & 7)) * 0.9;
		}

		private boolean working() {
			return Math.floorMod(this.seed >> 8, 3) == 0;
		}

		private static boolean log(BlockState s) {
			return s.is(ModBlocks.BEAVER_DAM);
		}

		private BlockState wood(int x, int y, int z) {
			int r = RandomSource.create(this.seed ^ BlockPos.asLong(x, y, z)).nextInt(9);
			return ModBlocks.BEAVER_DAM.defaultBlockState().setValue(RotatedPillarBlock.AXIS, r < 4 ? Direction.Axis.X : r < 8 ? Direction.Axis.Z : Direction.Axis.Y);
		}

		private void put(WorldGenLevel level, BoundingBox bb, BlockPos p, BlockState state) {
			if (bb.isInside(p)) level.setBlock(p, state, UPDATE);
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox bb, ChunkPos chunk, BlockPos reference) {
			Lodge lodge = new Lodge(this.at(LODGE, 0, WATER + 1), true);
			for (int x = bb.minX(); x <= bb.maxX(); x++) for (int z = bb.minZ(); z <= bb.maxZ(); z++) this.dam(level, x, z);
			this.lodge(level, bb, lodge);
			this.trees(level, bb);
			BlockPos start = this.at(DAM, 0, WATER + 1);
			if (!this.working() && bb.isInside(start)) for (int u = 0; u < 4; u++) {
				BlockPos p = this.at(DAM + u - 1, 0, WATER + 1);
				if (bb.isInside(p) && log(level.getBlockState(p))) {
					level.scheduleTick(p, ModBlocks.BEAVER_DAM, 40);
					break;
				}
			}
			this.beavers(level, bb);
		}

		private void dam(WorldGenLevel level, int x, int z) {
			double off = this.dam(x, z);
			if (Math.abs(off) > 1.7) return;
			int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) - 1;
			if (ground > WATER || ground < WATER - 26) return;
			// Oben schmal, unten breiter, zur trockenen Seite hin schräg.
			int top = Math.abs(off) <= 0.75 ? WATER + 1 : off > 0 ? WATER - (off > 1.2 ? 2 : 0) : WATER - 2;
			if (this.gap(x, z)) return;
			for (int y = ground + 1; y <= top; y++) level.setBlock(new BlockPos(x, y, z), this.wood(x, y, z), UPDATE);
		}

		/** An unfertigen Dämmen fehlt in der Mitte ein Stück. */
		private boolean gap(int x, int z) {
			if (!this.working()) return false;
			double v = -(x - this.cx) * Math.sin(this.turn) + (z - this.cz) * Math.cos(this.turn);
			return Math.abs(v) < 2.6;
		}

		private void lodge(WorldGenLevel level, BoundingBox bb, Lodge lodge) {
			for (Lodge.Cell c : lodge.cells()) {
				BlockPos p = c.pos();
				if (!bb.isInside(p)) continue;
				boolean wet = p.getY() <= WATER;
				if (c.part() != Lodge.Part.SHELL) level.setBlock(p, (wet || c.part() == Lodge.Part.TUNNEL ? Blocks.WATER : Blocks.AIR).defaultBlockState(), UPDATE);
				else level.setBlock(p, this.wood(p.getX(), p.getY(), p.getZ()), UPDATE);
				if (p.getY() == lodge.centre().getY() - 3) for (BlockPos d = p.below(); d.getY() > WATER - 12 && !level.getBlockState(d).isFaceSturdy(level, d, Direction.UP); d = d.below()) level.setBlock(d, this.wood(d.getX(), d.getY(), d.getZ()), UPDATE);
			}
			BlockPos floor = lodge.centre().above();
			this.put(level, bb, floor.offset(-2, 0, -1), Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
			if (bb.isInside(floor.offset(-2, 0, -1)) && level.getBlockEntity(floor.offset(-2, 0, -1)) instanceof RandomizableContainerBlockEntity c) c.setLootTable(STORE, this.seed);
			for (BlockPos p : new BlockPos[] {floor, floor.offset(-1, 0, 0), floor.offset(-1, 0, 1), floor.offset(0, 0, 1), floor.offset(0, 0, -1)}) this.put(level, bb, p, Blocks.LEAF_LITTER.defaultBlockState());
		}

		/** Ertrunkene Birken im Teich, rundherum angenagte Stümpfe und ein paar gefällte Stämme. */
		private void trees(WorldGenLevel level, BoundingBox bb) {
			RandomSource fixed = RandomSource.create(this.seed);
			for (int i = 0; i < 60; i++) {
				double u = fixed.nextDouble() * 40 - 28, v = fixed.nextDouble() * 48 - 24;
				int kind = fixed.nextInt(10), height = 3 + fixed.nextInt(4);
				Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(fixed);
				BlockPos p = this.at(u, v, 0);
				if (!bb.isInside(p.atY(WATER)) || Math.abs(this.dam(p.getX(), p.getZ())) < 3 || Math.hypot(u - LODGE, v) < 8) continue;
				int y = level.getHeight(Heightmap.Types.OCEAN_FLOOR, p.getX(), p.getZ());
				p = p.atY(y);
				BlockState below = level.getBlockState(p.below());
				boolean wet = level.getFluidState(p).is(FluidTags.WATER);
				if (y > WATER + 4 || !below.isFaceSturdy(level, p.below(), Direction.UP) || log(below)) continue;
				if (wet && u < DAM && WATER - y < 4 && i < 26) {
					for (int h = 0; h < height + WATER - y; h++) level.setBlock(p.above(h), (kind < 6 ? Blocks.BIRCH_LOG : Blocks.OAK_LOG).defaultBlockState(), UPDATE);
				} else if (!wet && level.getBlockState(p).canBeReplaced() && below.is(BlockTags.SUBSTRATE_OVERWORLD)) {
					Block gnawed = kind < 5 ? BeaverBlocks.GNAWED_BIRCH_LOG : kind < 8 ? BeaverBlocks.GNAWED_OAK_LOG : BeaverBlocks.GNAWED_ALDER_LOG;
					level.setBlock(p, gnawed.defaultBlockState(), UPDATE);
					Block log = kind < 5 ? Blocks.BIRCH_LOG : kind < 8 ? Blocks.OAK_LOG : ModBlocks.ALDER_LOG;
					if (fixed.nextInt(3) == 0) for (int h = 2; h < 2 + height; h++) {
						BlockPos lying = p.relative(side, h);
						if (!bb.isInside(lying) || !level.getBlockState(lying).canBeReplaced() || !level.getBlockState(lying.below()).isFaceSturdy(level, lying.below(), Direction.UP)) break;
						level.setBlock(lying, log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, side.getAxis()), UPDATE);
					}
				}
			}
		}

		private void beavers(WorldGenLevel level, BoundingBox bb) {
			DamPlan plan = this.working() ? this.rest() : null;
			for (int i = 0; i < 3; i++) {
				BlockPos p = i == 0 ? this.at(DAM - 4, 1, WATER) : this.at(LODGE + 9, i * 3 - 4, WATER);
				if (!bb.isInside(p)) continue;
				Beaver beaver = ModEntities.BEAVER.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
				if (beaver == null) continue;
				beaver.setPersistenceRequired();
				beaver.snapTo(p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, level.getRandom().nextInt(4) * 90.0F, 0.0F);
				beaver.finalizeSpawn(level, level.getCurrentDifficultyAt(p), EntitySpawnReason.STRUCTURE, null);
				beaver.setBaby(i == 2);
				if (plan != null && i < 2) beaver.setWork(plan, new ItemStack(Items.BIRCH_LOG, 4));
				level.addFreshEntityWithPassengers(beaver);
			}
		}

		/** Die Dammkrone in der Lücke. Sie ist aus der Formel bekannt, auch wenn die Nachbarchunks noch fehlen. */
		private DamPlan rest() {
			List<BlockPos> tops = new ArrayList<>();
			for (int x = this.cx - RADIUS; x <= this.cx + RADIUS; x++) for (int z = this.cz - RADIUS; z <= this.cz + RADIUS; z++)
				if (Math.abs(this.dam(x, z)) <= 0.75 && this.gap(x, z)) tops.add(new BlockPos(x, WATER + 1, z));
			tops.sort(Comparator.comparingDouble(p -> -(p.getX() - this.cx) * Math.sin(this.turn) + (p.getZ() - this.cz) * Math.cos(this.turn)));
			return tops.isEmpty() ? null : new DamPlan(tops, false);
		}
	}
}
