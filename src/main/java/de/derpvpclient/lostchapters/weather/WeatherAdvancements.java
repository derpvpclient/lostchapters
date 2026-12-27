package de.derpvpclient.lostchapters.weather;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.server.level.ServerPlayer;

/** Vergibt Errungenschaften, für die es keinen fertigen Auslöser gibt. Sie haben als Bedingung "minecraft:impossible". */
public final class WeatherAdvancements {
	private WeatherAdvancements() {}

	public static void award(ServerPlayer player, String name) {
		award(player, name, "done");
	}

	public static void award(ServerPlayer player, String name, String criterion) {
		var advancement = player.level().getServer().getAdvancements().get(Ids.of("weather/" + name));
		if (advancement != null) player.getAdvancements().award(advancement, criterion);
	}
}
