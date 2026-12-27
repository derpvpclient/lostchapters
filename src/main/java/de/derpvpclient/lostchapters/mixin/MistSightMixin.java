package de.derpvpclient.lostchapters.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import de.derpvpclient.lostchapters.weather.Fronts;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Im Nebel bemerken Monster einen erst aus der Nähe. */
@Mixin(LivingEntity.class)
abstract class MistSightMixin {
	@ModifyReturnValue(method = "getVisibilityPercent", at = @At("RETURN"))
	private double lostchapters$mist(double visibility, ServerLevel level, Entity looker) {
		return visibility * (1 - 0.5 * Fronts.mistAt(level, ((Entity) (Object) this).blockPosition()));
	}
}
