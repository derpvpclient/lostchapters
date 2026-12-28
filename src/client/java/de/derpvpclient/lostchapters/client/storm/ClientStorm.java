package de.derpvpclient.lostchapters.client.storm;

import de.derpvpclient.lostchapters.storm.StormSounds;
import de.derpvpclient.lostchapters.storm.StormWeather;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Das örtliche Gewitter beim Spieler: Himmel, Regen und Wind blenden weich ein, je nachdem wie viel
 * Gewitter-Gebiet um die Kamera liegt. Die Mixins StormLevelMixin und StormSkyMixin fragen hier nach.
 */
public final class ClientStorm {
	private ClientStorm() {}

	private static float rain, oRain, thunder, oThunder;

	static void init() {
		ClientTickEvents.END_LEVEL_TICK.register(ClientStorm::tick);
	}

	public static float rain(float partial) {
		return Mth.lerp(partial, oRain, rain);
	}

	public static float thunder(float partial) {
		return Mth.lerp(partial, oThunder, thunder);
	}

	private static void tick(ClientLevel level) {
		oRain = rain;
		oThunder = thunder;
		var camera = Minecraft.getInstance().getCameraEntity();
		StormWeather.Phase phase = StormWeather.phase(level);
		float share = 0;
		if (camera != null && phase != StormWeather.Phase.CALM) {
			BlockPos at = camera.blockPosition();
			for (int i = 0; i < 17; i++) {
				int r = i == 0 ? 0 : i < 9 ? 12 : 28;
				if (StormWeather.isStormBiome(level, at.offset((int) (Math.cos(i * Math.PI / 4) * r), 0, (int) (Math.sin(i * Math.PI / 4) * r)))) share += 1 / 17F;
			}
			// Am Rand schon ab der Hälfte voll: das Gewitter soll nicht erst mitten im Gebiet richtig loslegen.
			share = Math.min(1, share * 2);
		}
		boolean storm = phase == StormWeather.Phase.STORM;
		// In der Warnzeit nur Dämmerung und Niesel (unter 0,2 zählt es noch nicht als Regen).
		rain = Mth.approach(rain, storm ? share : 0.18F * share, 0.01F);
		thunder = Mth.approach(thunder, storm ? share : 0, 0.01F);
		if (camera != null && share > 0.3F) wind(level, camera.blockPosition(), phase);
	}

	/** Wind: Rauschen und waagerecht ziehende Partikel, in der Warnzeit am stärksten. */
	private static void wind(ClientLevel level, BlockPos at, StormWeather.Phase phase) {
		var random = level.getRandom();
		boolean warning = phase == StormWeather.Phase.WARNING;
		if (level.getGameTime() % (warning ? 70 : 160) == 0) {
			level.playLocalSound(at.getX() + random.nextInt(9) - 4, at.getY() + 4, at.getZ() + random.nextInt(9) - 4, StormSounds.WIND, SoundSource.WEATHER,
				warning ? 0.7F : 0.4F, 0.85F + random.nextFloat() * 0.3F, false);
		}
		for (int i = 0; i < (warning ? 3 : 1); i++) {
			BlockPos p = at.offset(random.nextInt(33) - 16, 0, random.nextInt(33) - 16);
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ());
			if (Math.abs(y - at.getY()) < 16) {
				level.addParticle(ParticleTypes.WHITE_ASH, p.getX() + random.nextDouble(), y + random.nextDouble() * 3, p.getZ() + random.nextDouble(), 1.6, 0.05, 0.5);
			}
		}
	}
}
