package de.derpvpclient.lostchapters.client.fjord;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.fjord.FjordModels.LongshipModel;
import de.derpvpclient.lostchapters.client.fjord.FjordModels.OrcaModel;
import de.derpvpclient.lostchapters.client.fjord.FjordModels.ReindeerModel;
import de.derpvpclient.lostchapters.client.fjord.FjordModels.SailModel;
import de.derpvpclient.lostchapters.client.fjord.FjordModels.TrollModel;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.fjord.entity.FjordEntities;
import de.derpvpclient.lostchapters.fjord.entity.Longship;
import de.derpvpclient.lostchapters.fjord.entity.Orca;
import de.derpvpclient.lostchapters.fjord.entity.Reindeer;
import de.derpvpclient.lostchapters.fjord.entity.Troll;
import de.derpvpclient.lostchapters.fjord.entity.TrollStatue;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.AABB;

/** Darstellung des Fjord-Updates. */
public final class FjordClient {
	private FjordClient() {}

	private static final ModelLayerLocation REINDEER = layer("reindeer", FjordMeshes::reindeer), SADDLE = layer("reindeer_saddle", FjordMeshes::reindeer_saddle), ORCA = layer("orca", FjordMeshes::orca),
		TROLL = layer("troll", FjordMeshes::troll), LONGSHIP = layer("longship", FjordMeshes::longship), SAIL = layer("longship_sail", FjordMeshes::longship_sail);

	private static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	public static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, FjordEntities.REINDEER, ReindeerRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, FjordEntities.ORCA, OrcaRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, FjordEntities.TROLL, TrollRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, FjordEntities.TROLL_STATUE, StatueRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, FjordEntities.LONGSHIP, LongshipRenderer::new);
	}

	private static class ReindeerRenderer extends MobRenderer<Reindeer, ReindeerModel.State, ReindeerModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("reindeer"), GEAR = MonsterClient.tex("reindeer_saddle");

		ReindeerRenderer(EntityRendererProvider.Context c) {
			super(c, new ReindeerModel(c.bakeLayer(REINDEER), false), 0.7F);
			ReindeerModel gear = new ReindeerModel(c.bakeLayer(SADDLE), true);
			RenderType glow = RenderTypes.eyes(MonsterClient.tex("reindeer_nose"));
			this.addLayer(new RenderLayer<>(this) {
				@Override
				public void submit(PoseStack pose, SubmitNodeCollector out, int light, ReindeerModel.State s, float yRot, float xRot) {
					if (s.isInvisible) return;
					if (s.saddled) out.order(1).submitModel(gear, s, pose, RenderTypes.entityCutout(GEAR), light, OverlayTexture.NO_OVERLAY, s.outlineColor);
					if (s.redNose) out.order(1).submitModel(this.getParentModel(), s, pose, glow, light, OverlayTexture.NO_OVERLAY, s.outlineColor);
				}
			});
		}

		@Override
		public Identifier getTextureLocation(ReindeerModel.State s) {
			return TEXTURE;
		}

		@Override
		public ReindeerModel.State createRenderState() {
			return new ReindeerModel.State();
		}

		@Override
		public void extractRenderState(Reindeer e, ReindeerModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.eat = e.getEatAnim(partial);
			s.stand = e.getStandAnim(partial);
			s.saddled = !e.getItemBySlot(EquipmentSlot.SADDLE).isEmpty();
			s.redNose = e.hasRedNose();
		}

		@Override
		protected void scale(ReindeerModel.State s, PoseStack pose) {
			if (s.isBaby) pose.scale(0.6F, 0.6F, 0.6F);
		}
	}

	private static class OrcaRenderer extends MobRenderer<Orca, LivingEntityRenderState, OrcaModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("orca");

		OrcaRenderer(EntityRendererProvider.Context c) {
			super(c, new OrcaModel(c.bakeLayer(ORCA)), 1.0F);
		}

		@Override
		public Identifier getTextureLocation(LivingEntityRenderState s) {
			return TEXTURE;
		}

		@Override
		public LivingEntityRenderState createRenderState() {
			return new LivingEntityRenderState();
		}

		@Override
		protected AABB getBoundingBoxForCulling(Orca e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(1.5);
		}

		@Override
		protected void scale(LivingEntityRenderState s, PoseStack pose) {
			if (s.isBaby) pose.scale(0.55F, 0.55F, 0.55F);
		}
	}

	private static class TrollRenderer extends MobRenderer<Troll, TrollModel.State, TrollModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("troll"), STONE = MonsterClient.tex("troll_stone");

		TrollRenderer(EntityRendererProvider.Context c) {
			super(c, new TrollModel(c.bakeLayer(TROLL)), 1.1F);
			RenderType glow = RenderTypes.eyes(MonsterClient.tex("troll_eyes")), stone = RenderTypes.entityTranslucent(STONE);
			this.addLayer(new RenderLayer<>(this) {
				@Override
				public void submit(PoseStack pose, SubmitNodeCollector out, int light, TrollModel.State s, float yRot, float xRot) {
					if (s.isInvisible) return;
					if (s.awake) out.order(1).submitModel(this.getParentModel(), s, pose, glow, light, OverlayTexture.NO_OVERLAY, s.outlineColor);
					// Der Stein wächst über ihn, bis nichts Lebendiges mehr zu sehen ist.
					if (s.stone > 0) out.order(1).submitModel(this.getParentModel(), s, pose, stone, light, OverlayTexture.NO_OVERLAY, ARGB.color(s.stone, 0xFFFFFF), null, s.outlineColor);
				}
			});
		}

		@Override
		public Identifier getTextureLocation(TrollModel.State s) {
			return TEXTURE;
		}

		@Override
		public TrollModel.State createRenderState() {
			return new TrollModel.State();
		}

		@Override
		protected AABB getBoundingBoxForCulling(Troll e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(1.5);
		}

		@Override
		public void extractRenderState(Troll e, TrollModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.curl = Mth.lerp(partial, e.oCurl, e.curl);
			s.stone = Mth.lerp(partial, e.oStone, e.stone);
			s.swing = e.swing < 0 ? -1 : e.swing + partial;
			s.statue = e.statuePose();
			s.shaking = e.mode() == Troll.WAKES;
			s.awake = e.mode() == Troll.AWAKE;
		}
	}

	private static class StatueRenderer extends EntityRenderer<TrollStatue, TrollModel.State> {
		private static final Identifier STONE = MonsterClient.tex("troll_stone");
		private final TrollModel model;

		StatueRenderer(EntityRendererProvider.Context c) {
			super(c);
			this.model = new TrollModel(c.bakeLayer(TROLL));
			this.shadowRadius = 1.1F;
		}

		@Override
		public TrollModel.State createRenderState() {
			return new TrollModel.State();
		}

		@Override
		protected AABB getBoundingBoxForCulling(TrollStatue e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(1.5);
		}

		@Override
		public void extractRenderState(TrollStatue e, TrollModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.stone = 1;
			s.statue = e.pose();
			s.curl = s.statue == TrollStatue.CURLED ? 1 : 0;
			s.bodyRot = e.getYRot(partial);
			s.shaking = e.shake > 0;
		}

		@Override
		public void submit(TrollModel.State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
			pose.pushPose();
			pose.rotateDegrees(Axis.YP, 180 - s.bodyRot);
			pose.scale(-1, -1, 1);
			pose.translate(0, -1.501F, 0);
			out.submitModel(this.model, s, pose, STONE, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
			pose.popPose();
			super.submit(s, pose, out, camera);
		}
	}

	private static class LongshipRenderer extends EntityRenderer<Longship, LongshipModel.State> {
		private static final Identifier TEXTURE = MonsterClient.tex("longship"), CLOTH = MonsterClient.tex("longship_sail"), STRIPES = MonsterClient.tex("longship_sail_stripes");
		private final LongshipModel model;
		private final SailModel sail;

		LongshipRenderer(EntityRendererProvider.Context c) {
			super(c);
			this.model = new LongshipModel(c.bakeLayer(LONGSHIP));
			this.sail = new SailModel(c.bakeLayer(SAIL));
			this.shadowRadius = 1.6F;
		}

		@Override
		public LongshipModel.State createRenderState() {
			return new LongshipModel.State();
		}

		@Override
		protected AABB getBoundingBoxForCulling(Longship e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(2.5).expandTowards(0, 3, 0);
		}

		@Override
		public void extractRenderState(Longship e, LongshipModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.yaw = e.getYRot(partial);
			s.hurt = Math.max(0, e.getHurtTime() - partial) * Math.max(0, e.getDamage() - partial) / 10;
			s.hurtDir = e.getHurtDir();
			s.row = Math.max(e.getRowingTime(0, partial), e.getRowingTime(1, partial));
			s.bubble = e.getBubbleAngle(partial);
			s.hoist = Mth.lerp(partial, e.oHoist, e.hoist);
			s.speed = Mth.lerp(partial, e.oFast, e.fast);
			s.sail = CommonColors.TEXTURE_TINT_COLORS.pick(e.sail());
		}

		@Override
		public void submit(LongshipModel.State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
			pose.pushPose();
			pose.rotateDegrees(Axis.YP, 180 - s.yaw);
			if (s.hurt > 0) pose.rotateDegrees(Axis.ZP, Mth.sin(s.hurt) * Math.min(8, s.hurt) * s.hurtDir);
			if (Math.abs(s.bubble) > 0.01F) pose.rotateDegrees(Axis.XP, s.bubble);
			// Hebt und senkt sich ein wenig mit den Wellen.
			pose.rotateDegrees(Axis.XP, Mth.sin(s.ageInTicks * 0.05F) * 0.8F - s.speed * 3);
			pose.rotateDegrees(Axis.ZP, Mth.sin(s.ageInTicks * 0.037F) * 0.9F);
			pose.scale(-1, -1, 1);
			pose.translate(0, -1.5F, 0);
			out.submitModel(this.model, s, pose, TEXTURE, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
			pose.translate(0, -71 / 16F, -4.6F / 16F);
			out.submitModel(this.sail, s, pose, RenderTypes.entityCutout(CLOTH), s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
			out.submitModel(this.sail, s, pose, RenderTypes.entityCutout(STRIPES), s.lightCoords, OverlayTexture.NO_OVERLAY, s.sail, null, s.outlineColor);
			pose.popPose();
			super.submit(s, pose, out, camera);
		}
	}
}
