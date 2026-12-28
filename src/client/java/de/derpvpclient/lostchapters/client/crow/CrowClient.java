package de.derpvpclient.lostchapters.client.crow;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.crow.CrowModels.ChimeModel;
import de.derpvpclient.lostchapters.client.crow.CrowModels.CrowModel;
import de.derpvpclient.lostchapters.client.crow.CrowModels.ScarecrowModel;
import de.derpvpclient.lostchapters.client.crow.CrowModels.StrawmanModel;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.crow.block.WindChimeBlock;
import de.derpvpclient.lostchapters.crow.block.WindChimeBlockEntity;
import de.derpvpclient.lostchapters.crow.entity.Crow;
import de.derpvpclient.lostchapters.crow.entity.CrowEntities;
import de.derpvpclient.lostchapters.crow.entity.Scarecrow;
import de.derpvpclient.lostchapters.crow.entity.Strawman;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Darstellung des Krähenfelder-Updates. */
public final class CrowClient {
	private CrowClient() {}

	private static final ModelLayerLocation CROW = layer("crow", CrowMeshes::crow), SCARECROW = layer("scarecrow", CrowMeshes::scarecrow);
	private static final Map<String, ModelLayerLocation> CHIMES = Map.of("bamboo", layer("bamboo_wind_chime", CrowMeshes::bamboo_wind_chime),
		"copper", layer("copper_wind_chime", CrowMeshes::copper_wind_chime), "amethyst", layer("amethyst_wind_chime", CrowMeshes::amethyst_wind_chime));

	private static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	public static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CrowEntities.CROW, CrowRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CrowEntities.SCARECROW, ScarecrowRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CrowEntities.STRAWMAN, StrawmanRenderer::new);
		BlockEntityRendererProvider<WindChimeBlockEntity, ChimeModel.State> chime = ChimeRenderer::new;
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Ids.of("wind_chime"), chime);
	}

	private static class CrowRenderer extends MobRenderer<Crow, CrowModel.State, CrowModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("crow");

		CrowRenderer(EntityRendererProvider.Context c) {
			super(c, new CrowModel(c.bakeLayer(CROW)), 0.25F);
			this.addLayer(new RenderLayer<>(this) {
				/** Beute quer im Schnabel. */
				@Override
				public void submit(PoseStack pose, SubmitNodeCollector out, int light, CrowModel.State s, float yRot, float xRot) {
					if (s.heldItem.isEmpty()) return;
					pose.pushPose();
					this.getParentModel().root().translateAndRotate(pose);
					this.getParentModel().root().getChild("body").translateAndRotate(pose);
					this.getParentModel().root().getChild("body").getChild("head").translateAndRotate(pose);
					pose.translate(0, -0.06F, -0.36F);
					pose.rotateDegrees(Axis.XP, 90);
					pose.scale(0.75F, 0.75F, 0.75F);
					s.heldItem.submit(pose, out, light, OverlayTexture.NO_OVERLAY, s.outlineColor);
					pose.popPose();
				}
			});
		}

		@Override
		public Identifier getTextureLocation(CrowModel.State s) {
			return TEXTURE;
		}

		@Override
		public CrowModel.State createRenderState() {
			return new CrowModel.State();
		}

		/** Auf dem eigenen Hut würde sie in der Ich-Perspektive nur im Bild hängen. */
		@Override
		public boolean shouldRender(Crow crow, Frustum culler, double x, double y, double z, float partial) {
			Minecraft game = Minecraft.getInstance();
			if (crow.getWearer() != null && crow.getWearer() == game.getCameraEntity() && game.options.getCameraType().isFirstPerson()) return false;
			return super.shouldRender(crow, culler, x, y, z, partial);
		}

		@Override
		public void extractRenderState(Crow e, CrowModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			HoldingEntityRenderState.extractHoldingEntityRenderState(e, s, this.itemModelResolver);
			s.flying = e.isFlyingNow();
			s.sitting = e.isInSittingPose();
			s.flap = Mth.lerp(partial, e.oFlap, e.flap);
			s.peck = Mth.lerp(partial, e.oPeck, e.peck);
			Player wearer = e.getWearer();
			if (wearer == null) return;
			// Sitzt genau auf dem Hut, auch zwischen zwei Ticks.
			Vec3 at = wearer.getPosition(partial);
			s.x = at.x;
			s.y = at.y + Crow.hatHeight(wearer);
			s.z = at.z;
			s.bodyRot = Mth.rotLerp(partial, wearer.yHeadRotO, wearer.yHeadRot);
			s.yRot = Mth.sin(s.ageInTicks * 0.05F) * 25;
			s.xRot = 0;
			s.walkAnimationSpeed = 0;
		}

		@Override
		protected void scale(CrowModel.State s, PoseStack pose) {
			if (s.isBaby) pose.scale(0.55F, 0.55F, 0.55F);
		}
	}

	private static class ScarecrowRenderer extends LivingEntityRenderer<Scarecrow, ArmorStandRenderState, ArmorStandArmorModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("scarecrow");

		ScarecrowRenderer(EntityRendererProvider.Context c) {
			super(c, new ScarecrowModel(c.bakeLayer(SCARECROW)), 0.3F);
			this.addLayer(new HumanoidArmorLayer<>(this, ArmorModelSet.bake(ModelLayers.ARMOR_STAND_ARMOR, c.getModelSet(), ArmorStandArmorModel::new), c.getEquipmentRenderer()));
			this.addLayer(new ItemInHandLayer<>(this));
			this.addLayer(new WingsLayer<>(this, c.getModelSet(), c.getEquipmentRenderer()));
			this.addLayer(new CustomHeadLayer<>(this, c.getModelSet(), c.getPlayerSkinRenderCache()));
		}

		@Override
		public Identifier getTextureLocation(ArmorStandRenderState s) {
			return TEXTURE;
		}

		@Override
		public ArmorStandRenderState createRenderState() {
			return new ArmorStandRenderState();
		}

		@Override
		public void extractRenderState(Scarecrow e, ArmorStandRenderState s, float partial) {
			super.extractRenderState(e, s, partial);
			HumanoidMobRenderer.extractHumanoidRenderState(e, s, partial, this.itemModelResolver);
			s.yRot = Mth.rotLerp(partial, e.yRotO, e.getYRot());
			s.showArms = true;
			s.bodyPose = e.getBodyPose();
			s.headPose = e.getHeadPose();
			s.leftArmPose = e.getLeftArmPose();
			s.rightArmPose = e.getRightArmPose();
			s.leftLegPose = s.rightLegPose = net.minecraft.world.entity.decoration.ArmorStand.DEFAULT_HEAD_POSE;
			s.wiggle = e.level().getGameTime() - e.lastHit + partial;
		}

		@Override
		protected void setupRotations(ArmorStandRenderState s, PoseStack pose, float bodyRot, float scale) {
			pose.rotateDegrees(Axis.YP, 180 - bodyRot);
			if (s.wiggle < 5) pose.rotateDegrees(Axis.YP, Mth.sin(s.wiggle / 1.5F * Mth.PI) * 3);
		}

		@Override
		protected boolean shouldShowName(Scarecrow e, double distance) {
			return e.isCustomNameVisible();
		}
	}

	private static class StrawmanRenderer extends MobRenderer<Strawman, StrawmanModel.State, StrawmanModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("scarecrow");
		private static final RenderType EYES = RenderTypes.eyes(MonsterClient.tex("strawman_eyes"));

		StrawmanRenderer(EntityRendererProvider.Context c) {
			super(c, new StrawmanModel(c.bakeLayer(SCARECROW)), 0.3F);
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public void submit(PoseStack pose, SubmitNodeCollector out, int light, StrawmanModel.State s, float yRot, float xRot) {
					if (s.awake > 0.5F) super.submit(pose, out, light, s, yRot, xRot);
				}

				@Override
				public RenderType renderType() {
					return EYES;
				}
			});
		}

		@Override
		public Identifier getTextureLocation(StrawmanModel.State s) {
			return TEXTURE;
		}

		@Override
		public StrawmanModel.State createRenderState() {
			return new StrawmanModel.State();
		}

		@Override
		public void extractRenderState(Strawman e, StrawmanModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.awake = Mth.lerp(partial, e.oAwake, e.awake);
		}
	}

	private static class ChimeRenderer implements BlockEntityRenderer<WindChimeBlockEntity, ChimeModel.State> {
		private final Map<String, ChimeModel> models = new HashMap<>();

		ChimeRenderer(BlockEntityRendererProvider.Context c) {
			CHIMES.forEach((material, layer) -> this.models.put(material, new ChimeModel(c.bakeLayer(layer))));
		}

		@Override
		public ChimeModel.State createRenderState() {
			return new ChimeModel.State();
		}

		@Override
		public void extractRenderState(WindChimeBlockEntity chime, ChimeModel.State s, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
			BlockEntityRenderer.super.extractRenderState(chime, s, partial, camera, breaking);
			s.strength = Mth.lerp(partial, chime.oStrength, chime.strength);
			s.time = chime.time + partial;
			if (chime.getBlockState().getBlock() instanceof WindChimeBlock block) s.material = block.material;
			s.texture = MonsterClient.tex(s.material + "_wind_chime");
		}

		@Override
		public void submit(ChimeModel.State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
			pose.pushPose();
			pose.translate(0.5F, 1.5F, 0.5F);
			pose.scale(-1, -1, 1);
			out.submitModel(this.models.get(s.material), s, pose, s.texture, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
			pose.popPose();
		}
	}
}
