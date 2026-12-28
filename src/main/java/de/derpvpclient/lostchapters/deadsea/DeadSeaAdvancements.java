package de.derpvpclient.lostchapters.deadsea;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.server.level.ServerPlayer;

/** Vergibt Errungenschaften, für die es keinen fertigen Auslöser gibt. Sie haben als Bedingung "minecraft:impossible". */
public final class DeadSeaAdvancements {
	private DeadSeaAdvancements() {}

	public static void award(ServerPlayer player, String name) {
		var advancement = player.level().getServer().getAdvancements().get(Ids.of("dead_sea/" + name));
		if (advancement == null) return;
		var progress = player.getAdvancements().getOrStartProgress(advancement);
		if (progress.isDone()) return;
		for (String criterion : progress.getRemainingCriteria()) player.getAdvancements().award(advancement, criterion);
	}
}
