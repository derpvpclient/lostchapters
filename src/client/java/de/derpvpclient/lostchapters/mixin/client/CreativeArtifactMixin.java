package de.derpvpclient.lostchapters.mixin.client;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Im Kreativ-Inventar klappen die Artefakt-Slots neben Brustpanzer, Hose und Zweithand auf (wie im Überlebensinventar). */
@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeArtifactMixin {
	private static final String WRAPPER = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V";
	/** Brust (54, 33) und Hose (108, 6) klappen nach rechts über die Spielerfigur, die Zweithand (35, 20) nach links. */
	private static final int[] X = {72, 17, -1, 126, 90}, Y = {33, 20, 20, 6, 33};

	@ModifyArg(method = "showTab", at = @At(value = "INVOKE", target = WRAPPER), index = 2)
	private int lostchapters$x(Slot target, int index, int x, int y) {
		return index > InventoryMenu.SHIELD_SLOT ? X[index - InventoryMenu.SHIELD_SLOT - 1] : x;
	}

	@ModifyArg(method = "showTab", at = @At(value = "INVOKE", target = WRAPPER), index = 3)
	private int lostchapters$y(Slot target, int index, int x, int y) {
		return index > InventoryMenu.SHIELD_SLOT ? Y[index - InventoryMenu.SHIELD_SLOT - 1] : y;
	}
}
