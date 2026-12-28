package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.Ids;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Eigene Bossleisten für Moorwächter, Wrackkrebs und Kraterfürst. Jeder hat Rahmen, Füllung, Füllung für die letzte Phase und Spitze
 * unter boss_bar/<name>_* im eingebauten Paket „storm_warden_bar“ (immer geladen).
 */
@Mixin(BossHealthOverlay.class)
public class ThemedBossBarMixin {
	@Inject(method = "extractBar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IILnet/minecraft/world/BossEvent;)V", at = @At("HEAD"), cancellable = true)
	private void lostchapters$themedBar(GuiGraphicsExtractor graphics, int x, int y, BossEvent event, CallbackInfo ci) {
		if (!(event.getName().getContents() instanceof TranslatableContents t)) return;
		// Die Leistenfarbe verrät die letzte Phase.
		String progress = switch (t.getKey()) {
			case "entity.lostchapters.bog_warden" -> event.getColor() == BossEvent.BossBarColor.RED ? "bog_warden_progress_rage" : "bog_warden_progress";
			case "entity.lostchapters.storm_warden" -> event.getColor() == BossEvent.BossBarColor.PURPLE ? "storm_warden_progress_flood" : "storm_warden_progress";
			case "entity.lostchapters.crater_lord" -> event.getColor() == BossEvent.BossBarColor.YELLOW ? "crater_lord_progress_rage" : "crater_lord_progress";
			case "entity.lostchapters.crypt_knight" -> event.getColor() == BossEvent.BossBarColor.BLUE ? "crypt_knight_progress_rage" : "crypt_knight_progress";
			case "entity.lostchapters.thunder_god" -> event.getColor() == BossEvent.BossBarColor.BLUE ? "thunder_god_progress_rage" : "thunder_god_progress";
			case "entity.lostchapters.leviathan" -> event.getColor() == BossEvent.BossBarColor.BLUE ? "leviathan_progress_rage" : "leviathan_progress";
			case "entity.lostchapters.night_queen" -> event.getColor() == BossEvent.BossBarColor.YELLOW ? "night_queen_progress_rage" : "night_queen_progress";
			default -> null;
		};
		if (progress == null) return;
		String name = progress.substring(0, progress.indexOf("_progress"));
		graphics.blitSprite(GuiPipeline.TEXTURED, Ids.of("boss_bar/" + name + "_frame"), x - 34, y - 9, 256, 34);
		int width = Mth.lerpDiscrete(event.getProgress(), 0, 182);
		if (width > 0) {
			graphics.blitSprite(GuiPipeline.TEXTURED, Ids.of("boss_bar/" + progress), 182, 5, 0, 0, x, y, width, 5);
			if (width < 182) graphics.blitSprite(GuiPipeline.TEXTURED, Ids.of("boss_bar/" + name + "_tip"), x + width - 3, y - 2, 5, 9);
		}
		if (name.equals("thunder_god")) {
			// Links Blau und Gelb, rechts Rot und Grün. Welche zerbrochen sind, reist als Wert im Namen mit.
			int broken = t.getArgs().length > 0 && t.getArgs()[0] instanceof Number n ? n.intValue() : 0;
			String[] drums = {"blue", "yellow", "red", "green"};
			int[] dx = {-34, -18, 184, 200}, dy = {2, -7, -7, 2};
			for (int i = 0; i < 4; i++)
				graphics.blitSprite(GuiPipeline.TEXTURED, Ids.of("boss_bar/thunder_god_drum_" + drums[i] + ((broken >> i & 1) == 1 ? "_broken" : "")), x + dx[i], y + dy[i], 16, 16);
		}
		ci.cancel();
	}
}
