package de.derpvpclient.lostchapters.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import de.derpvpclient.lostchapters.beta.BetaBiomes;
import de.derpvpclient.lostchapters.client.beta.BetaClient;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tiere und Monster sehen im Beta-Land aus wie damals. */
@Mixin(LivingEntityRenderer.class)
abstract class BetaMobLookMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
	private void lostchapters$markBeta(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
		state.setData(BetaClient.IN_BETA, entity.level().getBiome(entity.blockPosition()).is(BetaBiomes.BETA_LAND));
	}

	@ModifyExpressionValue(method = "getRenderType", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/LivingEntityRenderer;getTextureLocation(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)Lnet/minecraft/resources/Identifier;"))
	private Identifier lostchapters$betaTexture(Identifier texture, @Local(argsOnly = true) LivingEntityRenderState state) {
		return BetaClient.look(texture, state);
	}
}
