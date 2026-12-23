package de.derpvpclient.lostchapters.shroom;

import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.shroom.entity.Mushling;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.ShelfMushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Pilzhaus: ausgehöhlter dicker Stiel mit Hut als Dach, Tür und Fenstern. Ein oder zwei Pilzlinge mit derselben Hutfarbe wohnen darin. */
public record MushroomHouseFeature() implements Feature {
	public static final MapCodec<MushroomHouseFeature> CODEC = MapCodec.unit(MushroomHouseFeature::new);
	private static final double WALL = 3.7;
	private static final double ROOM = 2.6;

	@Override
	public MapCodec<MushroomHouseFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		if (!fits(level, origin)) return false;
		int look = random.nextInt(Mushling.LOOKS.length);
		BlockState cap = new Block[] {Blocks.RED_MUSHROOM_BLOCK, Blocks.BROWN_MUSHROOM_BLOCK, ShroomSetup.GLOWCAP_BLOCK}[look].defaultBlockState()
			.setValue(HugeMushroomBlock.DOWN, false);
		BlockState stem = Blocks.MUSHROOM_STEM.defaultBlockState();
		for (int dx = -6; dx <= 6; dx++) for (int dz = -6; dz <= 6; dz++) {
			double d = Math.hypot(dx, dz);
			BlockPos column = origin.offset(dx, 0, dz);
			if (d <= WALL) {
				boolean room = d < ROOM;
				for (int y = 0; y <= 3; y++) level.setBlock(column.above(y), room ? Blocks.AIR.defaultBlockState() : stem, 2);
				level.setBlock(column.below(), room ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : stem, 2);
				// Am Hang bis zum Boden auffüllen.
				for (int y = 2; y <= 5 && GiantMushroomFeature.replaceable(level.getBlockState(column.below(y))); y++) level.setBlock(column.below(y), stem, 2);
			}
			// Hut: hängender Rand, dann drei Stufen nach oben.
			if (d > 4.3 && d <= 5.7) level.setBlock(column.above(3), cap, 2);
			if (d <= 5.3) level.setBlock(column.above(4), cap, 2);
			if (d <= 4.2) level.setBlock(column.above(5), cap, 2);
			if (d <= 2.3) level.setBlock(column.above(6), cap, 2);
		}
		level.setBlock(origin.above(4), Blocks.SHROOMLIGHT.defaultBlockState(), 2);

		Direction front = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		BlockPos door = origin.relative(front, 3);
		BlockState doorState = Blocks.DARK_OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, front.getOpposite());
		level.setBlock(door, doorState, 2);
		level.setBlock(door.above(), doorState.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER), 2);
		for (int y = 0; y <= 1; y++) level.setBlock(door.relative(front).above(y), Blocks.AIR.defaultBlockState(), 2);
		for (Direction side : new Direction[] {front.getClockWise(), front.getOpposite(), front.getCounterClockWise()}) {
			boolean alongX = side.getAxis() == Direction.Axis.Z;
			level.setBlock(origin.relative(side, 3).above(), Blocks.GLASS_PANE.defaultBlockState()
				.setValue(CrossCollisionBlock.EAST, alongX).setValue(CrossCollisionBlock.WEST, alongX)
				.setValue(CrossCollisionBlock.NORTH, !alongX).setValue(CrossCollisionBlock.SOUTH, !alongX), 2);
			if (random.nextBoolean()) level.setBlock(origin.relative(side, 4).above(2),
				Blocks.SHELF_MUSHROOM.defaultBlockState().setValue(ShelfMushroomBlock.FACING, side).setValue(ShelfMushroomBlock.AGE, 1), 2);
		}
		BlockPos back = origin.relative(front.getOpposite(), 2);
		BlockPos barrel = back.relative(front.getClockWise());
		level.setBlock(barrel, Blocks.BARREL.defaultBlockState().setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP), 2);
		RandomizableContainer.setBlockEntityLootTable(level, random, barrel, ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/mushroom_house")));
		level.setBlock(barrel.above(), ShroomSetup.POTTED_GLOWSHROOM.defaultBlockState(), 2);

		int residents = 1 + random.nextInt(2);
		for (int i = 0; i < residents; i++) {
			Mushling mushling = ShroomMobs.MUSHLING.create(level.getLevel(), EntitySpawnReason.STRUCTURE);
			if (mushling == null) break;
			mushling.snapTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5, random.nextFloat() * 360.0F, 0.0F);
			mushling.finalizeSpawn(level, level.getCurrentDifficultyAt(origin), EntitySpawnReason.STRUCTURE, null);
			mushling.setLook(look);
			// Jeder Bewohner hat seinen Arbeitsplatz an der Rückwand.
			level.setBlock(i == 0 ? back.relative(front.getCounterClockWise()) : back, workplace(mushling.job(), front), 2);
			mushling.setHomeTo(origin, 20);
			level.addFreshEntityWithPassengers(mushling);
		}
		return true;
	}

	private static BlockState workplace(int job, Direction front) {
		return switch (Mushling.JOBS[job]) {
			case "cook" -> Blocks.SMOKER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, front);
			case "gardener" -> Blocks.COMPOSTER.defaultBlockState();
			case "lamplighter" -> Blocks.LANTERN.defaultBlockState();
			case "brewer" -> Blocks.BREWING_STAND.defaultBlockState();
			default -> Blocks.LOOM.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, front);
		};
	}

	/** Fester, ziemlich ebener Boden und Platz für Wände und Hut. */
	private static boolean fits(WorldGenLevel level, BlockPos origin) {
		if (origin.getY() + 8 >= level.getMaxY()) return false;
		for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
			double d = Math.hypot(dx, dz);
			if (d > 5.7) continue;
			BlockPos column = origin.offset(dx, 0, dz);
			for (int y = d <= WALL ? 0 : 1; y <= 6; y++) if (!GiantMushroomFeature.replaceable(level.getBlockState(column.above(y)))) return false;
			if (d <= WALL && !isGround(level.getBlockState(column.below())) && !isGround(level.getBlockState(column.below(2)))) return false;
		}
		return true;
	}

	private static boolean isGround(BlockState state) {
		return state.is(BlockTags.DIRT) || state.is(Blocks.MYCELIUM) || state.is(Blocks.PODZOL);
	}
}
