package de.derpvpclient.lostchapters.dungeon;

import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

/** Artefakt: wird in einem Artefakt-Slot getragen und wirkt, solange es dort liegt. */
public class ArtifactItem extends Item {
	/** Welcher Slot passt. Reihenfolge = Slots im Fenster: Amulett, Ring, Ring, Gürtel, Talisman. */
	public enum Kind { AMULET, RING, BELT, CHARM }

	public record Mod(Holder<Attribute> attribute, double amount, AttributeModifier.Operation operation) {}

	public final Kind kind;
	private final List<Mod> mods;
	private final @Nullable Holder<MobEffect> effect;

	public ArtifactItem(Properties props, Kind kind, @Nullable Holder<MobEffect> effect, Mod... mods) {
		super(props.stacksTo(1));
		this.kind = kind;
		this.effect = effect;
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
		if (this.effect == null) return;
		MobEffectInstance current = player.getEffect(this.effect);
		if (worn) {
			// Unter 220 Ticks auffrischen: Nachtsicht flackert sonst, Regeneration heilt im normalen Takt.
			if (current == null || current.getDuration() < 220) player.addEffect(new MobEffectInstance(this.effect, 260, 0, true, false));
		} else if (current != null && current.isAmbient() && !current.isVisible()) {
			// Nur den eigenen (unsichtbaren) Effekt entfernen, nicht einen getrunkenen Trank.
			player.removeEffect(this.effect);
		}
	}
}
