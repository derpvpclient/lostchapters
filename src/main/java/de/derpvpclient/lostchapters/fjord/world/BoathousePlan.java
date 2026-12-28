package de.derpvpclient.lostchapters.fjord.world;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Bauplan des Bootshauses: Hütte mit verschneitem Dach am Ufer, davor ein Steg ins tiefe Wasser. Höhe 0 ist der Boden der Hütte, Süden zeigt zum Wasser, zum Schluss wird alles gedreht. */
final class BoathousePlan {
	/** Hütte von FRONT bis BACK, Steg bis PIER. */
	static final int BACK = -10, FRONT = -3, PIER = 11, HALF = 3;

	final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
	final Set<BlockPos> posts = new LinkedHashSet<>();
	BlockPos chest, ship;
	private final RandomSource random;
	private final Rotation rotation;

	private BoathousePlan(long seed, Rotation rotation) {
		this.random = RandomSource.create(seed);
		this.rotation = rotation;
	}

	static BoathousePlan of(long seed, Rotation rotation) {
		BoathousePlan plan = new BoathousePlan(seed, rotation);
		plan.hut();
		plan.roof();
		plan.pier();
		return plan;
	}

	private BlockPos at(int x, int y, int z) {
		return new BlockPos(x, y, z).rotate(this.rotation);
	}

	private void set(int x, int y, int z, BlockState state) {
		this.blocks.put(this.at(x, y, z), state.rotate(this.rotation));
	}

	private void set(int x, int y, int z, Block block) {
		this.set(x, y, z, block.defaultBlockState());
	}

	private static BlockState log(Direction.Axis axis) {
		return Blocks.SPRUCE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
	}

	private static BlockState stairs(Direction facing, net.minecraft.world.level.block.state.properties.Half half) {
		return Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, half);
	}

	private void hut() {
		for (int x = -HALF; x <= HALF; x++) for (int z = BACK; z <= FRONT; z++) {
			boolean side = Math.abs(x) == HALF, end = z == BACK || z == FRONT, corner = side && end;
			this.set(x, 0, z, side || end ? this.random.nextInt(4) == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE : Blocks.SPRUCE_PLANKS);
			this.posts.add(this.at(x, 0, z));
			for (int y = 1; y <= 3; y++) {
				if (corner) this.set(x, y, z, log(Direction.Axis.Y));
				// Vorn ist die Hütte zum Wasser hin offen, wie ein Bootshaus.
				else if (z == FRONT && Math.abs(x) < 2) this.set(x, y, z, Blocks.AIR);
				else if (side && y == 2 && (z == -5 || z == -8)) this.set(x, y, z, Blocks.SPRUCE_FENCE);
				else if (side || end) this.set(x, y, z, y == 1 ? Blocks.STRIPPED_SPRUCE_WOOD : Blocks.SPRUCE_PLANKS);
				else this.set(x, y, z, Blocks.AIR);
			}
		}
		this.chest = this.at(-2, 1, BACK + 1);
		this.set(-2, 1, BACK + 1, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
		this.set(-1, 1, BACK + 1, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
		this.set(-2, 1, BACK + 2, Blocks.HAY_BLOCK);
		this.set(2, 1, BACK + 1, Blocks.CRAFTING_TABLE);
		this.set(2, 1, BACK + 2, Blocks.SMOKER.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
		this.set(1, 1, BACK + 1, Blocks.FLETCHING_TABLE);
		this.set(2, 1, -5, Blocks.OAK_LOG);
		this.set(2, 1, -4, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.WEST));
	}

	/** Steiles Satteldach, der First läuft zum Wasser. Obenauf liegt Schnee. */
	private void roof() {
		for (int z = BACK - 1; z <= FRONT + 1; z++) {
			for (int i = 0; i <= HALF; i++) {
				int x = HALF + 1 - i, y = 3 + i;
				this.set(-x, y, z, stairs(Direction.EAST, net.minecraft.world.level.block.state.properties.Half.BOTTOM));
				this.set(x, y, z, stairs(Direction.WEST, net.minecraft.world.level.block.state.properties.Half.BOTTOM));
				if (z >= BACK && z <= FRONT) for (int in = -x + 1; in < x; in++) this.set(in, y, z, i > 0 && (z == BACK || z == FRONT) ? Blocks.SPRUCE_PLANKS.defaultBlockState() : i == 0 ? this.blocks.getOrDefault(this.at(in, y, z), Blocks.AIR.defaultBlockState()).rotate(inverse(this.rotation)) : Blocks.AIR.defaultBlockState());
			}
			this.set(0, 7, z, log(Direction.Axis.Z));
			this.set(0, 8, z, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, 1 + this.random.nextInt(3)));
		}
		// Gekreuzte Giebelbretter.
		for (int z : new int[] {BACK - 1, FRONT + 1}) {
			this.set(-1, 8, z, Blocks.SPRUCE_FENCE);
			this.set(1, 8, z, Blocks.SPRUCE_FENCE);
		}
		this.set(0, 5, FRONT, Blocks.SPRUCE_FENCE);
		this.set(0, 6, BACK + 4, Blocks.SPRUCE_FENCE);
		this.set(0, 5, BACK + 4, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}

	private static Rotation inverse(Rotation r) {
		return r == Rotation.CLOCKWISE_90 ? Rotation.COUNTERCLOCKWISE_90 : r == Rotation.COUNTERCLOCKWISE_90 ? Rotation.CLOCKWISE_90 : r;
	}

	private void pier() {
		for (int z = FRONT + 1; z <= PIER; z++) for (int x = -1; x <= 1; x++) {
			boolean post = x != 0 && (z + 2) % 4 == 0;
			this.set(x, 0, z, post ? log(Direction.Axis.Y) : this.random.nextInt(12) == 0 && z > 1 ? Blocks.SPRUCE_SLAB.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
			for (int y = 1; y <= 3; y++) this.set(x, y, z, Blocks.AIR);
			if (post) this.posts.add(this.at(x, 0, z));
		}
		for (int x : new int[] {-1, 1}) {
			this.set(x, 1, PIER - 1, Blocks.SPRUCE_FENCE);
			this.set(x, 2, PIER - 1, Blocks.LANTERN);
		}
		this.ship = this.at(5, 0, 5);
	}
}
