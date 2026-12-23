package de.derpvpclient.lostchapters.dungeon;

import de.derpvpclient.lostchapters.Ids;
import java.util.Locale;
import net.minecraft.resources.Identifier;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Artefakt-Slot im Spielerinventar, nach Körperteil gruppiert wie bei Trinkets: Fährt man mit der Maus über den
 * Brustpanzer-, Hosen- oder Zweithand-Slot, klappt daneben eine Reihe mit den passenden Artefakt-Slots auf.
 * Nimmt nur seine Art.
 */
public class ArtifactSlot extends Slot {
	/** Slot i nimmt nur diese Art. */
	public static final ArtifactItem.Kind[] KINDS = {
		ArtifactItem.Kind.AMULET, ArtifactItem.Kind.RING, ArtifactItem.Kind.RING, ArtifactItem.Kind.BELT, ArtifactItem.Kind.CHARM};
	/** Gruppen nach Körperteil; ANCHOR ist der Slot im Inventar, an dem die Gruppe aufklappt. */
	public static final int CHEST = 0, LEGS = 1, HAND = 2;
	public static final int[] ANCHOR = {6, 7, 45};
	/** Gruppe je Slot: Amulett und Talisman an der Brust, Ringe an der Hand, Gürtel an der Hose. */
	public static final int[] GROUP = {CHEST, HAND, HAND, LEGS, CHEST};
	/** Lage im Überlebensinventar: Brust und Hose klappen links aus dem Fenster, die Ringe rechts neben der Zweithand. */
	public static final int[] X = {-10, 95, 113, -10, -28}, Y = {26, 62, 62, 44, 26};
	/** Nur beim Spieler: welche Gruppe gerade aufgeklappt ist (-1: keine). Wird vom Inventarfenster gesetzt. */
	public static int openGroup = -1;

	private final Player owner;

	public final ArtifactItem.Kind kind;

	public ArtifactSlot(Player owner, int index) {
		super(new View(owner), index, X[index], Y[index], Section.EQUIPMENT);
		this.kind = KINDS[index];
		this.owner = owner;
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		return stack.getItem() instanceof ArtifactItem a && a.kind == this.kind;
	}

	/** Beim Spieler nur sichtbar und anklickbar, solange die Gruppe aufgeklappt ist; der Server nimmt immer an. */
	@Override
	public boolean isActive() {
		return !this.owner.level().isClientSide() || openGroup == GROUP[this.getContainerSlot()];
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
