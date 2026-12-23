package de.derpvpclient.lostchapters.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.model.BogSchratModel;
import de.derpvpclient.lostchapters.entity.BogWarden;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** Der Moorwächter: ein Moorschrat in Riesengröße, mit eigener Textur (Torf, Wurzeln, glühendes Bernsteinherz). */
public class BogWardenRenderer extends MobRenderer<BogWarden, BogSchratRenderer.State, BogSchratModel> {
	private static final Identifier TEXTURE = Ids.of("textures/entity/bog_warden.png");

	public BogWardenRenderer(EntityRendererProvider.Context context) {
		super(context, new BogSchratModel(context.bakeLayer(BogSchratRenderer.LAYER)), 1.2F);
	}

	@Override
	public Identifier getTextureLocation(BogSchratRenderer.State state) {
		return TEXTURE;
	}

	@Override
	public BogSchratRenderer.State createRenderState() {
		return new BogSchratRenderer.State();
	}

	@Override
	public void extractRenderState(BogWarden entity, BogSchratRenderer.State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.swing = entity.getSwingAnimation(partialTicks);
		state.pose = entity.bossPose;
		state.poseTime = BossPoses.time(entity, partialTicks);
	}

	@Override
	protected void scale(BogSchratRenderer.State state, PoseStack poseStack) {
		poseStack.scale(1.6F, 1.6F, 1.6F);
	}
}
