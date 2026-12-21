package de.derpvpclient.lostchapters.client.volcano;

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
 * Vulkanwaran, Textur 64x32. UV-Felder: Körper 0,0 (6x4x12) · Kopf 36,0 (4x3x5) · Schwanz 0,16 (2x2x12) · Beine 30,16 (2x3x2).
 */
public class MonitorModel extends EntityModel<MonitorModel.State> {
	public static class State extends LivingEntityRenderState {
		public boolean basking;
	}

	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart[] legs = new ModelPart[4];

	public MonitorModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.tail = root.getChild("tail");
		for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 12.0F), PartPose.offset(0.0F, 19.0F, 0.0F));
		root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(36, 0).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 3.0F, 5.0F), PartPose.offset(0.0F, 19.0F, -6.0F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 12.0F),
			PartPose.offsetAndRotation(0.0F, 19.5F, 6.0F, -0.1F, 0.0F, 0.0F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(30, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F);
		root.addOrReplaceChild("leg0", leg, PartPose.offset(-3.5F, 21.0F, -4.0F));
		root.addOrReplaceChild("leg1", leg, PartPose.offset(3.5F, 21.0F, -4.0F));
		root.addOrReplaceChild("leg2", leg, PartPose.offset(-3.5F, 21.0F, 4.0F));
		root.addOrReplaceChild("leg3", leg, PartPose.offset(3.5F, 21.0F, 4.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos, speed = state.walkAnimationSpeed;
		for (int i = 0; i < 4; i++) {
			// Diagonal gegenüberliegende Beine bewegen sich zusammen, gespreizt wie bei einer Echse.
			float phase = (i == 0 || i == 3) ? 0.0F : Mth.PI;
			this.legs[i].xRot = Mth.cos(pos * 0.9F + phase) * 1.0F * speed;
			this.legs[i].zRot = (i % 2 == 0 ? 0.35F : -0.35F);
		}
		this.tail.yRot = Mth.sin(pos * 0.9F) * 0.4F * speed + Mth.sin(state.ageInTicks * 0.05F) * 0.12F;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		if (state.basking) this.head.xRot = -0.35F;
	}
}
