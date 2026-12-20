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
 * Ringelgans, Textur 64x32. UV-Felder: Körper 0,0 (6x5x9) · Hals 30,0 (2x6x2) · Kopf 38,0 (3x3x4) · Schnabel 52,0 (2x1x2)
 * · Schwanz 30,9 (4x2x2) · Flügel 0,14 (1x4x7, links gespiegelt) · Beine 16,14 (1x3x1) · Füße 20,14 (2x0x2).
 */
public class BrentGooseModel extends EntityModel<CoastBirdState> {
	private final ModelPart neck;
	private final ModelPart rightWing;
	private final ModelPart leftWing;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public BrentGooseModel(ModelPart root) {
		super(root);
		this.neck = root.getChild("neck");
		this.rightWing = root.getChild("right_wing");
		this.leftWing = root.getChild("left_wing");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.5F, -4.5F, 6.0F, 5.0F, 9.0F), PartPose.offset(0.0F, 18.0F, 0.5F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(30, 9).addBox(-2.0F, -1.0F, 0.0F, 4.0F, 2.0F, 2.0F),
			PartPose.offsetAndRotation(0.0F, 17.0F, 4.5F, 0.3F, 0.0F, 0.0F));
		PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(30, 0).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F),
			PartPose.offset(0.0F, 17.0F, -3.5F));
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(38, 0).addBox(-1.5F, -3.0F, -3.0F, 3.0F, 3.0F, 4.0F),
			PartPose.offset(0.0F, -5.5F, 0.0F));
		head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(52, 0).addBox(-1.0F, -1.5F, -5.0F, 2.0F, 1.0F, 2.0F), PartPose.ZERO);
		root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, 0.0F, -3.5F, 1.0F, 4.0F, 7.0F), PartPose.offset(-3.0F, 16.0F, 0.5F));
		root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 14).mirror().addBox(0.0F, 0.0F, -3.5F, 1.0F, 4.0F, 7.0F), PartPose.offset(3.0F, 16.0F, 0.5F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(16, 14).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F)
			.texOffs(20, 14).addBox(-1.0F, 3.0F, -1.5F, 2.0F, 0.0F, 2.0F);
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-1.5F, 21.0F, 1.0F));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(1.5F, 21.0F, 1.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(CoastBirdState state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.rightLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;
		this.leftLeg.xRot = Mth.cos(pos * 0.6662F + Mth.PI) * 1.4F * speed;
		// Im Flug die Beine nach hinten anlegen.
		this.rightLeg.xRot = Mth.lerp(state.flapSpeed, this.rightLeg.xRot, 1.3F);
		this.leftLeg.xRot = Mth.lerp(state.flapSpeed, this.leftLeg.xRot, 1.3F);
		this.neck.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.neck.xRot = state.xRot * Mth.DEG_TO_RAD * 0.5F + Mth.sin(pos * 0.6662F) * 0.1F * speed;
		float beat = (Mth.sin(state.flap) + 1.0F) * state.flapSpeed;
		this.rightWing.zRot = beat;
		this.leftWing.zRot = -beat;
		if (state.inWater) {
			// Schwimmt: Beine eingezogen, Körper liegt tiefer im Wasser.
			this.rightLeg.visible = false;
			this.leftLeg.visible = false;
			this.root().y += 3.0F;
		} else {
			this.rightLeg.visible = true;
			this.leftLeg.visible = true;
		}
	}
}
