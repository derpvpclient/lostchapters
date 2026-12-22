package de.derpvpclient.lostchapters.dungeon;

import de.derpvpclient.lostchapters.Ids;
import java.util.Locale;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Artefakt-Slot direkt im Spielerinventar, rechts neben dem Fenster. Nimmt nur seine Art. */
public class ArtifactSlot extends Slot {
	/** Slot i nimmt nur diese Art. */
	public static final ArtifactItem.Kind[] KINDS = {
		ArtifactItem.Kind.AMULET, ArtifactItem.Kind.RING, ArtifactItem.Kind.RING, ArtifactItem.Kind.BELT, ArtifactItem.Kind.CHARM};
	/** Lage im Inventarfenster (Item-Position des obersten Slots). */
	public static final int X = 183, Y = 9;

	public final ArtifactItem.Kind kind;

	public ArtifactSlot(Player owner, int index) {
		super(new View(owner), index, X, Y + index * 18, Section.EQUIPMENT);
		this.kind = KINDS[index];
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return stack.getItem() instanceof ArtifactItem a && a.kind == this.kind;
	}

	@Override
	public int getMaxStackSize() {
		return 1;
	}

	@Override
	public Identifier getNoItemIcon() {
		return Ids.of("container/slot/" + this.kind.name().toLowerCase(Locale.ROOT));
	}

	/** Liest bei jedem Zugriff den Anhang neu: nach Tod oder Laden ist es ein anderer Behälter. */
	public record View(Player owner) implements Container {
		private Container worn() {
			return Dungeons.worn(this.owner);
		}

		@Override public int getContainerSize() { return worn().getContainerSize(); }
		@Override public boolean isEmpty() { return worn().isEmpty(); }
		@Override public ItemStack getItem(int slot) { return worn().getItem(slot); }
		@Override public ItemStack removeItem(int slot, int count) { return worn().removeItem(slot, count); }
		@Override public ItemStack removeItemNoUpdate(int slot) { return worn().removeItemNoUpdate(slot); }
		@Override public void setItem(int slot, ItemStack stack) { worn().setItem(slot, stack); }
		@Override public void setChanged() { worn().setChanged(); }
		@Override public boolean stillValid(Player player) { return true; }
		@Override public void clearContent() { worn().clearContent(); }
	}
}
