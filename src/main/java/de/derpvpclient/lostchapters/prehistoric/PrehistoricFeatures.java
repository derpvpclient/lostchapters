package de.derpvpclient.lostchapters.prehistoric;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;

/** Weltgenerierung des Urzeittals: Baumfarne, Schuppenbäume, Teergruben und Tümpel, Riesenskelette und Nester. */
public final class PrehistoricFeatures {
	private PrehistoricFeatures() {}

	/** Sammelt Stamm und Laub eines Baums und setzt am Ende beides, das Laub mit dem richtigen Abstand zum Stamm. */
	private static final class Tree {
		private final WorldGenLevel level;
		private final Block leaves;
		private final Set<BlockPos> logs = new HashSet<>();
		private final Set<BlockPos> foliage = new HashSet<>();

		Tree(WorldGenLevel level, Block leaves) {
			this.level = level;
			this.leaves = leaves;
		}

		void log(BlockPos pos, Block block, Direction.Axis axis) {
			if (!free(this.level.getBlockState(pos))) return;
			this.level.setBlock(pos, block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis), 2);
			this.logs.add(pos.immutable());
		}

		void leaf(BlockPos pos) {
			this.foliage.add(pos.immutable());
		}

		/** Laub, das zu weit weg ist, bleibt dauerhaft stehen. Der Rest zerfällt, wenn man den Stamm fällt. */
		void finish() {
			Map<BlockPos, Integer> distance = new HashMap<>();
			ArrayDeque<BlockPos> open = new ArrayDeque<>(this.logs);
			this.logs.forEach(p -> distance.put(p, 0));
			while (!open.isEmpty()) {
				BlockPos pos = open.poll();
				for (Direction side : Direction.values()) {
					BlockPos next = pos.relative(side);
					if (!this.foliage.contains(next) || distance.containsKey(next)) continue;
					distance.put(next, distance.get(pos) + 1);
					open.add(next);
				}
			}
			for (BlockPos pos : this.foliage) {
				if (this.logs.contains(pos) || !free(this.level.getBlockState(pos))) continue;
				int d = distance.getOrDefault(pos, LeavesBlock.DECAY_DISTANCE);
				this.level.setBlock(pos, this.leaves.defaultBlockState().setValue(LeavesBlock.DISTANCE, Math.min(d, LeavesBlock.DECAY_DISTANCE)).setValue(LeavesBlock.PERSISTENT, d >= LeavesBlock.DECAY_DISTANCE), 2);
			}
		}
	}

	/** Baumfarn: schlanker, faseriger Stamm, oben ein Schopf aus acht Wedeln, die sich nach außen und unten biegen. */
	public record GiantFern() implements Feature {
		public static final MapCodec<GiantFern> CODEC = MapCodec.unit(GiantFern::new);

		@Override
		public MapCodec<GiantFern> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			if (!level.getBlockState(origin.below()).is(BlockTags.SUBSTRATE_OVERWORLD)) return false;
			// Mal kniehoch, mal ein richtiger Baum.
			boolean small = random.nextInt(3) == 0;
			int height = small ? 1 + random.nextInt(3) : 5 + random.nextInt(6);
			for (int y = 0; y < height + 2; y++) if (!free(level.getBlockState(origin.above(y)))) return false;
			Tree tree = new Tree(level, PrehistoricSetup.FERN_FROND);
			for (int y = 0; y < height; y++) tree.log(origin.above(y), PrehistoricSetup.FERN_TRUNK, Direction.Axis.Y);
			BlockPos top = origin.above(height);
			tree.leaf(top);
			double turn = random.nextDouble() * Math.PI;
			int arms = small ? 6 : 8;
			for (int i = 0; i < arms; i++) {
				double a = turn + i * Math.PI * 2 / arms;
				int length = small ? 2 + random.nextInt(2) : 4 + random.nextInt(3);
				BlockPos.MutableBlockPos tip = top.mutable();
				for (int s = 1; s <= length; s++) {
					// Erst leicht hoch, dann hängt der Wedel durch. Schritt für Schritt über die Flächen, damit er zusammenhängt.
					int x = top.getX() + (int) Math.round(Math.cos(a) * s), z = top.getZ() + (int) Math.round(Math.sin(a) * s);
					int y = top.getY() + (int) Math.round((small ? 0.4 : 0.7) - 0.12 * s * s);
					if (y > tip.getY()) tree.leaf(tip.setY(y));
					if (x != tip.getX()) tree.leaf(tip.setX(x));
					if (z != tip.getZ()) tree.leaf(tip.setZ(z));
					while (y < tip.getY()) tree.leaf(tip.setY(tip.getY() - 1));
				}
			}
			tree.finish();
			return true;
		}
	}

	/** Schuppenbaum: turmhoher, kahler Stamm. Oben gabelt er sich zweimal, an jeder Spitze sitzt ein Büschel langer Blätter. Junge Bäume sind ein Stab mit einem Büschel, manche alte liegen umgestürzt da. */
	public record ScaleTree() implements Feature {
		public static final MapCodec<ScaleTree> CODEC = MapCodec.unit(ScaleTree::new);

		@Override
		public MapCodec<ScaleTree> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			if (!level.getBlockState(origin.below()).is(BlockTags.SUBSTRATE_OVERWORLD)) return false;
			int kind = random.nextInt(20);
			if (kind == 0) return this.fallen(level, random, origin);
			if (kind < 6) return this.young(level, random, origin);
			int height = 13 + random.nextInt(8);
			if (origin.getY() + height + 12 > level.getMaxY()) return false;
			for (int y = 0; y < height + 6; y++) if (!free(level.getBlockState(origin.above(y)))) return false;
			Tree tree = new Tree(level, PrehistoricSetup.SCALE_LEAVES);
			for (int y = 0; y < height; y++) tree.log(origin.above(y), PrehistoricSetup.SCALE_LOG, Direction.Axis.Y);
			// Wurzelfuß: vier kurze Stützen, bis auf den Boden.
			for (Direction side : Direction.Plane.HORIZONTAL) {
				int up = random.nextInt(3);
				for (int y = up; y >= -3 && free(level.getBlockState(origin.relative(side).above(y))); y--) tree.log(origin.relative(side).above(y), PrehistoricSetup.SCALE_LOG, Direction.Axis.Y);
			}
			Direction main = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			for (Direction fork : new Direction[] {main, main.getOpposite()}) {
				BlockPos.MutableBlockPos pos = origin.above(height - 1).mutable();
				int length = 2 + random.nextInt(2);
				for (int s = 0; s < length; s++) this.step(tree, pos, fork);
				Direction side = fork.getClockWise();
				for (Direction twig : new Direction[] {side, side.getOpposite()}) {
					BlockPos.MutableBlockPos end = pos.mutable();
					int reach = 2 + random.nextInt(2);
					for (int s = 0; s < reach; s++) this.step(tree, end, twig);
					this.tuft(tree, end, random);
				}
			}
			tree.finish();
			return true;
		}

		/** Junger Baum: noch ungegabelt. */
		private boolean young(WorldGenLevel level, RandomSource random, BlockPos origin) {
			int height = 4 + random.nextInt(5);
			for (int y = 0; y < height + 3; y++) if (!free(level.getBlockState(origin.above(y)))) return false;
			Tree tree = new Tree(level, PrehistoricSetup.SCALE_LEAVES);
			for (int y = 0; y < height; y++) tree.log(origin.above(y), PrehistoricSetup.SCALE_LOG, Direction.Axis.Y);
			this.tuft(tree, origin.above(height - 1), random);
			tree.finish();
			return true;
		}

		/** Umgestürzter Baum: ein Stumpf und davor der liegende Stamm, nur auf ebenem Boden. */
		private boolean fallen(WorldGenLevel level, RandomSource random, BlockPos origin) {
			Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
			int length = 7 + random.nextInt(5);
			for (int i = 0; i < length + 2; i++) {
				BlockPos pos = origin.relative(side, i);
				if (!free(level.getBlockState(pos)) || !earth(level.getBlockState(pos.below()))) return false;
			}
			Tree tree = new Tree(level, PrehistoricSetup.SCALE_LEAVES);
			for (int y = 0; y < 2; y++) tree.log(origin.above(y), PrehistoricSetup.SCALE_LOG, Direction.Axis.Y);
			for (int i = 2; i < length + 2; i++) tree.log(origin.relative(side, i), PrehistoricSetup.SCALE_LOG, side.getAxis());
			return true;
		}

		/** Ein Block zur Seite und einer hoch. */
		private void step(Tree tree, BlockPos.MutableBlockPos pos, Direction side) {
			tree.log(pos.move(side), PrehistoricSetup.SCALE_LOG, side.getAxis());
			tree.log(pos.move(Direction.UP), PrehistoricSetup.SCALE_LOG, Direction.Axis.Y);
		}

		/** Büschel: oben rund, am Rand hängen einzelne Blätter herunter. */
		private void tuft(Tree tree, BlockPos center, RandomSource random) {
			for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
				int d = dx * dx + dz * dz;
				if (d > 5) continue;
				tree.leaf(center.offset(dx, 1, dz));
				if (d > 0) tree.leaf(center.offset(dx, 0, dz));
				if (d < 3) tree.leaf(center.offset(dx, 2, dz));
				if (d >= 4 && random.nextInt(3) > 0) for (int k = 1; k <= 1 + random.nextInt(2); k++) tree.leaf(center.offset(dx, -k, dz));
			}
		}
	}

	/** Flache Grube mit Teer (alte Knochen ragen heraus) oder mit Wasser über Schlamm. Nur auf ebenem Boden, damit nichts ausläuft. */
	public record Pit(boolean tar) implements Feature {
		public static final MapCodec<Pit> CODEC = Codec.BOOL.fieldOf("tar").xmap(Pit::new, Pit::tar);

		@Override
		public MapCodec<Pit> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			BlockPos ground = origin.below();
			int rx = 3 + random.nextInt(3), rz = 3 + random.nextInt(3);
			BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
			Set<BlockPos> area = new HashSet<>();
			for (int dx = -rx; dx <= rx; dx++) for (int dz = -rz; dz <= rz; dz++) {
				double d = (double) (dx * dx) / (rx * rx) + (double) (dz * dz) / (rz * rz);
				if (d <= 1.0 + random.nextDouble() * 0.2) area.add(ground.offset(dx, 0, dz));
			}
			// Grube und Rand müssen fester Boden auf einer Höhe sein.
			for (BlockPos p : area) for (Direction side : Direction.Plane.HORIZONTAL) {
				pos.setWithOffset(p, side);
				if (!earth(level.getBlockState(pos)) || !free(level.getBlockState(pos.move(Direction.UP)))) return false;
			}
			for (BlockPos p : area) {
				double d = Mth.square((double) (p.getX() - ground.getX()) / rx) + Mth.square((double) (p.getZ() - ground.getZ()) / rz);
				int depth = d < 0.4 ? 3 : 2;
				BlockState fill = this.tar ? PrehistoricSetup.TAR.defaultBlockState() : Blocks.WATER.defaultBlockState();
				for (int k = 0; k < depth; k++) level.setBlock(p.below(k), fill, 2);
				if (!this.tar) level.setBlock(p.below(depth), Blocks.MUD.defaultBlockState(), 2);
				clear(level, p.above());
				if (this.tar && d < 0.6 && random.nextInt(16) == 0) {
					Direction.Axis axis = Direction.Axis.values()[random.nextInt(3)];
					level.setBlock(p.above(), Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis), 2);
				}
			}
			return true;
		}
	}

	/** Riesenskelett: Wirbelsäule im Bogen, Rippen bis in den Boden, davor der Schädel. Unter den Rippen liegt seltsamer Kies. */
	public record Fossil() implements Feature {
		public static final MapCodec<Fossil> CODEC = MapCodec.unit(Fossil::new);
		private static final ResourceKey<LootTable> LOOT = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("archaeology/prehistoric_fossil"));

		@Override
		public MapCodec<Fossil> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(random), side = front.getClockWise();
			int length = 9 + random.nextInt(4), tail = 5, rib = 3 + random.nextInt(2);
			for (int i : new int[] {-tail, 0, length, length + 4}) {
				BlockPos p = origin.relative(front, i);
				if (Math.abs(level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, p.getX(), p.getZ()) - origin.getY()) > 1 || !level.getFluidState(p.below()).isEmpty()) return false;
			}
			for (int i = 0; i <= length; i++) {
				// Höchster Punkt in der Mitte des Brustkorbs.
				int top = rib + (int) Math.round(Math.sin(Math.PI * i / length) * 1.6);
				bone(level, origin.relative(front, i).above(top), front.getAxis());
				if (i % 2 != 0 || i == 0 || i == length) continue;
				int width = rib - (i < 3 || i > length - 3 ? 1 : 0);
				for (Direction s : new Direction[] {side, side.getOpposite()}) {
					if (random.nextInt(9) == 0) continue; // fehlende Rippe
					BlockPos p = origin.relative(front, i);
					for (int k = 1; k < width; k++) bone(level, p.relative(s, k).above(top), side.getAxis());
					int broken = random.nextInt(4) == 0 ? 1 + random.nextInt(2) : -1;
					for (int y = top - 1; y > broken; y--) bone(level, p.relative(s, width).above(y), Direction.Axis.Y);
				}
			}
			for (int i = 1; i <= tail; i++) bone(level, origin.relative(front, -i).above(Math.max(0, rib - i)), front.getAxis());
			// Schädel: vorn schmaler, mit Augenhöhlen.
			BlockPos head = origin.relative(front, length + 1);
			for (int f = 0; f < 5; f++) for (int s = -1; s <= 1; s++) for (int y = 0; y < 3; y++) {
				if (f > 2 && y == 2 || f == 1 && y == 1 && s != 0 || f > 2 && y == 1 && s != 0 && f == 4) continue;
				bone(level, head.relative(front, f).relative(side, s).above(y), front.getAxis());
			}
			for (int i = 0; i < 4; i++) {
				BlockPos p = origin.relative(front, 2 + random.nextInt(length - 3)).relative(side, random.nextInt(3) - 1).below();
				if (!earth(level.getBlockState(p))) continue;
				clear(level, p.above());
				level.setBlock(p, Blocks.SUSPICIOUS_GRAVEL.defaultBlockState(), 2);
				if (level.getBlockEntity(p) instanceof BrushableBlockEntity brushable) brushable.setLootTable(LOOT, random.nextLong());
			}
			return true;
		}

		private static void bone(WorldGenLevel level, BlockPos pos, Direction.Axis axis) {
			BlockState old = level.getBlockState(pos);
			if (free(old) || earth(old)) level.setBlock(pos, Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis), 2);
		}
	}

	/** Nest: flacher Ring aus grober Erde um ein Moospolster, darauf ein bis drei Eier derselben Art. */
	public record Nest() implements Feature {
		public static final MapCodec<Nest> CODEC = MapCodec.unit(Nest::new);

		@Override
		public MapCodec<Nest> codec() {
			return CODEC;
		}

		@Override
		public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
			for (BlockPos p : BlockPos.betweenClosed(origin.offset(-2, 0, -2), origin.offset(2, 0, 2)))
				if (!earth(level.getBlockState(p.below())) || !free(level.getBlockState(p)) || !free(level.getBlockState(p.above()))) return false;
			List<Block> eggs = List.of(PrehistoricSetup.TRICERATOPS_EGG, PrehistoricSetup.RAPTOR_EGG, PrehistoricSetup.BRACHIOSAURUS_EGG);
			BlockState egg = eggs.get(random.nextInt(eggs.size())).defaultBlockState();
			int count = 1 + random.nextInt(3);
			for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
				int d = dx * dx + dz * dz;
				if (d > 5) continue;
				BlockPos p = origin.offset(dx, 0, dz);
				clear(level, p);
				if (d > 2) {
					// Eine Lücke im Ring, sonst kommen Jungtiere nicht heraus.
					if (dx != 2) level.setBlock(p, random.nextInt(3) == 0 ? Blocks.PODZOL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState(), 2);
					continue;
				}
				level.setBlock(p.below(), Blocks.MOSS_BLOCK.defaultBlockState(), 2);
				if (count > 0 && (d == 0 || random.nextInt(3) == 0)) {
					level.setBlock(p, egg, 2);
					count--;
				}
			}
			return true;
		}
	}

	private static boolean earth(BlockState state) {
		return state.is(BlockTags.SUBSTRATE_OVERWORLD) || state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(BlockTags.TERRACOTTA) || state.is(Blocks.MUD);
	}

	private static boolean free(BlockState state) {
		return state.isAir() || state.is(BlockTags.REPLACEABLE_BY_TREES) || state.is(BlockTags.LEAVES);
	}

	/** Entfernt Gras und Farne, auch die obere Hälfte hoher Pflanzen. */
	private static void clear(WorldGenLevel level, BlockPos pos) {
		if (level.getBlockState(pos.above()).is(BlockTags.REPLACEABLE_BY_TREES)) level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 2);
		if (free(level.getBlockState(pos))) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
	}
}
