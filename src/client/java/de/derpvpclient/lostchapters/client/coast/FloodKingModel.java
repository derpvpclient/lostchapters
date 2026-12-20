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
 * Der Flutkönig, Textur 128x64. Ein gebückter Riese aus Wasser, Treibholz über den Schultern, hinter ihm bricht eine Welle.
 * UV-Felder: Rumpf 0,0 (12x14x8) · Kopf 40,0 (8x8x8) · Treibholzzacken 72,0 (2x5x2) · Welle 80,0 (14x10x0)
 * · Arme 0,22 (5x18x5) · Beine 20,22 (5x10x5) · Schulterholz 40,22 (14x3x3)
 * · Gezeitenklinge in der rechten Hand: Griff 80,12 (2x2x6) · Parierstange 98,12 (6x1x2) · Klinge 80,20 (1x6x20).
 */
public class FloodKingModel extends EntityModel<FloodKingModel.State> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart wave;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public FloodKingModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.wave = this.body.getChild("wave");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -14.0F, -4.0F, 12.0F, 14.0F, 8.0F),
			PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.3F, 0.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(40, 0).addBox(-4.0F, -8.0F, -6.0F, 8.0F, 8.0F, 8.0F),
			PartPose.offsetAndRotation(0.0F, -13.0F, -2.0F, -0.3F, 0.0F, 0.0F));
		CubeListBuilder spike = CubeListBuilder.create().texOffs(72, 0).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F);
		head.addOrReplaceChild("spike0", spike, PartPose.offsetAndRotation(-3.0F, -7.0F, -1.0F, -0.2F, 0.0F, -0.4F));
		head.addOrReplaceChild("spike1", spike, PartPose.offsetAndRotation(0.5F, -7.5F, -2.0F, -0.1F, 0.0F, 0.1F));
		head.addOrReplaceChild("spike2", spike, PartPose.offsetAndRotation(3.0F, -7.0F, 0.0F, 0.2F, 0.0F, 0.5F));
		body.addOrReplaceChild("wave", CubeListBuilder.create().texOffs(80, 0).addBox(-7.0F, -10.0F, 0.0F, 14.0F, 10.0F, 0.0F),
			PartPose.offsetAndRotation(0.0F, -12.0F, 4.0F, -0.5F, 0.0F, 0.0F));
		body.addOrReplaceChild("shoulders", CubeListBuilder.create().texOffs(40, 22).addBox(-7.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F),
			PartPose.offsetAndRotation(0.0F, -13.0F, 1.0F, 0.0F, 0.0F, 0.08F));
		root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 22).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 18.0F, 5.0F),
			PartPose.offset(-8.5F, 3.0F, -2.0F));
		// Die Gezeitenklinge, riesig in seiner Faust: zeigt nach vorn, die Klinge so lang wie er breit ist.
		PartDefinition blade = root.getChild("right_arm").addOrReplaceChild("blade", CubeListBuilder.create()
				.texOffs(80, 12).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 6.0F)
				.texOffs(98, 12).addBox(-3.0F, -0.5F, -5.0F, 6.0F, 1.0F, 2.0F)
				.texOffs(80, 20).addBox(-0.5F, -3.0F, -25.0F, 1.0F, 6.0F, 20.0F),
			PartPose.offsetAndRotation(0.0F, 15.0F, -1.0F, -0.25F, 0.0F, 0.0F));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2.5F, -2.0F, -2.5F, 5.0F, 18.0F, 5.0F),
			PartPose.offset(8.5F, 3.0F, -2.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(20, 22).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F),
			PartPose.offset(-3.5F, 14.0F, 0.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(20, 22).mirror().addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F),
			PartPose.offset(3.5F, 14.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6F;
		this.head.xRot += state.xRot * Mth.DEG_TO_RAD * 0.5F;
		this.rightLeg.xRot = Mth.cos(pos * 0.45F) * 0.8F * speed;
		this.leftLeg.xRot = Mth.cos(pos * 0.45F + Mth.PI) * 0.8F * speed;
		float swing = Mth.cos(pos * 0.45F) * 0.6F * speed;
		this.rightArm.xRot = -swing;
		this.leftArm.xRot = swing;
		this.rightArm.zRot = 0.15F;
		this.leftArm.zRot = -0.15F;
		// Die Welle in seinem Rücken wogt.
		this.wave.xRot = -0.5F + Mth.sin(state.ageInTicks * 0.12F) * 0.15F;
		this.body.zRot = Mth.sin(state.ageInTicks * 0.05F) * 0.03F;
		if (state.slam > 0) {
			// Wellenschlag: beide Arme hoch über den Kopf, dann auf den Boden.
			float t = 1.0F - state.slam / 20.0F;
			float arm = t < 0.6F ? -2.8F * (t / 0.6F) : -2.8F + 3.4F * ((t - 0.6F) / 0.4F);
			this.rightArm.xRot = arm;
			this.leftArm.xRot = arm;
			this.body.xRot = 0.3F + (t < 0.6F ? -0.25F * t : 0.5F * (t - 0.6F));
		}
	}

	public static class State extends LivingEntityRenderState {
		public float slam;
	}
}
