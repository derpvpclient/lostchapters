package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.dungeon.ArtifactSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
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

/**
 * Artefakt-Slots wie bei Trinkets: Maus über Brustpanzer, Hose oder Zweithand klappt eine kleine Leiste mit den
 * passenden Artefakt-Slots auf. Sie bleibt offen, solange die Maus auf dem Slot oder der Leiste ist.
 */
@Mixin(AbstractContainerScreen.class)
abstract class ArtifactPanelMixin {
	@Shadow @Final protected AbstractContainerMenu menu;
	@Shadow protected int leftPos;
	@Shadow protected int topPos;

	/** Ankerslot der Gruppe in diesem Fenster; im Kreativ-Inventar zählt die Nummer im Spielerinventar. */
	@Unique
	private @Nullable Slot lostchapters$anchor(int group) {
		int index = ArtifactSlot.ANCHOR[group];
		if (this.menu instanceof InventoryMenu) return this.menu.slots.get(index);
		for (Slot s : this.menu.slots) if (s.getContainerSlot() == index && !(s.container instanceof ArtifactSlot.View) && s.getClass() != Slot.class) return s;
		return null;
	}

	/** Rahmen der Leiste (links, oben, rechts, unten) um Anker und Artefakt-Slots, oder null ohne Artefakt-Slots. */
	@Unique
	private int @Nullable [] lostchapters$box(int group) {
		Slot anchor = this.lostchapters$anchor(group);
		if (anchor == null) return null;
		int x0 = anchor.x, y0 = anchor.y, x1 = anchor.x, y1 = anchor.y;
		boolean any = false;
		for (Slot s : this.menu.slots) {
			if (!(s.container instanceof ArtifactSlot.View)) continue;
			int i = s instanceof ArtifactSlot ? s.getContainerSlot() : s.getContainerSlot() - InventoryMenu.SHIELD_SLOT - 1;
			if (i < 0 || i >= ArtifactSlot.GROUP.length || ArtifactSlot.GROUP[i] != group) continue;
			any = true;
			x0 = Math.min(x0, s.x); y0 = Math.min(y0, s.y); x1 = Math.max(x1, s.x); y1 = Math.max(y1, s.y);
		}
		return any ? new int[] {x0 - 5, y0 - 5, x1 + 21, y1 + 21} : null;
	}

	@Unique
	private static boolean lostchapters$inside(int @Nullable [] b, double x, double y) {
		return b != null && x >= b[0] && x < b[2] && y >= b[1] && y < b[3];
	}

	/** Vor den Slots: entscheiden, welche Leiste offen ist, und ihren Hintergrund zeichnen. */
	@Inject(method = "extractContents", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractSlots(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
	private void lostchapters$popup(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (this.menu.slots.stream().noneMatch(s -> s.container instanceof ArtifactSlot.View)) return;
		double mx = graphics.mouseX() - this.leftPos, my = graphics.mouseY() - this.topPos;
		int open = ArtifactSlot.openGroup;
		if (open < 0 || !lostchapters$inside(this.lostchapters$box(open), mx, my)) {
			open = -1;
			for (int g = 0; g < ArtifactSlot.ANCHOR.length; g++) {
				Slot a = this.lostchapters$anchor(g);
				if (a != null && mx >= a.x - 1 && mx < a.x + 17 && my >= a.y - 1 && my < a.y + 17 && this.lostchapters$box(g) != null) open = g;
			}
		}
		ArtifactSlot.openGroup = open;
		if (open < 0) return;
		int[] b = this.lostchapters$box(open);
		int x0 = this.leftPos + b[0], y0 = this.topPos + b[1], x1 = this.leftPos + b[2], y1 = this.topPos + b[3];
		// Wie ein kleines Vanilla-Fenster: dunkler Rand mit runden Ecken, hell oben links, Schatten unten rechts.
		graphics.nextStratum();
		graphics.fill(x0 + 1, y0, x1 - 1, y1, 0xFF000000);
		graphics.fill(x0, y0 + 1, x1, y1 - 1, 0xFF000000);
		graphics.fill(x0 + 1, y0 + 1, x1 - 1, y1 - 1, 0xFF555555);
		graphics.fill(x0 + 1, y0 + 1, x1 - 2, y1 - 2, 0xFFFFFFFF);
		graphics.fill(x0 + 2, y0 + 2, x1 - 2, y1 - 2, 0xFFC6C6C6);
		Slot anchor = this.lostchapters$anchor(open);
		for (Slot s : this.menu.slots) if (s == anchor || s.container instanceof ArtifactSlot.View && s.isActive()) {
			int sx = this.leftPos + s.x, sy = this.topPos + s.y;
			graphics.fill(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
			graphics.fill(sx, sy, sx + 17, sy + 17, 0xFFFFFFFF);
			graphics.fill(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);
		}
	}

	@Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
	private void lostchapters$insidePopup(double mx, double my, CallbackInfoReturnable<Boolean> cir) {
		int open = ArtifactSlot.openGroup;
		if (open >= 0 && lostchapters$inside(this.lostchapters$box(open), mx - this.leftPos, my - this.topPos)) cir.setReturnValue(false);
	}
}
