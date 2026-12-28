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
		// Kurze Erklärung unter besonderen Items, wenn es einen Text "item.lostchapters.<name>.desc" gibt.
		net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
			var key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
			if (!key.getNamespace().equals("lostchapters")) return;
			String desc = (stack.getItem() instanceof net.minecraft.world.item.BlockItem ? "block" : "item") + ".lostchapters." + key.getPath() + ".desc";
			if (net.minecraft.locale.Language.getInstance().has(desc)) {
				lines.add(1, net.minecraft.network.chat.Component.translatable(desc).withStyle(net.minecraft.ChatFormatting.GRAY));
			}
		});
		ModelLayerRegistry.registerModelLayer(CraneRenderer.LAYER, CraneModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(BeaverRenderer.LAYER, BeaverModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, de.derpvpclient.lostchapters.meteor.MeteorItems.STAR_ARROW_ENTITY, de.derpvpclient.lostchapters.client.meteor.StarArrowRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CRANE, CraneRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BEAVER, BeaverRenderer::new);
		ModelLayerRegistry.registerModelLayer(WispRenderer.LAYER, WispModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.WISP, WispRenderer::new);
		ModelLayerRegistry.registerModelLayer(BogSchratRenderer.LAYER, BogSchratModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BOG_SCHRAT, BogSchratRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BOG_BODY, BogBodyRenderer::new);
		ModelLayerRegistry.registerModelLayer(de.derpvpclient.lostchapters.client.render.OwlRenderer.LAYER, de.derpvpclient.lostchapters.client.model.OwlModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.OWL, de.derpvpclient.lostchapters.client.render.OwlRenderer::new);
		ModelLayerRegistry.registerModelLayer(de.derpvpclient.lostchapters.client.render.BlackGrouseRenderer.LAYER, de.derpvpclient.lostchapters.client.model.BlackGrouseModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BLACK_GROUSE, de.derpvpclient.lostchapters.client.render.BlackGrouseRenderer::new);
		ModelLayerRegistry.registerModelLayer(de.derpvpclient.lostchapters.client.render.DragonflyRenderer.LAYER, de.derpvpclient.lostchapters.client.model.DragonflyModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.DRAGONFLY, de.derpvpclient.lostchapters.client.render.DragonflyRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.MOSS_CLUMP, net.minecraft.client.renderer.entity.ThrownItemRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BOG_WARDEN, de.derpvpclient.lostchapters.client.render.BogWardenRenderer::new);
		ModelLayerRegistry.registerModelLayer(de.derpvpclient.lostchapters.client.render.BossHazardRenderer.LAYER, de.derpvpclient.lostchapters.client.render.BossHazardRenderer::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BOSS_HAZARD, de.derpvpclient.lostchapters.client.render.BossHazardRenderer::new);
		de.derpvpclient.lostchapters.client.coast.CoastClient.init();
		de.derpvpclient.lostchapters.client.dungeon.DungeonClient.init();
		de.derpvpclient.lostchapters.client.volcano.VolcanoClient.init();
		de.derpvpclient.lostchapters.client.sea.SeaClient.init();
		de.derpvpclient.lostchapters.client.prehistoric.PrehistoricClient.init();
		de.derpvpclient.lostchapters.client.monster.MonsterClient.init();
		de.derpvpclient.lostchapters.client.shroom.ShroomClient.init();
		de.derpvpclient.lostchapters.client.beta.BetaClient.init();
		de.derpvpclient.lostchapters.client.storm.StormClient.init();
		de.derpvpclient.lostchapters.client.weather.WeatherClient.init();
		de.derpvpclient.lostchapters.client.deadsea.DeadSeaClient.init();
		de.derpvpclient.lostchapters.client.silkwood.SilkwoodClient.init();
		de.derpvpclient.lostchapters.client.caravan.CaravanClient.init();
		ModelLayerRegistry.registerModelLayer(de.derpvpclient.lostchapters.client.meteor.MeteorRenderer.LAYER, de.derpvpclient.lostchapters.client.meteor.MeteorRenderer::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, de.derpvpclient.lostchapters.meteor.Meteors.METEOR, de.derpvpclient.lostchapters.client.meteor.MeteorRenderer::new);
	}
}
