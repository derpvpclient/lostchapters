package de.derpvpclient.lostchapters.client.model;

import de.derpvpclient.lostchapters.client.render.OwlRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Sumpfohreule, Textur 64x32. UV-Felder: Körper 0,0 (6x7x5) · Kopf 24,0 (7x6x6) · Federohren 52,0 (1x2x1)
 * · Schnabel 56,0 (1x2x1) · Beine 52,4 (1x2x1) · Flügel 0,13 (1x6x5, links gespiegelt) · Schwanz 14,13 (4x1x3).
 */
public class OwlModel extends EntityModel<OwlRenderer.State> {
	private final ModelPart head;
	private final ModelPart rightWing;
	private final ModelPart leftWing;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public OwlModel(ModelPart root) {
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
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -7.0F, -2.5F, 6.0F, 7.0F, 5.0F), PartPose.offset(0.0F, 22.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 0).addBox(-3.5F, -6.0F, -3.0F, 7.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 15.0F, 0.0F));
		head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(56, 0).addBox(-0.5F, -3.0F, -3.5F, 1.0F, 2.0F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(52, 0).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
			PartPose.offsetAndRotation(-2.5F, -6.0F, -1.5F, 0.0F, 0.0F, -0.3F));
		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(52, 0).mirror().addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F),
			PartPose.offsetAndRotation(2.5F, -6.0F, -1.5F, 0.0F, 0.0F, 0.3F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(14, 13).addBox(-2.0F, 0.0F, 0.0F, 4.0F, 1.0F, 3.0F),
			PartPose.offsetAndRotation(0.0F, 21.0F, 2.0F, 0.6F, 0.0F, 0.0F));
		root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 13).addBox(-1.0F, 0.0F, -2.5F, 1.0F, 6.0F, 5.0F), PartPose.offset(-3.0F, 15.5F, 0.0F));
		root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 13).mirror().addBox(0.0F, 0.0F, -2.5F, 1.0F, 6.0F, 5.0F), PartPose.offset(3.0F, 15.5F, 0.0F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(52, 4).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F);
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-1.5F, 22.0F, 0.0F));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(1.5F, 22.0F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(OwlRenderer.State state) {
		super.setupAnim(state);
		// Eulen drehen den Kopf weit, der Körper bleibt ruhig.
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 1.4F;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		float spread = state.flapSpeed;
		float beat = (Mth.sin(state.flap) * 0.6F + 1.0F) * spread;
		this.rightWing.zRot = beat + spread * 0.5F;
		this.leftWing.zRot = -beat - spread * 0.5F;
		this.rightLeg.xRot = spread * 0.8F;
		this.leftLeg.xRot = spread * 0.8F;
	}
}
