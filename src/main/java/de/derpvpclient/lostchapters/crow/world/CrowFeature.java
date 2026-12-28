package de.derpvpclient.lostchapters.crow.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.crow.CrowBlocks;
import de.derpvpclient.lostchapters.crow.CrowTags;
import de.derpvpclient.lostchapters.crow.block.CrowNestBlock;
import de.derpvpclient.lostchapters.crow.block.CrowNestBlockEntity;
import de.derpvpclient.lostchapters.crow.entity.CrowEntities;
import de.derpvpclient.lostchapters.storm.world.SmoothNoise;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Bewuchs der Krähenfelder: Wildkorn in großen Flächen, einzelne verlassene Äcker mit Vogelscheuche und tote Bäume mit Nest. */
public record CrowFeature(Kind kind) implements Feature {
	public static final MapCodec<CrowFeature> CODEC = Kind.CODEC.fieldOf("kind").xmap(CrowFeature::new, CrowFeature::kind);

	public enum Kind implements StringRepresentable {
		GRAIN("grain"), OLD_FIELD("old_field"), NEST_TREE("nest_tree");

		public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
		private final String name;

		Kind(String name) {
			this.name = name;
		}

		@Override
		public String getSerializedName() {
			return this.name;
		}
	}

	private static final int UPDATE = Block.UPDATE_CLIENTS;

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("crow_fields"), CODEC);
	}

	@Override
	public MapCodec<CrowFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		return switch (this.kind) {
			case GRAIN -> grain(level, random, origin.getX() & ~15, origin.getZ() & ~15);
			case OLD_FIELD -> oldField(level, random, origin);
			case NEST_TREE -> nestTree(level, random, origin);
		};
	}

	/** Dicht an dicht in weiten Feldern, dazwischen Schneisen aus kurzem Gras. */
	private static boolean grain(WorldGenLevel level, RandomSource random, int x0, int z0) {
		SmoothNoise noise = new SmoothNoise(level.getSeed() ^ 0xC20BL);
		for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
			double field = noise.at(x, z, 38) * 0.75 + noise.at(x + 700, z, 11) * 0.25;
			if (random.nextDouble() > (field - 0.36) * 9) continue;
			BlockPos at = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
			if (level.isEmptyBlock(at) && level.getBlockState(at.below()).is(Blocks.GRASS_BLOCK) && level.getBiome(at).is(CrowTags.CROW_FIELDS)) level.setBlock(at, CrowBlocks.WILD_GRAIN.defaultBlockState(), UPDATE);
		}
		return true;
	}

	/** Kleiner Acker, den niemand mehr erntet. In der Mitte steht eine Vogelscheuche, und manche davon lebt. */
	private static boolean oldField(WorldGenLevel level, RandomSource random, BlockPos origin) {
		int w = 3 + random.nextInt(3), d = 3 + random.nextInt(2), y = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, origin.getX(), origin.getZ());
		for (int[] c : new int[][] {{-w, -d}, {w, -d}, {-w, d}, {w, d}, {0, 0}}) {
			BlockPos p = new BlockPos(origin.getX() + c[0], level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX() + c[0], origin.getZ() + c[1]) - 1, origin.getZ() + c[1]);
			if (Math.abs(p.getY() + 1 - y) > 1 || !level.getBlockState(p).is(Blocks.GRASS_BLOCK)) return false;
		}
		BlockPos middle = null;
		for (int dx = -w; dx <= w; dx++) for (int dz = -d; dz <= d; dz++) {
			int x = origin.getX() + dx, z = origin.getZ() + dz;
			BlockPos ground = new BlockPos(x, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1, z);
			if (Math.abs(ground.getY() + 1 - y) > 1 || !level.getBlockState(ground).is(Blocks.GRASS_BLOCK) || !level.getBlockState(ground.above()).canBeReplaced()) continue;
			boolean centre = dx == 0 && dz == 0, rim = Math.abs(dx) == w && Math.abs(dz) == d;
			if (rim || random.nextInt(9) == 0) {
				level.setBlock(ground, Blocks.COARSE_DIRT.defaultBlockState(), UPDATE);
				continue;
			}
			level.setBlock(ground, centre ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 7), UPDATE);
			level.setBlock(ground.above(), centre ? Blocks.AIR.defaultBlockState() : wheat(random), UPDATE);
			if (centre) middle = ground.above();
		}
		if (middle != null) spawn(level, random.nextInt(4) == 0 ? CrowEntities.STRAWMAN : CrowEntities.SCARECROW, middle, random.nextInt(8) * 45.0F);
		return true;
	}

	static BlockState wheat(RandomSource random) {
		int age = random.nextInt(6) == 0 ? 4 + random.nextInt(3) : CropBlock.MAX_AGE;
		return Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE, age);
	}

	static void spawn(WorldGenLevel level, EntityType<?> type, BlockPos at, float turn) {
		Entity entity = type.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
		if (entity == null) return;
		entity.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, turn, 0.0F);
		entity.setYHeadRot(turn);
		entity.setYBodyRot(turn);
		if (entity instanceof Mob mob) {
			mob.setPersistenceRequired();
			mob.finalizeSpawn(level, level.getCurrentDifficultyAt(at), EntitySpawnReason.STRUCTURE, null);
		}
		level.addFreshEntityWithPassengers(entity);
	}

	private static boolean nestTree(WorldGenLevel level, RandomSource random, BlockPos origin) {
		BlockPos foot = new BlockPos(origin.getX(), level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ()), origin.getZ());
		if (!level.getBlockState(foot.below()).is(Blocks.GRASS_BLOCK)) return false;
		for (int y = 1; y < 9; y++) if (!level.getBlockState(foot.above(y)).canBeReplaced()) return false;
		deadTree(random, foot, (p, state) -> {
			if (level.getBlockState(p).canBeReplaced()) setTree(level, p, state);
		});
		for (int i = random.nextInt(3); i > 0; i--) spawn(level, CrowEntities.CROW, foot.offset(1 - random.nextInt(3), 0, 2), random.nextInt(360));
		return true;
	}

	static void setTree(WorldGenLevel level, BlockPos p, BlockState state) {
		level.setBlock(p, state, UPDATE);
		if (state.is(CrowBlocks.CROW_NEST) && level.getBlockEntity(p) instanceof CrowNestBlockEntity nest) nest.fillLater();
	}

	/** Kahler Baum: ein Stamm, drei bis vier knorrige Äste, oben im Stamm das Nest. */
	static void deadTree(RandomSource random, BlockPos foot, BiConsumer<BlockPos, BlockState> out) {
		int height = 5 + random.nextInt(3);
		BlockState log = Blocks.POPLAR_LOG.defaultBlockState();
		for (int y = 0; y < height; y++) out.accept(foot.above(y), log);
		out.accept(foot.above(height), CrowBlocks.CROW_NEST.defaultBlockState().setValue(CrowNestBlock.FULL, true));
		int turn = random.nextInt(4), branches = 3 + random.nextInt(2);
		for (int i = 0; i < branches; i++) {
			Direction side = Direction.from2DDataValue(turn + i);
			BlockPos p = foot.above(Math.max(2, height - 1 - i));
			int length = 1 + random.nextInt(2);
			for (int n = 1; n <= length; n++) out.accept(p.relative(side, n), log.setValue(RotatedPillarBlock.AXIS, side.getAxis()));
			for (int n = 1; n <= 1 + random.nextInt(2); n++) out.accept(p.relative(side, length + (n == 1 && length == 1 ? 1 : 0)).above(n), log);
		}
	}
}
