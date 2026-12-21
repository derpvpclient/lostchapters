package de.derpvpclient.lostchapters.client.volcano;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.coast.CoastClient;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.volcano.monster.VolcanoMonsters;
import de.derpvpclient.lostchapters.volcano.VolcanoEntities;
import de.derpvpclient.lostchapters.volcano.entity.Flamingo;
import de.derpvpclient.lostchapters.volcano.entity.Monitor;
import de.derpvpclient.lostchapters.volcano.entity.CraterLord;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** Client-Teil der Vulkaninseln: Modelle und Renderer der Inseltiere. Wird aus LostChaptersClient aufgerufen. */
public final class VolcanoClient {
	private VolcanoClient() {}

	public static final ModelLayerLocation FLAMINGO = new ModelLayerLocation(Ids.of("flamingo"), "main");
	public static final ModelLayerLocation MONITOR = new ModelLayerLocation(Ids.of("monitor_lizard"), "main");

	public static void init() {
		ModelLayerRegistry.registerModelLayer(FLAMINGO, FlamingoModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(MONITOR, MonitorModel::createBodyLayer);
		EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, VolcanoEntities.FLAMINGO,
			c -> new CoastClient.BirdRenderer<Flamingo>(c, new FlamingoModel(c.bakeLayer(FLAMINGO)), "flamingo", 0.4F));
		EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, VolcanoEntities.LAVA_CRAB,
			c -> new CoastClient.HermitCrabRenderer(c, "lava_crab"));
		EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, VolcanoEntities.MONITOR, MonitorRenderer::new);
		// Verbrannte Monster: Vanilla-Modelle mit eigener Textur.
		EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, VolcanoEntities.CRATER_LORD, CraterLordRenderer::new);
		// Riesenlibelle: Modell der Moorlibelle, dreimal so groß, eigene Textur.
		Identifier meganeura = Ids.of("textures/entity/meganeura.png");
		EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup.MEGANEURA, c -> new de.derpvpclient.lostchapters.client.render.DragonflyRenderer(c) {
			@Override
			public Identifier getTextureLocation(de.derpvpclient.lostchapters.client.render.DragonflyRenderer.State state) {
				return meganeura;
			}

			@Override
			protected void scale(de.derpvpclient.lostchapters.client.render.DragonflyRenderer.State state, PoseStack poseStack) {
				poseStack.scale(3.0F, 3.0F, 3.0F);
			}
		});
		MonsterClient.skeleton(VolcanoMonsters.EMBER_SKELETON, "ember_skeleton");
		MonsterClient.creeper(VolcanoMonsters.MAGMA_CREEPER, "magma_creeper");
		MonsterClient.spider(VolcanoMonsters.LAVA_SPIDER, "lava_spider");
		Identifier zombie = MonsterClient.tex("charred_zombie");
		EntityRenderers.register(net.minecraft.client.core.registries.BuiltInClientRegistries.ENTITY_RENDERER, VolcanoMonsters.CHARRED_ZOMBIE, c -> new net.minecraft.client.renderer.entity.ZombieRenderer(c) {
			@Override
			public Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.ZombieRenderState state) {
				return zombie;
			}
		});
	}

	static class MonitorRenderer extends MobRenderer<Monitor, MonitorModel.State, MonitorModel> {
		private static final Identifier TEXTURE = Ids.of("textures/entity/monitor_lizard.png");

		MonitorRenderer(EntityRendererProvider.Context context) {
			super(context, new MonitorModel(context.bakeLayer(MONITOR)), 0.5F);
		}

		@Override
		public Identifier getTextureLocation(MonitorModel.State state) {
			return TEXTURE;
		}

		@Override
		public MonitorModel.State createRenderState() {
			return new MonitorModel.State();
		}

		@Override
		public void extractRenderState(Monitor entity, MonitorModel.State state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.basking = entity.baskTicks > 0;
		}

		@Override
		protected void scale(MonitorModel.State state, PoseStack poseStack) {
			if (state.isBaby) poseStack.scale(0.5F, 0.5F, 0.5F);
		}
	}

	/** Der Kraterfürst: das Riesenmodell des Sturmwächters, doppelt so groß, mit Glut-Augen. */
	static class CraterLordRenderer extends MobRenderer<CraterLord, de.derpvpclient.lostchapters.client.coast.StormWardenModel.State, de.derpvpclient.lostchapters.client.coast.StormWardenModel> {
		private static final Identifier TEXTURE = Ids.of("textures/entity/crater_lord.png");
		private static final net.minecraft.client.renderer.rendertype.RenderType EYES =
			net.minecraft.client.renderer.rendertype.RenderTypes.eyes(Ids.of("textures/entity/crater_lord_eyes.png"));

		CraterLordRenderer(EntityRendererProvider.Context context) {
			super(context, new de.derpvpclient.lostchapters.client.coast.StormWardenModel(context.bakeLayer(CoastClient.STORM_WARDEN)), 1.4F);
			this.addLayer(new net.minecraft.client.renderer.entity.layers.EyesLayer<>(this) {
				@Override
				public net.minecraft.client.renderer.rendertype.RenderType renderType() {
					return EYES;
				}
			});
		}

		@Override
		public Identifier getTextureLocation(de.derpvpclient.lostchapters.client.coast.StormWardenModel.State state) {
			return TEXTURE;
		}

		@Override
		public de.derpvpclient.lostchapters.client.coast.StormWardenModel.State createRenderState() {
			return new de.derpvpclient.lostchapters.client.coast.StormWardenModel.State();
		}

		@Override
		public void extractRenderState(CraterLord entity, de.derpvpclient.lostchapters.client.coast.StormWardenModel.State state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.slam = entity.slamTicks > 0 ? entity.slamTicks - partialTicks : 0;
		}

		@Override
		protected void scale(de.derpvpclient.lostchapters.client.coast.StormWardenModel.State state, PoseStack poseStack) {
			poseStack.scale(2.0F, 2.0F, 2.0F);
		}

		@Override
		protected int getBlockLightLevel(CraterLord entity, net.minecraft.core.BlockPos pos) {
			return 15;
		}
	}
}
