package de.derpvpclient.lostchapters.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.WeatherEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Was das Wetter am Boden macht: Kessel füllen sich passend zur Front, dazu Neuschnee und Pfützen. */
@Mixin(ServerLevel.class)
abstract class WeatherGroundMixin {
	@WrapOperation(method = "tickPrecipitation", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;I)Lnet/minecraft/world/level/biome/Biome$Precipitation;"))
	private Precipitation lostchapters$front(Biome biome, BlockPos pos, int seaLevel, Operation<Precipitation> usual) {
		return Fronts.adjust((ServerLevel) (Object) this, pos, usual.call(biome, pos, seaLevel));
	}

	@Inject(method = "tickPrecipitation", at = @At("TAIL"))
	private void lostchapters$ground(BlockPos pos, CallbackInfo ci) {
		WeatherEffects.onGround((ServerLevel) (Object) this, pos);
	}
}
