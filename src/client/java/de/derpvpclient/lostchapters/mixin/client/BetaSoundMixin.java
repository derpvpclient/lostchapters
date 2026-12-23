package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.client.beta.BetaSounds;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Jeder Klang, der im Beta-Land ertönt, wird vor dem Abspielen gegen den von damals getauscht. */
@Mixin(AbstractSoundInstance.class)
abstract class BetaSoundMixin {
	@Shadow protected double x;
	@Shadow protected double y;
	@Shadow protected double z;
	@Shadow protected boolean relative;

	@ModifyArg(method = "resolveAndSelectSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundManager;getSoundEvent(Lnet/minecraft/resources/Identifier;)Lnet/minecraft/client/sounds/WeighedSoundEvents;"))
	private Identifier lostchapters$betaSound(Identifier today) {
		return this.relative ? today : BetaSounds.at(today, this.x, this.y, this.z);
	}
}
