package de.derpvpclient.lostchapters.silkwood.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.silkwood.SilkBlocks;
import de.derpvpclient.lostchapters.silkwood.SilkTags;
import de.derpvpclient.lostchapters.silkwood.block.SilkStrandsBlock;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Bewuchs des Seidenwalds: Mondbäume, umgestürzte Stämme, Gras, Mondblüten und liegen gelassene Käferkugeln. */
public record SilkwoodFeature(Kind kind) implements Feature {
	public static final MapCodec<SilkwoodFeature> CODEC = Kind.CODEC.fieldOf("kind").xmap(SilkwoodFeature::new, SilkwoodFeature::kind);

	public enum Kind implements StringRepresentable {
		TREE("tree"), LOG("log"), GRASS("grass"), FLOWERS("flowers"), BALL("ball");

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

	private static final int UPDATE = 2;

	public static void init() {
		Registry.register(BuiltInRegistries.FEATURE_TYPE, Ids.of("silkwood"), CODEC);
	}

	@Override
	public MapCodec<SilkwoodFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		// Aus einem Setzling gewachsen: genau hier. Bei der Weltgenerierung wird der Boden gesucht.
		if (this.kind == Kind.TREE && origin.getY() > level.getMinY() + 1) return new Tree(level, random, origin).grow(random.nextInt(5) == 0 ? 0 : random.nextInt(4), false);
		if (insideStructure(level, origin)) return false;
		int ground = ground(level, origin.getX(), origin.getZ());
		if (ground < 0) return false;
		BlockPos at = origin.atY(ground + 1);
		return switch (this.kind) {
			case TREE -> new Tree(level, random, at).grow(random.nextInt(10) < 5 ? 1 : random.nextInt(4), true);
			case LOG -> fallen(level, random, at);
			case GRASS -> plants(level, random, at, 26, 14);
			case FLOWERS -> plants(level, random, at, 34, 2);
			case BALL -> ball(level, random, at);
		};
	}

	/** Bauwerke bleiben frei. */
	private static boolean insideStructure(WorldGenLevel level, BlockPos pos) {
		return level.getChunk(pos).getAllReferences().entrySet().stream().anyMatch(e -> !e.getValue().isEmpty() && !(e.getKey() instanceof SilkwoodStructure s && !s.keepsClear()));
	}

	/** Höhe des obersten Bodenblocks der Insel, -1 über der Leere. */
	private static int ground(WorldGenLevel level, int x, int z) {
		int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
		return y > level.getMinY() + 4 && level.getBlockState(new BlockPos(x, y, z)).is(SilkTags.SILK_GROUND) ? y : -1;
	}

	private static boolean free(WorldGenLevel level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		return s.isAir() || s.canBeReplaced();
	}

	private static BlockState log(Direction.Axis axis) {
		return SilkBlocks.MOONWOOD.log.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
	}

	/** Ein Büschel Gras, eine von `rare` Pflanzen ist eine Mondblüte. */
	private static boolean plants(WorldGenLevel level, RandomSource random, BlockPos at, int tries, int rare) {
		for (int i = 0; i < tries; i++) {
			int x = at.getX() + random.nextInt(7) - random.nextInt(7), z = at.getZ() + random.nextInt(7) - random.nextInt(7), y = ground(level, x, z);
			if (y < 0) continue;
			BlockPos p = new BlockPos(x, y + 1, z);
			if (level.getBlockState(p).isAir() && level.getBlockState(p.below()).is(SilkBlocks.MOON_TURF))
				level.setBlock(p, (random.nextInt(rare) == 0 ? SilkBlocks.MOONBLOOM : SilkBlocks.MOON_GRASS).defaultBlockState(), UPDATE);
		}
		return true;
	}

	private static boolean ball(WorldGenLevel level, RandomSource random, BlockPos at) {
		if (!level.getBlockState(at).isAir()) return false;
		level.setBlock(at, SilkBlocks.BEETLE_BALL.defaultBlockState(), UPDATE);
		return true;
	}

	/** Umgestürzter Stamm neben seinem Stumpf, stellenweise eingesponnen. */
	private static boolean fallen(WorldGenLevel level, RandomSource random, BlockPos at) {
		Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		int length = 5 + random.nextInt(4);
		for (int i = 0; i <= length + 1; i++) if (Math.abs(ground(level, at.getX() + d.getStepX() * i, at.getZ() + d.getStepZ() * i) + 1 - at.getY()) > 1) return false;
		put(level, at, log(Direction.Axis.Y));
		for (Direction side : Direction.Plane.HORIZONTAL) if (side != d && random.nextInt(3) > 0 && !level.getBlockState(at.relative(side).below()).isAir()) put(level, at.relative(side), SilkBlocks.MOONWOOD.wood.defaultBlockState());
		for (int i = 2; i <= length + 1; i++) {
			BlockPos p = at.relative(d, i);
			put(level, p, log(d.getAxis()));
			if (random.nextInt(4) == 0) put(level, p.above(), SilkBlocks.SILK_BLOCK.defaultBlockState());
			else if (random.nextInt(4) == 0) put(level, p.relative(random.nextBoolean() ? d.getClockWise() : d.getCounterClockWise()), SilkBlocks.SILK_BLOCK.defaultBlockState());
		}
		return true;
	}

	private static void put(WorldGenLevel level, BlockPos pos, BlockState state) {
		if (free(level, pos)) level.setBlock(pos, state, UPDATE);
	}

	/** Mondbaum: dunkler Stamm mit breitem Wurzelfuß, flache Kronenschirme in Stufen, darunter Fäden und leuchtende Kokons. */
	private static final class Tree {
		private final WorldGenLevel level;
		private final RandomSource random;
		private final BlockPos at;
		private final Map<BlockPos, BlockState> wood = new LinkedHashMap<>();
		private final Set<BlockPos> leaves = new LinkedHashSet<>(), silk = new LinkedHashSet<>();

		Tree(WorldGenLevel level, RandomSource random, BlockPos at) {
			this.level = level;
			this.random = random;
			this.at = at;
		}

		/** 0 junger Schirm, 1 großer Schirm, 2 Zwillingsstamm, 3 hoher Baum mit drei Stockwerken. */
		boolean grow(int shape, boolean natural) {
			int tall = switch (shape) {
				case 0 -> 4 + this.random.nextInt(2);
				case 1 -> 7 + this.random.nextInt(4);
				case 2 -> 5 + this.random.nextInt(3);
				default -> 13 + this.random.nextInt(4);
			};
			if (natural && !this.level.getBlockState(this.at.below()).is(SilkTags.SILK_GROUND)) return false;
			if (this.at.getY() + tall + 6 > this.level.getMaxY()) return false;
			for (int y = 1; y <= tall + 1; y++) if (!free(this.level, this.at.above(y))) return false;
			this.roots(shape == 3 ? 3 : shape == 0 ? 1 : 2);
			switch (shape) {
				case 0 -> this.canopy(this.trunk(this.at, tall, 0), 3.2 + this.random.nextDouble() * 0.6, 2);
				case 1 -> this.canopy(this.trunk(this.at, tall, 1 + this.random.nextInt(2)), 5.2 + this.random.nextDouble() * 1.4, 3);
				case 2 -> {
					BlockPos fork = this.trunk(this.at, tall, 1);
					Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(this.random);
					for (int s = 0; s < 2; s++) {
						Direction side = s == 0 ? d : d.getOpposite();
						BlockPos p = fork;
						for (int i = 0; i < 2 + s; i++) this.wood.put(p = p.relative(side), log(side.getAxis()));
						this.canopy(this.trunk(p, s == 0 ? 2 + this.random.nextInt(2) : 5 + this.random.nextInt(2), 0), s == 0 ? 4.2 : 3.6 + this.random.nextDouble(), 2);
					}
				}
				default -> {
					BlockPos top = this.trunk(this.at, tall, 0);
					this.canopy(this.at.above(tall * 9 / 20), 5.0 + this.random.nextDouble(), 2);
					this.canopy(this.at.above(tall * 15 / 20), 3.9 + this.random.nextDouble() * 0.6, 2);
					this.canopy(top.above(), 2.8, 2);
				}
			}
			this.build();
			return true;
		}

		/** Stamm nach oben, je Knick ein Block zur Seite. Gibt die Spitze zurück. */
		private BlockPos trunk(BlockPos from, int tall, int bends) {
			BlockPos p = from;
			Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(this.random);
			for (int y = 0; y <= tall; y++) {
				this.wood.put(p.above(y), log(Direction.Axis.Y));
				if (bends > 0 && y >= 3 && y == 3 + (tall - 4) * (bends - 1) / 2) {
					bends--;
					p = p.relative(d);
					this.wood.put(p.above(y), log(Direction.Axis.Y));
					if (this.random.nextBoolean()) d = d.getClockWise();
				}
			}
			return p.above(tall);
		}

		/** Ausgestellter Wurzelfuß: jede Wurzel steigt am Stamm auf und läuft ein Stück über den Boden. */
		private void roots(int size) {
			BlockState bark = SilkBlocks.MOONWOOD.wood.defaultBlockState();
			for (Direction d : Direction.Plane.HORIZONTAL) {
				if (size == 1 && this.random.nextInt(3) == 0) continue;
				int up = size == 1 ? 0 : this.random.nextInt(size);
				for (int y = 0; y <= up; y++) this.wood.put(this.at.relative(d).above(y), bark);
				if (size == 3 && this.random.nextBoolean()) this.wood.put(this.at.relative(d).relative(d.getClockWise()), bark);
				boolean far = size > 1 && this.random.nextInt(4) > 0;
				if (far) this.wood.put(this.at.relative(d, 2), log(d.getAxis()));
				// An Hängen reichen die Wurzeln bis zum Boden hinunter.
				for (int out = 1; out <= (far ? 2 : 1); out++) {
					BlockPos p = this.at.relative(d, out).below();
					for (int y = 0; y < 3 && this.level.getBlockState(p).isAir(); y++, p = p.below()) this.wood.put(p, bark);
				}
			}
		}

		/** Flacher Schirm aus Stufen: unten am weitesten, der Saum hängt stellenweise herab. */
		private void canopy(BlockPos middle, double radius, int steps) {
			double a1 = this.random.nextDouble() * Mth.TWO_PI, a2 = this.random.nextDouble() * Mth.TWO_PI;
			List<BlockPos> webs = new ArrayList<>();
			int wide = Mth.ceil(radius);
			for (int i = 0; i < 1 + (int) (radius * 0.9); i++) webs.add(middle.offset(this.random.nextInt(2 * wide + 1) - wide, this.random.nextInt(steps), this.random.nextInt(2 * wide + 1) - wide));
			for (int step = -1; step < steps; step++) {
				double r = radius * (step <= 0 ? 1 : step == 1 ? 0.76 : 0.45);
				int reach = Mth.ceil(r + 1);
				for (int x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) {
					double d = Math.sqrt(x * x + z * z), a = Math.atan2(z, x), edge = r + Math.sin(a * 3 + a1) * 0.55 + Math.sin(a * 5 + a2 + step) * 0.4;
					if (d > edge) continue;
					if (step < 0 && (d < edge - 1.3 || this.random.nextInt(5) < 2)) continue;
					BlockPos p = middle.offset(x, step, z);
					boolean web = webs.stream().anyMatch(w -> w.distSqr(p) < 2.1);
					(web ? this.silk : this.leaves).add(p);
				}
			}
			// Äste im untersten Schirm halten das Laub.
			int arm = Math.max(1, (int) radius - 2);
			for (Direction d : Direction.Plane.HORIZONTAL) for (int i = 1; i <= arm; i++) this.wood.put(middle.relative(d, i), log(d.getAxis()));
			if (radius > 4.5) for (Direction d : Direction.Plane.HORIZONTAL) this.wood.put(middle.relative(d, 2).relative(d.getClockWise(), 1), log(d.getClockWise().getAxis()));
		}

		private void build() {
			this.leaves.removeAll(this.wood.keySet());
			this.silk.removeAll(this.wood.keySet());
			this.leaves.removeAll(this.silk);
			// Entfernung zum Holz wie bei jedem Baum, damit das Laub nach dem Fällen verschwindet.
			Map<BlockPos, Integer> distance = new HashMap<>();
			ArrayDeque<BlockPos> open = new ArrayDeque<>(this.wood.keySet());
			while (!open.isEmpty()) {
				BlockPos p = open.poll();
				int next = distance.getOrDefault(p, 0) + 1;
				if (next >= LeavesBlock.DECAY_DISTANCE) continue;
				for (Direction d : Direction.values()) {
					BlockPos q = p.relative(d);
					if (this.leaves.contains(q) && !distance.containsKey(q)) {
						distance.put(q, next);
						open.add(q);
					}
				}
			}
			this.wood.forEach((p, s) -> {
				BlockState old = this.level.getBlockState(p);
				if (old.isAir() || old.canBeReplaced() || old.is(SilkBlocks.MOON_LEAVES) || old.is(SilkBlocks.MOON_SAPLING) || old.is(SilkBlocks.SILK_STRANDS) || old.is(SilkBlocks.MOONBLOOM)) this.level.setBlock(p, s, UPDATE);
			});
			this.leaves.retainAll(distance.keySet());
			this.leaves.forEach(p -> put(this.level, p, SilkBlocks.MOON_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, distance.get(p))));
			this.silk.forEach(p -> put(this.level, p, SilkBlocks.SILK_BLOCK.defaultBlockState()));
			List<BlockPos> under = new ArrayList<>();
			for (Set<BlockPos> part : List.of(this.leaves, this.silk)) for (BlockPos p : part) {
				BlockState above = this.level.getBlockState(p);
				if ((above.is(SilkBlocks.MOON_LEAVES) || above.is(SilkBlocks.SILK_BLOCK)) && this.level.getBlockState(p.below()).isAir()) under.add(p.below());
			}
			int cocoons = under.isEmpty() ? 0 : 1 + this.random.nextInt(2) + under.size() / 45;
			for (int i = 0; i < cocoons; i++) this.hang(under.get(this.random.nextInt(under.size())), this.random.nextInt(4), true);
			for (BlockPos p : under) if (this.random.nextInt(8) == 0) this.hang(p, 1 + this.random.nextInt(3) + this.random.nextInt(3), false);
		}

		/** Hängt Fäden ab, wahlweise mit einem Kokon am Ende, und lässt darunter Platz zum Gehen. */
		private void hang(BlockPos p, int length, boolean cocoon) {
			int space = 0;
			while (space < length + 4 && this.level.getBlockState(p.below(space)).isAir()) space++;
			length = Math.min(length, space - (cocoon ? 4 : 3));
			if (length < (cocoon ? 0 : 1)) return;
			for (int i = 0; i < length; i++) this.level.setBlock(p.below(i), SilkBlocks.SILK_STRANDS.defaultBlockState().setValue(SilkStrandsBlock.TIP, i == length - 1 && !cocoon), UPDATE);
			if (cocoon) this.level.setBlock(p.below(length), SilkBlocks.COCOON.defaultBlockState(), UPDATE);
		}
	}
}
