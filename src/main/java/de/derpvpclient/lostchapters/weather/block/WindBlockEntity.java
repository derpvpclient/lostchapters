package de.derpvpclient.lostchapters.weather.block;

import de.derpvpclient.lostchapters.weather.Front;
import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import de.derpvpclient.lostchapters.weather.WeatherSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Drehung von Wetterhahn und Windmühlenflügeln. Sie läuft nur bei den Spielern und braucht keine Speicherung,
 * weil der Zustand der Fronts ohnehin zu allen geschickt wird.
 */
public class WindBlockEntity extends BlockEntity {
	/** Winkel in Grad, beim Hahn 0 = Süden wie bei Wesen. */
	public float angle, oAngle;
	private float speed;
	private boolean started;

	public WindBlockEntity(BlockPos pos, BlockState state) {
		super(WeatherBlocks.WIND, pos, state);
	}

	/** Die Front, auf die der Hahn zeigt: die laufende, sonst die nächste. */
	public static Front pointsAt(Level level) {
		Fronts.State s = Fronts.state(level);
		return s.active() ? s.front() : s.next();
	}

	static void tickVane(Level level, BlockPos pos, BlockState state, WindBlockEntity vane) {
		vane.oAngle = vane.angle;
		if (level.dimension() != Level.OVERWORLD) {
			// Ohne Wetter dreht er sich ratlos im Kreis.
			vane.angle += 3;
			return;
		}
		float goal = pointsAt(level).from.toYRot(), wind = Fronts.windStrength(level, pos);
		if (!vane.started) {
			vane.started = true;
			vane.angle = vane.oAngle = goal;
		}
		float gust = Mth.sin(level.getGameTime() * 0.07F + pos.hashCode()) * Mth.sin(level.getGameTime() * 0.023F) * 14 * wind;
		float away = Mth.wrapDegrees(goal + gust - vane.angle);
		// Träge wie echtes Blech: Er beschleunigt, schwingt etwas über das Ziel hinaus und kommt zur Ruhe.
		vane.speed = (vane.speed + Math.clamp(away * 0.02F, -1.2F, 1.2F)) * 0.86F;
		vane.angle += vane.speed;
		if (Math.abs(vane.speed) > 2.5F && level.getGameTime() % 13 == 0)
			level.playLocalSound(pos, WeatherSounds.VANE_CREAK, SoundSource.BLOCKS, 0.5F, 0.9F + level.getRandom().nextFloat() * 0.2F, false);
	}

	static void tickSails(Level level, BlockPos pos, BlockState state, WindBlockEntity sails) {
		sails.oAngle = sails.angle;
		float goal = Fronts.windStrength(level, pos) * 5;
		sails.speed = sails.started ? sails.speed + (goal - sails.speed) * 0.01F : goal;
		sails.started = true;
		sails.angle += sails.speed;
	}
}
