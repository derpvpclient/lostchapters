package de.derpvpclient.lostchapters.client.coast;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Austernfischer, Textur 64x32. UV-Felder: Körper 0,0 (4x4x7) · Kopf 22,0 (3x3x3) · Schnabel 34,0 (1x1x4)
 * · Schwanz 44,0 (3x1x3) · Flügel 0,11 (1x3x6, links gespiegelt) · Beine 14,11 (1x5x1).
 */
public class OystercatcherModel extends EntityModel<CoastBirdState> {
	private final ModelPart head;
	private final ModelPart rightWing;
	private final ModelPart leftWing;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public OystercatcherModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.rightWing = root.getChild("right_wing");
		this.leftWing = root.getChild("left_wing");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, -3.5F, 4.0F, 4.0F, 7.0F), PartPose.offset(0.0F, 17.0F, 0.0F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(44, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 3.0F),
			PartPose.offsetAndRotation(0.0F, 16.0F, 3.5F, -0.2F, 0.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(22, 0).addBox(-1.5F, -3.0F, -2.0F, 3.0F, 3.0F, 3.0F),
			PartPose.offset(0.0F, 16.0F, -3.0F));
		head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(34, 0).addBox(-0.5F, -2.0F, -6.0F, 1.0F, 1.0F, 4.0F), PartPose.ZERO);
		root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 11).addBox(-1.0F, 0.0F, -3.0F, 1.0F, 3.0F, 6.0F), PartPose.offset(-2.0F, 15.5F, 0.5F));
		root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 11).mirror().addBox(0.0F, 0.0F, -3.0F, 1.0F, 3.0F, 6.0F), PartPose.offset(2.0F, 15.5F, 0.5F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(14, 11).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F);
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-1.0F, 19.0F, 0.5F));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(1.0F, 19.0F, 0.5F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(CoastBirdState state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.rightLeg.xRot = Mth.cos(pos * 0.9F) * 1.2F * speed;
		this.leftLeg.xRot = Mth.cos(pos * 0.9F + Mth.PI) * 1.2F * speed;
		// Im Flug die Beine nach hinten anlegen.
		this.rightLeg.xRot = Mth.lerp(state.flapSpeed, this.rightLeg.xRot, 1.3F);
		this.leftLeg.xRot = Mth.lerp(state.flapSpeed, this.leftLeg.xRot, 1.3F);
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		float beat = (Mth.sin(state.flap) + 1.0F) * state.flapSpeed;
		this.rightWing.zRot = beat;
		this.leftWing.zRot = -beat;
		if (state.probing) {
			// Stochert: Kopf tief, Schnabel pickt in schnellem Takt in den Schlick.
			this.head.xRot = 1.1F + Mth.sin(state.ageInTicks * 1.2F) * 0.25F;
		}
	}
}
