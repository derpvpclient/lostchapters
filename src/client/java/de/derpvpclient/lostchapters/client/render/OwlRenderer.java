package de.derpvpclient.lostchapters.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.model.OwlModel;
import de.derpvpclient.lostchapters.entity.Owl;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class OwlRenderer extends MobRenderer<Owl, OwlRenderer.State, OwlModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("owl"), "main");
	private static final Identifier TEXTURE = Ids.of("textures/entity/owl.png");

	public OwlRenderer(EntityRendererProvider.Context context) {
		super(context, new OwlModel(context.bakeLayer(LAYER)), 0.3F);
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
	public void extractRenderState(Owl entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.flap = Mth.lerp(partialTicks, entity.oFlap, entity.flap);
		state.flapSpeed = Mth.lerp(partialTicks, entity.oFlapSpeed, entity.flapSpeed);
	}

	@Override
	protected void scale(State state, PoseStack poseStack) {
		if (state.isBaby) poseStack.scale(0.5F, 0.5F, 0.5F);
	}

	public static class State extends LivingEntityRenderState {
		public float flap;
		public float flapSpeed;
	}
}
