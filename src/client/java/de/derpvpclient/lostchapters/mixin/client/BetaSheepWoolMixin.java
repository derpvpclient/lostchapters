package de.derpvpclient.lostchapters.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import de.derpvpclient.lostchapters.client.beta.BetaClient;
import net.minecraft.client.renderer.entity.layers.SheepWoolLayer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SheepWoolLayer.class)
abstract class BetaSheepWoolMixin {
	@ModifyExpressionValue(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/SheepRenderState;FF)V",
		at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/layers/SheepWoolLayer;SHEEP_WOOL_LOCATION:Lnet/minecraft/resources/Identifier;"))
	private Identifier lostchapters$betaWool(Identifier texture, @Local(argsOnly = true) SheepRenderState state) {
		return BetaClient.look(texture, state);
	}
}
