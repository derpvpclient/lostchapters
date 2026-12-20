package de.derpvpclient.lostchapters.coast;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/** Sturmhorn: Beute vom Sturmwächter. Ein Stoß ins Horn, und die Gezeit kippt: aus Flut wird Ebbe und umgekehrt, für zwei Minuten. */
public class StormHornItem extends Item {
	public StormHornItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		level.playSound(player, player.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 3.0F, 0.7F);
		if (level instanceof ServerLevel server) {
			CoastTides.flip(server, 2400);
			player.sendOverlayMessage(Component.translatable(CoastTides.rising(server) ? "lostchapters.tide.flood" : "lostchapters.tide.ebb"));
		}
		player.getCooldowns().addCooldown(player.getItemInHand(hand), 6000);
		return InteractionResult.SUCCESS;
	}
}
