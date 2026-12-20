package de.derpvpclient.lostchapters.coast;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;

/**
 * Echte Gezeiten im Wattenmeer: zweimal pro Minecraft-Tag fällt das Wasser um bis zu fünf Blöcke und kommt wieder.
 * Rund um jeden Spieler wird das Watt Reihe für Reihe angepasst, so läuft das Wasser Schicht für Schicht ab und auf.
 */
public final class CoastTides {
	private CoastTides() {}

	/** Ein Gezeiten-Zyklus dauert einen halben Tag: Flut zu Sonnenaufgang und Sonnenuntergang, Ebbe mittags und um Mitternacht. */
	public static final int CYCLE = 12000;
	public static final int MAX_DROP = 5;
	private static final int RADIUS = 56;
	/** Jede Sekunde wird jede vierte Reihe um den Spieler bearbeitet, nach vier Sekunden ist alles gleichmäßig. */
	private static final int PASSES = 4;

	/** Bis zu dieser Spielzeit ist die Gezeit durch das Sturmhorn gekippt (um einen halben Zyklus verschoben). */
	private static long flippedUntil;

	/** Kippt die Gezeit für eine Weile: aus Flut wird Ebbe, aus Ebbe Flut. */
	public static void flip(net.minecraft.server.level.ServerLevel level, int ticks) {
		flippedUntil = level.getGameTime() + ticks;
	}

	private static long tideTime(Level level) {
		return level.getOverworldClockTime() + (level.getGameTime() < flippedUntil ? CYCLE / 2 : 0);
	}

	/** 0 = Flut, MAX_DROP = tiefste Ebbe. */
	public static int drop(Level level) {
		double phase = (tideTime(level) % CYCLE) / (double) CYCLE;
		double low = (1 - Math.cos(phase * Math.PI * 2)) / 2;
		return Mth.floor(low * (MAX_DROP + 0.999));
	}

	/** Steigt das Wasser gerade? */
	public static boolean rising(Level level) {
		return tideTime(level) % CYCLE >= CYCLE / 2;
	}

	private static Boolean lastRising;

	public static void init() {
		ServerTickEvents.END_LEVEL_TICK.register(CoastTides::tick);
	}

	private static void tick(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD || level.getGameTime() % 20 != 0) return;
		int drop = drop(level);
		boolean turned = lastRising != null && lastRising != rising(level);
		lastRising = rising(level);
		int sea = level.getSeaLevel() - 1;
		int pass = (int) (level.getGameTime() / 20 % PASSES);
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (ServerPlayer player : level.players()) {
			if (player.isSpectator() && !player.entityTags().contains("lostchapters.tide_watcher")) continue;
			if (turned) announce(level, player);
			for (int dz = -RADIUS + pass; dz <= RADIUS; dz += PASSES) for (int dx = -RADIUS; dx <= RADIUS; dx++) {
				int x = player.getBlockX() + dx;
				int z = player.getBlockZ() + dz;
				if (!level.hasChunkAt(pos.set(x, sea, z)) || !level.getBiome(pos).is(CoastBiomes.TIDAL_FLATS)) continue;
				for (int y = sea; y > sea - MAX_DROP; y--) {
					pos.set(x, y, z);
					BlockState state = level.getBlockState(pos);
					boolean dry = y > sea - drop;
					if (dry && isSeaWater(state)) {
						level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
					} else if (!dry && state.isAir() && y >= level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z)) {
						// Nur bis zum Boden auffüllen: Luft unter dem Boden (Höhlen) bleibt trocken.
						level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
					}
				}
			}
		}
	}

	private static boolean isSeaWater(BlockState state) {
		return state.is(Blocks.WATER) && state.getFluidState().isSourceOfType(Fluids.WATER)
			|| state.is(Blocks.SEAGRASS) || state.is(Blocks.TALL_SEAGRASS);
	}

	/** Meldung in der Aktionsleiste, wenn sich im Watt die Richtung der Gezeiten ändert. */
	private static void announce(ServerLevel level, ServerPlayer player) {
		if (!level.getBiome(player.blockPosition()).is(CoastTags.IS_COAST)) return;
		boolean ebb = !rising(level);
		player.sendOverlayMessage(Component.translatable(ebb ? "lostchapters.tide.ebb" : "lostchapters.tide.flood"));
		level.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_UNDERWATER_ENTER, SoundSource.AMBIENT, 0.6f, ebb ? 0.7f : 1.1f);
	}
}
