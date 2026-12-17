package de.derpvpclient.lostchapters.client;

import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.client.model.BeaverModel;
import de.derpvpclient.lostchapters.client.model.CraneModel;
import de.derpvpclient.lostchapters.client.render.BeaverRenderer;
import de.derpvpclient.lostchapters.client.render.CraneRenderer;
import de.derpvpclient.lostchapters.client.render.WispRenderer;
import de.derpvpclient.lostchapters.client.render.BogSchratRenderer;
import de.derpvpclient.lostchapters.client.render.BogBodyRenderer;
import de.derpvpclient.lostchapters.client.model.BogSchratModel;
import de.derpvpclient.lostchapters.client.model.WispModel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.core.registries.BuiltInClientRegistries;

public class LostChaptersClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(CraneRenderer.LAYER, CraneModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(BeaverRenderer.LAYER, BeaverModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CRANE, CraneRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BEAVER, BeaverRenderer::new);
		ModelLayerRegistry.registerModelLayer(WispRenderer.LAYER, WispModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.WISP, WispRenderer::new);
		ModelLayerRegistry.registerModelLayer(BogSchratRenderer.LAYER, BogSchratModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BOG_SCHRAT, BogSchratRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BOG_BODY, BogBodyRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BOG_WARDEN, de.derpvpclient.lostchapters.client.render.BogWardenRenderer::new);
	}
}
