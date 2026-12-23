package de.derpvpclient.lostchapters.mixin.client;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Kreativ-Hülle um einen Inventar-Slot: aufgeklappt oder nicht entscheidet der eingehüllte Slot. */
@Mixin(targets = "net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen$SlotWrapper")
abstract class CreativeSlotActiveMixin extends Slot {
	@Shadow @Final Slot target;

	CreativeSlotActiveMixin(Container container, int slot, int x, int y) {
		super(container, slot, x, y, Section.EQUIPMENT);
	}

	@Override
	public boolean isActive() {
		return this.target.isActive();
	}
}
