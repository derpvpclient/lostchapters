package de.derpvpclient.lostchapters.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import de.derpvpclient.lostchapters.deadsea.BrineFluid;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityFluidInteraction;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Wesen prüfen „im Wasser“ gegen genau eine Flüssigkeit statt gegen die Marke. Lauge soll sich aber wie Wasser anfühlen: tragen, bremsen, platschen, Salzlinge auflösen. */
@Mixin(Entity.class)
abstract class BrineIsWaterMixin {
	@Shadow @Final protected EntityFluidInteraction fluidInteraction;

	@ModifyReturnValue(method = "isInWater", at = @At("RETURN"))
	private boolean lostchapters$inBrine(boolean water) {
		return water || this.fluidInteraction.isInFluid(BrineFluid.KEY);
	}

	@ModifyReturnValue(method = "isUnderWater", at = @At("RETURN"))
	private boolean lostchapters$underBrine(boolean water) {
		return water || this.fluidInteraction.isEyeInFluid(BrineFluid.KEY);
	}

	@WrapOperation(method = "onEnterFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/resources/ResourceKey;)Z"))
	private boolean lostchapters$splash(Holder<Fluid> fluid, ResourceKey<Fluid> water, Operation<Boolean> original) {
		return original.call(fluid, water) || fluid.is(BrineFluid.KEY);
	}
}
