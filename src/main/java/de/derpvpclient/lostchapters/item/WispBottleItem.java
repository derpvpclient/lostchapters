package de.derpvpclient.lostchapters.item;

import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.ModTags;
import de.derpvpclient.lostchapters.entity.Wisp;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Irrlicht in der Flasche: ein Schatzfinder. In der Hand flackert es umso schneller, je näher ein Schatz ist
 * (das Item-Modell wechselt zwischen langsam, mittel und schnell, dazu ein leises Klingen).
 * Lässt man es frei, fliegt es einem zum nächsten Schatz voraus. Die leere Flasche bleibt zurück.
 */
public class WispBottleItem extends Item {
	/** Bis wohin gesucht wird, in Chunks. */
	private static final int SEARCH_CHUNKS = 64;

	public WispBottleItem(Properties properties) {
		super(properties);
	}

	private static @Nullable BlockPos nearest(ServerLevel level, BlockPos from) {
		return level.findNearestMapStructure(ModTags.WISP_TREASURE, from, SEARCH_CHUNKS, false);
	}

	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, @Nullable EquipmentSlot slot) {
		if (!(owner instanceof Player player) || (slot != EquipmentSlot.MAINHAND && slot != EquipmentSlot.OFFHAND)) return;
		// Die Suche ist teuer: alle 2 Sekunden reicht.
		if ((level.getGameTime() + player.getId()) % 40 != 0) return;
		BlockPos target = nearest(level, player.blockPosition());
		double distance = target == null ? Double.MAX_VALUE : Math.sqrt(target.distToCenterSqr(player.position()));
		String speed = distance < 96 ? "fast" : distance < 320 ? "medium" : "slow";
		CustomModelData now = stack.get(DataComponents.CUSTOM_MODEL_DATA);
		if (now == null || !now.strings().contains(speed)) {
			stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(), List.of(), List.of(speed), List.of()));
		}
		if (!"slow".equals(speed)) {
			float pitch = "fast".equals(speed) ? 1.8F : 1.3F;
			level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.4F, pitch);
		}
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (level instanceof ServerLevel server) {
			BlockPos target = nearest(server, player.blockPosition());
			Wisp wisp = ModEntities.WISP.create(server, EntitySpawnReason.TRIGGERED);
			if (wisp != null) {
				wisp.setPos(player.getX(), player.getEyeY(), player.getZ());
				if (target != null) wisp.guide(player, target);
				server.addFreshEntity(wisp);
			}
			level.playSound(null, player.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1.0F, 1.4F);
		}
		player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.GLASS_BOTTLE)));
		return InteractionResult.SUCCESS;
	}
}
