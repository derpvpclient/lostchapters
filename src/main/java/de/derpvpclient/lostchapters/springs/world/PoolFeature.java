package de.derpvpclient.lostchapters.springs.world;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.springs.SpringBlocks;
import de.derpvpclient.lostchapters.springs.SpringTags;
import de.derpvpclient.lostchapters.springs.entity.SpringEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Heiße Quelle: ein rundliches Becken mit Steinrand. Außen kann man sitzen, in der Mitte ist es zwei tief, dort liegt der Quellstein. */
public record PoolFeature() implements Feature {
	public static final MapCodec<PoolFeature> CODEC = MapCodec.unit(new PoolFeature());
	/** Bis hierhin (Becken = 1) reicht der Rand. */
	private static final double RIM = 1.4;
	private static final int STEEP = 4;

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("hot_spring_pool"), CODEC);
	}

	@Override
	public MapCodec<PoolFeature> codec() {
		return CODEC;
	}

	private static int ground(WorldGenLevel level, int x, int z) {
		return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		// Von der Chunkmitte aus passt auch das größte Becken in die Nachbarchunks.
		int cx = (origin.getX() & ~15) + 5 + random.nextInt(6), cz = (origin.getZ() & ~15) + 5 + random.nextInt(6);
		double a = 3.6 + random.nextDouble() * 3.2, b = 3.2 + random.nextDouble() * 2.6, turn = random.nextDouble() * Math.PI, p1 = random.nextDouble() * 6.28, p2 = random.nextDouble() * 6.28;
		int reach = (int) Math.ceil(Math.max(a, b) * RIM * 1.2);
		int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE;
		for (int dx = -reach; dx <= reach; dx++) for (int dz = -reach; dz <= reach; dz++) {
			if (shape(dx, dz, a, b, turn, p1, p2) > RIM) continue;
			int g = ground(level, cx + dx, cz + dz);
			low = Math.min(low, g);
			high = Math.max(high, g);
			if (!level.getBlockState(new BlockPos(cx + dx, g, cz + dz)).is(Blocks.GRASS_BLOCK)) return false;
		}
		if (high - low > STEEP || low < level.getSeaLevel() || !level.getBiome(new BlockPos(cx, low, cz)).is(SpringTags.HOT_SPRINGS)) return false;
		int water = low + (high - low > 1 ? 1 : 0);
		for (int dx = -reach; dx <= reach; dx++) for (int dz = -reach; dz <= reach; dz++) {
			double f = shape(dx, dz, a, b, turn, p1, p2);
			if (f > RIM) continue;
			int x = cx + dx, z = cz + dz, g = ground(level, x, z);
			boolean pool = f < 1;
			// Ein Hang darf hinter dem Becken stehen bleiben, steigt vom Wasser aus aber in Stufen an.
			int top = pool ? water : f < 1.2 ? water + (random.nextInt(7) == 0 ? 1 : 0) : Math.clamp(g, water - 1, water + 1 + (int) ((f - 1.2) * 12));
			for (int y = Math.max(g, top) + 2; y > top; y--) set(level, x, y, z, Blocks.AIR.defaultBlockState());
			int bed = pool ? water - (f < 0.55 ? 2 : 1) : top;
			for (int y = bed + 1; y <= water && pool; y++) set(level, x, y, z, SpringBlocks.HOT_SPRING_WATER.defaultBlockState());
			for (int y = bed; y >= Math.min(g, bed - 1); y--) set(level, x, y, z, pool && y == bed && (f < 0.45 || f < 0.8 && random.nextInt(4) == 0) ? SpringBlocks.SPRING_STONE.defaultBlockState() : stone(random));
			if (!pool && f >= 1.2 && top == g && random.nextInt(3) > 0) set(level, x, top, z, Blocks.GRASS_BLOCK.defaultBlockState());
		}
		if (random.nextInt(3) == 0) for (int i = 1 + random.nextInt(2); i > 0; i--) {
			var tanuki = SpringEntities.TANUKI.create(level.getLevel(), EntitySpawnReason.CHUNK_GENERATION);
			if (tanuki == null) break;
			tanuki.snapTo(cx + 0.5 + (random.nextDouble() - 0.5) * a, water, cz + 0.5 + (random.nextDouble() - 0.5) * b, random.nextInt(360), 0);
			tanuki.setPersistenceRequired();
			level.addFreshEntityWithPassengers(tanuki);
		}
		return true;
	}

	/** Abstand von der Mitte: unter 1 liegt das Becken. Zwei Wellen machen aus der Ellipse eine natürliche Form. */
	private static double shape(int dx, int dz, double a, double b, double turn, double p1, double p2) {
		double x = dx * Math.cos(turn) + dz * Math.sin(turn), z = -dx * Math.sin(turn) + dz * Math.cos(turn), angle = Math.atan2(z, x);
		return Math.sqrt(x * x / (a * a) + z * z / (b * b)) * (1 + 0.12 * Math.sin(angle * 2 + p1) + 0.08 * Math.sin(angle * 3 + p2));
	}

	private static BlockState stone(RandomSource random) {
		int r = random.nextInt(20);
		return (r < 11 ? Blocks.STONE : r < 16 ? Blocks.ANDESITE : r < 18 ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE).defaultBlockState();
	}

	private static void set(WorldGenLevel level, int x, int y, int z, BlockState state) {
		level.setBlock(new BlockPos(x, y, z), state, Block.UPDATE_CLIENTS);
	}
}
