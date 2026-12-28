package de.derpvpclient.lostchapters.deadsea;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.deadsea.entity.ThrownHarpoon;
import java.util.UUID;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Knochenharpune: Rechtsklick wirft sie an der Kette. Kleine Gegner zieht sie zum Werfer, von großen und von Blöcken lässt er sich heranziehen.
 * Noch ein Rechtsklick lässt los. Wie beim Donnerkeil bleibt der Gegenstand im Slot, so kann er nicht verloren gehen.
 */
public class BoneHarpoonItem extends Item {
	/** Kennung der geworfenen Harpune. Nur vorhanden, solange sie unterwegs ist. */
	public static final DataComponentType<UUID> THROWN = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Ids.of("thrown_harpoon"),
		DataComponentType.<UUID>builder().persistent(UUIDUtil.CODEC).networkSynchronized(UUIDUtil.STREAM_CODEC).build());

	public BoneHarpoonItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
		UUID thrown = stack.get(THROWN);
		if (thrown != null) {
			if (server.getEntity(thrown) instanceof ThrownHarpoon harpoon) harpoon.reel();
			else stack.remove(THROWN);
			return InteractionResult.SUCCESS;
		}
		stack.set(THROWN, ThrownHarpoon.launch(server, player).getUUID());
		stack.hurtAndBreak(1, player, hand);
		server.playSound(null, player.blockPosition(), DeadSeaSounds.HARPOON_THROW, SoundSource.PLAYERS, 1.0F, 1.0F);
		player.getCooldowns().addCooldown(stack, 8);
		return InteractionResult.SUCCESS;
	}

	/** Ist die Harpune wieder da oder verschwunden, steckt sie von selbst wieder am Schaft. */
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		super.inventoryTick(stack, level, owner, slot);
		UUID thrown = stack.get(THROWN);
		if (thrown == null || owner.tickCount % 2 != 0 || level.getEntity(thrown) != null) return;
		stack.remove(THROWN);
		if (owner instanceof Player player) player.getCooldowns().addCooldown(stack, 10);
	}
}
