package de.derpvpclient.lostchapters.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.derpvpclient.lostchapters.storm.StormWeather;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Regensäulen des örtlichen Gewitters fallen nur im Gewitter-Gebiet, nicht über der Grenze. */
@Mixin(ClientLevel.class)
abstract class StormSkyMixin {
	@ModifyReturnValue(method = "getPrecipitationAt", at = @At("RETURN"))
	private Precipitation lostchapters$onlyInStormBiomes(Precipitation precipitation, BlockPos pos) {
		Level self = (Level) (Object) this;
		if (precipitation == Precipitation.NONE || ((LevelRainAccess) self).lostchapters$worldRain() > 0) return precipitation;
		return StormWeather.isStormBiome(self, pos) ? precipitation : Precipitation.NONE;
	}
}
