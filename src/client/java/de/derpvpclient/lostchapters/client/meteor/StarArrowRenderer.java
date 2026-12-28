package de.derpvpclient.lostchapters.client.meteor;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.meteor.StarArrow;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ArrowRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** Pfeil mit Sternspitze, immer voll hell. */
public class StarArrowRenderer extends ArrowRenderer<StarArrow, ArrowRenderState> {
	private static final Identifier TEXTURE = Ids.of("textures/entity/projectiles/star_arrow.png");

	public StarArrowRenderer(EntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	protected Identifier getTextureLocation(ArrowRenderState state) {
		return TEXTURE;
	}

	@Override
	protected int getBlockLightLevel(StarArrow entity, BlockPos pos) {
		return 15;
	}

	@Override
	public ArrowRenderState createRenderState() {
		return new ArrowRenderState();
	}
}
