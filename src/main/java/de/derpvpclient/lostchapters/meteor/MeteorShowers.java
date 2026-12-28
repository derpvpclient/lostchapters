package de.derpvpclient.lostchapters.meteor;

import de.derpvpclient.lostchapters.Ids;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Meteorschauer: in etwa jeder sechsten klaren Nacht ziehen fünf Minuten lang Sternschnuppen über den Himmel.
 * Welche Nacht es ist, folgt aus Weltseed und Tag, es muss also nichts gespeichert werden. Ab und zu schlägt ein Meteorit
 * in der Nähe ein: mit Abstand zum Spieler, mit Pfeifen vorher und nie bei etwas Gebautem.
 */
public final class MeteorShowers {
	private MeteorShowers() {}

	private static final int EVERY_NIGHTS = 6;
	private static final int START = 14000, END = 20000;
	/** Im Schnitt alle anderthalb Minuten ein Meteorit je Spieler, also drei bis vier pro Schauer. */
	private static final int IMPACT_CHANCE = 1800;

	/** Jeder fünfte Meteorit ist lila, am Himmel jede zehnte Sternschnuppe. */
	private static final int PURPLE_IMPACT = 5, PURPLE_STAR = 10;

	/** Mit dem Befehl gestartet: läuft bis zu dieser Spielzeit. */
	private static long forcedUntil;
	private static boolean wasActive;

	static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(MeteorShowers::tick);
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTING.register(server -> {
			forcedUntil = 0;
			wasActive = false;
		});
	}

	/** Startet sofort einen Schauer. */
	public static void force(ServerLevel level) {
		forcedUntil = level.getGameTime() + END - START;
	}

	public static boolean isActive(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD || level.isRaining() || !level.isDarkOutside()) return false;
		if (level.getGameTime() < forcedUntil) return true;
		long time = level.getOverworldClockTime();
		long ofDay = Math.floorMod(time, 24000L);
		return ofDay >= START && ofDay < END && isMeteorNight(level.getSeed(), Math.floorDiv(time, 24000L));
	}

	static boolean isMeteorNight(long seed, long day) {
		return RandomSource.create(seed ^ day * 0x9E3779B97F4A7C15L).nextInt(EVERY_NIGHTS) == 0;
	}

	private static void tick(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD) return;
		boolean active = isActive(level);
		boolean begins = active && !wasActive;
		wasActive = active;
		if (!active) return;
		RandomSource random = level.getRandom();
		for (ServerPlayer player : level.players()) {
			if (begins) player.level().playSound(null, player.blockPosition(), Meteors.SHOWER, SoundSource.AMBIENT, 1.0F, 1.0F);
			if (random.nextInt(3) == 0) shootingStar(level, player, random);
			if (random.nextInt(IMPACT_CHANCE) == 0) impactNear(level, player);
			if (level.getGameTime() % 20 == 0 && player.isScoping() && player.getXRot() < -15.0F && level.canSeeSky(BlockPos.containing(player.getEyePosition()))) {
				var wish = level.getServer().getAdvancements().get(Ids.of("make_a_wish"));
				if (wish != null) player.getAdvancements().award(wish, "watched");
			}
		}
	}

	/** Alle Sternschnuppen eines Schauers ziehen ungefähr in dieselbe Richtung, wie in echt. */
	private static void shootingStar(ServerLevel level, ServerPlayer player, RandomSource random) {
		// Nur so weit weg, wie Wesen noch bewegt werden; bei kleiner Simulationsweite dafür tiefer, damit man sie gut sieht.
		int reach = Math.clamp(level.getServer().getPlayerList().getSimulationDistance() * 16 - 40, 24, 90);
		double x = player.getX() + (random.nextDouble() * 2 - 1) * reach, z = player.getZ() + (random.nextDouble() * 2 - 1) * reach;
		double y = Math.max(player.getY(), level.getSeaLevel()) + 35 + reach * 0.4 + random.nextDouble() * 35;
		double yaw = 0.7 + random.nextGaussian() * 0.15, speed = 1.6 + random.nextDouble() * 1.4;
		Vec3 velocity = new Vec3(Math.cos(yaw) * speed, -0.35 * speed, Math.sin(yaw) * speed);
		int life = 18 + random.nextInt(18);
		Meteor.shootingStar(level, new Vec3(x, y, z).subtract(velocity.scale(life / 2.0)), velocity, life, random.nextInt(PURPLE_STAR) == 0);
	}

	/** Lässt einen Meteoriten 24 bis 56 Blöcke entfernt einschlagen, wenn sich eine freie Stelle in der Natur findet. */
	public static boolean impactNear(ServerLevel level, ServerPlayer player) {
		return impactNear(level, player, level.getRandom().nextInt(PURPLE_IMPACT) == 0);
	}

	public static boolean impactNear(ServerLevel level, ServerPlayer player, boolean purple) {
		RandomSource random = level.getRandom();
		for (int i = 0; i < 20; i++) {
			double a = random.nextDouble() * Math.PI * 2, d = 24 + random.nextDouble() * 32;
			int x = Mth.floor(player.getX() + Math.cos(a) * d), z = Mth.floor(player.getZ() + Math.sin(a) * d);
			BlockPos pos = findSpot(level, x, z);
			if (pos == null) continue;
			boolean close = level.players().stream().anyMatch(p -> p.blockPosition().closerThan(pos, 16));
			if (close) continue;
			double yaw = 0.7 + random.nextGaussian() * 0.2;
			Meteor.falling(level, pos, new Vec3(Math.cos(yaw) * 0.6, -1.5, Math.sin(yaw) * 0.6), 80, purple);
			return true;
		}
		return false;
	}

	private static @Nullable BlockPos findSpot(ServerLevel level, int x, int z) {
		BlockPos column = new BlockPos(x, 0, z);
		if (!level.isPositionEntityTicking(column)) return null;
		BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
		return isNaturalGround(level.getBlockState(pos.below())) && isFree(level, pos) && isWild(level, pos) ? pos : null;
	}

	private static boolean isNaturalGround(BlockState s) {
		return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.BADLANDS_TERRACOTTA)
			|| s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.PODZOL) || s.is(Blocks.MYCELIUM) || s.is(Blocks.GRAVEL) || s.is(Blocks.SNOW_BLOCK);
	}

	private static boolean isFree(ServerLevel level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		return s.canBeReplaced() && s.getFluidState().isEmpty();
	}

	/** Genug Platz für einen Krater: nichts Gebautes, kein Wasser oder Lava daneben und kein Baumstamm mittendrin. */
	private static boolean isWild(ServerLevel level, BlockPos pos) {
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-7, -5, -7), pos.offset(7, 3, 7))) {
			BlockState s = level.getBlockState(p);
			if (!s.getFluidState().isEmpty() || s.is(BlockTags.LOGS)) return false;
		}
		return !somethingBuilt(level, pos);
	}

	/** Sucht im Umkreis von acht Blöcken nach Spuren von Spielern oder Dörfern. */
	public static boolean somethingBuilt(ServerLevel level, BlockPos pos) {
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-8, -7, -8), pos.offset(8, 6, 8))) {
			BlockState s = level.getBlockState(p);
			if (s.isAir()) continue;
			if (s.hasBlockEntity() || s.is(BlockTags.PLANKS) || s.is(BlockTags.STAIRS) || s.is(BlockTags.SLABS) || s.is(BlockTags.WALLS) || s.is(BlockTags.FENCES)
				|| s.is(BlockTags.DOORS) || s.is(BlockTags.TRAPDOORS) || s.is(BlockTags.WOOL) || s.is(BlockTags.RAILS) || s.is(BlockTags.CROPS)
				|| s.is(BlockTags.STONE_BRICKS) || s.is(Blocks.FARMLAND) || s.is(Blocks.DIRT_PATH) || s.is(Blocks.COBBLESTONE) || s.is(Blocks.BRICKS)
				|| s.is(Blocks.GLASS) || s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN) || s.is(Blocks.REDSTONE_WIRE)) return true;
		}
		return false;
	}

	/** Schlägt den Krater und legt den glühenden Brocken hinein. Ersetzt nur Luft, kleine Pflanzen und natürlichen Boden. */
	static void placeMeteorite(ServerLevel level, BlockPos pos, boolean purple) {
		if (!isFree(level, pos) || !isNaturalGround(level.getBlockState(pos.below())) || !isWild(level, pos)) return;
		RandomSource random = level.getRandom();
		double turn = random.nextDouble() * Math.PI * 2;
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-7, 0, -7), pos.offset(7, 0, 7))) {
			int dx = p.getX() - pos.getX(), dz = p.getZ() - pos.getZ();
			// Leicht unrund, und der Rand ist nur in zwei, drei zusammenhängenden Bögen aufgeworfen.
			double a = Math.atan2(dz, dx) + turn, d = Math.hypot(dx, dz) + 0.4 * Math.sin(3 * a);
			if (d < RIM + 1.7) craterColumn(level, p.immutable(), d, Math.sin(2 * a + 1) + 0.5 * Math.sin(5 * a) > -0.1, random);
		}
		// Der Brocken steckt halb im Boden: außen Kruste, innen Eisen und zwei Blöcke mit Sternensplittern.
		BlockPos center = pos.below();
		MeteorImpacts.of(level).add(center);
		int second = random.nextInt(6);
		int inner = 0;
		for (BlockPos p : BlockPos.betweenClosed(center.offset(-2, -2, -2), center.offset(2, 2, 2))) {
			int dy = p.getY() - center.getY(), r = (int) p.distSqr(center);
			if (r > 5 || r == 5 && dy >= 0 && random.nextInt(5) < 2) continue;
			BlockState old = level.getBlockState(p);
			if (!canClear(old) && !isNaturalGround(old) && !old.is(Meteors.SCORCHED_EARTH)) continue;
			BlockState rock = r == 0 || r == 1 && inner++ == second ? (purple ? Meteors.PURPLE_STAR_METEORITE : Meteors.STAR_METEORITE).defaultBlockState()
				: r == 1 ? Meteors.IRON_METEORITE.defaultBlockState() : (purple ? Meteors.PURPLE_METEORITE : Meteors.METEORITE).defaultBlockState().setValue(MeteoriteBlock.HOT, true);
			level.setBlock(p, rock, Block.UPDATE_ALL);
		}
	}

	/** Abstand vom Mittelpunkt, an dem der Kraterrand aufgeworfen ist. */
	private static final double RIM = 5.5;

	/** Eine Säule des Kraters: innen eine Mulde, dann ein aufgeworfener Rand, außen einzelne versengte Stellen. */
	private static void craterColumn(ServerLevel level, BlockPos column, double d, boolean raised, RandomSource random) {
		BlockPos ground = null;
		for (int y = 3; y >= -4 && ground == null; y--) {
			BlockPos p = column.above(y);
			if (canClear(level.getBlockState(p))) continue;
			if (y == 3 || !isNaturalGround(level.getBlockState(p))) return;
			ground = p;
		}
		if (ground == null) return;
		BlockState loose = level.getBlockState(ground).is(BlockTags.SAND) ? level.getBlockState(ground) : Blocks.COARSE_DIRT.defaultBlockState();
		BlockState burnt = Meteors.SCORCHED_EARTH.defaultBlockState();
		if (d >= RIM + 0.8) {
			if (random.nextInt(5) < 2) level.setBlock(ground, random.nextInt(3) == 0 ? burnt : loose, Block.UPDATE_ALL);
			return;
		}
		if (d >= RIM - 0.4) {
			level.setBlock(ground, loose, Block.UPDATE_ALL);
			if (raised && canClear(level.getBlockState(ground.above(2)))) level.setBlock(ground.above(), random.nextInt(6) == 0 ? burnt : loose, Block.UPDATE_ALL);
			return;
		}
		int depth = (int) Math.round(3.2 * (1 - d * d / (RIM * RIM)));
		for (int i = 0; i < depth; i++) if (!isNaturalGround(level.getBlockState(ground.below(i)))) return;
		for (int i = 0; i < depth; i++) level.setBlock(ground.below(i), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		BlockPos floor = ground.below(depth);
		if (isNaturalGround(level.getBlockState(floor))) level.setBlock(floor, random.nextDouble() * 3 > d - 2.5 ? burnt : loose, Block.UPDATE_ALL);
	}

	/** Luft und kleine Pflanzen dürfen weichen. */
	private static boolean canClear(BlockState s) {
		return s.getFluidState().isEmpty() && (s.canBeReplaced() || s.is(BlockTags.FLOWERS));
	}
}
