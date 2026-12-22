package de.derpvpclient.lostchapters.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import de.derpvpclient.lostchapters.client.beta.BetaClient;
import net.minecraft.client.renderer.entity.layers.SlimeOuterLayer;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlimeOuterLayer.class)
abstract class BetaSlimeOuterMixin {
	@ModifyExpressionValue(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/SlimeRenderState;FF)V",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/SlimeRenderer;SLIME_LOCATION:Lnet/minecraft/resources/Identifier;"))
	private Identifier lostchapters$betaSlime(Identifier texture, @Local(argsOnly = true) SlimeRenderState state) {
		return BetaClient.look(texture, state);
	}
}
