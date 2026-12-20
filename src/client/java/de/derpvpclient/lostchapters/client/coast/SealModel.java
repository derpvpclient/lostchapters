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
 * Seehund, Textur 64x64. UV-Felder: Körper 0,0 (10x7x14) · Hinterleib 0,21 (8x5x7) · Kopf 30,21 (6x6x6) · Schnauze 48,21 (4x2x2)
 * · Vorderflossen 0,33 (2x1x4) · Schwanzflossen 12,33 (6x1x4).
 */
public class SealModel extends EntityModel<SealModel.State> {
	private final ModelPart head;
	private final ModelPart rear;
	private final ModelPart rightFlipper;
	private final ModelPart leftFlipper;
	private final ModelPart tail;

	public SealModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.rear = root.getChild("rear");
		this.tail = this.rear.getChild("tail");
		this.rightFlipper = root.getChild("right_flipper");
		this.leftFlipper = root.getChild("left_flipper");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -3.5F, -7.0F, 10.0F, 7.0F, 14.0F), PartPose.offset(0.0F, 20.5F, -1.0F));
		PartDefinition rear = root.addOrReplaceChild("rear", CubeListBuilder.create().texOffs(0, 21).addBox(-4.0F, -2.5F, 0.0F, 8.0F, 5.0F, 7.0F),
			PartPose.offset(0.0F, 21.5F, 6.0F));
		rear.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(12, 33).addBox(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 4.0F),
			PartPose.offsetAndRotation(0.0F, 1.5F, 7.0F, -0.2F, 0.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(30, 21).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 6.0F, 6.0F),
			PartPose.offset(0.0F, 18.0F, -7.5F));
		head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(48, 21).addBox(-2.0F, -1.0F, -7.0F, 4.0F, 2.0F, 2.0F), PartPose.ZERO);
		root.addOrReplaceChild("right_flipper", CubeListBuilder.create().texOffs(0, 33).addBox(-2.0F, -0.5F, -1.0F, 2.0F, 1.0F, 4.0F),
			PartPose.offsetAndRotation(-5.0F, 23.0F, -5.0F, 0.0F, 0.3F, 0.0F));
		root.addOrReplaceChild("left_flipper", CubeListBuilder.create().texOffs(0, 33).mirror().addBox(0.0F, -0.5F, -1.0F, 2.0F, 1.0F, 4.0F),
			PartPose.offsetAndRotation(5.0F, 23.0F, -5.0F, 0.0F, -0.3F, 0.0F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		if (state.inWater) {
			// Schwimmen: der Hinterleib schlägt seitlich, die Vorderflossen liegen an.
			float swim = Mth.sin(state.ageInTicks * 0.35F);
			this.rear.yRot = swim * 0.35F;
			this.tail.yRot = swim * 0.5F;
			this.rear.xRot = 0.0F;
			this.rightFlipper.zRot = 0.2F;
			this.leftFlipper.zRot = -0.2F;
		} else {
			// Robben an Land: Hinterleib hebt sich im Takt, die Flossen stemmen den Körper vor.
			this.rear.yRot = 0.0F;
			this.tail.yRot = 0.0F;
			this.rear.xRot = Mth.sin(pos * 0.8F) * 0.25F * speed;
			this.tail.xRot = -0.2F - Mth.sin(pos * 0.8F) * 0.3F * speed + Mth.sin(state.ageInTicks * 0.05F) * 0.1F;
			this.rightFlipper.xRot = Mth.cos(pos * 0.8F) * 0.8F * speed;
			this.leftFlipper.xRot = Mth.cos(pos * 0.8F) * 0.8F * speed;
			this.rightFlipper.zRot = 0.0F;
			this.leftFlipper.zRot = 0.0F;
		}
	}

	public static class State extends net.minecraft.client.renderer.entity.state.LivingEntityRenderState {
		public boolean inWater;
	}
}
