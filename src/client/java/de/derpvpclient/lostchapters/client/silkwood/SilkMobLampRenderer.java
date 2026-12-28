package de.derpvpclient.lostchapters.client.silkwood;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.silkwood.block.DrainedLampBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Ausgesaugte Lampe: zeigt die echte Lampe, aber erloschen. */
final class SilkMobLampRenderer implements BlockEntityRenderer<DrainedLampBlockEntity, SilkMobLampRenderer.State> {
	static final BlockEntityRendererProvider<DrainedLampBlockEntity, State> PROVIDER = SilkMobLampRenderer::new;
	private static final BlockDisplayContext CONTEXT = BlockDisplayContext.create();
	private final BlockModelResolver models;

	private SilkMobLampRenderer(BlockEntityRendererProvider.Context context) {
		this.models = context.blockModelResolver();
	}

	static class State extends BlockEntityRenderState {
		final BlockModelRenderState block = new BlockModelRenderState();
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(DrainedLampBlockEntity lamp, State state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
		BlockEntityRenderer.super.extractRenderState(lamp, state, partial, camera, breaking);
		BlockState original = lamp.original();
		if (original == null) {
			state.block.clear();
			return;
		}
		if (original.hasProperty(BlockStateProperties.LIT)) original = original.setValue(BlockStateProperties.LIT, false);
		this.models.update(state.block, original, CONTEXT);
		state.block.blockLightCoords = 0;
		// Zwei Drittel des Umgebungslichts: deutlich erloschen, aber noch zu erkennen.
		state.lightCoords = LightCoordsUtil.pack(LightCoordsUtil.block(state.lightCoords) * 2 / 3, LightCoordsUtil.sky(state.lightCoords) * 2 / 3);
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
		if (!state.block.isEmpty()) state.block.submit(pose, out, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
	}
}
