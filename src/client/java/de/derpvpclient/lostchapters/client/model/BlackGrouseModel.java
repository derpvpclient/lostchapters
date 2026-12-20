package de.derpvpclient.lostchapters.client.model;

import de.derpvpclient.lostchapters.client.render.BlackGrouseRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Birkhuhn, Textur 64x32. UV-Felder: Körper 0,0 (5x5x7) · Kopf 24,0 (3x4x3) · Schnabel 36,0 (1x1x1)
 * · rote Rose 40,0 (3x1x1) · Beine 48,0 (1x3x1) · Leierschwanz 0,13 (6x4x1) · Flügel 16,13 (1x4x6, links gespiegelt).
 */
public class BlackGrouseModel extends EntityModel<BlackGrouseRenderer.State> {
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart rightWing;
	private final ModelPart leftWing;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;

	public BlackGrouseModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.tail = root.getChild("tail");
		this.rightWing = root.getChild("right_wing");
		this.leftWing = root.getChild("left_wing");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2.5F, -3.5F, 5.0F, 5.0F, 7.0F), PartPose.offset(0.0F, 18.5F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(24, 0).addBox(-1.5F, -4.0F, -2.0F, 3.0F, 4.0F, 3.0F), PartPose.offset(0.0F, 17.0F, -3.0F));
		head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(36, 0).addBox(-0.5F, -2.5F, -3.0F, 1.0F, 1.0F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("rose", CubeListBuilder.create().texOffs(40, 0).addBox(-1.5F, -4.5F, -1.5F, 3.0F, 1.0F, 1.0F), PartPose.ZERO);
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 13).addBox(-3.0F, -4.0F, 0.0F, 6.0F, 4.0F, 1.0F),
			PartPose.offsetAndRotation(0.0F, 18.0F, 3.0F, -0.5F, 0.0F, 0.0F));
		root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(16, 13).addBox(-1.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F), PartPose.offset(-2.5F, 16.5F, 0.0F));
		root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(16, 13).mirror().addBox(0.0F, 0.0F, -3.0F, 1.0F, 4.0F, 6.0F), PartPose.offset(2.5F, 16.5F, 0.0F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(48, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F);
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-1.0F, 21.0F, 0.5F));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(1.0F, 21.0F, 0.5F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(BlackGrouseRenderer.State state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.rightLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;
		this.leftLeg.xRot = Mth.cos(pos * 0.6662F + Mth.PI) * 1.4F * speed;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		float spread = state.flapSpeed;
		float beat = (Mth.sin(state.flap) + 1.0F) * spread;
		this.rightWing.zRot = beat;
		this.leftWing.zRot = -beat;
		if (state.lek) {
			// Balz: Schwanz senkrecht gefächert, Flügel hängen, Kopf nickt tief.
			float t = state.ageInTicks;
			this.tail.xRot = -1.45F;
			this.tail.zRot = Mth.sin(t * 0.5F) * 0.05F;
			this.rightWing.zRot = 0.35F;
			this.leftWing.zRot = -0.35F;
			this.head.xRot = 0.5F + Mth.sin(t * 0.4F) * 0.35F;
		} else {
			this.tail.xRot = -0.5F;
			this.tail.zRot = 0.0F;
		}
	}
}
