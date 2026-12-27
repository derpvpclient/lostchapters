package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.weather.entity.Deer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

/** Wesen, die mit dem Wetter kommen: Hirsche im Nebel, Laubfrösche im Regen, Staubteufel im Sandsturm. */
final class WeatherSpawns {
	private WeatherSpawns() {}

	static void init() {
		BiomeModifications.addSpawn(BiomeSelectors.tag(WeatherTags.TREE_FROGS), MobCategory.CREATURE, WeatherEntities.TREE_FROG, 5, 1, 2);
		SpawnPlacements.register(WeatherEntities.TREE_FROG, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Animal::checkAnimalSpawnRules);
		ServerTickEvents.END_LEVEL_TICK.register(level -> {
			if (level.dimension() != Level.OVERWORLD || level.getGameTime() % 40 != 0 || !level.getGameRules().get(GameRules.SPAWN_MOBS)) return;
			for (ServerPlayer player : level.players()) if (!player.isSpectator()) around(level, player);
		});
	}

	private static void around(ServerLevel level, ServerPlayer player) {
		RandomSource random = level.getRandom();
		BlockPos at = player.blockPosition();
		if (Fronts.mistAt(level, at) > 0.6F && random.nextInt(7) == 0 && few(level, at, WeatherEntities.DEER, 4)) {
			BlockPos spot = spot(level, at, 17, 12);
			if (spot != null && level.getBiome(spot).is(WeatherTags.DEER_MEADOWS) && level.getBlockState(spot.below()).is(Blocks.GRASS_BLOCK)) {
				for (int i = 0, n = 1 + random.nextInt(3); i < n; i++) if (spawn(level, WeatherEntities.DEER, spot) instanceof Deer deer) deer.setVisitor();
			}
		}
		Sky sky = Fronts.skyAt(level, at);
		if (sky == Sky.RAIN && random.nextInt(20) == 0 && few(level, at, WeatherEntities.TREE_FROG, 4)) {
			BlockPos spot = spot(level, at, 10, 14);
			if (spot != null && level.getBiome(spot).is(WeatherTags.TREE_FROGS)) spawn(level, WeatherEntities.TREE_FROG, spot);
		}
		if (sky == Sky.SANDSTORM && level.getDifficulty() != Difficulty.PEACEFUL && random.nextInt(8) == 0 && few(level, at, WeatherEntities.DUST_DEVIL, 2)) {
			BlockPos spot = spot(level, at, 18, 12);
			if (spot != null && Fronts.skyAt(level, spot) == Sky.SANDSTORM && level.getBlockState(spot.below()).is(BlockTags.SAND)) spawn(level, WeatherEntities.DUST_DEVIL, spot);
		}
	}

	private static boolean few(ServerLevel level, BlockPos at, EntityType<? extends Mob> type, int limit) {
		return level.getEntities(type, new AABB(at).inflate(56), e -> true).size() < limit;
	}

	/** Eine freie Stelle unter offenem Himmel, mindestens so weit weg. */
	private static @Nullable BlockPos spot(ServerLevel level, BlockPos at, int min, int spread) {
		double a = level.getRandom().nextDouble() * Math.PI * 2, r = min + level.getRandom().nextInt(spread);
		BlockPos column = at.offset((int) (Math.cos(a) * r), 0, (int) (Math.sin(a) * r));
		if (!level.isPositionEntityTicking(column)) return null;
		BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, column);
		return Math.abs(top.getY() - at.getY()) < 16 && level.getFluidState(top.below()).isEmpty() ? top : null;
	}

	private static @Nullable Mob spawn(ServerLevel level, EntityType<? extends Mob> type, BlockPos spot) {
		return type.spawn(level, spot, EntitySpawnReason.EVENT);
	}
}
