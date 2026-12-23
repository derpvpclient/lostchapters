package de.derpvpclient.lostchapters.client.coast;

import de.derpvpclient.lostchapters.client.render.BossPoses;
import de.derpvpclient.lostchapters.entity.BossPose;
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
 * Der Sturmwächter der Tiefe, Textur 128x64. Ein gebückter Riese aus Wasser, Treibholz über den Schultern, hinter ihm bricht eine Welle.
 * UV-Felder: Rumpf 0,0 (12x14x8) · Kopf 40,0 (8x8x8) · Treibholzzacken 72,0 (2x5x2) · Welle 80,0 (14x10x0)
 * · Arme 0,22 (5x18x5) · Beine 20,22 (5x10x5) · Schulterholz 40,22 (14x3x3)
 * · Sturmanker in der rechten Hand: Schaft 80,12 (3x32x3) · Ring 92,12 (1x5x5) · Spitze 92,22 (3x3x3) · Flunken 104,12 (4x8x4)
 * · Ankerstock 40,52 (18x3x3) · Ankerarme 40,58 (22x3x3).
 */
public class StormWardenModel extends EntityModel<StormWardenModel.State> {
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart wave;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final ModelPart anchor;

	public StormWardenModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.wave = this.body.getChild("wave");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.anchor = this.rightArm.getChild("anchor");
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
		// Der Sturmanker, riesig in seiner Faust: aufrecht gehalten, die Ankerarme ragen hoch über seinen Kopf.
		root.getChild("right_arm").addOrReplaceChild("anchor", CubeListBuilder.create()
				.texOffs(80, 12).addBox(-1.5F, -26.0F, -1.5F, 3.0F, 32.0F, 3.0F)
				.texOffs(92, 12).addBox(-0.5F, 6.0F, -2.5F, 1.0F, 5.0F, 5.0F)
				.texOffs(40, 52).addBox(-9.0F, 1.0F, -1.5F, 18.0F, 3.0F, 3.0F)
				.texOffs(40, 58).addBox(-11.0F, -28.0F, -1.5F, 22.0F, 3.0F, 3.0F)
				.texOffs(92, 22).addBox(-1.5F, -31.0F, -1.5F, 3.0F, 3.0F, 3.0F)
				.texOffs(104, 12).addBox(-13.0F, -30.0F, -2.0F, 4.0F, 8.0F, 4.0F)
				.texOffs(104, 12).mirror().addBox(9.0F, -30.0F, -2.0F, 4.0F, 8.0F, 4.0F),
			PartPose.offset(0.0F, 15.0F, -1.0F));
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
		// Der rechte Arm trägt den Anker vor sich her, der Anker bleibt aufrecht.
		this.rightArm.xRot = -0.55F - swing * 0.2F;
		this.anchor.xRot = -this.rightArm.xRot - 0.15F;
		this.anchor.zRot = -0.15F;
		this.leftArm.xRot = swing;
		this.rightArm.zRot = 0.15F;
		this.leftArm.zRot = -0.15F;
		// Die Welle in seinem Rücken wogt.
		this.wave.xRot = -0.5F + Mth.sin(state.ageInTicks * 0.12F) * 0.15F;
		this.body.zRot = Mth.sin(state.ageInTicks * 0.05F) * 0.03F;
		float tilt = BossPoses.apply(state.pose, state.poseTime, this.root, this.head, this.rightArm, this.leftArm);
		if (state.pose == BossPose.SPIN) {
			// Beim Wirbeln verlängert der Anker den ausgestreckten Arm.
			float out = Math.min(1.0F, Math.min(state.poseTime / 10.0F, (state.pose.length - state.poseTime) / 6.0F));
			this.anchor.xRot += (Mth.PI - this.anchor.xRot) * out;
		} else if (state.pose != BossPose.NONE) this.anchor.xRot = tilt - this.rightArm.xRot - 0.15F;
		this.anchor.visible = !state.anchorOut;
	}

	public static class State extends LivingEntityRenderState {
		public BossPose pose = BossPose.NONE;
		public float poseTime;
		public boolean anchorOut;
	}
}
