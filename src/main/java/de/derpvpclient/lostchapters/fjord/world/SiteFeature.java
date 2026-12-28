package de.derpvpclient.lostchapters.fjord.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.fjord.FjordBlocks;
import de.derpvpclient.lostchapters.fjord.FjordTags;
import de.derpvpclient.lostchapters.fjord.block.RuneStoneBlock;
import de.derpvpclient.lostchapters.fjord.entity.FjordEntities;
import de.derpvpclient.lostchapters.fjord.entity.Troll;
import de.derpvpclient.lostchapters.fjord.entity.TrollStatue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.storage.loot.LootTable;

/** Kleine Fundorte im Fjord: Moospolster, Runensteine, alte Trollstatuen und die Höhlen, in denen Trolle schlafen. */
public record SiteFeature(String kind) implements Feature {
	public static final MapCodec<SiteFeature> CODEC = Codec.STRING.fieldOf("kind").xmap(SiteFeature::new, SiteFeature::kind);
	private static final ResourceKey<LootTable> HOARD = ResourceKey.create(Registries.LOOT_TABLE, Ids.of("chests/troll_den"));

	@Override
	public MapCodec<SiteFeature> codec() {
		return CODEC;
	}

	@Override
	public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
		int x = (origin.getX() & ~15) + 4 + random.nextInt(8), z = (origin.getZ() & ~15) + 4 + random.nextInt(8);
		return switch (this.kind) {
			case "moss" -> moss(level, random, x, z, 5, 26);
			case "runes" -> runes(level, random, x, z);
			case "statue" -> statue(level, random, x, z);
			default -> den(level, random, x, z);
		};
	}

	private static int ground(WorldGenLevel level, int x, int z) {
		return level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
	}

	private static void set(WorldGenLevel level, BlockPos pos, Block block) {
		level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS);
	}

	private static boolean fjord(WorldGenLevel level, BlockPos pos) {
		return level.getBiome(pos).is(FjordTags.FJORD);
	}

	/** Ist das Gelände im Umkreis fast eben, trocken und bewachsen? */
	private static boolean meadow(WorldGenLevel level, int x, int z, int reach, int slope) {
		int y = ground(level, x, z);
		if (y < level.getSeaLevel() || !fjord(level, new BlockPos(x, y, z))) return false;
		for (int dx = -reach; dx <= reach; dx++) for (int dz = -reach; dz <= reach; dz++) {
			int g = ground(level, x + dx, z + dz);
			if (Math.abs(g - y) > slope || !level.getBlockState(new BlockPos(x + dx, g, z + dz)).is(BlockTags.SUBSTRATE_OVERWORLD)) return false;
		}
		return true;
	}

	private static boolean moss(WorldGenLevel level, RandomSource random, int x, int z, int reach, int tries) {
		boolean any = false;
		for (int i = 0; i < tries; i++) {
			int px = x + random.nextInt(reach + 1) - random.nextInt(reach + 1), pz = z + random.nextInt(reach + 1) - random.nextInt(reach + 1);
			BlockPos at = new BlockPos(px, ground(level, px, pz) + 1, pz);
			BlockState below = level.getBlockState(at.below());
			boolean rock = below.is(BlockTags.BASE_STONE_OVERWORLD) || below.is(Blocks.GRAVEL) || below.is(Blocks.MOSSY_COBBLESTONE);
			if (at.getY() > 110 || !level.isEmptyBlock(at) || !rock && random.nextInt(6) != 0 || !fjord(level, at) || !FjordBlocks.TROLL_MOSS.defaultBlockState().canSurvive(level, at)) continue;
			set(level, at, FjordBlocks.TROLL_MOSS);
			any = true;
		}
		return any;
	}

	/** Ein bis drei Runensteine, die denselben Fleck Wiese ansehen. */
	private static boolean runes(WorldGenLevel level, RandomSource random, int x, int z) {
		if (!meadow(level, x, z, 3, 2)) return false;
		int count = 1 + random.nextInt(3), turn = random.nextInt(4);
		for (int i = 0; i < count; i++) {
			Direction side = Direction.from2DDataValue(turn + i);
			int px = x + side.getStepX() * (count > 1 ? 3 : 0), pz = z + side.getStepZ() * (count > 1 ? 3 : 0);
			BlockPos at = new BlockPos(px, ground(level, px, pz) + 1, pz);
			BlockState stone = FjordBlocks.RUNE_STONE.defaultBlockState().setValue(RuneStoneBlock.FACING, side.getOpposite());
			level.setBlock(at, stone, Block.UPDATE_CLIENTS);
			level.setBlock(at.above(), stone.setValue(RuneStoneBlock.HALF, DoubleBlockHalf.UPPER), Block.UPDATE_CLIENTS);
			set(level, at.below(), Blocks.MOSSY_COBBLESTONE);
		}
		moss(level, random, x, z, 3, 8);
		return true;
	}

	/** Hier hat es einen Troll erwischt, lange bevor jemand kam. */
	private static boolean statue(WorldGenLevel level, RandomSource random, int x, int z) {
		if (!meadow(level, x, z, 2, 1)) return false;
		int top = 0;
		for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) top = Math.max(top, ground(level, x + dx, z + dz));
		TrollStatue statue = FjordEntities.TROLL_STATUE.create(level.getLevel(), EntitySpawnReason.CHUNK_GENERATION);
		if (statue == null) return false;
		for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) for (int y = ground(level, x + dx, z + dz) + 1; y <= top; y++) set(level, new BlockPos(x + dx, y, z + dz), Blocks.MOSSY_COBBLESTONE);
		statue.pose(1 + random.nextInt(2));
		statue.snapTo(x + 0.5, top + 1, z + 0.5, random.nextInt(360), 0);
		level.addFreshEntity(statue);
		moss(level, random, x, z, 4, 14);
		return true;
	}

	// ---------- Trollhöhle ----------

	private static boolean den(WorldGenLevel level, RandomSource random, int x, int z) {
		int first = random.nextInt(4);
		for (int i = 0; i < 4; i++) {
			Direction in = Direction.from2DDataValue(first + i);
			int y = ground(level, x, z);
			if (y < level.getSeaLevel() || y > 96 || !fjord(level, new BlockPos(x, y, z)) || !level.getFluidState(new BlockPos(x, y + 1, z)).isEmpty()) return false;
			int wall = wall(level, x, z, y, in);
			if (wall < 0) continue;
			carve(level, random, new BlockPos(x, y, z).relative(in, wall), in);
			return true;
		}
		return false;
	}

	/** Schritte bis zur Felswand, hinter der genug Berg für eine Höhle liegt, sonst -1. */
	private static int wall(WorldGenLevel level, int x, int z, int y, Direction in) {
		Direction side = in.getClockWise();
		for (int k = 1; k <= 5; k++) {
			if (ground(level, x + in.getStepX() * k, z + in.getStepZ() * k) < y + 6) continue;
			for (int d = k + 2; d <= k + 11; d += 3) for (int s = -5; s <= 5; s += 5)
				if (ground(level, x + in.getStepX() * d + side.getStepX() * s, z + in.getStepZ() * d + side.getStepZ() * s) < y + 8) return -1;
			return k;
		}
		return -1;
	}

	/** Gang nach innen, hinten eine Kammer. Boden aus Geröll und Moos, an der Rückwand die Beute des Trolls. */
	private static void carve(WorldGenLevel level, RandomSource random, BlockPos door, Direction in) {
		Direction side = in.getClockWise();
		for (int d = -3; d <= 11; d++) for (int s = -5; s <= 5; s++) {
			double wide = d < 4 ? 2.6 : 4.4 * Math.sqrt(Math.max(0, 1 - (d - 6.5) * (d - 6.5) / 22));
			double f = Math.abs(s) / Math.max(0.1, wide);
			if (f > 1) continue;
			int high = (int) Math.round((d < 4 ? 4.4 : 5.4) * Math.sqrt(1 - f * f * 0.75) + random.nextDouble() * 0.6);
			BlockPos floor = door.relative(in, d).relative(side, s);
			for (int y = 1; y <= high; y++) if (level.getFluidState(floor.above(y)).isEmpty()) set(level, floor.above(y), Blocks.AIR);
			if (d < 0 && !level.getBlockState(floor).isAir()) continue;
			int r = random.nextInt(10);
			set(level, floor, r < 4 ? Blocks.STONE : r < 7 ? Blocks.GRAVEL : r < 9 ? Blocks.MOSSY_COBBLESTONE : Blocks.COBBLESTONE);
			if (level.getBlockState(floor.below()).isAir()) set(level, floor.below(), Blocks.STONE);
			if (random.nextInt(5) == 0 && d > 0) set(level, floor.above(), FjordBlocks.TROLL_MOSS);
		}
		BlockPos bed = door.relative(in, 6);
		BlockPos chest = door.relative(in, 9).relative(side, random.nextBoolean() ? 1 : -1).above();
		level.setBlock(chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, in.getOpposite()), Block.UPDATE_CLIENTS);
		if (level.getBlockEntity(chest) instanceof RandomizableContainerBlockEntity c) c.setLootTable(HOARD, random.nextLong());
		for (int i = 0; i < 4; i++) {
			BlockPos p = bed.relative(in, random.nextInt(5) - 1).relative(side, (random.nextBoolean() ? 1 : -1) * (2 + random.nextInt(2))).above();
			if (level.isEmptyBlock(p) && level.getBlockState(p.below()).isFaceSturdy(level, p.below(), Direction.UP))
				level.setBlock(p, i == 0 ? Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, random.nextInt(16)) : Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, random.nextBoolean() ? Direction.Axis.X : Direction.Axis.Z), Block.UPDATE_CLIENTS);
		}
		Troll troll = FjordEntities.TROLL.create(level.getLevel(), EntitySpawnReason.CHUNK_GENERATION);
		if (troll == null) return;
		troll.home(bed.above());
		troll.snapTo(bed.getX() + 0.5, bed.getY() + 1, bed.getZ() + 0.5, in.getOpposite().toYRot(), 0);
		troll.yBodyRot = troll.yHeadRot = troll.getYRot();
		level.addFreshEntityWithPassengers(troll);
	}
}
