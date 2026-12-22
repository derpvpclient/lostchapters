package de.derpvpclient.lostchapters.mixin;

import de.derpvpclient.lostchapters.dungeon.ArtifactItem;
import de.derpvpclient.lostchapters.dungeon.ArtifactSlot;
import de.derpvpclient.lostchapters.dungeon.Dungeons;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fünf Artefakt-Slots hinten ans Spielerinventar (Indizes 46-50); Shift-Klick legt an und ab. */
@Mixin(InventoryMenu.class)
abstract class InventoryMenuMixin extends AbstractContainerMenu {
	private static final int FIRST = InventoryMenu.SHIELD_SLOT + 1;

	protected InventoryMenuMixin() {
		super(null, 0);
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void lostchapters$addSlots(Inventory inventory, boolean active, Player owner, CallbackInfo ci) {
		for (int i = 0; i < Dungeons.SLOTS; i++) this.addSlot(new ArtifactSlot(owner, i));
	}

	@Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
	private void lostchapters$quickMove(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
		Slot slot = this.slots.get(index);
		if (!slot.hasItem()) return;
		ItemStack stack = slot.getItem();
		boolean fromArtifact = index >= FIRST;
		if (!fromArtifact && (index < InventoryMenu.INV_SLOT_START || index >= InventoryMenu.USE_ROW_SLOT_END || !(stack.getItem() instanceof ArtifactItem))) return;
		ItemStack before = stack.copy();
		boolean moved = fromArtifact
			? this.moveItemStackTo(stack, InventoryMenu.INV_SLOT_START, InventoryMenu.USE_ROW_SLOT_END, false)
			: this.moveItemStackTo(stack, FIRST, FIRST + Dungeons.SLOTS, false);
		if (!moved) {
			if (fromArtifact) cir.setReturnValue(ItemStack.EMPTY);
			return; // Artefakt-Slots voll: normales Verschieben zwischen Inventar und Leiste
		}
		if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
		else slot.setChanged();
		cir.setReturnValue(before);
	}
}
