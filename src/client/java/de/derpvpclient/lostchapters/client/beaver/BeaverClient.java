package de.derpvpclient.lostchapters.client.beaver;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.ModEntities;
import de.derpvpclient.lostchapters.beaver.entity.BeaverEntities;
import de.derpvpclient.lostchapters.beaver.entity.LogChestRaft;
import de.derpvpclient.lostchapters.beaver.entity.Otter;
import de.derpvpclient.lostchapters.client.beaver.BeaverModels.BeaverModel;
import de.derpvpclient.lostchapters.client.beaver.BeaverModels.OtterModel;
import de.derpvpclient.lostchapters.client.beaver.BeaverModels.RaftModel;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.entity.Beaver;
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
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;

/** Darstellung des Biberfluss-Updates. */
public final class BeaverClient {
	private BeaverClient() {}

	private static final ModelLayerLocation BEAVER = layer("beaver", BeaverMeshes::beaver), OTTER = layer("otter", BeaverMeshes::otter), RAFT = layer("log_raft", BeaverMeshes::log_raft);

	private static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	public static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.BEAVER, BeaverRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, BeaverEntities.OTTER, OtterRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, BeaverEntities.LOG_RAFT, RaftRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, BeaverEntities.LOG_CHEST_RAFT, RaftRenderer::new);
	}

	private static class BeaverRenderer extends MobRenderer<Beaver, BeaverModel.State, BeaverModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("beaver");

		BeaverRenderer(EntityRendererProvider.Context c) {
			super(c, new BeaverModel(c.bakeLayer(BEAVER)), 0.45F);
		}

		@Override
		public Identifier getTextureLocation(BeaverModel.State s) {
			return TEXTURE;
		}

		@Override
		public BeaverModel.State createRenderState() {
			return new BeaverModel.State();
		}

		@Override
		public void extractRenderState(Beaver e, BeaverModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.sitting = e.isInSittingPose() || e.isPassenger();
			s.inWater = e.isInWater() && !e.isPassenger();
			s.log = !e.getMainHandItem().isEmpty();
			s.gnaw = Mth.lerp(partial, e.oGnaw, e.gnaw);
		}

		@Override
		protected void scale(BeaverModel.State s, PoseStack pose) {
			if (s.isBaby) pose.scale(0.5F, 0.5F, 0.5F);
		}
	}

	private static class OtterRenderer extends MobRenderer<Otter, OtterModel.State, OtterModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("otter");

		OtterRenderer(EntityRendererProvider.Context c) {
			super(c, new OtterModel(c.bakeLayer(OTTER)), 0.35F);
		}

		@Override
		public Identifier getTextureLocation(OtterModel.State s) {
			return TEXTURE;
		}

		@Override
		public OtterModel.State createRenderState() {
			return new OtterModel.State();
		}

		@Override
		public void extractRenderState(Otter e, OtterModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.inWater = e.isInWater() && !e.isPassenger();
			s.back = Mth.lerp(partial, e.oBack, e.back);
			s.crack = Mth.lerp(partial, e.oCrack, e.crack);
		}

		@Override
		protected void scale(OtterModel.State s, PoseStack pose) {
			if (s.isBaby) pose.scale(0.5F, 0.5F, 0.5F);
		}
	}

	private static class RaftRenderer extends EntityRenderer<AbstractBoat, RaftModel.State> {
		private static final Identifier TEXTURE = MonsterClient.tex("log_raft");
		private final RaftModel model;

		RaftRenderer(EntityRendererProvider.Context c) {
			super(c);
			this.model = new RaftModel(c.bakeLayer(RAFT));
			this.shadowRadius = 0.9F;
		}

		@Override
		public RaftModel.State createRenderState() {
			return new RaftModel.State();
		}

		@Override
		public void extractRenderState(AbstractBoat e, RaftModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.yaw = e.getYRot(partial);
			s.hurt = Math.max(0, e.getHurtTime() - partial) * Math.max(0, e.getDamage() - partial) / 10;
			s.hurtDir = e.getHurtDir();
			s.row = e.getRowingTime(0, partial) + e.getRowingTime(1, partial);
			s.bubble = e.getBubbleAngle(partial);
			s.chest = e instanceof LogChestRaft;
		}

		@Override
		public void submit(RaftModel.State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
			pose.pushPose();
			pose.rotateDegrees(Axis.YP, 180 - s.yaw);
			if (s.hurt > 0) pose.rotateDegrees(Axis.ZP, Mth.sin(s.hurt) * Math.min(12, s.hurt) * s.hurtDir);
			if (Math.abs(s.bubble) > 0.01F) pose.rotateDegrees(Axis.XP, s.bubble);
			pose.scale(-1, -1, 1);
			pose.translate(0, -1.5F, 0);
			out.submitModel(this.model, s, pose, TEXTURE, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
			pose.popPose();
			super.submit(s, pose, out, camera);
		}
	}
}
