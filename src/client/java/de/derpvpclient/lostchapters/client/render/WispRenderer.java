package de.derpvpclient.lostchapters.client.render;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.model.WispModel;
import de.derpvpclient.lostchapters.entity.Wisp;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

public class WispRenderer extends MobRenderer<Wisp, WispRenderer.State, WispModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("wisp"), "main");
	private static final Identifier TEXTURE = Ids.of("textures/entity/wisp.png");

	public WispRenderer(EntityRendererProvider.Context context) {
		super(context, new WispModel(context.bakeLayer(LAYER)), 0.0F);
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
	protected int getBlockLightLevel(Wisp entity, BlockPos pos) {
		return 15;
	}

	public static class State extends LivingEntityRenderState {
	}
}
