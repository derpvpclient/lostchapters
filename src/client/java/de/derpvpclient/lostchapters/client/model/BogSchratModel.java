package de.derpvpclient.lostchapters.client.model;

import de.derpvpclient.lostchapters.client.render.BogSchratRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Moorschrat, Textur 128x64. UV-Felder: Körper 0,0 (12x14x8) · Kopf 0,22 (8x8x8) · Moosbart 32,22 (8x5x2)
 * · Moosmähne 40,0 (14x4x10) · Arme 0,40 (4x18x4, links gespiegelt) · Beine 16,40 (4x10x4, links gespiegelt)
 * · Wurzelhörner 52,22 (1x6x1).
 */
public class BogSchratModel extends EntityModel<BogSchratRenderer.State> {
	private final ModelPart head;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public BogSchratModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -14.0F, -4.0F, 12.0F, 14.0F, 8.0F),
			PartPose.offsetAndRotation(0.0F, 14.0F, 0.0F, 0.15F, 0.0F, 0.0F));
		body.addOrReplaceChild("mane", CubeListBuilder.create().texOffs(40, 0).addBox(-7.0F, -15.0F, -5.0F, 14.0F, 4.0F, 10.0F), PartPose.ZERO);
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 22).addBox(-4.0F, -8.0F, -5.0F, 8.0F, 8.0F, 8.0F),
			PartPose.offset(0.0F, 0.5F, -2.5F));
		head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(32, 22).addBox(-4.0F, 0.0F, -5.0F, 8.0F, 5.0F, 2.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_horn", CubeListBuilder.create().texOffs(52, 22).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
			PartPose.offsetAndRotation(-3.0F, -7.5F, -1.0F, -0.3F, 0.0F, -0.4F));
		head.addOrReplaceChild("left_horn", CubeListBuilder.create().texOffs(52, 22).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F),
			PartPose.offsetAndRotation(3.0F, -7.5F, -1.0F, -0.3F, 0.0F, 0.4F));
		root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 40).addBox(-4.0F, -1.0F, -2.0F, 4.0F, 18.0F, 4.0F), PartPose.offset(-6.0F, 2.0F, -1.0F));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 40).mirror().addBox(0.0F, -1.0F, -2.0F, 4.0F, 18.0F, 4.0F), PartPose.offset(6.0F, 2.0F, -1.0F));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 40).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F), PartPose.offset(-3.0F, 14.0F, 0.0F));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 40).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 10.0F, 4.0F), PartPose.offset(3.0F, 14.0F, 0.0F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	@Override
	public void setupAnim(BogSchratRenderer.State state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		this.rightLeg.xRot = Mth.cos(pos * 0.6F) * 1.0F * speed;
		this.leftLeg.xRot = -Mth.cos(pos * 0.6F) * 1.0F * speed;
		// Schwere, schwingende Arme wie bei einem Golem; beim Schlag hoch und runter.
		float swing = state.swing;
		this.rightArm.xRot = -Mth.cos(pos * 0.6F) * 0.6F * speed - Mth.sin(swing * Mth.PI) * 2.0F;
		this.leftArm.xRot = Mth.cos(pos * 0.6F) * 0.6F * speed - Mth.sin(swing * Mth.PI) * 2.0F;
		this.rightArm.zRot = 0.08F + Mth.sin(state.ageInTicks * 0.05F) * 0.03F;
		this.leftArm.zRot = -this.rightArm.zRot;
		de.derpvpclient.lostchapters.client.render.BossPoses.apply(state.pose, state.poseTime, this.root, this.head, this.rightArm, this.leftArm);
	}
}
