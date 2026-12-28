package de.derpvpclient.lostchapters.client.silkwood;

import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.silkwood.entity.ShroudedEnderman;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.monster.enderman.EndermanModel;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.EnderEyesLayer;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Enderman;

/** Verhüllter Enderman: Bewegungen wie der gewöhnliche, mit Seide über den Augen und losen Binden, die mitschwingen. */
final class SilkEndermanRenderer extends EndermanRenderer {
	private static final ModelLayerLocation LAYER = SilkMobClient.layer("shrouded_enderman", SilkEndermanRenderer::shape);
	private static final Identifier TEXTURE = MonsterClient.tex("silkwood/shrouded_enderman");

	static class State extends EndermanRenderState {
		float tilt;
	}

	private SilkEndermanRenderer(EntityRendererProvider.Context c) {
		super(c);
		this.model = new Shape(c.bakeLayer(LAYER));
		this.layers.removeIf(l -> l instanceof EnderEyesLayer);
	}

	@SuppressWarnings("unchecked")
	static EntityRendererProvider<ShroudedEnderman> provider() {
		EntityRendererProvider<Enderman> p = SilkEndermanRenderer::new;
		return (EntityRendererProvider<ShroudedEnderman>) (EntityRendererProvider<?>) p;
	}

	private static LayerDefinition shape() {
		MeshDefinition mesh = net.minecraft.client.model.HumanoidModel.createMesh(CubeDeformation.NONE, -14);
		PartDefinition root = mesh.getRoot();
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.offset(0, -13, 0));
		head.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(0, 16).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(-0.5F)), PartPose.ZERO);
		head.addOrReplaceChild("band", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5F, -6, -4.5F, 9, 4, 9), PartPose.rotation(0, 0, 0.06F));
		head.addOrReplaceChild("end", CubeListBuilder.create().texOffs(36, 32).addBox(-1, 0, 0, 2, 9, 1), PartPose.offset(-3, -3, 4));
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 16).addBox(-4, 0, -2, 8, 12, 4), PartPose.offset(0, -14, 0));
		body.addOrReplaceChild("sash", CubeListBuilder.create().texOffs(0, 46).addBox(-4.5F, -1.5F, -2.5F, 9, 3, 5), PartPose.offsetAndRotation(0, 5.5F, 0, 0, 0, 0.3F));
		CubeListBuilder limb = CubeListBuilder.create().texOffs(56, 0).addBox(-1, -2, -1, 2, 30, 2), leg = CubeListBuilder.create().texOffs(56, 0).addBox(-1, 0, -1, 2, 30, 2);
		root.addOrReplaceChild("right_arm", limb, PartPose.offset(-5, -12, 0)).addOrReplaceChild("wrap", CubeListBuilder.create().texOffs(28, 46).addBox(-1.5F, 15, -1.5F, 3, 6, 3), PartPose.ZERO);
		root.addOrReplaceChild("left_arm", limb, PartPose.offset(5, -12, 0));
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-2, -5, 0));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(2, -5, 0));
		return LayerDefinition.create(mesh, 64, 64);
	}

	private static class Shape extends EndermanModel<EndermanRenderState> {
		private final ModelPart end;

		Shape(ModelPart root) {
			super(root);
			this.end = this.head.getChild("end");
		}

		@Override
		public void setupAnim(EndermanRenderState state) {
			super.setupAnim(state);
			float tilt = state instanceof State s ? s.tilt : 0;
			// Beim Lauschen legt er den Kopf schief.
			this.head.zRot = tilt * 0.5F + Mth.sin(state.ageInTicks * 0.05F) * 0.04F;
			this.head.yRot *= 1 - tilt;
			this.end.xRot = 0.12F + Mth.sin(state.ageInTicks * 0.09F) * 0.1F + Math.min(0.9F, state.walkAnimationSpeed * 0.7F);
		}
	}

	@Override
	public Identifier getTextureLocation(EndermanRenderState state) {
		return TEXTURE;
	}

	@Override
	public EndermanRenderState createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(Enderman e, EndermanRenderState state, float partial) {
		super.extractRenderState(e, state, partial);
		if (state instanceof State s && e instanceof ShroudedEnderman shrouded) s.tilt = Mth.lerp(partial, shrouded.oTilt, shrouded.tilt);
	}
}
