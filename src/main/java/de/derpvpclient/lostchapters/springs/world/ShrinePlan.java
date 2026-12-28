package de.derpvpclient.lostchapters.springs.world;

import de.derpvpclient.lostchapters.springs.SpringBlocks;
import de.derpvpclient.lostchapters.springs.block.PaperLanternBlock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;

/** Bauplan eines kleinen Schreins: Tor, Weg mit Steinlaternen und ein offenes Dach auf roten Pfosten. Höhe 0 ist der Boden, Süden ist vorn, zum Schluss wird alles gedreht. */
final class ShrinePlan {
	static final int RADIUS = 9;

	final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
	final List<BlockPos> chests = new ArrayList<>();
	private final RandomSource random;
	private final Rotation rotation;

	private ShrinePlan(long seed) {
		this.random = RandomSource.create(seed);
		this.rotation = Rotation.values()[this.random.nextInt(4)];
	}

	static ShrinePlan of(long seed) {
		ShrinePlan plan = new ShrinePlan(seed);
		plan.path();
		plan.gate();
		plan.house();
		return plan;
	}

	private void set(int x, int y, int z, BlockState state) {
		this.blocks.put(new BlockPos(x, y, z).rotate(this.rotation), state.rotate(this.rotation));
	}

	private void set(int x, int y, int z, Block block) {
		this.set(x, y, z, block.defaultBlockState());
	}

	private boolean chance(int percent) {
		return this.random.nextInt(100) < percent;
	}

	private static BlockState red(Direction.Axis axis) {
		return Blocks.STRIPPED_MANGROVE_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
	}

	private static BlockState slab(Block block, SlabType type) {
		return block.defaultBlockState().setValue(SlabBlock.TYPE, type);
	}

	private static BlockState lantern(DyeColor color) {
		return SpringBlocks.PAPER_LANTERNS.get(color).defaultBlockState().setValue(PaperLanternBlock.HANGING, true).setValue(PaperLanternBlock.LIT, true);
	}

	private BlockState bricks() {
		return (this.chance(25) ? Blocks.MOSSY_STONE_BRICKS : this.chance(12) ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS).defaultBlockState();
	}

	private void path() {
		for (int z = 2; z <= RADIUS; z++) for (int x = -1; x <= 1; x++) {
			// Kies statt Gras in den Lücken, sonst wachsen Büsche mitten auf dem Weg.
			this.set(x, 0, z, x != 0 && this.chance(35) ? Blocks.GRAVEL : this.chance(30) ? Blocks.MOSSY_COBBLESTONE : this.chance(40) ? Blocks.ANDESITE : Blocks.STONE);
			this.set(x, 1, z, Blocks.AIR);
		}
		for (int x : new int[] {-3, 3}) {
			this.set(x, 0, 4, Blocks.MOSSY_COBBLESTONE);
			this.set(x, 1, 4, SpringBlocks.STONE_LANTERN);
			this.set(x, 2, 4, Blocks.AIR);
		}
	}

	/** Rotes Tor am Anfang des Weges. */
	private void gate() {
		int z = 7;
		for (int x : new int[] {-2, 2}) {
			this.set(x, 0, z, Blocks.STONE);
			for (int y = 1; y <= 5; y++) this.set(x, y, z, red(Direction.Axis.Y));
		}
		for (int x = -1; x <= 1; x++) for (int y = 1; y <= 5; y++) this.set(x, y, z, y == 4 ? red(Direction.Axis.X) : Blocks.AIR.defaultBlockState());
		for (int x = -3; x <= 3; x++) this.set(x, 6, z, red(Direction.Axis.X));
		for (int x = -4; x <= 4; x++) this.set(x, Math.abs(x) == 4 ? 6 : 7, z, slab(Blocks.DEEPSLATE_TILE_SLAB, Math.abs(x) == 4 ? SlabType.TOP : SlabType.BOTTOM));
		this.set(-3, 5, z, lantern(DyeColor.WHITE));
		this.set(3, 5, z, lantern(DyeColor.WHITE));
	}

	private void house() {
		int z0 = -5, z1 = 0;
		for (int x = -3; x <= 3; x++) for (int z = z0; z <= z1; z++) {
			boolean corner = Math.abs(x) == 3 && (z == z0 || z == z1), back = z == z0;
			for (int y = -2; y <= 1; y++) this.set(x, y, z, y == 1 && !corner && !back && Math.abs(x) < 3 && z < z1 ? Blocks.POLISHED_ANDESITE.defaultBlockState() : this.bricks());
			for (int y = 2; y <= 5; y++) {
				if (corner) this.set(x, y, z, red(Direction.Axis.Y));
				else if (y == 5 && (Math.abs(x) == 3 || z == z0 || z == z1)) this.set(x, y, z, red(Math.abs(x) == 3 ? Direction.Axis.Z : Direction.Axis.X));
				else if (back) this.set(x, y, z, Blocks.BAMBOO_MOSAIC);
				else this.set(x, y, z, Blocks.AIR);
			}
		}
		for (int x = -1; x <= 1; x++) this.set(x, 1, 1, Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.NORTH));
		for (int x = -1; x <= 1; x++) this.set(x, 0, 1, Blocks.STONE_BRICKS);
		// Niedrige Seitenwände.
		for (int z = z0 + 1; z < z1; z++) for (int x : new int[] {-3, 3}) this.set(x, 2, z, Blocks.MANGROVE_FENCE);
		this.roof(-4, 4, z0 - 1, z1 + 1, 6);
		// Altar.
		this.set(0, 2, z0 + 1, Blocks.CHISELED_STONE_BRICKS);
		this.set(0, 3, z0 + 1, SpringBlocks.STONE_LANTERN);
		for (int x : new int[] {-1, 1}) {
			this.set(x, 2, z0 + 1, slab(Blocks.STONE_BRICK_SLAB, SlabType.BOTTOM));
			this.set(x * 2, 2, z0 + 1, x == 1 ? Blocks.DECORATED_POT.defaultBlockState() : Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
		}
		this.chests.add(new BlockPos(-2, 2, z0 + 1).rotate(this.rotation));
		this.set(2, 2, z0 + 2, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 1 + this.random.nextInt(3)));
		this.set(-2, 4, z1, lantern(DyeColor.RED));
		this.set(2, 4, z1, lantern(DyeColor.RED));
	}

	/** Walmdach aus Schieferziegeln, an den Ecken leicht hochgezogen. */
	private void roof(int x0, int x1, int z0, int z1, int y) {
		Block stairs = Blocks.DEEPSLATE_TILE_STAIRS;
		for (int i = 0; x0 + i <= x1 - i && z0 + i <= z1 - i; i++, y++) {
			int a = x0 + i, b = x1 - i, c = z0 + i, d = z1 - i;
			if (d - c <= 1) {
				// First.
				for (int x = a; x <= b; x++) for (int z = c; z <= d; z++) this.set(x, y, z, slab(Blocks.DEEPSLATE_TILE_SLAB, SlabType.BOTTOM));
				break;
			}
			for (int x = a; x <= b; x++) for (int z = c; z <= d; z++) {
				boolean west = x == a, east = x == b, north = z == c, south = z == d;
				if (!west && !east && !north && !south) {
					if (i == 0) this.set(x, y, z, slab(Blocks.MANGROVE_SLAB, SlabType.TOP));
					continue;
				}
				Direction up = south ? Direction.NORTH : north ? Direction.SOUTH : west ? Direction.EAST : Direction.WEST;
				StairsShape shape = !(west || east) || !(north || south) ? StairsShape.STRAIGHT : (south ? west : east) ? StairsShape.OUTER_RIGHT : StairsShape.OUTER_LEFT;
				this.set(x, y, z, stairs.defaultBlockState().setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, Half.BOTTOM).setValue(StairBlock.SHAPE, shape));
			}
			if (i == 0) for (int x : new int[] {a, b}) for (int z : new int[] {c, d}) this.set(x, y, z, slab(Blocks.DEEPSLATE_TILE_SLAB, SlabType.TOP));
		}
	}
}
