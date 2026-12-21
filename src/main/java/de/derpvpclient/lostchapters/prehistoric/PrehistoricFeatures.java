package de.derpvpclient.lostchapters.prehistoric;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Weltgenerierung des Urzeittals: Baumfarne und Teergruben. */
public final class PrehistoricFeatures {
	private PrehistoricFeatures() {}

	/** Baumfarn: schlanker Stamm, oben ein Schopf aus acht Wedeln, die sich nach außen und unten biegen. */
	public record GiantFern() implements Feature {
		public static final MapCodec<GiantFern> CODEC = MapCodec.unit(GiantFern::new);

		@Override
		public MapCodec<GiantFern> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			if (!level.getBlockState(origin.below()).is(BlockTags.DIRT)) return false;
			int height = 5 + random.nextInt(6);
			for (int y = 0; y < height + 2; y++) if (!free(level.getBlockState(origin.above(y)))) return false;
			BlockState trunk = Blocks.JUNGLE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
			for (int y = 0; y < height; y++) level.setBlock(origin.above(y), trunk, 2);
			BlockState frond = PrehistoricSetup.FERN_FROND.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
			BlockPos top = origin.above(height);
			set(level, top, frond);
			set(level, top.above(), frond);
			double turn = random.nextDouble() * Math.PI;
			for (int i = 0; i < 8; i++) {
				double a = turn + i * Math.PI / 4;
				int length = 4 + random.nextInt(3);
				for (int s = 1; s <= length; s++) {
					double y = 0.6 - 0.12 * s * s; // erst leicht hoch, dann hängt der Wedel durch
					set(level, top.offset((int) Math.round(Math.cos(a) * s), (int) Math.round(y), (int) Math.round(Math.sin(a) * s)), frond);
				}
			}
			return true;
		}
	}

	/** Teergrube: ein flacher, unregelmäßiger Tümpel aus Teer, darin ragen alte Knochen heraus. */
	public record TarPit() implements Feature {
		public static final MapCodec<TarPit> CODEC = MapCodec.unit(TarPit::new);

		@Override
		public MapCodec<TarPit> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			BlockPos ground = origin.below();
			if (!level.getBlockState(ground).is(BlockTags.DIRT)) return false;
			int rx = 2 + random.nextInt(3), rz = 2 + random.nextInt(3);
			BlockState tar = PrehistoricSetup.TAR.defaultBlockState();
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			for (int dx = -rx; dx <= rx; dx++) for (int dz = -rz; dz <= rz; dz++) {
				double d = (double) (dx * dx) / (rx * rx) + (double) (dz * dz) / (rz * rz);
				if (d > 1.0 + random.nextDouble() * 0.2) continue;
				int depth = d < 0.4 ? 3 : 2;
				for (int k = 0; k < depth; k++) {
					pos.set(ground.getX() + dx, ground.getY() - k, ground.getZ() + dz);
					if (level.getBlockState(pos).is(BlockTags.DIRT) || level.getBlockState(pos).is(BlockTags.BASE_STONE_OVERWORLD)) level.setBlock(pos, tar, 2);
				}
				// Pflanzen über dem Teer entfernen.
				pos.set(ground.getX() + dx, ground.getY() + 1, ground.getZ() + dz);
				if (level.getBlockState(pos).is(BlockTags.REPLACEABLE)) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
				if (d < 0.6 && random.nextInt(14) == 0)
					level.setBlock(pos, Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.values()[random.nextInt(3)]), 2);
			}
			return true;
		}
	}

	private static boolean free(BlockState state) {
		return state.isAir() || state.is(BlockTags.REPLACEABLE_BY_TREES) || state.is(BlockTags.LEAVES);
	}

	private static void set(WorldGenLevel level, BlockPos pos, BlockState state) {
		if (free(level.getBlockState(pos))) level.setBlock(pos, state, 2);
	}
}
