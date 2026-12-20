package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.client.dungeon.ArtifactLayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Getragene Artefakte in den Renderzustand übernehmen, damit ArtifactLayer sie zeichnen kann. */
@Mixin(LivingEntityRenderer.class)
abstract class ArtifactExtractMixin {
	@Shadow
	@Final
	protected ItemModelResolver itemModelResolver;

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
	private void lostchapters$artifacts(LivingEntity entity, LivingEntityRenderState state, float partialTicks, CallbackInfo ci) {
		ArtifactLayer.extract(entity, state, this.itemModelResolver);
	}
}
