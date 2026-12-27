package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.weather.WeatherTags;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Wer einen Regenschirm in der Hand hat, hält ihn hoch über den Kopf. */
@Mixin(HumanoidModel.class)
abstract class UmbrellaArmMixin {
	@Shadow
	@Final
	public ModelPart rightArm;
	@Shadow
	@Final
	public ModelPart leftArm;

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
	private void lostchapters$holdUp(HumanoidRenderState state, CallbackInfo info) {
		if (state.swimAmount > 0 || state.isFallFlying || state.currentSwing != null) return;
		if (state.rightHandItemStack.is(WeatherTags.UMBRELLAS)) lostchapters$raise(this.rightArm, state.ageInTicks);
		if (state.leftHandItemStack.is(WeatherTags.UMBRELLAS)) lostchapters$raise(this.leftArm, state.ageInTicks);
	}

	private static void lostchapters$raise(ModelPart arm, float age) {
		arm.xRot = -1.35F + (float) Math.sin(age * 0.07F) * 0.03F;
		arm.yRot = arm.zRot = 0;
	}
}
