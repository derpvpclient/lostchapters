package de.derpvpclient.lostchapters.caravan.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.CaravanBlocks;
import de.derpvpclient.lostchapters.caravan.CaravanTags;
import de.derpvpclient.lostchapters.caravan.block.SunSailBlock;
import de.derpvpclient.lostchapters.caravan.entity.CaravanEntities;
import de.derpvpclient.lostchapters.caravan.entity.JarCrawler;
import de.derpvpclient.lostchapters.storm.world.SmoothNoise;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.storage.loot.LootTable;

/** Palmenoase und versunkene Stadt: beides Stationen der Karawane, Chunk für Chunk aus einem Plan gebaut. */
public class CaravanStructure extends Structure {
	public static final MapCodec<CaravanStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i), Codec.BOOL.fieldOf("city").forGetter(s -> s.city)).apply(i, CaravanStructure::new));
	public static StructureType<CaravanStructure> TYPE;
	public static StructurePieceType CITY_PIECE, OASIS_PIECE;
	/** So weit reicht die Oase, danach folgt der Auslauf der Dünen. */
	static final int OASIS_RADIUS = 24;
	private static final int MARGIN = 26;

	private final boolean city;

	public CaravanStructure(StructureSettings settings, boolean city) {
		super(settings);
		this.city = city;
	}

	public static void init() {
		TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, Ids.of("caravan_station"), () -> CODEC);
		CITY_PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("sunken_city"), (StructurePieceType) (context, tag) -> new CityPiece(tag));
		OASIS_PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, Ids.of("palm_oasis"), (StructurePieceType) (context, tag) -> new OasisPiece(tag));
	}

	@Override
	public Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
		int x = context.chunkPos().getMiddleBlockX(), z = context.chunkPos().getMiddleBlockZ(), r = this.city ? City.RADIUS : OASIS_RADIUS;
		int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE, sum = 0;
		for (int i = 0; i <= 8; i++) {
			double a = i * Math.PI / 4;
			int d = i == 8 ? 0 : r;
			int y = context.chunkGenerator().getFirstOccupiedHeight(x + (int) (Math.cos(a) * d), z + (int) (Math.sin(a) * d), Heightmap.Types.OCEAN_FLOOR_WG, context.heightAccessor(), context.randomState());
			low = Math.min(low, y);
			high = Math.max(high, y);
			sum += y;
		}
		if (low < 62 || high - low > (this.city ? 20 : 14)) return Optional.empty();
		int y = sum / 9;
		long seed = context.random().nextLong();
		return Optional.of(new GenerationStub(new BlockPos(x, y, z), builder -> builder.addPiece(this.city ? new CityPiece(x, y, z, seed) : new OasisPiece(x, y, z, seed))));
	}

	@Override
	public StructureType<?> type() {
		return TYPE;
	}

	/** Bauwerk in der Nähe, für das die Dünen Platz lassen. */
	public record Site(int x, int z, int radius) {
		/** 0 am Bauwerk, 1 ab dem Ende des Auslaufs. */
		double open(int px, int pz) {
			double d = Math.sqrt((px - this.x) * (px - this.x) + (pz - this.z) * (pz - this.z));
			double t = Math.clamp((d - this.radius) / (MARGIN - 2), 0.0, 1.0);
			return t * t * (3 - 2 * t);
		}
	}

	/** Startwert des Bauplans, mit dem die Stadt gebaut wurde. */
	public static Long seedOf(StructureStart start) {
		return start.getPieces().getFirst() instanceof CityPiece p ? p.seed : null;
	}

	static List<Site> sites(WorldGenLevel level, BlockPos at) {
		List<Site> sites = new ArrayList<>();
		level.getChunk(at).getAllReferences().forEach((structure, starts) -> {
			if (!(structure instanceof CaravanStructure)) return;
			for (long packed : starts) {
				ChunkPos c = ChunkPos.unpack(packed);
				StructureStart start = level.getChunk(c.x(), c.z(), net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS).getStartForStructure(structure);
				if (start != null && !start.getPieces().isEmpty() && start.getPieces().getFirst() instanceof StationPiece p) sites.add(new Site(p.cx, p.cz, p.radius));
			}
		});
		return sites;
	}

	abstract static class StationPiece extends StructurePiece {
		final int cx, y, cz, radius;
		final long seed;

		StationPiece(StructurePieceType type, int cx, int y, int cz, long seed, int radius, int bottom, int top) {
			super(type, 0, new BoundingBox(cx - radius - MARGIN, y + bottom, cz - radius - MARGIN, cx + radius + MARGIN, y + top, cz + radius + MARGIN));
			this.cx = cx;
			this.y = y;
			this.cz = cz;
			this.seed = seed;
			this.radius = radius;
		}

		StationPiece(StructurePieceType type, CompoundTag tag, int radius) {
			super(type, tag);
			this.cx = tag.getIntOr("cx", 0);
			this.y = tag.getIntOr("y", 64);
			this.cz = tag.getIntOr("cz", 0);
			this.seed = tag.getLongOr("seed", 0L);
			this.radius = radius;
		}

		@Override
		protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
			tag.putInt("cx", this.cx);
			tag.putInt("y", this.y);
			tag.putInt("cz", this.cz);
			tag.putLong("seed", this.seed);
		}

		/** Gelände zwischen Bauwerk und Umgebung angleichen: gleiche Höhe innen, außen das alte Gelände. */
		void level(WorldGenLevel level, BoundingBox bb, BlockState top, BlockState under) {
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (int x = bb.minX(); x <= bb.maxX(); x++) for (int z = bb.minZ(); z <= bb.maxZ(); z++) {
				double d = Math.sqrt((x - this.cx) * (x - this.cx) + (z - this.cz) * (z - this.cz));
				double t = Math.clamp((d - this.radius) / 10.0, 0.0, 1.0);
				if (t >= 1) continue;
				int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
				int want = (int) Math.round(this.y + (ground - this.y) * t * t * (3 - 2 * t));
				// Am Rand zu Savanne oder Wald bleibt die Wiese stehen und franst in den Sand aus.
				boolean meadow = d > this.radius - 2 + new java.util.Random(x * 31L + z * 17L).nextInt(6) && level.getBlockState(pos.set(x, ground, z)).is(Blocks.GRASS_BLOCK);
				for (int y = want + 1; y <= Math.max(ground, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z)); y++) level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
				for (int y = Math.min(ground, want) - 3; y <= want; y++) level.setBlock(pos.set(x, y, z), meadow ? (y == want ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState() : y > want - 3 ? top : under, Block.UPDATE_CLIENTS);
			}
		}

		void spawn(WorldGenLevel level, BoundingBox bb, EntityType<? extends Mob> type, BlockPos at) {
			if (!bb.isInside(at)) return;
			Mob mob = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
			if (mob == null) return;
			mob.setPersistenceRequired();
			mob.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, level.getRandom().nextInt(4) * 90.0F, 0.0F);
			mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.STRUCTURE, null);
			if (mob instanceof JarCrawler c) c.setHiding(true);
			level.addFreshEntityWithPassengers(mob);
		}
	}

	// ---------- Versunkene Stadt ----------

	static class CityPiece extends StationPiece {
		private static final ResourceKey<LootTable> CHEST = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/sunken_city"));

		CityPiece(int cx, int y, int cz, long seed) {
			super(CITY_PIECE, cx, y, cz, seed, City.RADIUS, City.BOTTOM - 2, City.TOP);
		}

		CityPiece(CompoundTag tag) {
			super(CITY_PIECE, tag, City.RADIUS);
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox bb, ChunkPos chunk, BlockPos reference) {
			this.level(level, bb, Blocks.SAND.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState());
			City city = City.of(this.seed);
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			// Untergrund fest machen, damit Höhlen nicht in die Kanäle brechen.
			for (int x = bb.minX(); x <= bb.maxX(); x++) for (int z = bb.minZ(); z <= bb.maxZ(); z++) {
				int dx = x - this.cx, dz = z - this.cz;
				if (dx * dx + dz * dz > City.RADIUS * City.RADIUS) continue;
				for (int y = City.BOTTOM; y < 0; y++) {
					pos.set(x, this.y + y, z);
					BlockState s = level.getBlockState(pos);
					if (s.isAir() || !s.getFluidState().isEmpty()) level.setBlock(pos, Blocks.SANDSTONE.defaultBlockState(), Block.UPDATE_CLIENTS);
				}
				int sand = city.sandHeight(dx, dz, 0);
				for (int y = 1; y <= sand; y++) if (!city.base.containsKey(new BlockPos(dx, y, dz)) || city.base.get(new BlockPos(dx, y, dz)).isAir() && !this.tower(dx, dz))
					level.setBlock(pos.set(x, this.y + y, z), CaravanBlocks.CITY_SAND.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
			BlockPos zero = new BlockPos(this.cx, this.y, this.cz);
			city.base.forEach((p, state) -> {
				BlockPos at = p.offset(zero);
				if (!bb.isInside(at)) return;
				boolean buried = p.getY() > 0 && state.isAir() && p.getY() <= city.sandHeight(p.getX(), p.getZ(), 0) && !this.tower(p.getX(), p.getZ());
				if (!buried) level.setBlock(at, state, Block.UPDATE_CLIENTS);
				// Das Becken ist bis zum Rand zugeweht.
				if (state.isAir() && p.getY() <= 0 && p.getY() > -3) level.setBlock(at, CaravanBlocks.CITY_SAND.defaultBlockState(), Block.UPDATE_CLIENTS);
			});
			for (BlockPos p : city.chests) {
				BlockPos at = p.offset(zero);
				if (bb.isInside(at) && level.getBlockEntity(at) instanceof RandomizableContainerBlockEntity c) c.setLootTable(CHEST, this.seed);
			}
			for (BlockPos p : city.crawlers) if (p.getY() < 0) this.spawn(level, bb, CaravanEntities.JAR_CRAWLER, p.offset(zero));
			for (BlockPos p : city.scorpions) this.spawn(level, bb, CaravanEntities.SAND_SCORPION, p.offset(zero));
		}

		/** In den Windtürmen liegt kein Sand. */
		private boolean tower(int x, int z) {
			return Math.abs(Math.abs(x) - 20) <= 2 && (Math.abs(z + 17) <= 2 || Math.abs(z - 15) <= 2);
		}
	}

	// ---------- Palmenoase ----------

	static class OasisPiece extends StationPiece {
		OasisPiece(int cx, int y, int cz, long seed) {
			super(OASIS_PIECE, cx, y, cz, seed, OASIS_RADIUS, -8, 20);
		}

		OasisPiece(CompoundTag tag) {
			super(OASIS_PIECE, tag, OASIS_RADIUS);
		}

		/** Abstand zum Ufer: negativ im See. */
		private double shore(SmoothNoise n, int x, int z) {
			double a = Math.atan2(z, x);
			double wave = 1.6 * Math.sin(a * 2 + (this.seed & 7)) + 1.1 * Math.sin(a * 3 + (this.seed >> 3 & 7));
			return Math.sqrt(x * x + z * z) - 9.5 - wave - (n.at(x, z, 5) - 0.5) * 2;
		}

		@Override
		public void postProcess(WorldGenLevel level, StructureManager manager, ChunkGenerator generator, RandomSource random, BoundingBox bb, ChunkPos chunk, BlockPos reference) {
			this.level(level, bb, Blocks.SAND.defaultBlockState(), Blocks.SANDSTONE.defaultBlockState());
			SmoothNoise n = new SmoothNoise(this.seed);
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (int x = bb.minX(); x <= bb.maxX(); x++) for (int z = bb.minZ(); z <= bb.maxZ(); z++) {
				int dx = x - this.cx, dz = z - this.cz;
				if (dx * dx + dz * dz > this.radius * this.radius) continue;
				double s = this.shore(n, dx, dz);
				if (s < 0) {
					int depth = 1 + (int) Math.min(4, -s * 0.7);
					for (int d = 0; d < depth; d++) level.setBlock(pos.set(x, this.y - d, z), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
					level.setBlock(pos.set(x, this.y - depth, z), (n.at(x, z, 4) > 0.6 ? Blocks.CLAY : Blocks.SAND).defaultBlockState(), Block.UPDATE_CLIENTS);
					if (depth >= 2 && random.nextInt(7) == 0) level.setBlock(pos.set(x, this.y - depth + 1, z), Blocks.SEAGRASS.defaultBlockState(), Block.UPDATE_CLIENTS);
				} else if (s < 5 + n.at(dx, dz, 7) * 6) {
					level.setBlock(pos.set(x, this.y, z), Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
					level.setBlock(pos.set(x, this.y - 1, z), Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS);
					if (this.camp(dx, dz)) continue;
					int r = random.nextInt(20);
					BlockState plant = r < 8 ? Blocks.SHORT_GRASS.defaultBlockState() : r < 10 ? Blocks.FERN.defaultBlockState() : r == 10 ? Blocks.BUSH.defaultBlockState()
						: r == 11 && n.at(dx, dz, 6) > 0.5 ? Blocks.POPPY.defaultBlockState() : null;
					if (plant != null) level.setBlock(pos.set(x, this.y + 1, z), plant, Block.UPDATE_CLIENTS);
					if (s < 1 && random.nextInt(4) == 0 && this.wet(level, pos.set(x, this.y, z))) for (int h = 1; h <= 2 + random.nextInt(2); h++) level.setBlock(new BlockPos(x, this.y + h, z), Blocks.SUGAR_CANE.defaultBlockState(), Block.UPDATE_CLIENTS);
				}
			}
			this.stamp(level, bb);
			this.palms(level, bb, n);
			this.camp(level, bb);
		}

		private boolean wet(WorldGenLevel level, BlockPos pos) {
			for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(pos.relative(d)).is(Blocks.WATER)) return true;
			return false;
		}

		private void palms(WorldGenLevel level, BoundingBox bb, SmoothNoise n) {
			RandomSource fixed = RandomSource.create(this.seed);
			List<BlockPos> used = new ArrayList<>();
			for (int i = 0; i < 60 && used.size() < 11; i++) {
				double a = fixed.nextDouble() * Math.PI * 2, r = 9 + fixed.nextDouble() * 11;
				int dx = (int) (Math.cos(a) * r), dz = (int) (Math.sin(a) * r);
				double s = this.shore(n, dx, dz);
				BlockPos p = new BlockPos(this.cx + dx, this.y + 1, this.cz + dz);
				long tree = fixed.nextLong();
				if (s < 1 || s > 8 || this.camp(dx, dz) || used.stream().anyMatch(o -> o.distSqr(p) < 16)) continue;
				used.add(p);
				DatePalm.build(RandomSource.create(tree), p, (at, state) -> {
					if (!bb.isInside(at)) return;
					BlockState old = level.getBlockState(at);
					if (old.isAir() || old.canBeReplaced()) level.setBlock(at, state, Block.UPDATE_CLIENTS);
				});
			}
		}

		/** Rastplatz am Ostufer: Feuer, Sonnensegel, Krüge. Hier hält die Karawane. */
		private boolean camp(int dx, int dz) {
			return dx >= 13 && dx <= 20 && Math.abs(dz) <= 4;
		}

		private void camp(WorldGenLevel level, BoundingBox bb) {
			for (int dx = 13; dx <= 20; dx++) for (int dz = -4; dz <= 4; dz++) {
				this.put(level, bb, dx, 0, dz, Blocks.SAND.defaultBlockState());
				this.put(level, bb, dx, -1, dz, Blocks.SANDSTONE.defaultBlockState());
				for (int h = 1; h <= 5; h++) this.put(level, bb, dx, h, dz, Blocks.AIR.defaultBlockState());
			}
			this.put(level, bb, 15, 1, 0, Blocks.CAMPFIRE.defaultBlockState());
			DyeColor color = new DyeColor[] {DyeColor.RED, DyeColor.CYAN, DyeColor.YELLOW, DyeColor.ORANGE}[(int) (this.seed >>> 8 & 3)];
			for (int x = 0; x < 3; x++) for (int z = 0; z < 5; z++) {
				boolean corner = (x == 0 || x == 2) && (z == 0 || z == 4);
				if (corner) for (int h = 1; h <= 2; h++) this.put(level, bb, 18 + x, h, z - 2, CaravanBlocks.DATE_PALM.fence.defaultBlockState());
				BlockState sail = CaravanBlocks.SUN_SAILS.get(color).defaultBlockState().setValue(SunSailBlock.SIDES.get(Direction.WEST), x > 0).setValue(SunSailBlock.SIDES.get(Direction.EAST), x < 2)
					.setValue(SunSailBlock.SIDES.get(Direction.NORTH), z > 0).setValue(SunSailBlock.SIDES.get(Direction.SOUTH), z < 4);
				this.put(level, bb, 18 + x, 3, z - 2, sail);
			}
			this.put(level, bb, 19, 2, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
			this.put(level, bb, 20, 1, 0, CaravanBlocks.CLAY_JAR.defaultBlockState());
			this.put(level, bb, 20, 1, 1, Blocks.BARREL.defaultBlockState());
			this.put(level, bb, 19, 1, -1, CaravanBlocks.SHAGGY_CARPET.defaultBlockState());
			this.put(level, bb, 19, 1, 0, CaravanBlocks.SHAGGY_CARPET.defaultBlockState());
			this.put(level, bb, 19, 1, 1, CaravanBlocks.SHAGGY_CARPET.defaultBlockState());
		}

		private void put(WorldGenLevel level, BoundingBox bb, int dx, int dy, int dz, BlockState state) {
			BlockPos p = new BlockPos(this.cx + dx, this.y + dy, this.cz + dz);
			if (bb.isInside(p)) level.setBlock(p, state, Block.UPDATE_CLIENTS);
		}

		/** Die Oase bekommt ihr eigenes Biom, damit Gras, Wasser und Tiere passen. */
		private void stamp(WorldGenLevel level, BoundingBox bb) {
			Holder<Biome> oasis = level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(CaravanTags.PALM_OASIS);
			ChunkAccess chunk = level.getChunk(bb.getCenter());
			chunk.fillBiomes((x, y, z) -> {
				int dx = x + 2 - this.cx, dz = z + 2 - this.cz;
				return y > this.y - 12 && dx * dx + dz * dz <= (this.radius + 2) * (this.radius + 2) ? oasis : chunk.getBiome(x, y, z);
			});
		}
	}
}
