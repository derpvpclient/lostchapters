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
 * Der Wrackkrebs, Textur 128x128. Ein riesiger Einsiedlerkrebs, sein Haus ist das Heck eines Schiffswracks, in der rechten Schere trägt er den Sturmanker.
 * UV-Felder: Rumpf oben 0,0 (16x7x22) · Rumpf unten 0,29 (12x6x18) · Panzer 76,0 (16x7x10) · Achterdeck 76,17 (16x6x7)
 * · große Schere 60,30 (7x7x7) mit Fingern 88,30 (2x7x4) · kleine Schere 100,30 (5x5x5) mit Fingern 120,30 (1x5x3)
 * · Arm 0,53 (4x9x4) · Bein oben 16,53 (9x3x3) · Bein unten 40,53 (3x12x3) · Augenstiel 52,53 (2x5x2) · Auge 60,53 (4x4x4) · Tang 76,53 (6x10x0)
 * · Mast 0,68 (2x24x2) · Rah 0,96 (18x2x2) · Segel 8,68 (16x14x0) · Anker: Schaft 44,70 (3x28x3) · Ring 56,70 (1x5x5) · Spitze 56,80 (3x3x3)
 * · Flunken 68,70 (2x8x6) · Ankerstock 56,86 (14x2x2) · Ankerarme 56,92 (3x14x3).
 */
public class WreckCrabModel extends EntityModel<WreckCrabModel.State> {
	private final ModelPart head;
	private final ModelPart wreck;
	private final ModelPart sail;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart anchor;
	private final ModelPart[] legs = new ModelPart[6];

	public WreckCrabModel(ModelPart root) {
		super(root);
		this.head = root.getChild("body").getChild("head");
		this.wreck = root.getChild("wreck");
		this.sail = this.wreck.getChild("mast").getChild("sail");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.anchor = this.rightArm.getChild("anchor");
		for (int i = 0; i < 6; i++) this.legs[i] = root.getChild("leg" + i);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(76, 0).addBox(-8.0F, -3.5F, -5.0F, 16.0F, 7.0F, 10.0F),
			PartPose.offset(0.0F, 15.5F, -8.0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, -3.0F, -3.5F));
		for (int side = -1; side <= 1; side += 2) {
			head.addOrReplaceChild(side < 0 ? "right_eye" : "left_eye", CubeListBuilder.create()
					.texOffs(52, 53).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F)
					.texOffs(60, 53).addBox(-2.0F, -8.0F, -2.5F, 4.0F, 4.0F, 4.0F),
				PartPose.offsetAndRotation(side * 3.0F, 0.0F, 0.0F, 0.15F, 0.0F, side * 0.2F));
		}

		// Das Wrack sitzt schief auf seinem Rücken, der abgebrochene Bug ist die Öffnung.
		PartDefinition wreck = root.addOrReplaceChild("wreck", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-8.0F, -13.0F, -7.0F, 16.0F, 7.0F, 22.0F)
				.texOffs(0, 29).addBox(-6.0F, -6.0F, -5.0F, 12.0F, 6.0F, 18.0F)
				.texOffs(76, 17).addBox(-8.0F, -19.0F, 8.0F, 16.0F, 6.0F, 7.0F),
			PartPose.offsetAndRotation(0.0F, 19.0F, 1.0F, 0.0F, 0.0F, 0.08F));
		CubeListBuilder kelp = CubeListBuilder.create().texOffs(76, 53).addBox(-3.0F, 0.0F, 0.0F, 6.0F, 10.0F, 0.0F);
		wreck.addOrReplaceChild("kelp0", kelp, PartPose.offsetAndRotation(-8.2F, -8.0F, 3.0F, 0.0F, Mth.HALF_PI, 0.0F));
		wreck.addOrReplaceChild("kelp1", kelp, PartPose.offsetAndRotation(8.2F, -9.0F, 9.0F, 0.0F, Mth.HALF_PI, 0.0F));
		PartDefinition mast = wreck.addOrReplaceChild("mast", CubeListBuilder.create()
				.texOffs(0, 68).addBox(-1.0F, -24.0F, -1.0F, 2.0F, 24.0F, 2.0F)
				.texOffs(0, 96).addBox(-9.0F, -21.0F, -2.5F, 18.0F, 2.0F, 2.0F),
			PartPose.offsetAndRotation(0.0F, -13.0F, 2.0F, -0.12F, 0.0F, 0.1F));
		mast.addOrReplaceChild("sail", CubeListBuilder.create().texOffs(8, 68).addBox(-8.0F, 0.0F, 0.0F, 16.0F, 14.0F, 0.0F),
			PartPose.offset(0.0F, -19.5F, -1.6F));

		PartDefinition right = root.addOrReplaceChild("right_arm", CubeListBuilder.create()
				.texOffs(0, 53).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F)
				.texOffs(60, 30).addBox(-3.5F, 6.0F, -3.5F, 7.0F, 7.0F, 7.0F),
			PartPose.offset(-9.0F, 15.0F, -10.0F));
		right.addOrReplaceChild("finger0", CubeListBuilder.create().texOffs(88, 30).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(-3.0F, 12.0F, 0.0F, 0.0F, 0.0F, -0.1F));
		right.addOrReplaceChild("finger1", CubeListBuilder.create().texOffs(88, 30).mirror().addBox(-1.0F, 0.0F, -2.0F, 2.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(3.0F, 12.0F, 0.0F, 0.0F, 0.0F, 0.1F));
		// Der Sturmanker: aufrecht zwischen den Scherenfingern, die Ankerarme ragen hoch über ihn.
		PartDefinition anchor = right.addOrReplaceChild("anchor", CubeListBuilder.create()
				.texOffs(44, 70).addBox(-1.5F, -25.0F, -1.5F, 3.0F, 28.0F, 3.0F)
				.texOffs(56, 70).addBox(-0.5F, 3.0F, -2.5F, 1.0F, 5.0F, 5.0F)
				.texOffs(56, 86).addBox(-7.0F, -7.0F, -1.0F, 14.0F, 2.0F, 2.0F)
				.texOffs(56, 80).addBox(-1.5F, -28.0F, -1.5F, 3.0F, 3.0F, 3.0F),
			PartPose.offset(0.0F, 16.0F, 0.0F));
		// Zwei schräge Ankerarme, an jedem Ende eine flache Flunke.
		for (int side = -1; side <= 1; side += 2) {
			PartDefinition arm = anchor.addOrReplaceChild(side < 0 ? "right_fluke" : "left_fluke",
				CubeListBuilder.create().texOffs(56, 92).addBox(-1.5F, -1.5F, -1.51F, 3.0F, 14.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -25.5F, 0.0F, 0.0F, 0.0F, side * -1.05F));
			arm.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(68, 70).addBox(-1.0F, -8.0F, -3.0F, 2.0F, 8.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 12.5F, 0.0F, 0.0F, 0.0F, side * -1.0F));
		}
		PartDefinition left = root.addOrReplaceChild("left_arm", CubeListBuilder.create()
				.texOffs(0, 53).mirror().addBox(-2.0F, -2.0F, -2.0F, 4.0F, 9.0F, 4.0F)
				.texOffs(100, 30).addBox(-2.5F, 6.0F, -2.5F, 5.0F, 5.0F, 5.0F),
			PartPose.offset(9.0F, 15.0F, -10.0F));
		left.addOrReplaceChild("finger0", CubeListBuilder.create().texOffs(120, 30).addBox(-0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(-1.8F, 10.5F, 0.0F, 0.0F, 0.0F, 0.15F));
		left.addOrReplaceChild("finger1", CubeListBuilder.create().texOffs(120, 30).mirror().addBox(-0.5F, 0.0F, -1.5F, 1.0F, 5.0F, 3.0F), PartPose.offsetAndRotation(1.8F, 10.5F, 0.0F, 0.0F, 0.0F, -0.15F));

		for (int i = 0; i < 6; i++) {
			boolean r = i < 3;
			float side = r ? 1.0F : -1.0F;
			CubeListBuilder thigh = CubeListBuilder.create().texOffs(16, 53), shin = CubeListBuilder.create().texOffs(40, 53);
			if (r) thigh.addBox(-9.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F);
			else {
				thigh.mirror().addBox(0.0F, -1.5F, -1.5F, 9.0F, 3.0F, 3.0F);
				shin.mirror();
			}
			PartDefinition leg = root.addOrReplaceChild("leg" + i, thigh,
				PartPose.offsetAndRotation(-7.0F * side, 16.5F, -7.0F + (i % 3) * 5.0F, 0.0F, side * (-0.35F + (i % 3) * 0.45F), side * 0.5F));
			leg.addOrReplaceChild("shin", shin.addBox(-1.5F, -1.0F, -1.5F, 3.0F, 12.0F, 3.0F), PartPose.offsetAndRotation(-8.0F * side, 0.0F, 0.0F, 0.0F, 0.0F, -0.38F * side));
		}
		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = Math.min(1.0F, state.walkAnimationSpeed);
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.5F;
		this.head.xRot += state.xRot * Mth.DEG_TO_RAD * 0.3F;
		// Er trippelt: je drei Beine heben sich im Wechsel. Beim Wirbeln trippeln sie auch auf der Stelle.
		if (state.pose == BossPose.SPIN) {
			pos = state.poseTime;
			speed = 0.8F;
		}
		for (int i = 0; i < 6; i++) {
			float side = i < 3 ? 1.0F : -1.0F, phase = pos * 0.7F + (i % 2) * Mth.PI;
			this.legs[i].yRot += Mth.cos(phase) * 0.4F * speed;
			this.legs[i].zRot += side * Math.max(0.0F, Mth.sin(phase)) * 0.5F * speed;
		}
		// Das Wrack schaukelt wie in der Dünung, das Segel weht.
		this.wreck.zRot += Mth.sin(state.ageInTicks * 0.05F) * 0.03F + Mth.sin(pos * 0.7F) * 0.04F * speed;
		this.sail.xRot = -0.12F + Mth.sin(state.ageInTicks * 0.1F) * 0.12F;
		this.rightArm.xRot = -1.75F + Mth.cos(pos * 0.35F) * 0.08F * speed;
		this.leftArm.xRot = -1.3F + Mth.sin(state.ageInTicks * 0.08F) * 0.12F;
		this.leftArm.zRot = 0.2F;
		this.anchor.xRot = -this.rightArm.xRot - 0.15F;
		this.anchor.zRot = -0.15F;
		float tilt = BossPoses.apply(state.pose, state.poseTime, this.root, this.head, this.rightArm, this.leftArm);
		if (state.pose != BossPose.NONE) {
			// Flach und lang: er kippt weniger als die Riesen, sonst taucht er vorn in den Boden.
			this.root.xRot *= 0.35F;
			this.root.y = 24.0F - 24.0F * Mth.cos(this.root.xRot);
			this.root.z = -24.0F * Mth.sin(this.root.xRot);
			if (state.pose == BossPose.SPIN) {
				// Beim Wirbeln verlängert der Anker die ausgestreckte Schere.
				float out = Math.min(1.0F, Math.min(state.poseTime / 10.0F, (state.pose.length - state.poseTime) / 6.0F));
				this.anchor.xRot += (Mth.PI - this.anchor.xRot) * out;
			} else {
				this.rightArm.xRot = Math.min(this.rightArm.xRot, -1.2F);
				this.leftArm.xRot = Math.min(this.leftArm.xRot, -0.9F);
				this.anchor.xRot = tilt - this.rightArm.xRot - 0.15F;
			}
		}
		this.anchor.visible = !state.anchorOut;
	}

	public static class State extends LivingEntityRenderState {
		public BossPose pose = BossPose.NONE;
		public float poseTime;
		public boolean anchorOut;
	}
}
