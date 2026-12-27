package de.derpvpclient.lostchapters.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.derpvpclient.lostchapters.weather.Fronts;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome.Precipitation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Regen- und Schneesäulen passend zur Front, auch die Regengeräusche fragen hier nach. */
@Mixin(ClientLevel.class)
abstract class WeatherColumnsMixin {
	@ModifyReturnValue(method = "getPrecipitationAt", at = @At("RETURN"))
	private Precipitation lostchapters$front(Precipitation usual, BlockPos pos) {
		return Fronts.adjust((Level) (Object) this, pos, usual);
	}
}
