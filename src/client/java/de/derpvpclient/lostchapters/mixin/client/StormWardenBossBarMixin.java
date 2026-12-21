package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Eigene Bossleiste für den Sturmwächter der Tiefe: Tiefsee-Leiste mit rollender Welle, in Ketten mit Ankern gefasst. */
@Mixin(BossHealthOverlay.class)
public class StormWardenBossBarMixin {
	private static final Identifier FRAME = Ids.of("boss_bar/storm_warden_frame");
	private static final Identifier PROGRESS = Ids.of("boss_bar/storm_warden_progress");
	private static final Identifier PROGRESS_FLOOD = Ids.of("boss_bar/storm_warden_progress_flood");
	private static final Identifier TIP = Ids.of("boss_bar/storm_warden_tip");

	// Die Bilder liegen im eingebauten Paket „storm_warden_bar“ (immer geladen), in doppelter Auflösung.
	@Inject(method = "extractBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/BossEvent;)V", at = @At("HEAD"), cancellable = true)
	private void lostchapters$stormWardenBar(GuiGraphicsExtractor graphics, int x, int y, BossEvent event, CallbackInfo ci) {
		if (!(event.getName().getContents() instanceof TranslatableContents t) || !t.getKey().equals("entity.lostchapters.storm_warden")) return;
		graphics.blitSprite(GuiPipeline.TEXTURED, FRAME, x - 19, y - 7, 220, 18);
		int width = Mth.lerpDiscrete(event.getProgress(), 0, 182);
		// Lila heißt: die Flut ist da (letzte Phase).
		Identifier progress = event.getColor() == BossEvent.BossBarColor.PURPLE ? PROGRESS_FLOOD : PROGRESS;
		if (width > 0) {
			graphics.blitSprite(GuiPipeline.TEXTURED, progress, 182, 5, 0, 0, x, y, width, 5);
			if (width < 182) graphics.blitSprite(GuiPipeline.TEXTURED, TIP, x + width - 3, y - 2, 5, 9);
		}
		ci.cancel();
	}
}
