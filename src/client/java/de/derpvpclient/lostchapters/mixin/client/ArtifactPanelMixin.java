package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.dungeon.ArtifactSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Leiste mit den Artefakt-Slots rechts am Inventar zeichnen; Klicks darauf werfen nichts weg. */
@Mixin(AbstractContainerScreen.class)
abstract class ArtifactPanelMixin {
	@Unique private static final Identifier PANEL = Ids.of("textures/gui/artifact_panel.png");
	@Unique private static final int W = 26, H = 98;

	@Shadow @Final protected AbstractContainerMenu menu;
	@Shadow protected int leftPos;
	@Shadow protected int topPos;

	/** Oberster Artefakt-Slot, falls dieses Fenster welche zeigt (Inventar, Kreativ-Inventar). */
	@Unique
	private @Nullable Slot lostchapters$firstArtifact() {
		for (Slot s : this.menu.slots) if (s.container instanceof ArtifactSlot.View) return s; // erster = oberster (Kreativ nummeriert anders)
		return null;
	}

	@Inject(method = "extractContents", at = @At("HEAD"))
	private void lostchapters$panel(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		Slot s = this.lostchapters$firstArtifact();
		if (s == null) return;
		graphics.blit(GuiPipeline.TEXTURED, PANEL, this.leftPos + s.x - 5, this.topPos + s.y - 5, 0.0F, 0.0F, W, H, 32, 128);
	}

	@Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
	private void lostchapters$insidePanel(double mx, double my, CallbackInfoReturnable<Boolean> cir) {
		Slot s = this.lostchapters$firstArtifact();
		if (s == null) return;
		double x = mx - (this.leftPos + s.x - 5), y = my - (this.topPos + s.y - 5);
		if (x >= 0 && x < W && y >= 0 && y < H) cir.setReturnValue(false);
	}
}
