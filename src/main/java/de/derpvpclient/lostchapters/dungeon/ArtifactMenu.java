package de.derpvpclient.lostchapters.dungeon;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Fenster mit den fünf Artefakt-Slots über dem Inventar (Trichter-Layout). */
public class ArtifactMenu extends AbstractContainerMenu {
	/** Slot i nimmt nur diese Art. */
	public static final ArtifactItem.Kind[] KINDS = {
		ArtifactItem.Kind.AMULET, ArtifactItem.Kind.RING, ArtifactItem.Kind.RING, ArtifactItem.Kind.BELT, ArtifactItem.Kind.CHARM};

	private final Container worn;

	public ArtifactMenu(int containerId, Inventory inventory) {
		this(containerId, inventory, new SimpleContainer(Dungeons.SLOTS));
	}

	public ArtifactMenu(int containerId, Inventory inventory, Container worn) {
		super(Dungeons.MENU, containerId);
		this.worn = worn;
		for (int i = 0; i < Dungeons.SLOTS; i++) {
			ArtifactItem.Kind kind = KINDS[i];
			this.addSlot(new Slot(worn, i, 44 + i * 18, 20, Slot.Section.CONTAINER) {
				@Override
				public boolean mayPlace(ItemStack stack) {
					return stack.getItem() instanceof ArtifactItem a && a.kind == kind;
				}

				@Override
				public int getMaxStackSize() {
					return 1;
				}
			});
		}
		this.addStandardInventorySlots(inventory, 8, 51);
	}

	@Override
	public boolean stillValid(Player player) {
		return player.isAlive();
	}

	@Override
	public ItemStack quickMoveStack(Player player, int slotIndex) {
		Slot slot = this.slots.get(slotIndex);
		if (!slot.hasItem()) return ItemStack.EMPTY;
		ItemStack stack = slot.getItem();
		ItemStack clicked = stack.copy();
		boolean moved = slotIndex < Dungeons.SLOTS
			? this.moveItemStackTo(stack, Dungeons.SLOTS, this.slots.size(), true)
			: this.moveItemStackTo(stack, 0, Dungeons.SLOTS, false);
		if (!moved) return ItemStack.EMPTY;
		if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
		else slot.setChanged();
		return clicked;
	}
}
