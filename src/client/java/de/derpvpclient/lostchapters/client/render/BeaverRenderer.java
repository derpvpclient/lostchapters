package de.derpvpclient.lostchapters.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.model.BeaverModel;
import de.derpvpclient.lostchapters.entity.Beaver;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class BeaverRenderer extends MobRenderer<Beaver, BeaverRenderer.State, BeaverModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("beaver"), "main");
	private static final Identifier TEXTURE = Ids.of("textures/entity/beaver.png");

	public BeaverRenderer(EntityRendererProvider.Context context) {
		super(context, new BeaverModel(context.bakeLayer(LAYER)), 0.45F);
	}

	@Override
	public Identifier getTextureLocation(State state) {
		return TEXTURE;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(Beaver entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.sitting = entity.isInSittingPose();
		state.inWater = entity.isInWater();
	}

	@Override
	protected void scale(State state, PoseStack poseStack) {
		if (state.isBaby) poseStack.scale(0.5F, 0.5F, 0.5F);
	}

	public static class State extends LivingEntityRenderState {
		public boolean sitting;
		public boolean inWater;
	}
}
