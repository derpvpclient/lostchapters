package de.derpvpclient.lostchapters.client.caravan;

import de.derpvpclient.lostchapters.caravan.entity.LoadGiant;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

/** Darstellung des Karawanen-Updates. */
public final class CaravanClient {
	private CaravanClient() {}

	public static void init() {
		CaravanRenderers.init();
		MirageDrawing.init();
		ClientTickEvents.END_CLIENT_TICK.register(CaravanClient::carry);
	}

	/**
	 * Wer auf einem Lastriesen steht, wird mitgenommen. Das passiert erst, wenn sich in diesem Tick alles bewegt hat:
	 * So bleibt der eigene Schritt weich, und im nächsten Tick steht der Spieler wieder genau auf der Plattform.
	 */
	private static void carry(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (p == null || mc.level == null || mc.isPaused() || p.isPassenger() || p.isSpectator() || p.getAbilities().flying) return;
		for (LoadGiant g : mc.level.getEntitiesOfClass(LoadGiant.class, p.getBoundingBox().inflate(2, 7, 2), g -> g.isAlive() && !g.isBaby())) {
			Vec3 step = new Vec3(g.getX() - g.xo, g.getY() - g.yo, g.getZ() - g.zo);
			double top = g.getY() + g.getBbHeight(), height = p.getY() - (top - step.y);
			double half = g.getBbWidth() / 2 + 0.3;
			if (Math.abs(p.getX() - g.xo) > half || Math.abs(p.getZ() - g.zo) > half || height < -0.45 || height > 2.2 || step.lengthSqr() > 4) continue;
			double y = p.getY() + step.y;
			if (height < 0.02 && p.getDeltaMovement().y <= 0) {
				y = top;
				p.setOnGround(true);
				p.resetFallDistance();
			}
			p.setPos(p.getX() + step.x, y, p.getZ() + step.z);
			return;
		}
	}
}
