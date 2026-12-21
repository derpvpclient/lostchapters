package de.derpvpclient.lostchapters.shroom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/**
 * Riesenpilz, höher als die Bäume: dicker Stiel, Hut als Kuppel (flat = false) oder als breiter, an den Rändern hängender Schirm.
 * Unter dem Hut hängen Leuchtblöcke (glow), die den Wald nachts erhellen.
 */
public record GiantMushroomFeature(BlockState cap, BlockState glow, boolean flat, int minHeight, int maxHeight) implements Feature {
	public static final MapCodec<GiantMushroomFeature> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
		BlockState.CODEC.fieldOf("cap").forGetter(GiantMushroomFeature::cap),
		BlockState.CODEC.fieldOf("glow").forGetter(GiantMushroomFeature::glow),
		Codec.BOOL.fieldOf("flat").forGetter(GiantMushroomFeature::flat),
		Codec.INT.fieldOf("min_height").forGetter(GiantMushroomFeature::minHeight),
		Codec.INT.fieldOf("max_height").forGetter(GiantMushroomFeature::maxHeight)
	).apply(i, GiantMushroomFeature::new));

	@Override
	public MapCodec<GiantMushroomFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		BlockState ground = level.getBlockState(origin.below());
		if (!ground.is(BlockTags.DIRT) && !ground.is(Blocks.MYCELIUM)) return false;
		int height = this.minHeight + random.nextInt(this.maxHeight - this.minHeight + 1);
		int thick = height >= 14 ? 2 : 1;
		int radius = Math.max(4, Math.min(9, height / 3 + (this.flat ? 2 : 0)));
		if (origin.getY() + height + 3 >= level.getMaxY()) return false;
		// Platz für den Stiel?
		for (int y = 0; y < height; y++) for (int dx = 0; dx < thick; dx++) for (int dz = 0; dz < thick; dz++)
			if (!replaceable(level.getBlockState(origin.offset(dx, y, dz)))) return false;
		BlockState stem = Blocks.MUSHROOM_STEM.defaultBlockState().setValue(HugeMushroomBlock.UP, false).setValue(HugeMushroomBlock.DOWN, false);
		for (int y = 0; y < height; y++) for (int dx = 0; dx < thick; dx++) for (int dz = 0; dz < thick; dz++)
			level.setBlock(origin.offset(dx, y, dz), stem, 2);
		double cx = origin.getX() + (thick - 1) / 2.0, cz = origin.getZ() + (thick - 1) / 2.0;
		int top = origin.getY() + height;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (int dx = -radius - 1; dx <= radius + thick; dx++) for (int dz = -radius - 1; dz <= radius + thick; dz++) {
			int x = origin.getX() + dx, z = origin.getZ() + dz;
			double d = Math.hypot(x - cx, z - cz);
			if (d > radius + 0.5) continue;
			int y;
			if (this.flat) {
				// Schirm: flach, am Rand eine Reihe tiefer.
				y = d > radius - 1.2 ? top - 1 : top;
			} else {
				// Kuppel.
				y = top + (int) Math.round(Math.sqrt(Math.max(0, radius * radius - d * d)) * 0.6) - (int) (radius * 0.2);
			}
			this.cap(level, pos.set(x, y, z));
			// Kuppelrand nach unten schließen.
			if (!this.flat && d > radius - 1.5) for (int k = 1; k <= 2; k++) this.cap(level, pos.set(x, y - k, z));
			// Leuchtende Lamellen unter dem Hut.
			if (d > thick && d < radius - 0.5 && random.nextInt(7) == 0 && level.getBlockState(pos.set(x, y - 1, z)).isAir())
				level.setBlock(pos, this.glow, 2);
		}
		return true;
	}

	private void cap(WorldGenLevel level, BlockPos pos) {
		if (replaceable(level.getBlockState(pos))) level.setBlock(pos, this.cap, 2);
	}

	private static boolean replaceable(BlockState state) {
		return state.isAir() || state.is(BlockTags.LEAVES) || state.is(BlockTags.REPLACEABLE_BY_TREES);
	}
}
