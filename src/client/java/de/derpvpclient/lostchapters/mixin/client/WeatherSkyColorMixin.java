package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.client.weather.ClientWeather;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.level.dimension.DimensionType.Skybox;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Färbt den Himmel, wenn Hagel oder ein Sturm naht. */
@Mixin(SkyRenderer.class)
abstract class WeatherSkyColorMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void lostchapters$weather(ClientLevel level, float partial, Camera camera, SkyRenderState state, CallbackInfo ci) {
		if (state.skybox != Skybox.OVERWORLD) return;
		state.skyColor = ClientWeather.sky(state.skyColor, level, partial);
		float clear = ClientWeather.clearness(partial);
		if (clear < 1) state.sunriseAndSunsetColor = new Vector4f(state.sunriseAndSunsetColor).mul(1, 1, 1, clear);
	}
}
