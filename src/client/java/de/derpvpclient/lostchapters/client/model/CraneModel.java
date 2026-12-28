package de.derpvpclient.lostchapters.client.model;

import de.derpvpclient.lostchapters.client.render.CraneRenderer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Kranich, Textur 64x32. UV-Felder: Körper 0,0 (6x6x10) · Hals 32,0 (2x10x2) · Kopf 40,0 (3x3x4) · Schnabel 40,8 (1x1x5)
 * · rote Kappe 54,0 (2x1x2) · Beine 56,4 (1x11x1) · Flügel 0,16 (1x5x9, links gespiegelt) · Schwanz 20,16 (5x2x4).
 */
public class CraneModel extends EntityModel<CraneRenderer.State> {
	private final ModelPart neck;
	private final ModelPart head;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final ModelPart rightWing;
	private final ModelPart leftWing;

	public CraneModel(ModelPart root) {
		super(root);
		this.neck = root.getChild("neck");
		this.head = this.neck.getChild("head");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.rightWing = root.getChild("right_wing");
		this.leftWing = root.getChild("left_wing");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 10.0F), PartPose.offset(0.0F, 10.0F, 0.0F));
		root.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(20, 16).addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 4.0F),
			PartPose.offsetAndRotation(0.0F, 9.0F, 4.5F, -0.45F, 0.0F, 0.0F));
		PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, -10.0F, -1.0F, 2.0F, 10.0F, 2.0F),
			PartPose.offsetAndRotation(0.0F, 8.5F, -4.0F, 0.2F, 0.0F, 0.0F));
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(40, 0).addBox(-1.5F, -3.0F, -2.5F, 3.0F, 3.0F, 4.0F),
			PartPose.offsetAndRotation(0.0F, -9.5F, 0.0F, -0.2F, 0.0F, 0.0F));
		head.addOrReplaceChild("beak", CubeListBuilder.create().texOffs(40, 8).addBox(-0.5F, -2.0F, -7.5F, 1.0F, 1.0F, 5.0F), PartPose.ZERO);
		head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(54, 0).addBox(-1.0F, -3.5F, -1.5F, 2.0F, 1.0F, 2.0F), PartPose.ZERO);
		CubeListBuilder leg = CubeListBuilder.create().texOffs(56, 4).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 11.0F, 1.0F);
		root.addOrReplaceChild("right_leg", leg, PartPose.offset(-1.5F, 13.0F, 1.0F));
		root.addOrReplaceChild("left_leg", leg, PartPose.offset(1.5F, 13.0F, 1.0F));
		root.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -4.5F, 1.0F, 5.0F, 9.0F), PartPose.offset(-3.0F, 7.5F, 0.0F));
		root.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(0.0F, 0.0F, -4.5F, 1.0F, 5.0F, 9.0F), PartPose.offset(3.0F, 7.5F, 0.0F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public void setupAnim(CraneRenderer.State state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.rightLeg.xRot = Mth.cos(pos * 0.6662F) * 1.1F * speed;
		this.leftLeg.xRot = Mth.cos(pos * 0.6662F + Mth.PI) * 1.1F * speed;
		// Der Hals nickt beim Gehen, der Kopf schaut sich um.
		this.neck.xRot += Mth.cos(pos * 0.6662F * 2.0F) * 0.15F * speed;
		this.neck.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6F;
		this.head.xRot += state.xRot * Mth.DEG_TO_RAD;
		if (state.dance > 0) {
			// Tanz: verbeugt sich tief und wirft den Kopf dann in den Nacken.
			float bow = Mth.sin(state.ageInTicks * 0.26F) * state.dance;
			this.neck.xRot += bow * 0.75F;
			this.head.xRot -= bow * 0.45F;
			this.neck.yRot += Mth.sin(state.ageInTicks * 0.13F) * 0.35F * state.dance;
		}
		float spread = state.flapSpeed;
		float beat = (Mth.sin(state.flap) + 1.0F) * spread;
		this.rightWing.zRot = beat + spread * 0.6F;
		this.leftWing.zRot = -beat - spread * 0.6F;
	}
}
