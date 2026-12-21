package de.derpvpclient.lostchapters.client.sea;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.coast.CoastClient;
import de.derpvpclient.lostchapters.sea.SeaSetup;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.animal.fish.CodModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/** Darstellung der neuen Meerestiere. Fische nutzen das Kabeljau-Modell, Hai, Rochen und Seeteufel eigene Modelle. */
public final class SeaClient {
	private SeaClient() {}

	private static final ModelLayerLocation SHARK = new ModelLayerLocation(Ids.of("shark"), "main");
	private static final ModelLayerLocation MANTA_RAY = new ModelLayerLocation(Ids.of("manta_ray"), "main");
	private static final ModelLayerLocation ANGLERFISH = new ModelLayerLocation(Ids.of("anglerfish"), "main");

	public static void init() {
		ModelLayerRegistry.registerModelLayer(SHARK, Shark::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(MANTA_RAY, Manta::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(ANGLERFISH, Anglerfish::createBodyLayer);
		cod(SeaSetup.MACKEREL, "mackerel", 1.0F);
		cod(SeaSetup.TROUT, "trout", 1.15F);
		cod(SeaSetup.CATFISH, "catfish", 1.7F);
		cod(SeaSetup.TUNA, "tuna", 2.6F);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, SeaSetup.SHARK, c -> scaled(c, new Shark(c.bakeLayer(SHARK)), "shark", 1.5F, 1.0F, null));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, SeaSetup.MANTA_RAY, c -> scaled(c, new Manta(c.bakeLayer(MANTA_RAY)), "manta_ray", 1.6F, 1.0F, null));
		RenderType lure = RenderTypes.eyes(Ids.of("textures/entity/anglerfish_lure.png"));
		// Nur der Köder leuchtet, auch in völliger Dunkelheit.
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, SeaSetup.ANGLERFISH, c -> scaled(c, new Anglerfish(c.bakeLayer(ANGLERFISH)), "anglerfish", 1.4F, 0.5F, lure));
	}

	private static <T extends Mob> void cod(EntityType<T> type, String name, float scale) {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, c -> scaled(c, new CodModel(c.bakeLayer(ModelLayers.COD)), name, scale, 0.3F * scale, null));
	}

	private static <T extends Mob> CoastClient.SimpleRenderer<T> scaled(EntityRendererProvider.Context c, EntityModel<LivingEntityRenderState> model, String name, float scale, float shadow, RenderType glow) {
		return new CoastClient.SimpleRenderer<T>(c, model, name, shadow, -1) {
			{
				if (glow != null) this.addLayer(new EyesLayer<>(this) {
					@Override
					public RenderType renderType() {
						return glow;
					}
				});
			}

			@Override
			protected void scale(LivingEntityRenderState state, PoseStack poseStack) {
				poseStack.scale(scale, scale, scale);
			}
		};
	}

	/** Hai: langer grauer Leib, hohe Rückenflosse, Schwanz schlägt seitlich. */
	static class Shark extends EntityModel<LivingEntityRenderState> {
		private final ModelPart tail;
		private final ModelPart tailFin;

		Shark(ModelPart root) {
			super(root);
			this.tail = root.getChild("body").getChild("tail");
			this.tailFin = this.tail.getChild("tail_fin");
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -7.0F, 6.0F, 6.0F, 14.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
			body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 20).addBox(-2.5F, -2.5F, -6.0F, 5.0F, 5.0F, 6.0F), PartPose.offset(0.0F, 0.5F, -7.0F));
			body.addOrReplaceChild("dorsal", CubeListBuilder.create().texOffs(40, 0).addBox(-0.5F, -5.0F, -1.0F, 1.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -3.0F, -1.0F, -0.35F, 0.0F, 0.0F));
			body.addOrReplaceChild("left_fin", CubeListBuilder.create().texOffs(24, 20).addBox(0.0F, 0.0F, 0.0F, 6.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(3.0F, 1.5F, -3.0F, 0.0F, -0.4F, 0.5F));
			body.addOrReplaceChild("right_fin", CubeListBuilder.create().texOffs(24, 24).addBox(-6.0F, 0.0F, 0.0F, 6.0F, 1.0F, 3.0F), PartPose.offsetAndRotation(-3.0F, 1.5F, -3.0F, 0.0F, 0.4F, -0.5F));
			PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 7.0F), PartPose.offset(0.0F, -0.5F, 7.0F));
			tail.addOrReplaceChild("tail_fin", CubeListBuilder.create().texOffs(24, 32).addBox(-0.5F, -6.0F, 0.0F, 1.0F, 10.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.5F, 0.0F, 0.0F));
			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			float beat = Mth.sin(state.ageInTicks * (0.25F + state.walkAnimationSpeed * 0.6F));
			this.tail.yRot = beat * 0.25F;
			this.tailFin.yRot = beat * 0.35F;
		}
	}

	/** Mantarochen: flacher Leib mit breiten Schwingen, die langsam auf und ab schlagen. */
	static class Manta extends EntityModel<LivingEntityRenderState> {
		private final ModelPart leftWing;
		private final ModelPart rightWing;

		Manta(ModelPart root) {
			super(root);
			ModelPart body = root.getChild("body");
			this.leftWing = body.getChild("left_wing");
			this.rightWing = body.getChild("right_wing");
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -1.0F, -4.0F, 6.0F, 2.0F, 8.0F)
				.texOffs(28, 0).addBox(-3.0F, -0.5F, -6.0F, 1.0F, 1.0F, 2.0F).texOffs(28, 3).addBox(2.0F, -0.5F, -6.0F, 1.0F, 1.0F, 2.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
			body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 10).addBox(0.0F, -0.5F, -3.0F, 9.0F, 1.0F, 7.0F), PartPose.offset(3.0F, 0.0F, 0.0F));
			body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 18).addBox(-9.0F, -0.5F, -3.0F, 9.0F, 1.0F, 7.0F), PartPose.offset(-3.0F, 0.0F, 0.0F));
			body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 4.0F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			float flap = Mth.sin(state.ageInTicks * 0.12F) * 0.45F;
			this.leftWing.zRot = flap;
			this.rightWing.zRot = -flap;
		}
	}

	/** Seeteufel: plumper dunkler Kopf mit offenem Maul und einem leuchtenden Köder an der Angel. */
	static class Anglerfish extends EntityModel<LivingEntityRenderState> {
		private final ModelPart jaw;
		private final ModelPart stalk;
		private final ModelPart tail;

		Anglerfish(ModelPart root) {
			super(root);
			ModelPart body = root.getChild("body");
			this.jaw = body.getChild("jaw");
			this.stalk = body.getChild("stalk");
			this.tail = body.getChild("tail");
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.5F, 6.0F, 6.0F, 7.0F), PartPose.offset(0.0F, 20.0F, 0.0F));
			body.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 13).addBox(-3.5F, 0.0F, -4.0F, 7.0F, 2.0F, 5.0F), PartPose.offset(0.0F, 1.0F, -3.0F));
			PartDefinition stalk = body.addOrReplaceChild("stalk", CubeListBuilder.create().texOffs(26, 0).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F), PartPose.offset(0.0F, -3.0F, -2.0F));
			stalk.addOrReplaceChild("lure", CubeListBuilder.create().texOffs(30, 0).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offset(0.0F, -5.0F, 0.0F));
			body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(26, 13).addBox(-0.5F, -2.5F, 0.0F, 1.0F, 5.0F, 4.0F), PartPose.offset(0.0F, 0.0F, 3.5F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			this.jaw.xRot = 0.25F + Mth.sin(state.ageInTicks * 0.08F) * 0.15F;
			this.stalk.xRot = -0.7F + Mth.sin(state.ageInTicks * 0.1F) * 0.12F;
			this.tail.yRot = Mth.sin(state.ageInTicks * 0.3F) * 0.3F;
		}
	}
}
