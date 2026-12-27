package de.derpvpclient.lostchapters.weather.item;

import de.derpvpclient.lostchapters.weather.Front;
import de.derpvpclient.lostchapters.weather.WeatherSounds;
import de.derpvpclient.lostchapters.weather.entity.CloudRocket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Wolkenrakete: auf den Boden gestellt fliegt sie hoch, platzt und ruft ihre Front herbei. Ohne Front macht sie den Himmel klar. */
public class CloudRocketItem extends Item {
	public final @Nullable Front front;

	public CloudRocketItem(@Nullable Front front, Properties properties) {
		super(properties);
		this.front = front;
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Player player = context.getPlayer();
		if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
		if (level.dimension() != Level.OVERWORLD) {
			if (player instanceof ServerPlayer server) server.sendOverlayMessage(Component.translatable("item.lostchapters.cloud_rocket.no_sky"));
			return InteractionResult.FAIL;
		}
		ItemStack stack = context.getItemInHand();
		Vec3 at = context.getClickLocation().add(context.getClickedFace().getUnitVec3().scale(0.2));
		CloudRocket rocket = new CloudRocket(level, player, at, stack.copyWithCount(1));
		level.addFreshEntity(rocket);
		level.playSound(null, rocket, WeatherSounds.ROCKET_LAUNCH, SoundSource.AMBIENT, 2.0F, 1.0F);
		stack.consume(1, player);
		return InteractionResult.SUCCESS;
	}
}
