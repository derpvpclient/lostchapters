package de.derpvpclient.lostchapters.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.model.DragonflyModel;
import de.derpvpclient.lostchapters.entity.Dragonfly;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class DragonflyRenderer extends MobRenderer<Dragonfly, DragonflyRenderer.State, DragonflyModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("dragonfly"), "main");
	private static final Identifier TEXTURE = Ids.of("textures/entity/dragonfly.png");

	public DragonflyRenderer(EntityRendererProvider.Context context) {
		super(context, new DragonflyModel(context.bakeLayer(LAYER)), 0.0F);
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
	public void extractRenderState(Dragonfly entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.perched = entity.isPerched();
	}

	@Override
	protected void scale(State state, PoseStack poseStack) {
		if (state.isBaby) poseStack.scale(0.5F, 0.5F, 0.5F);
	}

	public static class State extends LivingEntityRenderState {
		public boolean perched;
	}
}
