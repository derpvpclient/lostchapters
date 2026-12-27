package de.derpvpclient.lostchapters.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import de.derpvpclient.lostchapters.client.weather.ClientWeather;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Morgennebel, Sand- und Schneesturm verkürzen die Sicht, Hagel färbt sie grünlich. Unter Wasser und in Lava ändert sich nichts. */
@Mixin(FogRenderer.class)
abstract class WeatherFogMixin {
	@ModifyReturnValue(method = "setupFog", at = @At("RETURN"))
	private FogData lostchapters$weather(FogData fog, @Local(argsOnly = true) Camera camera, @Local(argsOnly = true) DeltaTracker delta, @Local(argsOnly = true) ClientLevel level) {
		if (camera.getFogType() == FogType.NONE) ClientWeather.fog(fog, level, delta.getGameTimeDeltaPartialTick(false));
		return fog;
	}
}
