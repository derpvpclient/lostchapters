package de.derpvpclient.lostchapters.meteor;

import de.derpvpclient.lostchapters.Ids;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
		Meteor.shootingStar(level, new Vec3(x, y, z).subtract(velocity.scale(life / 2.0)), velocity, life);
	}

	/** Lässt einen Meteoriten 24 bis 56 Blöcke entfernt einschlagen, wenn sich eine freie Stelle in der Natur findet. */
	public static boolean impactNear(ServerLevel level, ServerPlayer player) {
		RandomSource random = level.getRandom();
		for (int i = 0; i < 10; i++) {
			double a = random.nextDouble() * Math.PI * 2, d = 24 + random.nextDouble() * 32;
			int x = Mth.floor(player.getX() + Math.cos(a) * d), z = Mth.floor(player.getZ() + Math.sin(a) * d);
			BlockPos pos = findSpot(level, x, z);
			if (pos == null) continue;
			boolean close = level.players().stream().anyMatch(p -> p.blockPosition().closerThan(pos, 16));
			if (close) continue;
			double yaw = 0.7 + random.nextGaussian() * 0.2;
			Meteor.falling(level, pos, new Vec3(Math.cos(yaw) * 0.6, -1.5, Math.sin(yaw) * 0.6), 80);
			return true;
		}
		return false;
	}

	private static @Nullable BlockPos findSpot(ServerLevel level, int x, int z) {
		BlockPos column = new BlockPos(x, 0, z);
		if (!level.isPositionEntityTicking(column)) return null;
		BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
		return isNaturalGround(level.getBlockState(pos.below())) && isFree(level, pos) && !somethingBuilt(level, pos) ? pos : null;
	}

	private static boolean isNaturalGround(BlockState s) {
		return s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.BADLANDS_TERRACOTTA)
			|| s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.PODZOL) || s.is(Blocks.MYCELIUM) || s.is(Blocks.GRAVEL) || s.is(Blocks.SNOW_BLOCK);
	}

	private static boolean isFree(ServerLevel level, BlockPos pos) {
		BlockState s = level.getBlockState(pos);
		return s.canBeReplaced() && s.getFluidState().isEmpty();
	}

	/** Sucht im Umkreis von acht Blöcken nach Spuren von Spielern oder Dörfern. */
	private static boolean somethingBuilt(ServerLevel level, BlockPos pos) {
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-8, -4, -8), pos.offset(8, 6, 8))) {
			BlockState s = level.getBlockState(p);
			if (s.isAir()) continue;
			if (s.hasBlockEntity() || s.is(BlockTags.PLANKS) || s.is(BlockTags.STAIRS) || s.is(BlockTags.SLABS) || s.is(BlockTags.WALLS) || s.is(BlockTags.FENCES)
				|| s.is(BlockTags.DOORS) || s.is(BlockTags.TRAPDOORS) || s.is(BlockTags.WOOL) || s.is(BlockTags.RAILS) || s.is(BlockTags.CROPS)
				|| s.is(BlockTags.STONE_BRICKS) || s.is(Blocks.FARMLAND) || s.is(Blocks.DIRT_PATH) || s.is(Blocks.COBBLESTONE) || s.is(Blocks.BRICKS)
				|| s.is(Blocks.GLASS) || s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN) || s.is(Blocks.REDSTONE_WIRE)) return true;
		}
		return false;
	}

	/** Legt den glühenden Brocken ab. Ersetzt nur Luft, Gras und den natürlichen Boden darunter. */
	static void placeMeteorite(ServerLevel level, BlockPos pos) {
		if (!isFree(level, pos) || !isNaturalGround(level.getBlockState(pos.below())) || somethingBuilt(level, pos)) return;
		RandomSource random = level.getRandom();
		BlockState hot = Meteors.METEORITE.defaultBlockState().setValue(MeteoriteBlock.HOT, true);
		level.setBlock(pos.below(), hot, Block.UPDATE_ALL);
		level.setBlock(pos, hot, Block.UPDATE_ALL);
		Direction gap = Direction.Plane.HORIZONTAL.getRandomDirection(random);
		for (Direction dir : Direction.Plane.HORIZONTAL) {
			BlockPos side = pos.relative(dir);
			if (dir != gap && random.nextInt(3) != 0 && isFree(level, side) && isNaturalGround(level.getBlockState(side.below()))) level.setBlock(side, hot, Block.UPDATE_ALL);
		}
		// Versengter Boden rundherum.
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-3, -2, -3), pos.offset(3, 1, 3))) {
			double d = Math.hypot(p.getX() - pos.getX(), p.getZ() - pos.getZ());
			if (d < 3.4 && random.nextFloat() > d * 0.25F && level.getBlockState(p).is(Blocks.GRASS_BLOCK)) level.setBlock(p, Blocks.COARSE_DIRT.defaultBlockState(), Block.UPDATE_ALL);
		}
	}
}
