package de.derpvpclient.lostchapters.weather.item;

import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.WeatherTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Was der aufgespannte Regenschirm in der Hand kann: Hagel abhalten und bei Wind sanft hinuntertragen. */
public final class Umbrellas {
	private Umbrellas() {}

	/** Ab dieser Windstärke trägt der Schirm. An ruhigen Tagen fällt man wie immer. */
	private static final float CARRIES = 0.45F;

	public static boolean isHeld(LivingEntity e) {
		return e.getMainHandItem().is(WeatherTags.UMBRELLAS) || e.getOffhandItem().is(WeatherTags.UMBRELLAS);
	}

	/** Trägt der Wind diesen Spieler gerade? Gilt auf beiden Seiten gleich, braucht freien Himmel. */
	public static boolean isCarried(Player player) {
		return isHeld(player) && !player.onGround() && !player.getAbilities().flying && !player.isFallFlying() && !player.isInWater() && !player.isInLava() && !player.isPassenger()
			&& Fronts.isExposed(player.level(), player.blockPosition()) && Fronts.windStrength(player.level(), player.blockPosition()) >= CARRIES;
	}

	/** Bremst den Fall und schiebt mit dem Wind. Läuft beim Spieler selbst, weil er seine Bewegung bestimmt. */
	public static void glide(Player player) {
		Vec3 move = player.getDeltaMovement();
		if (move.y >= -0.14 || !isCarried(player)) return;
		Vec3 push = Fronts.wind(player.level()).scale(0.015 * Fronts.windStrength(player.level(), player.blockPosition()));
		player.setDeltaMovement(move.x + push.x, Math.max(-0.14, move.y * 0.7), move.z + push.z);
		player.resetFallDistance();
	}
}
