package de.derpvpclient.lostchapters.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DynamicGpuData;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.dimension.DimensionType.Skybox;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Über dem Seidenwald wird der Himmel des Endes nachtblau und zeigt Sterne. Wie stark, sagt der Wert star_brightness des Bioms, er blendet an den Grenzen weich über. */
@Mixin(SkyRenderer.class)
abstract class SilkNightSkyMixin {
	@Unique
	private float lostchapters$night;

	@Shadow
	private void renderStars(RenderPass pass, float brightness, PoseStack pose) {
		throw new AssertionError();
	}

	@Inject(method = "extractRenderState", at = @At("RETURN"))
	private void lostchapters$night(ClientLevel level, float partial, Camera camera, SkyRenderState state, CallbackInfo ci) {
		this.lostchapters$night = state.skybox == Skybox.END ? camera.attributeProbe().getValue(EnvironmentAttributes.STAR_BRIGHTNESS, partial) : 0;
	}

	@WrapOperation(method = "renderEndSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/DynamicGpuData;writeTransform(Lorg/joml/Matrix4f;)Lcom/mojang/renderpearl/api/buffers/GpuBufferSlice;"))
	private GpuBufferSlice lostchapters$blue(DynamicGpuData data, Matrix4f matrix, Operation<GpuBufferSlice> original) {
		float n = this.lostchapters$night;
		return n < 0.01F ? original.call(data, matrix) : data.writeTransform(matrix, new Vector4f(1 + n * 0.05F, 1 + n * 1.0F, 1 + n * 1.55F, 1));
	}

	@WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SkyRenderer;renderEndSky(Lcom/mojang/renderpearl/api/commands/RenderPass;)V"))
	private void lostchapters$stars(SkyRenderer self, RenderPass pass, Operation<Void> original) {
		original.call(self, pass);
		if (this.lostchapters$night >= 0.01F) this.renderStars(pass, this.lostchapters$night, new PoseStack());
	}
}
