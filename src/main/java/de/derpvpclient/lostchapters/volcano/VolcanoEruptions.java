package de.derpvpclient.lostchapters.volcano;

import de.derpvpclient.lostchapters.Ids;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.projectile.hurtingprojectile.SmallFireball;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;

/**
 * Vulkanausbrüche: Ist ein Spieler auf den Vulkaninseln, bricht ab und zu der nächste Vulkan aus.
 * Dann grollt es, Rauch und Lava schießen aus dem Krater, Asche rieselt und Glutbrocken fallen vom Himmel.
 */
public final class VolcanoEruptions {
	private VolcanoEruptions() {}

	/** Im Schnitt etwa alle 15 Minuten pro Spieler auf den Inseln. */
	private static final int CHANCE = 18000;
	private static final int DURATION = 600;
	private static final ResourceKey<Structure> VOLCANO = ResourceKey.create(Registries.STRUCTURE, Ids.of("volcano"));
	/** Laufende Ausbrüche: Kraterposition -> verbleibende Ticks. */
	private static final Map<BlockPos, Integer> ACTIVE = new HashMap<>();

	static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(VolcanoEruptions::tick);
	}

	private static void tick(ServerLevel level) {
		if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD) return;
		RandomSource random = level.getRandom();
		for (ServerPlayer player : level.players()) {
			if (random.nextInt(CHANCE) != 0 || !level.getBiome(player.blockPosition()).is(VolcanoTags.IS_VOLCANIC)) continue;
			BlockPos crater = findCrater(level, player.blockPosition());
			if (crater != null) start(level, crater);
		}
		ACTIVE.replaceAll((crater, left) -> {
			erupt(level, crater, left, random);
			return left - 1;
		});
		ACTIVE.values().removeIf(left -> left <= 0);
	}

	/** Kratermitte des nächsten Vulkans im Umkreis von etwa 150 Blöcken, sonst null. */
	public static BlockPos findCrater(ServerLevel level, BlockPos near) {
		var holder = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).get(VOLCANO).orElse(null);
		if (holder == null) return null;
		var hit = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(holder), near, 10, false);
		if (hit == null) return null;
		// Der Kegel steht immer in der Mitte seines Chunks.
		int x = (hit.getFirst().getX() & ~15) + 8, z = (hit.getFirst().getZ() & ~15) + 8;
		if (!level.hasChunkAt(new BlockPos(x, 0, z))) return null;
		return new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
	}

	public static void start(ServerLevel level, BlockPos crater) {
		if (ACTIVE.putIfAbsent(crater, DURATION) == null)
			level.playSound(null, crater, SoundEvents.AMBIENT_BASALT_DELTAS_ADDITIONS.value(), SoundSource.AMBIENT, 16.0F, 0.5F);
	}

	public static boolean isErupting() {
		return !ACTIVE.isEmpty();
	}

	private static void erupt(ServerLevel level, BlockPos crater, int left, RandomSource random) {
		double x = crater.getX() + 0.5, y = crater.getY() + 1, z = crater.getZ() + 0.5;
		// Rauchsäule und Lavafontäne.
		level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, true, x, y + 2, z, 25, 3.0, 2.0, 3.0, 0.12, net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket.RandomizationType.DEFAULT);
		level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 10, z, 40, 5.0, 8.0, 5.0, 0.08);
		level.sendParticles(ParticleTypes.LAVA, x, y, z, 30, 3.0, 1.0, 3.0, 0.0);
		if (left % 60 == 0) level.playSound(null, crater, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.AMBIENT, 12.0F, 0.4F + random.nextFloat() * 0.2F);
		for (ServerPlayer player : level.players()) {
			if (player.distanceToSqr(x, player.getY(), z) > 160 * 160) continue;
			// Ascheregen rund um den Spieler.
			level.sendParticles(player, ParticleTypes.ASH, true, false, player.getX(), player.getY() + 8, player.getZ(), 40, 12.0, 4.0, 12.0, 0.0);
			level.sendParticles(player, ParticleTypes.WHITE_ASH, true, false, player.getX(), player.getY() + 6, player.getZ(), 20, 10.0, 4.0, 10.0, 0.0);
			// Glutbrocken: fallen schräg vom Himmel in der Nähe des Vulkans.
			if (left % 8 == 0 && player.distanceToSqr(x, player.getY(), z) < 90 * 90) {
				double fx = player.getX() + random.nextInt(41) - 20, fz = player.getZ() + random.nextInt(41) - 20;
				Vec3 dir = new Vec3((fx - x) * 0.002, -0.12, (fz - z) * 0.002);
				SmallFireball ember = new SmallFireball(level, fx - dir.x * 200, player.getY() + 40, fz - dir.z * 200, dir);
				level.addFreshEntity(ember);
			}
		}
	}
}
