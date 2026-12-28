package de.derpvpclient.lostchapters.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.model.CraneModel;
import de.derpvpclient.lostchapters.entity.Crane;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class CraneRenderer extends MobRenderer<Crane, CraneRenderer.State, CraneModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("crane"), "main");
	private static final Identifier TEXTURE = Ids.of("textures/entity/crane.png"), RED_CROWNED = Ids.of("textures/entity/crane_red_crowned.png");

	public CraneRenderer(EntityRendererProvider.Context context) {
		super(context, new CraneModel(context.bakeLayer(LAYER)), 0.4F);
	}

	@Override
	public Identifier getTextureLocation(State state) {
		return state.redCrowned ? RED_CROWNED : TEXTURE;
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(Crane entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.flap = Mth.lerp(partialTicks, entity.oFlap, entity.flap);
		state.flapSpeed = Mth.lerp(partialTicks, entity.oFlapSpeed, entity.flapSpeed);
		state.redCrowned = entity.isRedCrowned();
		state.dance = Math.clamp(entity.danceTicks - partialTicks, 0.0F, 20.0F) / 20.0F;
	}

	@Override
	protected void scale(State state, PoseStack poseStack) {
		if (state.isBaby) poseStack.scale(0.5F, 0.5F, 0.5F);
	}

	public static class State extends LivingEntityRenderState {
		public float flap;
		public float flapSpeed;
		public boolean redCrowned;
		/** 0 bis 1, klingt am Ende des Tanzes aus. */
		public float dance;
	}
}
