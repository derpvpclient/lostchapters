package de.derpvpclient.lostchapters.client.silkwood;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Quader und UV-Felder der Wesen des Seidenwalds. Erzeugt von tools/silkwood-mobs.py, nicht von Hand ändern. */
final class SilkMobLayers {
	private SilkMobLayers() {}

	static LayerDefinition silkworm() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		PartDefinition seg0 = all.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(76, 0).addBox(-5, -9, -4, 10, 9, 8).texOffs(60, 69).addBox(-3, -11, -2, 6, 2, 4), PartPose.offset(0, -3, -11));
		seg0.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(80, 69).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(-3, -1, 0));
		seg0.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(80, 69).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(3, -1, 0));
		PartDefinition seg1 = all.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(76, 0).addBox(-5, -9, -4, 10, 9, 8).texOffs(60, 69).addBox(-3, -11, -2, 6, 2, 4), PartPose.offset(0, -3, -4));
		seg1.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(80, 69).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(-3, -1, 0));
		seg1.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(80, 69).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(3, -1, 0));
		PartDefinition seg2 = all.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(76, 0).addBox(-5, -9, -4, 10, 9, 8).texOffs(60, 69).addBox(-3, -11, -2, 6, 2, 4), PartPose.offset(0, -3, 3));
		seg2.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(80, 69).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(-3, -1, 0));
		seg2.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(80, 69).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(3, -1, 0));
		PartDefinition seg3 = all.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(76, 0).addBox(-5, -9, -4, 10, 9, 8).texOffs(60, 69).addBox(-3, -11, -2, 6, 2, 4), PartPose.offset(0, -3, 10));
		seg3.addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(80, 69).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(-3, -1, 0));
		seg3.addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(80, 69).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(3, -1, 0));
		PartDefinition seg4 = all.addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(76, 0).addBox(-5, -9, -4, 10, 9, 8).texOffs(60, 69).addBox(-3, -11, -2, 6, 2, 4), PartPose.offset(0, -3, 17));
		seg4.addOrReplaceChild("leg_r4", CubeListBuilder.create().texOffs(80, 69).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(-3, -1, 0));
		seg4.addOrReplaceChild("leg_l4", CubeListBuilder.create().texOffs(80, 69).addBox(-1, 0, -1, 2, 4, 2), PartPose.offset(3, -1, 0));
		PartDefinition head = seg0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 69).addBox(-5, -9, -6, 10, 9, 6), PartPose.offset(0, -1, -4));
		head.addOrReplaceChild("feel_r", CubeListBuilder.create().texOffs(112, 0).addBox(-0.5F, -6, -0.5F, 1, 6, 1).texOffs(116, 0).addBox(-1.5F, -8, -1.5F, 3, 3, 3), PartPose.offsetAndRotation(-3, -9, -3, 0.1F, 0, -0.3F));
		head.addOrReplaceChild("feel_l", CubeListBuilder.create().texOffs(112, 0).addBox(-0.5F, -6, -0.5F, 1, 6, 1).texOffs(116, 0).addBox(-1.5F, -8, -1.5F, 3, 3, 3), PartPose.offsetAndRotation(3, -9, -3, 0.1F, 0, 0.3F));
		seg1.addOrReplaceChild("silk1", CubeListBuilder.create().texOffs(32, 69).addBox(-5.5F, -9.5F, -1.5F, 11, 10, 3), PartPose.offset(0, 0, 0));
		seg2.addOrReplaceChild("silk2", CubeListBuilder.create().texOffs(32, 69).addBox(-5.5F, -9.5F, -1.5F, 11, 10, 3), PartPose.offset(0, 0, 0));
		seg3.addOrReplaceChild("silk3", CubeListBuilder.create().texOffs(32, 69).addBox(-5.5F, -9.5F, -1.5F, 11, 10, 3), PartPose.offset(0, 0, 0));
		all.addOrReplaceChild("cocoon", CubeListBuilder.create().texOffs(0, 36).addBox(-7, -13, -10.5F, 14, 12, 21).texOffs(70, 36).addBox(-5, -14, -8.5F, 10, 14, 17).texOffs(0, 0).addBox(-5, -11, -14, 10, 8, 28), PartPose.offset(0, 0, 0));
		return LayerDefinition.create(mesh, 128, 128);
	}

	static LayerDefinition moon_moth() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(44, 26).addBox(-2.5F, -3, -3.5F, 5, 5, 5).texOffs(42, 48).addBox(-3.5F, -2, -4.5F, 7, 3, 3), PartPose.offset(0, -4, 0));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 48).addBox(-2, -2, -0.5F, 4, 4, 7), PartPose.offset(0, 0, 1));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(44, 37).addBox(-3, -3, -4, 6, 5, 4), PartPose.offset(0, 0, -4));
		head.addOrReplaceChild("feel_r", CubeListBuilder.create().texOffs(22, 48).addBox(-2.5F, -7, 0, 5, 7, 0), PartPose.offsetAndRotation(-2, -3, -3, 0.5F, 0, -0.5F));
		body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 0).addBox(-16, 0, -6.5F, 16, 0, 13), PartPose.offset(-2, -2, -1));
		body.addOrReplaceChild("hind_r", CubeListBuilder.create().texOffs(0, 26).addBox(-11, 0, -0.5F, 11, 0, 11), PartPose.offset(-2, -1.6F, 1));
		head.addOrReplaceChild("feel_l", CubeListBuilder.create().texOffs(32, 48).addBox(-2.5F, -7, 0, 5, 7, 0), PartPose.offsetAndRotation(2, -3, -3, 0.5F, 0, 0.5F));
		body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 13).addBox(0, 0, -6.5F, 16, 0, 13), PartPose.offset(2, -2, -1));
		body.addOrReplaceChild("hind_l", CubeListBuilder.create().texOffs(0, 37).addBox(0, 0, -0.5F, 11, 0, 11), PartPose.offset(2, -1.6F, 1));
		return LayerDefinition.create(mesh, 64, 64);
	}

	static LayerDefinition ball_beetle() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 100).addBox(-5.5F, -5, -4.5F, 11, 6, 13).texOffs(88, 0).addBox(-6, -7, -9.5F, 12, 7, 5), PartPose.offsetAndRotation(0, -4, 11, 0.12F, 0, 0));
		body.addOrReplaceChild("case_r", CubeListBuilder.create().texOffs(56, 54).addBox(-7, -1, 0, 7, 8, 14), PartPose.offset(0, -7, -5));
		body.addOrReplaceChild("case_l", CubeListBuilder.create().texOffs(0, 78).addBox(0, -1, 0, 7, 8, 14), PartPose.offset(0, -7, -5));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(100, 28).addBox(-4, -4, -4, 8, 5, 4), PartPose.offset(0, -1, -9));
		head.addOrReplaceChild("feel_r", CubeListBuilder.create().texOffs(122, 0).addBox(-0.5F, -4, -0.5F, 1, 4, 1), PartPose.offsetAndRotation(-3, -4, -3, 0.4F, 0, -0.6F));
		all.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(106, 54).addBox(-6, -1, -1, 6, 2, 2).texOffs(98, 54).addBox(-7, 0, -1, 2, 5, 2), PartPose.offsetAndRotation(-5, -5, 4, 0, 0.5F, 0));
		all.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(106, 54).addBox(-6, -1, -1, 6, 2, 2).texOffs(98, 54).addBox(-7, 0, -1, 2, 5, 2), PartPose.offset(-5, -5, 9));
		all.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(106, 54).addBox(-6, -1, -1, 6, 2, 2).texOffs(98, 54).addBox(-7, 0, -1, 2, 5, 2), PartPose.offsetAndRotation(-5, -5, 14, 0, -0.5F, 0));
		head.addOrReplaceChild("feel_l", CubeListBuilder.create().texOffs(122, 0).addBox(-0.5F, -4, -0.5F, 1, 4, 1), PartPose.offsetAndRotation(3, -4, -3, 0.4F, 0, 0.6F));
		all.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(106, 54).addBox(0, -1, -1, 6, 2, 2).texOffs(98, 54).addBox(5, 0, -1, 2, 5, 2), PartPose.offsetAndRotation(5, -5, 4, 0, -0.5F, 0));
		all.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(106, 54).addBox(0, -1, -1, 6, 2, 2).texOffs(98, 54).addBox(5, 0, -1, 2, 5, 2), PartPose.offset(5, -5, 9));
		all.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(106, 54).addBox(0, -1, -1, 6, 2, 2).texOffs(98, 54).addBox(5, 0, -1, 2, 5, 2), PartPose.offsetAndRotation(5, -5, 14, 0, 0.5F, 0));
		all.addOrReplaceChild("ball", CubeListBuilder.create().texOffs(42, 78).addBox(-8, -5, -5, 16, 10, 10).texOffs(48, 0).addBox(-5, -8, -5, 10, 16, 10).texOffs(0, 28).addBox(-5, -5, -8, 10, 10, 16).texOffs(52, 28).addBox(-7, -7, -5, 14, 14, 10).texOffs(0, 54).addBox(-7, -5, -7, 14, 10, 14).texOffs(0, 0).addBox(-5, -7, -7, 10, 14, 14), PartPose.offset(0, -8, -7));
		return LayerDefinition.create(mesh, 128, 128);
	}

	static LayerDefinition light_eater() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-9, -10, -7, 18, 10, 14).texOffs(68, 24).addBox(-6.5F, -13, -4, 13, 3, 10).texOffs(0, 39).addBox(-8, 0, -7.5F, 2, 3, 1).texOffs(6, 39).addBox(-4, 0, -7.5F, 2, 2, 1).texOffs(6, 39).addBox(2, 0, -7.5F, 2, 2, 1).texOffs(0, 39).addBox(6, 0, -7.5F, 2, 3, 1), PartPose.offset(0, -8, 0));
		PartDefinition jaw = body.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(64, 0).addBox(-9, 1, -13, 18, 6, 14).texOffs(0, 39).addBox(-6, -2, -13.5F, 2, 3, 1).texOffs(0, 39).addBox(-1, -2, -13.5F, 2, 3, 1).texOffs(0, 39).addBox(4, -2, -13.5F, 2, 3, 1), PartPose.offset(0, -1, 6));
		body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 24).addBox(-17, -10, 0, 17, 15, 0), PartPose.offset(-9, -6, 4));
		body.addOrReplaceChild("feel_r", CubeListBuilder.create().texOffs(114, 24).addBox(-0.5F, -7, -0.5F, 1, 7, 1), PartPose.offsetAndRotation(-4, -12, -1, 0.2F, 0, -0.45F));
		body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(34, 24).addBox(0, -10, 0, 17, 15, 0), PartPose.offset(9, -6, 4));
		body.addOrReplaceChild("feel_l", CubeListBuilder.create().texOffs(114, 24).addBox(-0.5F, -7, -0.5F, 1, 7, 1), PartPose.offsetAndRotation(4, -12, -1, 0.2F, 0, 0.45F));
		jaw.addOrReplaceChild("foot0", CubeListBuilder.create().texOffs(118, 24).addBox(-1, 0, -1, 2, 5, 2), PartPose.offset(-5, 7, -6));
		jaw.addOrReplaceChild("foot1", CubeListBuilder.create().texOffs(118, 24).addBox(-1, 0, -1, 2, 5, 2), PartPose.offset(0, 7, -6));
		jaw.addOrReplaceChild("foot2", CubeListBuilder.create().texOffs(118, 24).addBox(-1, 0, -1, 2, 5, 2), PartPose.offset(5, 7, -6));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition silk_spinner() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(46, 0).addBox(-4.5F, -7, -5.5F, 9, 7, 9).texOffs(120, 0).addBox(-2.5F, -1, -5.5F, 1, 3, 1).texOffs(120, 0).addBox(1.5F, -1, -5.5F, 1, 3, 1), PartPose.offset(0, -1, 0));
		body.addOrReplaceChild("back", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -11, -5, 11, 11, 10).texOffs(86, 0).addBox(-3.5F, -13, -3, 7, 2, 6), PartPose.offset(0, -8, 0));
		PartDefinition leg_r0 = body.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(0, 21).addBox(-11, -1, -1, 11, 2, 2), PartPose.offsetAndRotation(-4, -6, -3, 0, 0.55F, 0.45F));
		leg_r0.addOrReplaceChild("shin_r0", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5F, 0, -0.5F, 1, 12, 1), PartPose.offsetAndRotation(-10.5F, 0, 0, 0, 0, -0.5F));
		PartDefinition leg_r1 = body.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(0, 21).addBox(-11, -1, -1, 11, 2, 2), PartPose.offsetAndRotation(-4, -6, 0, 0, 0, 0.45F));
		leg_r1.addOrReplaceChild("shin_r1", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5F, 0, -0.5F, 1, 12, 1), PartPose.offsetAndRotation(-10.5F, 0, 0, 0, 0, -0.5F));
		PartDefinition leg_r2 = body.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(0, 21).addBox(-11, -1, -1, 11, 2, 2), PartPose.offsetAndRotation(-4, -6, 3, 0, -0.55F, 0.45F));
		leg_r2.addOrReplaceChild("shin_r2", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5F, 0, -0.5F, 1, 12, 1), PartPose.offsetAndRotation(-10.5F, 0, 0, 0, 0, -0.5F));
		PartDefinition leg_l0 = body.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(0, 21).addBox(0, -1, -1, 11, 2, 2), PartPose.offsetAndRotation(4, -6, -3, 0, -0.55F, -0.45F));
		leg_l0.addOrReplaceChild("shin_l0", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5F, 0, -0.5F, 1, 12, 1), PartPose.offsetAndRotation(10.5F, 0, 0, 0, 0, 0.5F));
		PartDefinition leg_l1 = body.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(0, 21).addBox(0, -1, -1, 11, 2, 2), PartPose.offsetAndRotation(4, -6, 0, 0, -0, -0.45F));
		leg_l1.addOrReplaceChild("shin_l1", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5F, 0, -0.5F, 1, 12, 1), PartPose.offsetAndRotation(10.5F, 0, 0, 0, 0, 0.5F));
		PartDefinition leg_l2 = body.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(0, 21).addBox(0, -1, -1, 11, 2, 2), PartPose.offsetAndRotation(4, -6, 3, 0, 0.55F, -0.45F));
		leg_l2.addOrReplaceChild("shin_l2", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5F, 0, -0.5F, 1, 12, 1), PartPose.offsetAndRotation(10.5F, 0, 0, 0, 0, 0.5F));
		all.addOrReplaceChild("thread", CubeListBuilder.create().texOffs(42, 0).addBox(-0.5F, -16, -0.5F, 1, 16, 1), PartPose.offset(0, 0, 0));
		all.addOrReplaceChild("glint", CubeListBuilder.create().texOffs(112, 0).addBox(-1, -1, -1, 2, 2, 2), PartPose.offset(0, 0, 0));
		return LayerDefinition.create(mesh, 128, 32);
	}

	static LayerDefinition empty_husk() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		all.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(18, 36).addBox(-2.5F, 0, -2.5F, 5, 9, 5).texOffs(0, 52).addBox(-3, 8, -4.5F, 6, 3, 7), PartPose.offset(-3, -11, 0));
		all.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(18, 36).addBox(-2.5F, 0, -2.5F, 5, 9, 5).texOffs(0, 52).addBox(-3, 8, -4.5F, 6, 3, 7), PartPose.offset(3, -11, 0));
		PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(54, 0).addBox(-4.5F, -12, -2.5F, 9, 12, 5).texOffs(90, 36).addBox(-6, -3, -3.5F, 12, 3, 7).texOffs(90, 36).addBox(-6, -7, -3.5F, 12, 3, 7).texOffs(90, 36).addBox(-6, -12, -3.5F, 12, 3, 7).texOffs(116, 0).addBox(-1, -12, -4.5F, 2, 11, 1), PartPose.offset(0, -11, 0));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(82, 0).addBox(-4.5F, -8, -4, 9, 8, 8).texOffs(66, 36).addBox(-1, -10, -5, 2, 3, 10), PartPose.offset(0, -12, 0));
		head.addOrReplaceChild("head_4", CubeListBuilder.create().texOffs(38, 52).addBox(-1, -4, -1, 2, 8, 2), PartPose.offsetAndRotation(0, -12, -5, 0.45F, 0, 0));
		body.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(38, 36).addBox(-3.5F, -4, -4, 6, 5, 8).texOffs(0, 36).addBox(-2, -1, -2.5F, 4, 11, 5), PartPose.offset(-8, -10, 0));
		body.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(38, 36).addBox(-2.5F, -4, -4, 6, 5, 8).texOffs(0, 36).addBox(-2, -1, -2.5F, 4, 11, 5), PartPose.offset(8, -10, 0));
		body.addOrReplaceChild("shield", CubeListBuilder.create().texOffs(24, 0).addBox(-6.5F, -8, -1, 13, 20, 2).texOffs(8, 0).addBox(-3.5F, -10, -0.5F, 7, 24, 1), PartPose.offsetAndRotation(5, -5, -6, 0, -0.1F, 0));
		body.addOrReplaceChild("lance", CubeListBuilder.create().texOffs(0, 0).addBox(-1, -22, -1, 2, 34, 2).texOffs(26, 52).addBox(-2, -30, -1, 4, 8, 2).texOffs(46, 52).addBox(-1, -33, -1, 2, 3, 2), PartPose.offset(-9, -1, -4));
		return LayerDefinition.create(mesh, 128, 64);
	}
}
