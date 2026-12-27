package de.derpvpclient.lostchapters.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.derpvpclient.lostchapters.weather.Fronts;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Die Front bestimmt mit, ob es Regen, Schnee oder gar nichts Nasses gibt. */
@Mixin(Level.class)
abstract class WeatherLevelMixin {
	@ModifyReturnValue(method = "precipitationAt", at = @At("RETURN"))
	private Precipitation lostchapters$front(Precipitation usual, BlockPos pos) {
		return Fronts.adjust((Level) (Object) this, pos, usual);
	}
}
