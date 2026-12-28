package de.derpvpclient.lostchapters.springs;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Vergibt Errungenschaften, für die es keinen fertigen Auslöser gibt. Sie haben als Bedingung "minecraft:impossible". */
public final class SpringAdvancements {
	private SpringAdvancements() {}

	public static void award(ServerPlayer player, String name) {
		award(player, name, null);
	}

	/** Mit criterion wird nur dieser eine Teil der Errungenschaft erfüllt. */
	public static void award(ServerPlayer player, String name, @Nullable String criterion) {
		var advancement = player.level().getServer().getAdvancements().get(Ids.of("springs/" + name));
		if (advancement == null) return;
		var progress = player.getAdvancements().getOrStartProgress(advancement);
		if (progress.isDone()) return;
		for (String open : progress.getRemainingCriteria()) if (criterion == null || criterion.equals(open)) player.getAdvancements().award(advancement, open);
	}

	public static void awardNear(ServerLevel level, Vec3 at, double reach, String name) {
		for (ServerPlayer p : level.players()) if (!p.isSpectator() && p.distanceToSqr(at) < reach * reach) award(p, name);
	}
}
