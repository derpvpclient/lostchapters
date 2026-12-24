package de.derpvpclient.lostchapters.mixin.client;

import de.derpvpclient.lostchapters.beta.BetaBiomes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Nachts war es in der Beta grau statt blau: gleiche Helligkeit, nur ohne Farbstich. */
@Mixin(LightmapRenderStateExtractor.class)
abstract class BetaNightMixin {
	@Shadow @Final private Minecraft minecraft;

	@Inject(method = "extract", at = @At("TAIL"))
	private void lostchapters$greyNight(LightmapRenderState state, float partialTicks, CallbackInfo ci) {
		var player = this.minecraft.player;
		if (!state.needsUpdate || player == null || state.skyLightColor == null || !player.level().getBiome(player.blockPosition()).is(BetaBiomes.BETA_LAND)) return;
		float grey = state.skyLightColor.x() * 0.3F + state.skyLightColor.y() * 0.59F + state.skyLightColor.z() * 0.11F;
		state.skyLightColor = new Vector3f(grey, grey, grey);
	}
}
