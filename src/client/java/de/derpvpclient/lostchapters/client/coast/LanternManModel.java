package de.derpvpclient.lostchapters.client.coast;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/**
 * Laternenmann, Textur 64x64. Hager, gebückt, aus Treibholz mit Tangbehang. UV-Felder: Rumpf 0,0 (6x12x4)
 * · Kopf 20,0 (6x6x6) · Tangbart 44,0 (6x6x1) · Arme 0,16 (2x16x2) · Beine 8,16 (2x13x2) · Laterne 16,16 (4x5x4)
 * · Bügel 32,16 (2x2x0) · Tangfransen 40,16 (6x8x0).
 */
public class LanternManModel extends EntityModel<LanternManModel.State> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public LanternManModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = root.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// Gebückt: der Rumpf neigt sich nach vorn, der Kopf hängt davor.
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -12.0F, -2.0F, 6.0F, 12.0F, 4.0F),
			PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.3F, 0.0F, 0.0F));
		body.addOrReplaceChild("fringe", CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 8.0F, 0.0F),
			PartPose.offset(0.0F, -1.0F, 2.1F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(20, 0).addBox(-3.0F, -6.0F, -4.0F, 6.0F, 6.0F, 6.0F),
			PartPose.offset(0.0F, 0.5F, -3.5F));
		head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(44, 0).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 6.0F, 1.0F),
			PartPose.offset(0.0F, 0.0F, -4.0F));
		PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 16.0F, 2.0F),
			PartPose.offset(-4.0F, 1.0F, -2.5F));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(-1.0F, -1.0F, -1.0F, 2.0F, 16.0F, 2.0F),
			PartPose.offset(4.0F, 1.0F, -2.5F));
		PartDefinition lantern = rightArm.addOrReplaceChild("lantern", CubeListBuilder.create().texOffs(16, 16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 5.0F, 4.0F),
			PartPose.offset(0.0F, 17.0F, 0.0F));
		lantern.addOrReplaceChild("handle", CubeListBuilder.create().texOffs(32, 16).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 2.0F, 0.0F), PartPose.ZERO);
		CubeListBuilder leg = CubeListBuilder.create().texOffs(8, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 13.0F, 2.0F);
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-1.6F, 11.0F, 0.0F));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(1.6F, 11.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		this.rightLeg.xRot = Mth.cos(pos * 0.5F) * 0.9F * speed;
		this.leftLeg.xRot = Mth.cos(pos * 0.5F + Mth.PI) * 0.9F * speed;
		float sway = Mth.sin(state.ageInTicks * 0.05F);
		this.body.zRot = sway * 0.04F;
		if (state.lit) {
			// Hält die Laterne vor sich, sie pendelt leise.
			this.rightArm.xRot = -0.7F + sway * 0.08F;
			this.rightArm.getChild("lantern").xRot = 0.7F - sway * 0.08F;
			this.leftArm.xRot = Mth.cos(pos * 0.5F) * 0.5F * speed;
		} else {
			// Laterne aus: beide Arme greifen nach vorn, die Finger zittern.
			float twitch = Mth.sin(state.ageInTicks * 0.9F) * 0.06F;
			this.rightArm.xRot = -1.45F + twitch;
			this.leftArm.xRot = -1.45F - twitch;
			this.rightArm.getChild("lantern").xRot = 1.45F;
		}
		this.rightArm.zRot = 0.08F;
		this.leftArm.zRot = -0.08F;
	}

	public static class State extends LivingEntityRenderState {
		public boolean lit;
	}
}
