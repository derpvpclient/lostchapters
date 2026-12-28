package de.derpvpclient.lostchapters.crow.world;

import de.derpvpclient.lostchapters.crow.CrowBlocks;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeafLitterBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Bauplan eines verlassenen Hofs. Gleicher Startwert, gleicher Hof. Höhe 0 ist der Boden, Süden ist vorn, zum Schluss wird alles gedreht. */
final class FarmPlan {
	static final int RADIUS = 20;

	record Figure(BlockPos at, float turn, boolean living) {}

	final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
	final List<BlockPos> chests = new ArrayList<>(), crows = new ArrayList<>();
	final List<Figure> figures = new ArrayList<>();
	private final RandomSource random;
	private final Rotation rotation;

	private FarmPlan(long seed) {
		this.random = RandomSource.create(seed);
		this.rotation = Rotation.values()[this.random.nextInt(4)];
	}

	static FarmPlan of(long seed) {
		FarmPlan plan = new FarmPlan(seed);
		plan.path();
		plan.field(-17, 3, -4, 17);
		plan.field(4, 3, 17, 17);
		plan.house();
		plan.barn();
		plan.well();
		plan.yard();
		// Eine der drei Vogelscheuchen lebt. Welche, muss man selbst herausfinden.
		int living = plan.random.nextInt(3), i = 0;
		for (int[] p : new int[][] {{-11, 9, 0}, {10, 11, 0}, {17, -1, 45}}) plan.figure(p[0], p[1], p[2], living == i++);
		return plan;
	}

	// ---------- Werkzeug ----------

	private void set(int x, int y, int z, BlockState state) {
		this.blocks.put(new BlockPos(x, y, z).rotate(this.rotation), state.rotate(this.rotation));
	}

	private void set(int x, int y, int z, Block block) {
		this.set(x, y, z, block.defaultBlockState());
	}

	private boolean chance(int percent) {
		return this.random.nextInt(100) < percent;
	}

	private void figure(int x, int z, float turn, boolean living) {
		float r = turn + switch (this.rotation) {
			case CLOCKWISE_90 -> 90;
			case CLOCKWISE_180 -> 180;
			case COUNTERCLOCKWISE_90 -> 270;
			default -> 0;
		};
		this.set(x, 0, z, Blocks.COARSE_DIRT);
		this.set(x, 1, z, Blocks.AIR);
		this.figures.add(new Figure(new BlockPos(x, 1, z).rotate(this.rotation), r, living));
	}

	private BlockState cobble() {
		return (this.chance(35) ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE).defaultBlockState();
	}

	private static BlockState stairs(Block block, Direction up) {
		return block.defaultBlockState().setValue(StairBlock.FACING, up);
	}

	private static BlockState log(Direction.Axis axis) {
		return Blocks.POPLAR_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
	}

	// ---------- Draußen ----------

	private void path() {
		for (int z = -5; z <= RADIUS; z++) for (int x = -1; x <= 1; x++) if (x == 0 || this.chance(80)) this.set(x, 0, z, this.chance(18) ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH);
		for (int x = -9; x <= 10; x++) for (int z = -5; z <= -4; z++) if (this.chance(75)) this.set(x, 0, z, this.chance(25) ? Blocks.COARSE_DIRT : Blocks.DIRT_PATH);
	}

	/** Weizenfeld mit Wassergraben in der Mitte und löchrigem Zaun. */
	private void field(int x0, int z0, int x1, int z1) {
		int ditch = (x0 + x1) / 2;
		// Hier haben die Krähen schon gefressen.
		int bx = x0 + 3 + this.random.nextInt(x1 - x0 - 5), bz = z0 + 3 + this.random.nextInt(z1 - z0 - 5);
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
			if (x == x0 || x == x1 || z == z0 || z == z1) {
				boolean corner = (x == x0 || x == x1) && (z == z0 || z == z1);
				if (corner || this.chance(78)) this.set(x, 1, z, Blocks.POPLAR_FENCE);
				continue;
			}
			if (x == ditch && z > z0 + 1 && z < z1 - 1) {
				this.set(x, 0, z, Blocks.WATER);
				this.set(x, -1, z, Blocks.DIRT);
				continue;
			}
			boolean bare = (x - bx) * (x - bx) + (z - bz) * (z - bz) < 5 || this.chance(4);
			if (bare && this.chance(45)) {
				this.set(x, 0, z, Blocks.COARSE_DIRT);
				continue;
			}
			this.set(x, 0, z, Blocks.FARMLAND.defaultBlockState().setValue(FarmlandBlock.MOISTURE, 7));
			if (!bare) this.set(x, 1, z, CrowFeature.wheat(this.random));
		}
		this.crows.add(new BlockPos(bx, 1, bz).rotate(this.rotation));
		this.crows.add(new BlockPos(bx + 1, 1, bz).rotate(this.rotation));
	}

	private void well() {
		for (int x = -1; x <= 1; x++) for (int z = -10; z <= -8; z++) {
			boolean middle = x == 0 && z == -9, corner = x != 0 && z != -9;
			for (int y = -5; y <= (middle ? -1 : 1); y++) this.set(x, y, z, middle ? y == -5 ? this.cobble() : Blocks.WATER.defaultBlockState() : this.cobble());
			if (middle) for (int y = 0; y <= 3; y++) this.set(x, y, z, Blocks.AIR);
			if (corner) for (int y = 2; y <= 3; y++) this.set(x, y, z, Blocks.POPLAR_FENCE);
			this.set(x, 4, z, middle ? CrowBlocks.STRAW_THATCH : CrowBlocks.STRAW_THATCH_SLAB);
		}
		this.set(0, 5, -9, CrowBlocks.STRAW_THATCH_SLAB);
		this.set(0, 3, -9, Blocks.IRON_CHAIN);
	}

	private void yard() {
		CrowFeature.deadTree(this.random, new BlockPos(0, 0, 0), (p, state) -> this.blocks.put(p.offset(new BlockPos(-17, 1, -3).rotate(this.rotation)), state));
		// Kürbisse beim Feld.
		for (int i = 0; i < 7; i++) this.set(7 + this.random.nextInt(9), 1, -2 + this.random.nextInt(4), Blocks.PUMPKIN);
		this.set(8, 1, 1, Blocks.CARVED_PUMPKIN);
		for (int i = 0; i < 14; i++) {
			int x = -16 + this.random.nextInt(14), z = -2 + this.random.nextInt(4);
			this.set(x, 1, z, Blocks.LEAF_LITTER.defaultBlockState().setValue(LeafLitterBlock.AMOUNT, 1 + this.random.nextInt(4)));
		}
		this.set(3, 1, -7, Blocks.COMPOSTER);
		this.set(2, 1, -4, Blocks.HAY_BLOCK);
	}

	// ---------- Haus ----------

	/** Satteldach aus Stroh mit dem First von vorn nach hinten. Ein Loch, wo es eingefallen ist. */
	private void roof(int x0, int x1, int y, int z0, int z1, int holeX, int holeZ) {
		int half = (x1 - x0) / 2;
		for (int z = z0; z <= z1; z++) for (int i = 0; i <= half; i++) {
			for (int side = 0; side < 2; side++) {
				int x = side == 0 ? x0 + i : x1 - i;
				if (i > 0 && (x - holeX) * (x - holeX) + (z - holeZ) * (z - holeZ) < 5 + this.random.nextInt(3) || this.chance(2)) continue;
				if (i == half) this.set(x, y + i, z, CrowBlocks.STRAW_THATCH_SLAB);
				else {
					this.set(x, y + i, z, stairs(CrowBlocks.STRAW_THATCH_STAIRS, side == 0 ? Direction.EAST : Direction.WEST));
					if (i > 0) this.set(x, y + i - 1, z, stairs(CrowBlocks.STRAW_THATCH_STAIRS, side == 0 ? Direction.WEST : Direction.EAST).setValue(StairBlock.HALF, net.minecraft.world.level.block.state.properties.Half.TOP));
				}
			}
		}
	}

	private void gable(int x0, int x1, int y, int z, Block block) {
		for (int i = 0; x0 + i <= x1 - i; i++) for (int x = x0 + i; x <= x1 - i; x++) this.set(x, y + i, z, block);
	}

	private void house() {
		int x0 = -14, x1 = -6, z0 = -16, z1 = -8;
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
			boolean wallX = x == x0 || x == x1, wallZ = z == z0 || z == z1;
			for (int y = -2; y < 0; y++) this.set(x, y, z, this.cobble());
			this.set(x, 0, z, wallX || wallZ ? this.cobble() : (this.chance(12) ? Blocks.COARSE_DIRT : Blocks.POPLAR_PLANKS).defaultBlockState());
			for (int y = 1; y <= 4; y++) {
				if (wallX && wallZ) this.set(x, y, z, log(Direction.Axis.Y));
				else if (wallX || wallZ) this.set(x, y, z, y == 1 ? this.cobble() : y == 4 ? log(wallX ? Direction.Axis.Z : Direction.Axis.X) : Blocks.POPLAR_PLANKS.defaultBlockState());
				else this.set(x, y, z, Blocks.AIR);
			}
		}
		this.gable(x0 + 1, x1 - 1, 5, z0, Blocks.POPLAR_PLANKS);
		this.gable(x0 + 1, x1 - 1, 5, z1, Blocks.POPLAR_PLANKS);
		this.roof(x0 - 1, x1 + 1, 4, z0 - 1, z1 + 1, x0 + 2, z0 + 3);
		for (int z = z0 + 1; z < z1; z += 3) for (int x = x0 + 1; x < x1; x++) this.set(x, 4, z, log(Direction.Axis.X));
		// Fenster, manche ohne Scheibe.
		for (int[] w : new int[][] {{x0, -14}, {x0, -11}, {x1, -14}, {x1, -11}, {-12, z1}, {-8, z1}, {-10, z0}}) this.set(w[0], 2, w[1], this.chance(60) ? Blocks.GLASS_PANE : Blocks.AIR);
		this.set(-10, 6, z1, Blocks.GLASS_PANE);
		// Tür steht offen.
		BlockState door = Blocks.POPLAR_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH).setValue(DoorBlock.OPEN, true);
		this.set(-10, 1, z1, door);
		this.set(-10, 2, z1, door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
		// Vordach auf zwei Pfosten, daran das Windspiel.
		for (int x = x0; x <= x1; x++) for (int z = z1 + 1; z <= z1 + 2; z++) {
			this.set(x, 0, z, Blocks.POPLAR_PLANKS);
			this.set(x, 4, z, CrowBlocks.STRAW_THATCH_SLAB);
		}
		for (int x : new int[] {x0, -12, -8, x1}) {
			this.set(x, 1, z1 + 2, Blocks.POPLAR_FENCE);
			if (x == x0 || x == x1) for (int y = 2; y <= 3; y++) this.set(x, y, z1 + 2, Blocks.POPLAR_FENCE);
		}
		this.set(-8, 3, z1 + 2, CrowBlocks.BAMBOO_WIND_CHIME);
		this.set(-13, 1, z1 + 1, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
		// Einrichtung.
		for (int y = 1; y <= 8; y++) this.set(x1 - 1, y, z0 + 1, y == 1 ? Blocks.FURNACE.defaultBlockState().setValue(FurnaceBlock.FACING, Direction.WEST) : this.cobble());
		this.set(x1 - 1, 1, z0 + 2, Blocks.CRAFTING_TABLE);
		BlockState bed = Blocks.STRAW_BED.defaultBlockState();
		if (bed.hasProperty(BedBlock.FACING) && bed.hasProperty(BedBlock.PART)) {
			this.set(x0 + 1, 1, z0 + 1, bed.setValue(BedBlock.FACING, Direction.NORTH).setValue(BedBlock.PART, BedPart.HEAD));
			this.set(x0 + 1, 1, z0 + 2, bed.setValue(BedBlock.FACING, Direction.NORTH).setValue(BedBlock.PART, BedPart.FOOT));
		}
		this.chest(x0 + 2, z0 + 1, Direction.SOUTH);
		this.set(x1 - 1, 1, z1 - 2, Blocks.POPLAR_FENCE);
		this.set(x1 - 1, 2, z1 - 2, Blocks.POPLAR_PRESSURE_PLATE);
		this.set(x1 - 1, 1, z1 - 1, stairs(Blocks.POPLAR_STAIRS, Direction.SOUTH));
		this.set(x0 + 1, 3, z1 - 1, Blocks.COBWEB);
		this.set(x1 - 1, 3, z1 - 1, Blocks.COBWEB);
	}

	private void chest(int x, int z, Direction facing) {
		this.set(x, 1, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, facing));
		this.chests.add(new BlockPos(x, 1, z).rotate(this.rotation));
	}

	// ---------- Scheune ----------

	private void barn() {
		int x0 = 5, x1 = 15, z0 = -18, z1 = -7;
		for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
			boolean wallX = x == x0 || x == x1, wallZ = z == z0 || z == z1;
			boolean post = wallX && (z - z0) % 4 == 0 || wallX && z == z1 || wallZ && (x == 8 || x == 12 || wallX);
			boolean gate = z == z1 && x > 8 && x < 12;
			this.set(x, -1, z, Blocks.DIRT);
			this.set(x, 0, z, post ? this.cobble() : (this.chance(30) ? Blocks.DIRT : Blocks.COARSE_DIRT).defaultBlockState());
			for (int y = 1; y <= 5; y++) {
				if (post) this.set(x, y, z, log(Direction.Axis.Y));
				else if (gate && y < 5) this.set(x, y, z, Blocks.AIR);
				// Ein paar Bretter fehlen.
				else if (wallX || wallZ) this.set(x, y, z, y > 1 && y < 5 && this.chance(13) ? Blocks.AIR : Blocks.POPLAR_PLANKS);
				else this.set(x, y, z, Blocks.AIR);
			}
		}
		this.gable(x0 + 1, x1 - 1, 6, z0, Blocks.POPLAR_PLANKS);
		this.gable(x0 + 1, x1 - 1, 6, z1, Blocks.POPLAR_PLANKS);
		this.set(10, 8, z1, Blocks.AIR);
		this.roof(x0 - 1, x1 + 1, 5, z0 - 1, z1 + 1, x1 - 2, z0 + 7);
		for (int z = z0 + 4; z < z1; z += 4) for (int x = x0 + 1; x < x1; x++) this.set(x, 5, z, log(Direction.Axis.X));
		// Heuballen, hinten gestapelt.
		for (int x = x0 + 1; x < x1; x++) for (int z = z0 + 1; z <= z0 + 3; z++) {
			int high = Math.max(0, 3 - (z - z0 - 1) - this.random.nextInt(2) - (x > 11 ? 1 : 0));
			for (int y = 1; y <= high; y++) this.set(x, y, z, Blocks.HAY_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, this.random.nextBoolean() ? Direction.Axis.X : Direction.Axis.Y));
		}
		this.chest(x1 - 1, z0 + 6, Direction.WEST);
		this.set(x1 - 1, 1, z0 + 7, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
		this.set(x0 + 1, 1, z1 - 2, Blocks.HAY_BLOCK);
		this.set(x0 + 1, 4, z1 - 1, Blocks.COBWEB);
		this.set(x1 - 1, 4, z0 + 1, Blocks.COBWEB);
		this.set(10, 4, z0 + 8, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}
}
