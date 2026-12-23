package de.derpvpclient.lostchapters.client.render;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.model.BogSchratModel;
import de.derpvpclient.lostchapters.entity.BogSchrat;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class BogSchratRenderer extends MobRenderer<BogSchrat, BogSchratRenderer.State, BogSchratModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("bog_schrat"), "main");
	private static final Identifier TEXTURE = Ids.of("textures/entity/bog_schrat.png");

	public BogSchratRenderer(EntityRendererProvider.Context context) {
		super(context, new BogSchratModel(context.bakeLayer(LAYER)), 0.7F);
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
	public void extractRenderState(BogSchrat entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.swing = entity.getSwingAnimation(partialTicks);
	}

	public static class State extends LivingEntityRenderState {
		public float swing;
		/** Nur beim Moorwächter: Haltung seiner Angriffe. */
		public de.derpvpclient.lostchapters.entity.BossPose pose = de.derpvpclient.lostchapters.entity.BossPose.NONE;
		public float poseTime;
	}
}
