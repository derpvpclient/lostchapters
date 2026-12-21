package de.derpvpclient.lostchapters.client.volcano;

import de.derpvpclient.lostchapters.client.coast.CoastBirdState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Flamingo, Textur 64x32. UV-Felder: Körper 0,0 (6x5x9) · Hals 30,0 (2x10x2) · Kopf 38,0 (3x3x4) · Schnabel 52,0 (1x2x3)
 * · Flügel 0,14 (1x4x8, links gespiegelt) · Beine 20,14 (1x14x1) · Schwanz 40,14 (4x1x3).
 */
public class FlamingoModel extends EntityModel<CoastBirdState> {
	private final ModelPart head;
	private final ModelPart rightWing;
	private final ModelPart leftWing;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public FlamingoModel(ModelPart root) {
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
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.5F, -4.5F, 6.0F, 5.0F, 9.0F), PartPose.offset(0.0F, 8.0F, 0.0F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(40, 14).addBox(-2.0F, -0.5F, 0.0F, 4.0F, 1.0F, 3.0F),
			PartPose.offsetAndRotation(0.0F, 7.0F, 4.5F, -0.3F, 0.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(30, 0).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 10.0F, 2.0F),
			PartPose.offset(0.0F, 7.0F, -4.0F));
		head.addOrReplaceChild("skull", CubeListBuilder.create().texOffs(38, 0).addBox(-1.5F, -13.0F, -3.0F, 3.0F, 3.0F, 4.0F), PartPose.ZERO);
		head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(52, 0).addBox(-0.5F, -12.0F, -6.0F, 1.0F, 2.0F, 3.0F), PartPose.ZERO);
		root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 14).addBox(-1.0F, 0.0F, -4.0F, 1.0F, 4.0F, 8.0F), PartPose.offset(-3.0F, 6.0F, 0.5F));
		root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 14).mirror().addBox(0.0F, 0.0F, -4.0F, 1.0F, 4.0F, 8.0F), PartPose.offset(3.0F, 6.0F, 0.5F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(20, 14).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 14.0F, 1.0F);
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-1.2F, 10.0F, 1.0F));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(1.2F, 10.0F, 1.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(CoastBirdState state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.rightLeg.xRot = Mth.cos(pos * 0.6F) * 0.9F * speed;
		this.leftLeg.xRot = Mth.cos(pos * 0.6F + Mth.PI) * 0.9F * speed;
		// Im Stehen ab und zu auf einem Bein: das linke wird angewinkelt.
		if (speed < 0.05F && state.flapSpeed < 0.1F && (int) (state.ageInTicks / 200) % 2 == 1) this.leftLeg.xRot = 1.6F;
		// Im Flug die Beine lang nach hinten strecken.
		this.rightLeg.xRot = Mth.lerp(state.flapSpeed, this.rightLeg.xRot, 1.5F);
		this.leftLeg.xRot = Mth.lerp(state.flapSpeed, this.leftLeg.xRot, 1.5F);
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD * 0.5F;
		// Im Flug den Hals nach vorn strecken.
		this.head.xRot = Mth.lerp(state.flapSpeed, this.head.xRot, -1.3F);
		float beat = (Mth.sin(state.flap) + 1.0F) * state.flapSpeed;
		this.rightWing.zRot = beat;
		this.leftWing.zRot = -beat;
	}
}
