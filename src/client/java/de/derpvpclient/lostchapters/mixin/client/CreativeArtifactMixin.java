package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.dungeon.ArtifactSlot;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Im Kreativ-Inventar die Artefakt-Slots rechts neben das Fenster legen statt über die Schnellleiste. */
@Mixin(CreativeModeInventoryScreen.class)
abstract class CreativeArtifactMixin {
	private static final String WRAPPER = "Lnet/minecraft/client/gui/screens/inventory/CreativeModeInventoryScreen$SlotWrapper;<init>(Lnet/minecraft/world/inventory/Slot;III)V";

	@ModifyArg(method = "showTab", at = @At(value = "INVOKE", target = WRAPPER), index = 2)
	private int lostchapters$x(Slot target, int index, int x, int y) {
		return index > InventoryMenu.SHIELD_SLOT ? 195 + 7 : x;
	}

	@ModifyArg(method = "showTab", at = @At(value = "INVOKE", target = WRAPPER), index = 3)
	private int lostchapters$y(Slot target, int index, int x, int y) {
		return index > InventoryMenu.SHIELD_SLOT ? ArtifactSlot.Y + (index - InventoryMenu.SHIELD_SLOT - 1) * 18 : y;
	}
}
