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
import net.minecraft.world.item.ItemStack;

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

	/** Rechtsklick legt an wie bei Rüstung: erster passender freier Slot, sonst wird getauscht. */
	@Override
	public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
		var worn = Dungeons.worn(player);
		int target = -1;
		for (int i = 0; i < Dungeons.SLOTS; i++) {
			if (ArtifactSlot.KINDS[i] != this.kind) continue;
			if (worn.getItem(i).isEmpty()) { target = i; break; }
			if (target < 0) target = i;
		}
		if (target < 0) return net.minecraft.world.InteractionResult.PASS;
		if (!level.isClientSide()) {
			ItemStack held = player.getItemInHand(hand);
			ItemStack old = worn.getItem(target);
			worn.setItem(target, held.copy());
			player.setItemInHand(hand, old); // Artefakte stapeln nicht: altes landet in der Hand wie beim Rüstungstausch
			level.playSound(null, player.getX(), player.getY(), player.getZ(), net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_CHAIN, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.2F);
		}
		return net.minecraft.world.InteractionResult.SUCCESS;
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
