package de.derpvpclient.lostchapters.roots.world;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.roots.RootBlocks;
import de.derpvpclient.lostchapters.roots.RootTags;
import de.derpvpclient.lostchapters.roots.block.GlowTuberBlock;
import de.derpvpclient.lostchapters.roots.block.RootStrandBlock;
import de.derpvpclient.lostchapters.storm.world.SmoothNoise;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Bewuchs der Wurzelhöhlen: Humus und Moos am Boden, dicke Wurzeln quer durch die Höhlen, Stränge und Leuchtknollen. */
public record RootFeature() implements Feature {
	public static final MapCodec<RootFeature> CODEC = MapCodec.unit(new RootFeature());
	private static final int UPDATE = Block.UPDATE_CLIENTS;

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("root_caves"), CODEC);
	}

	@Override
	public MapCodec<RootFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		int x0 = origin.getX() & ~15, z0 = origin.getZ() & ~15;
		for (int i = 0; i < 40; i++) thickRoot(level, random, new BlockPos(x0 + random.nextInt(16), level.getMinY() + 8 + random.nextInt(Math.max(1, 80 - level.getMinY())), z0 + random.nextInt(16)));
		SmoothNoise noise = new SmoothNoise(level.getSeed() ^ 0x3007CL);
		BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
		for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
			int top = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 6;
			double soil = noise.at(x, z, 13) * 0.7 + noise.at(x + 500, z, 5) * 0.3;
			boolean wasAir = false;
			for (int y = level.getMinY() + 6; y <= top; y++) {
				boolean air = level.getBlockState(at.set(x, y, z)).isAir();
				if (air != wasAir && level.getBiome(at).is(RootTags.ROOT_CAVES)) {
					if (air) floor(level, random, at.immutable(), soil);
					else ceiling(level, random, at.below(), soil);
				}
				wasAir = air;
			}
		}
		return true;
	}

	static boolean natural(BlockState s) {
		return s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.SUBSTRATE_OVERWORLD) || s.is(Blocks.GRAVEL) || s.is(Blocks.CLAY) || s.is(RootBlocks.HUMUS);
	}

	/** at = erster freier Block über dem Boden. */
	static void floor(WorldGenLevel level, RandomSource random, BlockPos at, double soil) {
		BlockPos ground = at.below();
		if (!natural(level.getBlockState(ground))) {
			if (level.getBlockState(ground).is(RootTags.ROOTWOOD_LOGS) && random.nextInt(16) == 0) tuber(level, random, at, Direction.UP);
			return;
		}
		if (soil < 0.36) return;
		boolean moss = soil > 0.6;
		level.setBlock(ground, (moss ? Blocks.MOSS_BLOCK : RootBlocks.HUMUS).defaultBlockState(), UPDATE);
		if (natural(level.getBlockState(ground.below()))) level.setBlock(ground.below(), RootBlocks.HUMUS.defaultBlockState(), UPDATE);
		int r = random.nextInt(100);
		if (r < 2) tuber(level, random, at, Direction.UP);
		else if (moss && r < 26) level.setBlock(at, Blocks.MOSS_CARPET.defaultBlockState(), UPDATE);
		else if (moss && r < 40) level.setBlock(at, Blocks.FERN.defaultBlockState(), UPDATE);
		else if (r < 5) level.setBlock(at, Blocks.BROWN_MUSHROOM.defaultBlockState(), UPDATE);
	}

	/** at = letzter freier Block unter der Decke. */
	static void ceiling(WorldGenLevel level, RandomSource random, BlockPos at, double soil) {
		BlockPos roof = at.above();
		if (!level.getBlockState(at).isAir()) return;
		boolean wood = level.getBlockState(roof).is(RootTags.ROOTWOOD_LOGS);
		if (!wood && !natural(level.getBlockState(roof)) || soil < 0.3 && !wood) return;
		if (!wood) level.setBlock(roof, (random.nextInt(3) == 0 ? Blocks.ROOTED_DIRT : RootBlocks.HUMUS).defaultBlockState(), UPDATE);
		int r = random.nextInt(100);
		if (r < 7) strand(level, at, 1 + random.nextInt(7));
		else if (r < 26 && !wood) level.setBlock(at, Blocks.HANGING_ROOTS.defaultBlockState(), UPDATE);
		else if (r < 28) tuber(level, random, at, Direction.DOWN);
	}

	static void strand(WorldGenLevel level, BlockPos top, int length) {
		// Unten bleibt immer Platz zum Durchlaufen.
		int free = 0;
		while (free < length + 2 && level.getBlockState(top.below(free)).isAir()) free++;
		length = Math.min(length, free - 2);
		for (int i = 0; i < length; i++) level.setBlock(top.below(i), RootBlocks.ROOT_STRAND.defaultBlockState().setValue(RootStrandBlock.TIP, i == length - 1), UPDATE);
	}

	static void tuber(WorldGenLevel level, RandomSource random, BlockPos at, Direction side) {
		BlockState state = RootBlocks.GLOW_TUBER.defaultBlockState().setValue(GlowTuberBlock.FACING, side).setValue(GlowTuberBlock.AGE, random.nextInt(3));
		if (level.getBlockState(at).isAir() && state.canSurvive(level, at)) level.setBlock(at, state, UPDATE);
	}

	// ---------- Dicke Wurzeln ----------

	/** Kommt an der Decke heraus, biegt sich durch die Höhle und verschwindet im Boden. */
	private static void thickRoot(WorldGenLevel level, RandomSource random, BlockPos from) {
		if (!level.getBlockState(from).isAir() || !level.getBiome(from).is(RootTags.ROOT_CAVES)) return;
		BlockPos up = from, down = from;
		while (level.getBlockState(up).isAir() && up.getY() - from.getY() < 20) up = up.above();
		double turn = random.nextDouble() * Math.PI * 2;
		int reach = 3 + random.nextInt(8);
		down = new BlockPos(from.getX() + (int) Math.round(Math.cos(turn) * reach), from.getY(), from.getZ() + (int) Math.round(Math.sin(turn) * reach));
		while (level.getBlockState(down).isAir() && from.getY() - down.getY() < 20) down = down.below();
		int height = up.getY() - down.getY();
		if (height < 5 || height > 26 || !natural(level.getBlockState(up)) && !level.getBlockState(up).is(RootTags.ROOTWOOD_LOGS)) return;
		curve(level, random, up.above(2), down.below(2), random.nextInt(3) == 0 ? 1.45 : 0.9, 1.5 + random.nextDouble() * 2.5);
	}

	/** Geschwungene Wurzel zwischen zwei Punkten. Nur durch Luft und natürlichen Boden. */
	static void curve(WorldGenLevel level, RandomSource random, BlockPos a, BlockPos b, double radius, double bend) {
		double dx = b.getX() - a.getX(), dy = b.getY() - a.getY(), dz = b.getZ() - a.getZ(), length = Math.sqrt(dx * dx + dy * dy + dz * dz);
		double side = random.nextDouble() * Math.PI * 2;
		int steps = (int) Math.ceil(length * 1.6);
		double px = a.getX(), py = a.getY(), pz = a.getZ();
		for (int i = 0; i <= steps; i++) {
			double t = i / (double) steps, arc = Math.sin(t * Math.PI) * bend, wave = Math.sin(t * Math.PI * 3) * bend * 0.3;
			// Oben fällt die Wurzel steil, unten läuft sie flach aus.
			double s = t * t * (3 - 2 * t);
			double x = a.getX() + dx * s + Math.cos(side) * arc - Math.sin(side) * wave, y = a.getY() + dy * t, z = a.getZ() + dz * s + Math.sin(side) * arc + Math.cos(side) * wave;
			blob(level, random, x, y, z, radius * (1.15 - 0.45 * t), axis(x - px, y - py, z - pz));
			px = x;
			py = y;
			pz = z;
		}
	}

	static Direction.Axis axis(double dx, double dy, double dz) {
		dx = Math.abs(dx);
		dy = Math.abs(dy);
		dz = Math.abs(dz);
		return dy >= dx && dy >= dz ? Direction.Axis.Y : dx > dz ? Direction.Axis.X : Direction.Axis.Z;
	}

	private static void blob(WorldGenLevel level, RandomSource random, double x, double y, double z, double r, Direction.Axis axis) {
		int n = (int) Math.ceil(r);
		BlockPos mid = BlockPos.containing(x + 0.5, y + 0.5, z + 0.5);
		for (BlockPos p : BlockPos.betweenClosed(mid.offset(-n, -n, -n), mid.offset(n, n, n))) {
			double ex = p.getX() - x, ey = p.getY() - y, ez = p.getZ() - z;
			if (ex * ex + ey * ey + ez * ez > r * r && !p.equals(mid)) continue;
			BlockState old = level.getBlockState(p);
			if (!old.isAir() && !old.canBeReplaced() && !natural(old) || !old.getFluidState().isEmpty()) continue;
			level.setBlock(p, wood(random, axis), UPDATE);
		}
	}

	/** Meist Rinde, dazwischen leuchtende Stellen. */
	static BlockState wood(RandomSource random, Direction.Axis axis) {
		return (random.nextInt(11) == 0 ? RootBlocks.GLOWING_ROOT : RootBlocks.ROOT.log).defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
	}
}
