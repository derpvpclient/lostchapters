package de.derpvpclient.lostchapters.mixin;

import de.derpvpclient.lostchapters.weather.Fronts;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** /weather rain bringt Regen und nicht zufällig Hagel. */
@Mixin(MinecraftServer.class)
abstract class WeatherServerMixin {
	@Inject(method = "setWeatherParameters", at = @At("TAIL"))
	private void lostchapters$rainFront(int clearTime, int rainTime, boolean raining, boolean thundering, CallbackInfo ci) {
		Fronts.onWeatherSet((MinecraftServer) (Object) this, raining);
	}
}
