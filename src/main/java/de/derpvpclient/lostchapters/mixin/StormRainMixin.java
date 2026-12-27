package de.derpvpclient.lostchapters.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.derpvpclient.lostchapters.storm.StormWeather;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Regen des örtlichen Gewitters: „Regnet es hier?“ gilt im Gewitter-Gebiet auch ohne Weltregen, sonst nirgends. */
@Mixin(Level.class)
abstract class StormRainMixin {
	@Shadow protected float rainLevel;

	@Shadow public abstract boolean canHaveWeather();

	@ModifyExpressionValue(method = "precipitationAt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isRaining()Z"))
	private boolean lostchapters$localRain(boolean raining, BlockPos pos) {
		// rainLevel statt isRaining(): beim Spieler zählt dort schon das örtliche Gewitter mit.
		return this.canHaveWeather() && this.rainLevel > 0.2F || StormWeather.isLocalRain((Level) (Object) this, pos);
	}
}
