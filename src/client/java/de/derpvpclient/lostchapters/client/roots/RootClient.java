package de.derpvpclient.lostchapters.client.roots;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.client.roots.RootModels.BeetleModel;
import de.derpvpclient.lostchapters.client.roots.RootModels.MoleModel;
import de.derpvpclient.lostchapters.client.roots.RootModels.SpiderModel;
import de.derpvpclient.lostchapters.roots.entity.EmberBeetle;
import de.derpvpclient.lostchapters.roots.entity.Mole;
import de.derpvpclient.lostchapters.roots.entity.RootEntities;
import de.derpvpclient.lostchapters.roots.entity.RootSpider;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** Darstellung des Wurzelhöhlen-Updates. */
public final class RootClient {
	private RootClient() {}

	private static final ModelLayerLocation MOLE = layer("mole", RootMeshes::mole), BEETLE = layer("ember_beetle", RootMeshes::ember_beetle), SPIDER = layer("root_spider", RootMeshes::root_spider);

	private static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	public static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, RootEntities.MOLE, MoleRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, RootEntities.EMBER_BEETLE, BeetleRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, RootEntities.ROOT_SPIDER, SpiderRenderer::new);
	}

	private static class MoleRenderer extends MobRenderer<Mole, MoleModel.State, MoleModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("mole");

		MoleRenderer(EntityRendererProvider.Context c) {
			super(c, new MoleModel(c.bakeLayer(MOLE)), 0.35F);
		}

		@Override
		public Identifier getTextureLocation(MoleModel.State s) {
			return TEXTURE;
		}

		@Override
		public MoleModel.State createRenderState() {
			return new MoleModel.State();
		}

		@Override
		protected float getShadowRadius(MoleModel.State s) {
			return super.getShadowRadius(s) * (1 - s.sunk) * (s.isBaby ? 0.55F : 1);
		}

		@Override
		public void extractRenderState(Mole e, MoleModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.mode = e.mode();
			s.sunk = Mth.lerp(partial, e.oSunk, e.sunk);
			s.rising = e.sunk < e.oSunk;
			s.digs = Mth.lerp(partial, e.oDigs, e.digs);
		}

		@Override
		protected void scale(MoleModel.State s, PoseStack pose) {
			if (s.isBaby) pose.scale(0.55F, 0.55F, 0.55F);
		}
	}

	private static class BeetleRenderer extends MobRenderer<EmberBeetle, BeetleModel.State, BeetleModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("ember_beetle");
		private static final RenderType GLOW = RenderTypes.eyes(MonsterClient.tex("ember_beetle_glow"));

		BeetleRenderer(EntityRendererProvider.Context c) {
			super(c, new BeetleModel(c.bakeLayer(BEETLE)), 0.12F);
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public RenderType renderType() {
					return GLOW;
				}
			});
		}

		@Override
		public Identifier getTextureLocation(BeetleModel.State s) {
			return TEXTURE;
		}

		@Override
		public BeetleModel.State createRenderState() {
			return new BeetleModel.State();
		}

		/** Die eigene Glut beleuchtet auch den Panzer. */
		@Override
		protected int getBlockLightLevel(EmberBeetle e, BlockPos pos) {
			return Math.max(9, super.getBlockLightLevel(e, pos));
		}

		@Override
		public void extractRenderState(EmberBeetle e, BeetleModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.resting = e.isResting();
		}
	}

	private static class SpiderRenderer extends MobRenderer<RootSpider, SpiderModel.State, SpiderModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("root_spider"), HIDDEN = MonsterClient.tex("root_spider_hidden");
		private static final RenderType EYES = RenderTypes.eyes(MonsterClient.tex("root_spider_eyes")), SHADOW = RenderTypes.entityTranslucent(MonsterClient.tex("root_spider_shadow")),
			THREAD = RenderTypes.entityCutout(MonsterClient.tex("root_spider_thread"));

		SpiderRenderer(EntityRendererProvider.Context c) {
			super(c, new SpiderModel(c.bakeLayer(SPIDER)), 0.6F);
			this.addLayer(new EyesLayer<>(this) {
				/** Auf der Lauer sind die Augen zu. */
				@Override
				public void submit(PoseStack pose, SubmitNodeCollector out, int light, SpiderModel.State s, float yRot, float xRot) {
					if (s.mode != RootSpider.LURK) super.submit(pose, out, light, s, yRot, xRot);
				}

				@Override
				public RenderType renderType() {
					return EYES;
				}
			});
		}

		@Override
		public Identifier getTextureLocation(SpiderModel.State s) {
			return s.mode == RootSpider.LURK ? HIDDEN : TEXTURE;
		}

		@Override
		public SpiderModel.State createRenderState() {
			return new SpiderModel.State();
		}

		/** Hängend macht nur der eigene, warnende Schatten auf sie aufmerksam. */
		@Override
		protected float getShadowRadius(SpiderModel.State s) {
			return hangs(s) ? 0 : super.getShadowRadius(s);
		}

		private static boolean hangs(SpiderModel.State s) {
			return s.mode == RootSpider.LURK || s.mode == RootSpider.WARN || s.mode == RootSpider.DROP || s.mode == RootSpider.CLIMB;
		}

		/** Schatten und Faden müssen auch zu sehen sein, wenn sie selbst außerhalb des Bildes hängt. */
		@Override
		protected AABB getBoundingBoxForCulling(RootSpider e, float partial) {
			AABB box = super.getBoundingBoxForCulling(e, partial);
			if (!e.hangs()) return box;
			box = box.setMaxY(Math.max(box.maxY, e.ceiling()));
			return e.mode() == RootSpider.WARN || e.mode() == RootSpider.DROP ? box.setMinY(Math.min(box.minY, e.floor())) : box;
		}

		@Override
		public void extractRenderState(RootSpider e, SpiderModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.mode = e.mode();
			s.fold = Mth.lerp(partial, e.oFold, e.fold);
			s.stuck = Mth.lerp(partial, e.oStuck, e.stuck);
			s.shade = Mth.lerp(partial, e.oShade, e.shade);
			s.floor = (float) (e.floor() - s.y);
			s.ceiling = (float) (e.ceiling() - s.y);
		}

		@Override
		public void submit(SpiderModel.State s, PoseStack stack, SubmitNodeCollector out, CameraRenderState camera) {
			float top = 0.85F;
			if ((s.mode == RootSpider.DROP || s.mode == RootSpider.CLIMB) && s.ceiling > top) out.submitCustomGeometry(stack, THREAD, (pose, b) -> {
				for (int k = 0; k < 2; k++) {
					float x = k == 0 ? 0.25F : 0, z = k == 0 ? 0 : 0.25F, v = s.ceiling - top;
					vertex(pose, b, -x, top, -z, 0, 0, -1, s.lightCoords);
					vertex(pose, b, x, top, z, 1, 0, -1, s.lightCoords);
					vertex(pose, b, x, s.ceiling, z, 1, v, -1, s.lightCoords);
					vertex(pose, b, -x, s.ceiling, -z, 0, v, -1, s.lightCoords);
				}
			});
			if (s.shade > 0 && s.floor < -0.5F) out.submitCustomGeometry(stack, SHADOW, (pose, b) -> {
				// Wächst, je länger sie zielt.
				float r = 0.45F + 0.65F * s.shade, y = s.floor + 0.02F;
				int colour = ARGB.color((int) (90 + 165 * s.shade), 0xFFFFFF);
				vertex(pose, b, -r, y, -r, 0, 0, colour, s.lightCoords);
				vertex(pose, b, -r, y, r, 0, 1, colour, s.lightCoords);
				vertex(pose, b, r, y, r, 1, 1, colour, s.lightCoords);
				vertex(pose, b, r, y, -r, 1, 0, colour, s.lightCoords);
			});
			super.submit(s, stack, out, camera);
		}

		private static void vertex(PoseStack.Pose pose, VertexConsumer b, float x, float y, float z, float u, float v, int colour, int light) {
			b.addVertex(pose, x, y, z).setColor(colour).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
		}
	}
}
