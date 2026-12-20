package de.derpvpclient.lostchapters.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.model.BlackGrouseModel;
import de.derpvpclient.lostchapters.entity.BlackGrouse;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class BlackGrouseRenderer extends MobRenderer<BlackGrouse, BlackGrouseRenderer.State, BlackGrouseModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("black_grouse"), "main");
	private static final Identifier TEXTURE = Ids.of("textures/entity/black_grouse.png");

	public BlackGrouseRenderer(EntityRendererProvider.Context context) {
		super(context, new BlackGrouseModel(context.bakeLayer(LAYER)), 0.3F);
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
	public void extractRenderState(BlackGrouse entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.flap = Mth.lerp(partialTicks, entity.oFlap, entity.flap);
		state.flapSpeed = Mth.lerp(partialTicks, entity.oFlapSpeed, entity.flapSpeed);
		state.lek = entity.lekTicks > 0;
	}

	@Override
	protected void scale(State state, PoseStack poseStack) {
		if (state.isBaby) poseStack.scale(0.5F, 0.5F, 0.5F);
	}

	public static class State extends LivingEntityRenderState {
		public float flap;
		public float flapSpeed;
		public boolean lek;
	}
}
