package de.derpvpclient.lostchapters.client.caravan;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.entity.CaravanEntities;
import de.derpvpclient.lostchapters.caravan.entity.CaravanTrader;
import de.derpvpclient.lostchapters.caravan.entity.JarCrawler;
import de.derpvpclient.lostchapters.caravan.entity.Jerboa;
import de.derpvpclient.lostchapters.caravan.entity.LoadGiant;
import de.derpvpclient.lostchapters.caravan.entity.Ostrich;
import de.derpvpclient.lostchapters.caravan.entity.SandSailer;
import de.derpvpclient.lostchapters.caravan.entity.SandScorpion;
import de.derpvpclient.lostchapters.client.caravan.CaravanModels.Giant;
import de.derpvpclient.lostchapters.client.caravan.CaravanModels.GiantGear;
import de.derpvpclient.lostchapters.client.caravan.CaravanModels.JarModel;
import de.derpvpclient.lostchapters.client.caravan.CaravanModels.JerboaModel;
import de.derpvpclient.lostchapters.client.caravan.CaravanModels.OstrichModel;
import de.derpvpclient.lostchapters.client.caravan.CaravanModels.SailerModel;
import de.derpvpclient.lostchapters.client.caravan.CaravanModels.ScorpionModel;
import de.derpvpclient.lostchapters.client.caravan.CaravanModels.TraderModel;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** Renderer der Karawanen-Figuren. */
final class CaravanRenderers {
	private CaravanRenderers() {}

	private static final ModelLayerLocation GIANT = layer("load_giant", CaravanMeshes::load_giant), GEAR = layer("load_giant_gear", CaravanMeshes::load_giant_gear),
		OSTRICH = layer("ostrich", CaravanMeshes::ostrich), JERBOA = layer("jerboa", CaravanMeshes::jerboa), CRAWLER = layer("jar_crawler", CaravanMeshes::jar_crawler),
		SCORPION = layer("sand_scorpion", CaravanMeshes::sand_scorpion), TRADER = layer("caravan_trader", CaravanMeshes::caravan_trader), SAILER = layer("sand_sailer", CaravanMeshes::sand_sailer);

	private static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CaravanEntities.LOAD_GIANT, GiantRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CaravanEntities.OSTRICH, OstrichRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CaravanEntities.JERBOA, JerboaRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CaravanEntities.JAR_CRAWLER, CrawlerRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CaravanEntities.SAND_SCORPION, ScorpionRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CaravanEntities.TRADER, TraderRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CaravanEntities.SAND_SAILER, SailerRenderer::new);
	}

	private abstract static class Simple<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<S>> extends MobRenderer<T, S, M> {
		private final Identifier texture;
		private final float baby;

		Simple(EntityRendererProvider.Context c, M model, String texture, float shadow, float baby) {
			super(c, model, shadow);
			this.texture = MonsterClient.tex(texture);
			this.baby = baby;
		}

		@Override
		public Identifier getTextureLocation(S state) {
			return this.texture;
		}

		@Override
		protected void scale(S state, PoseStack pose) {
			if (state.isBaby) pose.scale(this.baby, this.baby, this.baby);
		}

		@Override
		protected float getShadowRadius(S state) {
			return super.getShadowRadius(state) * (state.isBaby ? this.baby : 1);
		}
	}

	private static class GiantRenderer extends Simple<LoadGiant, Giant.State, Giant> {
		GiantRenderer(EntityRendererProvider.Context c) {
			super(c, new Giant(c.bakeLayer(GIANT)), "load_giant", 1.8F, 0.35F);
			GiantGear gear = new GiantGear(c.bakeLayer(GEAR));
			Identifier texture = MonsterClient.tex("load_giant_gear");
			this.addLayer(new RenderLayer<>(this) {
				@Override
				public void submit(PoseStack pose, SubmitNodeCollector out, int light, Giant.State s, float yRot, float xRot) {
					if (!s.isBaby && (s.caravan || s.tame)) coloredCutoutModelCopyLayerRender(gear, texture, pose, out, light, s, -1, 1);
				}
			});
		}

		@Override
		public Giant.State createRenderState() {
			return new Giant.State();
		}

		@Override
		public void extractRenderState(LoadGiant e, Giant.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.caravan = e.isCaravan();
			s.tame = e.isTame();
			s.chests = e.chests();
			s.bell = Math.min(1, Math.max(0, e.bell() - partial) / 25);
		}

		/** Das Zeltdach ragt weit über die Trefferbox hinaus. */
		@Override
		protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(LoadGiant e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(2.5, 0, 2.5).expandTowards(0, 6, 0);
		}
	}

	private static class OstrichRenderer extends Simple<Ostrich, OstrichModel.State, OstrichModel> {
		private static final Identifier CHICK = MonsterClient.tex("ostrich_baby");

		OstrichRenderer(EntityRendererProvider.Context c) {
			super(c, new OstrichModel(c.bakeLayer(OSTRICH)), "ostrich", 0.5F, 0.45F);
		}

		@Override
		public Identifier getTextureLocation(OstrichModel.State s) {
			return s.isBaby ? CHICK : super.getTextureLocation(s);
		}

		@Override
		public OstrichModel.State createRenderState() {
			return new OstrichModel.State();
		}

		@Override
		public void extractRenderState(Ostrich e, OstrichModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.peck = Mth.lerp(partial, e.oPeck, e.peck);
			s.stomp = Mth.lerp(partial, e.oStomp, e.stomp);
		}
	}

	private static class JerboaRenderer extends Simple<Jerboa, JerboaModel.State, JerboaModel> {
		JerboaRenderer(EntityRendererProvider.Context c) {
			super(c, new JerboaModel(c.bakeLayer(JERBOA)), "jerboa", 0.2F, 0.5F);
		}

		@Override
		protected void scale(JerboaModel.State s, PoseStack pose) {
			pose.scale(0.7F, 0.7F, 0.7F);
			super.scale(s, pose);
		}

		@Override
		public JerboaModel.State createRenderState() {
			return new JerboaModel.State();
		}

		@Override
		public void extractRenderState(Jerboa e, JerboaModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.hop = Mth.lerp(partial, e.oHop, e.hop);
			s.dig = Mth.lerp(partial, e.oDig, e.dig);
		}
	}

	private static class CrawlerRenderer extends Simple<JarCrawler, JarModel.State, JarModel> {
		CrawlerRenderer(EntityRendererProvider.Context c) {
			super(c, new JarModel(c.bakeLayer(CRAWLER)), "jar_crawler", 0.4F, 1);
		}

		@Override
		public JarModel.State createRenderState() {
			return new JarModel.State();
		}

		@Override
		public void extractRenderState(JarCrawler e, JarModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.naked = e.isNaked();
			s.alert = e.isAlert();
			s.hide = Mth.lerp(partial, e.oHide, e.hide);
			s.eyes = Mth.lerp(partial, e.oEyes, e.eyes);
			s.attack = e.getSwingAnimation(partial);
		}
	}

	private static class ScorpionRenderer extends Simple<SandScorpion, ScorpionModel.State, ScorpionModel> {
		ScorpionRenderer(EntityRendererProvider.Context c) {
			super(c, new ScorpionModel(c.bakeLayer(SCORPION)), "sand_scorpion", 0.7F, 1);
		}

		@Override
		public ScorpionModel.State createRenderState() {
			return new ScorpionModel.State();
		}

		@Override
		public void extractRenderState(SandScorpion e, ScorpionModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.buried = Mth.lerp(partial, e.oBuried, e.buried);
			s.warn = Mth.lerp(partial, e.oWarn, e.warn);
			s.strike = Mth.lerp(partial, e.oStrike, e.strike);
		}

		@Override
		protected float getShadowRadius(ScorpionModel.State s) {
			return super.getShadowRadius(s) * (1 - s.buried);
		}

		@Override
		protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(SandScorpion e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(1);
		}
	}

	private static class TraderRenderer extends Simple<CaravanTrader, TraderModel.State, TraderModel> {
		private static final Identifier[] ROBES = {MonsterClient.tex("caravan_trader_0"), MonsterClient.tex("caravan_trader_1"), MonsterClient.tex("caravan_trader_2")};

		TraderRenderer(EntityRendererProvider.Context c) {
			super(c, new TraderModel(c.bakeLayer(TRADER)), "caravan_trader_0", 0.5F, 0.5F);
		}

		@Override
		public Identifier getTextureLocation(TraderModel.State s) {
			return ROBES[s.robe % 3];
		}

		@Override
		public TraderModel.State createRenderState() {
			return new TraderModel.State();
		}

		@Override
		protected void scale(TraderModel.State s, PoseStack pose) {
			pose.scale(0.9375F, 0.9375F, 0.9375F);
		}

		@Override
		public void extractRenderState(CaravanTrader e, TraderModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.robe = e.goods();
		}
	}

	private static class SailerRenderer extends EntityRenderer<SandSailer, SailerModel.State> {
		private static final Identifier TEXTURE = MonsterClient.tex("sand_sailer");
		private final SailerModel model;

		SailerRenderer(EntityRendererProvider.Context c) {
			super(c);
			this.model = new SailerModel(c.bakeLayer(SAILER));
			this.shadowRadius = 0.9F;
		}

		@Override
		public SailerModel.State createRenderState() {
			return new SailerModel.State();
		}

		@Override
		public void extractRenderState(SandSailer e, SailerModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.yaw = e.getYRot(partial);
			s.lean = Mth.lerp(partial, e.oLean, e.lean);
			s.sail = Mth.lerp(partial, e.oSail, e.sail);
			s.hurt = Math.max(0, e.getHurtTime() - partial) * Math.max(0, e.getDamage() - partial) / 10;
			s.hurtDir = e.getHurtDir();
		}

		@Override
		public void submit(SailerModel.State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
			pose.pushPose();
			pose.rotateDegrees(Axis.YP, 180 - s.yaw);
			pose.rotateDegrees(Axis.XP, s.lean);
			if (s.hurt > 0) pose.rotateDegrees(Axis.ZP, Mth.sin(s.hurt) * Math.min(12, s.hurt) * s.hurtDir);
			pose.scale(-1, -1, 1);
			pose.translate(0, -1.5F, 0);
			out.submitModel(this.model, s, pose, TEXTURE, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
			pose.popPose();
			super.submit(s, pose, out, camera);
		}

		@Override
		protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(SandSailer e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(1.5, 0, 1.5).expandTowards(0, 5, 0);
		}
	}
}
