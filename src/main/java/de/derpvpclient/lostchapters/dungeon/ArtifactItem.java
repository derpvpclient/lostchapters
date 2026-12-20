package de.derpvpclient.lostchapters.dungeon;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;

/** Artefakt: wird in einem Artefakt-Slot getragen und wirkt, solange es dort liegt. */
public class ArtifactItem extends Item {
	/** Welcher Slot passt. Reihenfolge = Slots im Fenster: Amulett, Ring, Ring, Gürtel, Talisman. */
	public enum Kind { AMULET, RING, BELT, CHARM }

	public record Mod(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {}

	public final Kind kind;
	private final List<Mod> mods;

	public ArtifactItem(Properties props, Kind kind, Mod... mods) {
		super(props.stacksTo(1));
		this.kind = kind;
		this.mods = List.of(mods);
	}

	private Identifier id() {
		return BuiltInRegistries.ITEM.getKey(this);
	}

	/** Schaltet die Wirkung an oder aus. Wird jede Sekunde für jedes Artefakt aufgerufen. */
	void apply(ServerPlayer player, boolean worn) {
		for (Mod mod : this.mods) {
			AttributeInstance inst = player.getAttribute(mod.attribute());
			if (inst == null) continue;
			if (worn) inst.addOrUpdateTransientModifier(new AttributeModifier(this.id(), mod.amount(), mod.operation()));
			else inst.removeModifier(this.id());
		}
	}
}
