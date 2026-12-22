package de.derpvpclient.lostchapters.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.derpvpclient.lostchapters.beta.BetaBiomes;
import de.derpvpclient.lostchapters.beta.BetaSetup;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Im Beta-Land klingt der Spieler bei Schaden wie damals. */
@Mixin(Player.class)
abstract class BetaHurtSoundMixin {
	@ModifyReturnValue(method = "getHurtSound", at = @At("RETURN"))
	private SoundEvent lostchapters$betaHurt(SoundEvent sound) {
		Player self = (Player) (Object) this;
		return sound == SoundEvents.PLAYER_HURT && self.level().getBiome(self.blockPosition()).is(BetaBiomes.BETA_LAND) ? BetaSetup.HURT : sound;
	}
}
