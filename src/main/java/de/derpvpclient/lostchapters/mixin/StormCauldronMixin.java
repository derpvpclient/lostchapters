package de.derpvpclient.lostchapters.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import de.derpvpclient.lostchapters.storm.StormWeather;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Kessel füllen sich auch im örtlichen Gewitter. */
@Mixin(ServerLevel.class)
abstract class StormCauldronMixin {
	@ModifyExpressionValue(method = "tickPrecipitation", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;isRaining()Z"))
	private boolean lostchapters$localRain(boolean raining, BlockPos pos) {
		ServerLevel level = (ServerLevel) (Object) this;
		return raining || StormWeather.phase(level) == StormWeather.Phase.STORM
			&& StormWeather.isStormBiome(level, level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, pos));
	}
}
