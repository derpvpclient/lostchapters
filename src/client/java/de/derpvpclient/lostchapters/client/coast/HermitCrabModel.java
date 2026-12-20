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
 * Einsiedlerkrebs, Textur 64x32. UV-Felder: Schneckenhaus 0,0 (6x5x6) · Spitze 24,0 (3x3x3) · Körper 0,11 (4x2x3)
 * · Augenstiele 14,11 (1x2x1) · Scheren 18,11 (2x2x3, rechts) und 28,11 (1x1x2, links) · Beine 0,17 (3x1x1).
 */
public class HermitCrabModel extends EntityModel<HermitCrabModel.State> {
	private final ModelPart body;
	private final ModelPart[] legs = new ModelPart[6];

	public HermitCrabModel(ModelPart root) {
		super(root);
		this.body = root.getChild("body");
		for (int i = 0; i < 6; i++) this.legs[i] = root.getChild("leg" + i);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition shell = root.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -5.0F, -2.0F, 6.0F, 5.0F, 6.0F),
			PartPose.offset(0.0F, 23.0F, 0.0F));
		shell.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(24, 0).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 3.0F),
			PartPose.offsetAndRotation(0.5F, -3.5F, 3.5F, 0.4F, 0.3F, 0.0F));
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 11).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 2.0F, 3.0F),
			PartPose.offset(0.0F, 21.5F, -1.5F));
		CubeListBuilder stalk = CubeListBuilder.create().texOffs(14, 11).addBox(-0.5F, -2.0F, -0.5F, 1.0F, 2.0F, 1.0F);
		body.addOrReplaceChild("right_eye", stalk, PartPose.offsetAndRotation(-1.0F, -1.0F, -2.5F, -0.2F, 0.0F, -0.2F));
		body.addOrReplaceChild("left_eye", stalk, PartPose.offsetAndRotation(1.0F, -1.0F, -2.5F, -0.2F, 0.0F, 0.2F));
		body.addOrReplaceChild("right_claw", CubeListBuilder.create().texOffs(18, 11).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 3.0F),
			PartPose.offsetAndRotation(-2.5F, 0.5F, -2.5F, 0.0F, 0.3F, 0.0F));
		body.addOrReplaceChild("left_claw", CubeListBuilder.create().texOffs(28, 11).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
			PartPose.offsetAndRotation(2.3F, 0.5F, -2.5F, 0.0F, -0.3F, 0.0F));
		for (int i = 0; i < 6; i++) {
			boolean right = i < 3;
			CubeListBuilder leg = CubeListBuilder.create().texOffs(0, 17);
			if (right) leg.addBox(-3.0F, 0.0F, -0.5F, 3.0F, 1.0F, 1.0F);
			else leg.mirror().addBox(0.0F, 0.0F, -0.5F, 3.0F, 1.0F, 1.0F);
			root.addOrReplaceChild("leg" + i, leg, PartPose.offsetAndRotation(right ? -1.8F : 1.8F, 22.0F, -2.5F + (i % 3) * 1.3F, 0.0F, 0.0F, right ? -0.5F : 0.5F));
		}
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		// Versteckt: Körper und Beine verschwinden im Haus.
		this.body.visible = !state.hiding;
		for (int i = 0; i < 6; i++) {
			ModelPart leg = this.legs[i];
			leg.visible = !state.hiding;
			float phase = state.walkAnimationPos * 1.6F + i * 1.2F;
			leg.yRot = Mth.cos(phase) * 0.5F * state.walkAnimationSpeed;
			leg.zRot += Mth.sin(phase) * 0.3F * state.walkAnimationSpeed;
		}
		this.body.getChild("right_claw").xRot = Mth.sin(state.ageInTicks * 0.1F) * 0.1F;
	}

	public static class State extends LivingEntityRenderState {
		public boolean hiding;
	}
}
