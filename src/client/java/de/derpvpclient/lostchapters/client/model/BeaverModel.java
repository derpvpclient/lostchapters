package de.derpvpclient.lostchapters.client.model;

import de.derpvpclient.lostchapters.client.render.BeaverRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Biber, Textur 64x32. UV-Felder: Körper 0,0 (8x6x12) · Kopf 40,0 (6x5x5) · Zähne 40,10 (2x2x1) · Ohren 46,10 (1x1x1)
 * · Nase 52,10 (2x1x1) · Kelle (Schwanz) 0,18 (6x1x8) · Beine 28,18 (2x3x2).
 */
public class BeaverModel extends EntityModel<BeaverRenderer.State> {
	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart[] legs = new ModelPart[4];

	public BeaverModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.tail = root.getChild("tail");
		String[] names = {"right_hind_leg", "left_hind_leg", "right_front_leg", "left_front_leg"};
		for (int i = 0; i < 4; i++) this.legs[i] = root.getChild(names[i]);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.0F, -6.0F, 8.0F, 6.0F, 12.0F), PartPose.offset(0.0F, 18.0F, 0.0F));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(40, 0).addBox(-3.0F, -2.5F, -5.0F, 6.0F, 5.0F, 5.0F),
			PartPose.offset(0.0F, 17.0F, -5.5F));
		head.addOrReplaceChild("teeth", CubeListBuilder.create().texOffs(40, 10).addBox(-1.0F, 1.5F, -5.5F, 2.0F, 2.0F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(52, 10).addBox(-1.0F, -1.5F, -5.5F, 2.0F, 1.0F, 1.0F), PartPose.ZERO);
		head.addOrReplaceChild("right_ear", CubeListBuilder.create().texOffs(46, 10).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offset(-2.5F, -2.5F, -1.5F));
		head.addOrReplaceChild("left_ear", CubeListBuilder.create().texOffs(46, 10).addBox(-0.5F, -1.0F, -0.5F, 1.0F, 1.0F, 1.0F), PartPose.offset(2.5F, -2.5F, -1.5F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 18).addBox(-3.0F, -0.5F, 0.0F, 6.0F, 1.0F, 8.0F),
			PartPose.offsetAndRotation(0.0F, 19.5F, 5.5F, -0.15F, 0.0F, 0.0F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(28, 18).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.8F, 21.0F, 4.0F));
		root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(2.8F, 21.0F, 4.0F));
		root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.8F, 21.0F, -4.0F));
		root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(2.8F, 21.0F, -4.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(BeaverRenderer.State state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		for (int i = 0; i < 4; i++) {
			this.legs[i].xRot = Mth.cos(pos * 0.9F + (i == 1 || i == 2 ? Mth.PI : 0.0F)) * 1.2F * speed;
		}
		// Die Kelle wippt beim Laufen und klatscht im Wasser.
		this.tail.xRot = -0.15F + Mth.sin(pos * 0.9F) * 0.25F * speed + (state.inWater ? Mth.sin(state.ageInTicks * 0.4F) * 0.4F : 0.0F);
		if (state.sitting) {
			for (ModelPart leg : this.legs) leg.xRot = 0.0F;
			this.root().y += 1.5F;
		}
	}
}
