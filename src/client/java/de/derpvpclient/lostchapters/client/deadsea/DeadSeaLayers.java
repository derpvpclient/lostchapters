package de.derpvpclient.lostchapters.client.deadsea;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Quader und UV-Felder der Wesen des toten Meers. Erzeugt von tools/deadsea-mobs.py, nicht von Hand ändern. */
final class DeadSeaLayers {
	private DeadSeaLayers() {}

	static LayerDefinition salt_ray() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7, -5, -10, 14, 5, 20).texOffs(114, 25).addBox(-6.5F, -8, -9, 3, 3, 4).texOffs(20, 42).addBox(-5.5F, -3, -14.5F, 3, 2, 5).texOffs(114, 25).addBox(3.5F, -8, -9, 3, 3, 4).texOffs(20, 42).addBox(2.5F, -3, -14.5F, 3, 2, 5), PartPose.offset(0, -8, 0));
		PartDefinition wing_r = body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(68, 0).addBox(-11, -1, -8, 11, 3, 16), PartPose.offset(-7, -3, -1));
		wing_r.addOrReplaceChild("tip_r", CubeListBuilder.create().texOffs(64, 25).addBox(-9, 0, -4, 9, 2, 10).texOffs(0, 42).addBox(-14, 0, -0.5F, 5, 2, 5), PartPose.offset(-11, 0, 0));
		PartDefinition wing_l = body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(68, 0).addBox(0, -1, -8, 11, 3, 16), PartPose.offset(7, -3, -1));
		wing_l.addOrReplaceChild("tip_l", CubeListBuilder.create().texOffs(64, 25).addBox(0, 0, -4, 9, 2, 10).texOffs(0, 42).addBox(9, 0, -0.5F, 5, 2, 5), PartPose.offset(11, 0, 0));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 25).addBox(-1.5F, -2, 0, 3, 3, 14), PartPose.offset(0, -3, 10));
		tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(34, 25).addBox(-1, -1, -0.5F, 2, 2, 13).texOffs(36, 42).addBox(-0.5F, -5, 1.5F, 1, 4, 3), PartPose.offset(0, 0, 14));
		body.addOrReplaceChild("body_7", CubeListBuilder.create().texOffs(102, 25).addBox(-1.5F, -3, -1.5F, 3, 6, 3), PartPose.offsetAndRotation(1, -7, 4, -0.2F, 0, -0.3F));
		body.addOrReplaceChild("body_8", CubeListBuilder.create().texOffs(44, 42).addBox(-1, -2, -1, 2, 4, 2), PartPose.offsetAndRotation(-3, -6, 6, -0.3F, 0, 0.25F));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition ammonite() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		PartDefinition foot = all.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(0, 36).addBox(-4.5F, -4, -10.5F, 9, 4, 17), PartPose.offset(0, 0, 0));
		PartDefinition head = foot.addOrReplaceChild("head", CubeListBuilder.create().texOffs(96, 0).addBox(-4, -6, -5.5F, 8, 6, 7), PartPose.offset(0, -3, -9));
		head.addOrReplaceChild("arm0", CubeListBuilder.create().texOffs(52, 36).addBox(-1, 0, -6.5F, 2, 2, 7), PartPose.offsetAndRotation(-3, -1, -5, 0.35F, 0, 0));
		head.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(52, 36).addBox(-1, 0, -6.5F, 2, 2, 7), PartPose.offsetAndRotation(-1, -1, -5, 0.35F, 0, 0));
		head.addOrReplaceChild("arm2", CubeListBuilder.create().texOffs(52, 36).addBox(-1, 0, -6.5F, 2, 2, 7), PartPose.offsetAndRotation(1, -1, -5, 0.35F, 0, 0));
		head.addOrReplaceChild("arm3", CubeListBuilder.create().texOffs(52, 36).addBox(-1, 0, -6.5F, 2, 2, 7), PartPose.offsetAndRotation(3, -1, -5, 0.35F, 0, 0));
		all.addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -18, -9, 8, 18, 18).texOffs(52, 0).addBox(-5, -15, -6, 10, 12, 12), PartPose.offset(0, -3, 2));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition saltling() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		all.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(48, 19).addBox(-1.5F, 0, -1.5F, 3, 4, 3), PartPose.offset(-4, -4, -3));
		all.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(48, 19).addBox(-1.5F, 0, -1.5F, 3, 4, 3), PartPose.offset(4, -4, -3));
		all.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(48, 19).addBox(-1.5F, 0, -1.5F, 3, 4, 3), PartPose.offset(-4, -4, 3));
		all.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(48, 19).addBox(-1.5F, 0, -1.5F, 3, 4, 3), PartPose.offset(4, -4, 3));
		PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.5F, -8, -5.5F, 13, 8, 11), PartPose.offset(0, -3, 0));
		body.addOrReplaceChild("body_5", CubeListBuilder.create().texOffs(0, 19).addBox(-2, -5, -2, 4, 10, 4), PartPose.offsetAndRotation(-4, -12, 1, -0.1F, 0, -0.3F));
		body.addOrReplaceChild("body_6", CubeListBuilder.create().texOffs(48, 0).addBox(-2, -7.5F, -2, 4, 15, 4), PartPose.offsetAndRotation(0, -14.5F, 2, -0.02F, 0, 0));
		body.addOrReplaceChild("body_7", CubeListBuilder.create().texOffs(0, 19).addBox(-2, -5, -2, 4, 10, 4), PartPose.offsetAndRotation(4, -12, 0, 0.06F, 0, 0.3F));
		body.addOrReplaceChild("body_8", CubeListBuilder.create().texOffs(16, 19).addBox(-2, -3.5F, -2, 4, 7, 4), PartPose.offsetAndRotation(2, -10.5F, -3, 0.14F, 0, 0.15F));
		body.addOrReplaceChild("body_9", CubeListBuilder.create().texOffs(32, 19).addBox(-2, -3, -2, 4, 6, 4), PartPose.offsetAndRotation(-3, -10, -3, 0.22F, 0, -0.2F));
		body.addOrReplaceChild("face", CubeListBuilder.create().texOffs(0, 33).addBox(-4.5F, -7, -5.7F, 9, 5, 1), PartPose.offset(0, 0, 0));
		return LayerDefinition.create(mesh, 64, 64);
	}

	static LayerDefinition pickled_piglin() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		all.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(0, 19).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-2, -12, 0));
		all.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(0, 19).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(2, -12, 0));
		PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(40, 0).addBox(-4, -12, -2, 8, 12, 4).texOffs(10, 46).addBox(-5.5F, -13, -2.5F, 9, 3, 5), PartPose.offset(0, -12, 0));
		body.addOrReplaceChild("body_3", CubeListBuilder.create().texOffs(56, 35).addBox(-1, -2.5F, -1, 2, 5, 2), PartPose.offsetAndRotation(-2.915F, -13.5F, 0.928F, 0.24F, 0, -0.07F));
		body.addOrReplaceChild("body_4", CubeListBuilder.create().texOffs(38, 46).addBox(-1, -2.5F, -1, 2, 5, 2), PartPose.offsetAndRotation(-4.8F, -13.5F, -0.056F, 0.02F, 0, -0.03F));
		body.addOrReplaceChild("body_5", CubeListBuilder.create().texOffs(0, 55).addBox(-1, -1.5F, -1, 2, 3, 2), PartPose.offsetAndRotation(-3.012F, -12.5F, -0.304F, -0.05F, 0, 0.06F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(4, 0).addBox(-5, -8, -4, 10, 8, 8).texOffs(54, 46).addBox(-2, -4, -5, 4, 4, 1).texOffs(0, 35).addBox(-5.5F, -9, -4.5F, 11, 2, 9).texOffs(14, 55).addBox(-3, -2, -5.7F, 1, 2, 1).texOffs(14, 55).addBox(2, -2, -5.7F, 1, 2, 1), PartPose.offset(0, -12, 0));
		head.addOrReplaceChild("head_7", CubeListBuilder.create().texOffs(46, 46).addBox(-1, -2, -1, 2, 4, 2), PartPose.offsetAndRotation(1.434F, -9, 1.218F, -0.36F, 0, 0.13F));
		head.addOrReplaceChild("head_8", CubeListBuilder.create().texOffs(48, 35).addBox(-1, -3.5F, -1, 2, 7, 2), PartPose.offsetAndRotation(3.03F, -10.5F, 1.987F, 0.21F, 0, -0.23F));
		head.addOrReplaceChild("head_9", CubeListBuilder.create().texOffs(56, 19).addBox(-1, -4, -1, 2, 8, 2), PartPose.offsetAndRotation(-0.77F, -11, -0.426F, -0.25F, 0, 0.27F));
		head.addOrReplaceChild("head_10", CubeListBuilder.create().texOffs(40, 35).addBox(-1, -3.5F, -1, 2, 7, 2), PartPose.offsetAndRotation(-0.362F, -10.5F, 2.68F, 0.08F, 0, 0.27F));
		head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(0, 46).addBox(-1, 0, -2, 1, 5, 4), PartPose.offsetAndRotation(-5, -6, 0, 0, 0, 0.5F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(16, 19).addBox(-2, -2, -2, 4, 12, 4), PartPose.offset(-6, -10, 0));
		head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(0, 46).addBox(0, 0, -2, 1, 5, 4), PartPose.offsetAndRotation(5, -6, 0, 0, 0, -0.5F));
		body.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(16, 19).addBox(-2, -2, -2, 4, 12, 4), PartPose.offset(6, -10, 0));
		arm_r.addOrReplaceChild("pick", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -14, -0.5F, 1, 18, 1).texOffs(32, 19).addBox(-0.5F, -15, -5.5F, 1, 2, 11).texOffs(8, 55).addBox(-0.5F, -13, -6.5F, 1, 2, 2).texOffs(8, 55).addBox(-0.5F, -13, 4.5F, 1, 2, 2), PartPose.offsetAndRotation(0, 9, -1, 1.5F, 0, 0));
		return LayerDefinition.create(mesh, 64, 64);
	}

	static LayerDefinition reef_moray() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		all.addOrReplaceChild("rock0", CubeListBuilder.create().texOffs(30, 42).addBox(-3.5F, -4, -4, 7, 6, 8), PartPose.offset(12, 0, -0));
		all.addOrReplaceChild("rock1", CubeListBuilder.create().texOffs(60, 42).addBox(-3.5F, -3, -4, 7, 5, 8), PartPose.offsetAndRotation(9.193F, 0, -7.713F, 0, -0.7F, 0));
		all.addOrReplaceChild("rock2", CubeListBuilder.create().texOffs(90, 0).addBox(-3.5F, -7, -4, 7, 9, 8), PartPose.offsetAndRotation(2.084F, 0, -11.818F, 0, -1.4F, 0));
		all.addOrReplaceChild("rock3", CubeListBuilder.create().texOffs(0, 42).addBox(-3.5F, -5, -4, 7, 7, 8), PartPose.offsetAndRotation(-6, 0, -10.392F, 0, -2.09F, 0));
		all.addOrReplaceChild("rock4", CubeListBuilder.create().texOffs(60, 42).addBox(-3.5F, -3, -4, 7, 5, 8), PartPose.offsetAndRotation(-11.276F, 0, -4.104F, 0, -2.79F, 0));
		all.addOrReplaceChild("rock5", CubeListBuilder.create().texOffs(60, 42).addBox(-3.5F, -3, -4, 7, 5, 8), PartPose.offsetAndRotation(-11.276F, 0, 4.104F, 0, -3.49F, 0));
		all.addOrReplaceChild("rock6", CubeListBuilder.create().texOffs(0, 42).addBox(-3.5F, -5, -4, 7, 7, 8), PartPose.offsetAndRotation(-6, 0, 10.392F, 0, -4.19F, 0));
		all.addOrReplaceChild("rock7", CubeListBuilder.create().texOffs(60, 42).addBox(-3.5F, -3, -4, 7, 5, 8), PartPose.offsetAndRotation(2.084F, 0, 11.818F, 0, -4.89F, 0));
		all.addOrReplaceChild("rock8", CubeListBuilder.create().texOffs(0, 42).addBox(-3.5F, -5, -4, 7, 7, 8), PartPose.offsetAndRotation(9.193F, 0, 7.713F, 0, -5.59F, 0));
		all.addOrReplaceChild("hole", CubeListBuilder.create().texOffs(50, 23).addBox(-8, -1, -8, 16, 1, 16), PartPose.offset(0, 0, 0));
		PartDefinition neck = all.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
		PartDefinition seg0 = neck.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(54, 0).addBox(-4.5F, -11, -4.5F, 9, 11, 9).texOffs(114, 23).addBox(-0.5F, -11, 4, 1, 11, 4), PartPose.offset(0, 0, 0));
		PartDefinition seg1 = seg0.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(54, 0).addBox(-4.5F, -11, -4.5F, 9, 11, 9).texOffs(114, 23).addBox(-0.5F, -11, 4, 1, 11, 4), PartPose.offset(0, -10, 0));
		PartDefinition seg2 = seg1.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(54, 0).addBox(-4.5F, -11, -4.5F, 9, 11, 9).texOffs(114, 23).addBox(-0.5F, -11, 4, 1, 11, 4), PartPose.offset(0, -10, 0));
		PartDefinition seg3 = seg2.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(54, 0).addBox(-4.5F, -11, -4.5F, 9, 11, 9).texOffs(114, 23).addBox(-0.5F, -11, 4, 1, 11, 4), PartPose.offset(0, -10, 0));
		PartDefinition head = seg3.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -6, -13.5F, 10, 6, 17).texOffs(120, 0).addBox(-4.5F, -1, -4.5F, 1, 3, 1).texOffs(120, 0).addBox(-4.5F, -1, -8.5F, 1, 3, 1).texOffs(120, 0).addBox(-4.5F, -1, -12.5F, 1, 3, 1).texOffs(120, 0).addBox(3.5F, -1, -4.5F, 1, 3, 1).texOffs(120, 0).addBox(3.5F, -1, -8.5F, 1, 3, 1).texOffs(120, 0).addBox(3.5F, -1, -12.5F, 1, 3, 1), PartPose.offset(0, -11, 0));
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 23).addBox(-4.5F, 0, -14, 9, 3, 16).texOffs(124, 0).addBox(-4, -2, -7.5F, 1, 2, 1).texOffs(124, 0).addBox(-4, -2, -10.5F, 1, 2, 1).texOffs(124, 0).addBox(-4, -2, -13.5F, 1, 2, 1).texOffs(124, 0).addBox(3, -2, -7.5F, 1, 2, 1).texOffs(124, 0).addBox(3, -2, -10.5F, 1, 2, 1).texOffs(124, 0).addBox(3, -2, -13.5F, 1, 2, 1), PartPose.offset(0, 0, 1));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition leviathan() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		PartDefinition root = all.addOrReplaceChild("root", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 80).addBox(-22, -20, -38, 44, 20, 38).texOffs(0, 180).addBox(-23, -23, -23, 46, 6, 28).texOffs(0, 138).addBox(-16, -15, -65, 32, 14, 28).texOffs(148, 180).addBox(-11, -11, -86, 22, 9, 22).texOffs(236, 336).addBox(-16.5F, -2, -43.5F, 3, 6, 3).texOffs(236, 336).addBox(13.5F, -2, -43.5F, 3, 6, 3).texOffs(236, 336).addBox(-15.7F, -2, -50.5F, 3, 6, 3).texOffs(236, 336).addBox(12.7F, -2, -50.5F, 3, 6, 3).texOffs(236, 336).addBox(-14.9F, -2, -57.5F, 3, 6, 3).texOffs(236, 336).addBox(11.9F, -2, -57.5F, 3, 6, 3).texOffs(236, 336).addBox(-14.1F, -2, -64.5F, 3, 6, 3).texOffs(236, 336).addBox(11.1F, -2, -64.5F, 3, 6, 3).texOffs(236, 336).addBox(-13.3F, -2, -71.5F, 3, 6, 3).texOffs(236, 336).addBox(10.3F, -2, -71.5F, 3, 6, 3).texOffs(236, 336).addBox(-12.5F, -2, -78.5F, 3, 6, 3).texOffs(236, 336).addBox(9.5F, -2, -78.5F, 3, 6, 3).texOffs(236, 336).addBox(-11.7F, -2, -85.5F, 3, 6, 3).texOffs(236, 336).addBox(8.7F, -2, -85.5F, 3, 6, 3), PartPose.offset(0, 0, 0));
		head.addOrReplaceChild("head_2", CubeListBuilder.create().texOffs(204, 138).addBox(-4, -11, -4, 8, 22, 8), PartPose.offsetAndRotation(-11.319F, -32, -0.308F, 0.07F, 0, -0.1F));
		head.addOrReplaceChild("head_3", CubeListBuilder.create().texOffs(0, 214).addBox(-3.5F, -8.5F, -3.5F, 7, 17, 7), PartPose.offsetAndRotation(-11.858F, -29.5F, -6.636F, -0.36F, 0, 0.2F));
		head.addOrReplaceChild("head_4", CubeListBuilder.create().texOffs(132, 214).addBox(-4, -7.5F, -4, 8, 15, 8), PartPose.offsetAndRotation(-1.977F, -28.5F, -3.982F, -0.17F, 0, 0.18F));
		head.addOrReplaceChild("head_5", CubeListBuilder.create().texOffs(198, 301).addBox(-3.5F, -4.5F, -3.5F, 7, 9, 7), PartPose.offsetAndRotation(-13.124F, -25.5F, -2.976F, 0.07F, 0, -0.31F));
		head.addOrReplaceChild("head_6", CubeListBuilder.create().texOffs(0, 238).addBox(-4, -7, -4, 8, 14, 8), PartPose.offsetAndRotation(-8.434F, -28, -7.855F, -0.33F, 0, 0.29F));
		head.addOrReplaceChild("head_7", CubeListBuilder.create().texOffs(68, 214).addBox(-2, -10, -2, 4, 20, 4), PartPose.offsetAndRotation(-4.381F, -31, -14.06F, 0.07F, 0, -0.21F));
		head.addOrReplaceChild("head_8", CubeListBuilder.create().texOffs(122, 260).addBox(-2.5F, -8, -2.5F, 5, 16, 5), PartPose.offsetAndRotation(6.988F, -28, -21.293F, 0.05F, 0, -0.27F));
		head.addOrReplaceChild("head_9", CubeListBuilder.create().texOffs(134, 320).addBox(-2.5F, -4.5F, -2.5F, 5, 9, 5), PartPose.offsetAndRotation(11.885F, -24.5F, -19.095F, -0.18F, 0, 0.17F));
		head.addOrReplaceChild("head_10", CubeListBuilder.create().texOffs(54, 301).addBox(-3, -6, -3, 6, 12, 6), PartPose.offsetAndRotation(12.858F, -26, -14.157F, 0.15F, 0, -0.15F));
		head.addOrReplaceChild("head_11", CubeListBuilder.create().texOffs(114, 320).addBox(-2.5F, -4.5F, -2.5F, 5, 9, 5), PartPose.offsetAndRotation(14.023F, -24.5F, -17.283F, -0.3F, 0, -0.14F));
		PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(236, 336).addBox(-17.5F, -4, -25.5F, 3, 6, 3).texOffs(236, 336).addBox(-16.5F, -4, -33.5F, 3, 6, 3).texOffs(236, 336).addBox(-15.5F, -4, -41.5F, 3, 6, 3).texOffs(236, 336).addBox(-14.5F, -4, -49.5F, 3, 6, 3).texOffs(236, 336).addBox(-13.5F, -4, -57.5F, 3, 6, 3).texOffs(236, 336).addBox(-12.5F, -4, -65.5F, 3, 6, 3).texOffs(236, 336).addBox(-11.5F, -4, -73.5F, 3, 6, 3).texOffs(236, 336).addBox(14.5F, -4, -25.5F, 3, 6, 3).texOffs(236, 336).addBox(13.5F, -4, -33.5F, 3, 6, 3).texOffs(236, 336).addBox(12.5F, -4, -41.5F, 3, 6, 3).texOffs(236, 336).addBox(11.5F, -4, -49.5F, 3, 6, 3).texOffs(236, 336).addBox(10.5F, -4, -57.5F, 3, 6, 3).texOffs(236, 336).addBox(9.5F, -4, -65.5F, 3, 6, 3).texOffs(236, 336).addBox(8.5F, -4, -73.5F, 3, 6, 3).texOffs(42, 281).addBox(-14, 2, -80, 28, 7, 12), PartPose.offsetAndRotation(0, -1, -4, 0.2F, 0, 0));
		jaw.addOrReplaceChild("jaw_13", CubeListBuilder.create().texOffs(0, 0).addBox(-3, -4, -36, 6, 8, 72), PartPose.offsetAndRotation(-16, 5, -35, 0, -0.09F, 0));
		jaw.addOrReplaceChild("jaw_14", CubeListBuilder.create().texOffs(0, 0).addBox(-3, -4, -36, 6, 8, 72), PartPose.offsetAndRotation(16, 5, -35, 0, 0.09F, 0));
		PartDefinition spine0 = root.addOrReplaceChild("spine0", CubeListBuilder.create().texOffs(84, 214).addBox(-6.5F, -17, 1.5F, 13, 12, 11).texOffs(20, 281).addBox(-2, -30, 3.5F, 4, 13, 7).texOffs(184, 138).addBox(-24.5F, -6, 4.5F, 5, 26, 5).texOffs(184, 138).addBox(19.5F, -6, 4.5F, 5, 26, 5).texOffs(84, 214).addBox(-6.5F, -17, 16.5F, 13, 12, 11).texOffs(20, 281).addBox(-2, -30, 18.5F, 4, 13, 7).texOffs(184, 138).addBox(-24.5F, -6, 19.5F, 5, 26, 5).texOffs(184, 138).addBox(19.5F, -6, 19.5F, 5, 26, 5).texOffs(84, 214).addBox(-6.5F, -17, 31.5F, 13, 12, 11).texOffs(20, 281).addBox(-2, -30, 33.5F, 4, 13, 7).texOffs(184, 138).addBox(-24.5F, -6, 34.5F, 5, 26, 5).texOffs(184, 138).addBox(19.5F, -6, 34.5F, 5, 26, 5).texOffs(84, 214).addBox(-6.5F, -17, 46.5F, 13, 12, 11).texOffs(20, 281).addBox(-2, -30, 48.5F, 4, 13, 7).texOffs(184, 138).addBox(-24.5F, -6, 49.5F, 5, 26, 5).texOffs(184, 138).addBox(19.5F, -6, 49.5F, 5, 26, 5), PartPose.offset(0, 0, 4));
		spine0.addOrReplaceChild("spine0_16", CubeListBuilder.create().texOffs(56, 336).addBox(-9.5F, -2.5F, -2.5F, 19, 5, 5), PartPose.offsetAndRotation(-12, -9.5F, 7, 0, 0, -0.35F));
		spine0.addOrReplaceChild("spine0_17", CubeListBuilder.create().texOffs(222, 260).addBox(-2.5F, -7.5F, -2.5F, 5, 15, 5), PartPose.offsetAndRotation(-17, 24.5F, 7, 0, 0, -0.7F));
		spine0.addOrReplaceChild("spine0_18", CubeListBuilder.create().texOffs(56, 336).addBox(-9.5F, -2.5F, -2.5F, 19, 5, 5), PartPose.offsetAndRotation(12, -9.5F, 7, 0, 0, 0.35F));
		spine0.addOrReplaceChild("spine0_19", CubeListBuilder.create().texOffs(222, 260).addBox(-2.5F, -7.5F, -2.5F, 5, 15, 5), PartPose.offsetAndRotation(17, 24.5F, 7, 0, 0, 0.7F));
		spine0.addOrReplaceChild("spine0_20", CubeListBuilder.create().texOffs(56, 336).addBox(-9.5F, -2.5F, -2.5F, 19, 5, 5), PartPose.offsetAndRotation(-12, -9.5F, 22, 0, 0, -0.35F));
		spine0.addOrReplaceChild("spine0_21", CubeListBuilder.create().texOffs(222, 260).addBox(-2.5F, -7.5F, -2.5F, 5, 15, 5), PartPose.offsetAndRotation(-17, 24.5F, 22, 0, 0, -0.7F));
		spine0.addOrReplaceChild("spine0_22", CubeListBuilder.create().texOffs(56, 336).addBox(-9.5F, -2.5F, -2.5F, 19, 5, 5), PartPose.offsetAndRotation(12, -9.5F, 22, 0, 0, 0.35F));
		spine0.addOrReplaceChild("spine0_23", CubeListBuilder.create().texOffs(222, 260).addBox(-2.5F, -7.5F, -2.5F, 5, 15, 5), PartPose.offsetAndRotation(17, 24.5F, 22, 0, 0, 0.7F));
		spine0.addOrReplaceChild("spine0_24", CubeListBuilder.create().texOffs(56, 336).addBox(-9.5F, -2.5F, -2.5F, 19, 5, 5), PartPose.offsetAndRotation(-12, -9.5F, 37, 0, 0, -0.35F));
		spine0.addOrReplaceChild("spine0_25", CubeListBuilder.create().texOffs(222, 260).addBox(-2.5F, -7.5F, -2.5F, 5, 15, 5), PartPose.offsetAndRotation(-17, 24.5F, 37, 0, 0, -0.7F));
		spine0.addOrReplaceChild("spine0_26", CubeListBuilder.create().texOffs(56, 336).addBox(-9.5F, -2.5F, -2.5F, 19, 5, 5), PartPose.offsetAndRotation(12, -9.5F, 37, 0, 0, 0.35F));
		spine0.addOrReplaceChild("spine0_27", CubeListBuilder.create().texOffs(222, 260).addBox(-2.5F, -7.5F, -2.5F, 5, 15, 5), PartPose.offsetAndRotation(17, 24.5F, 37, 0, 0, 0.7F));
		spine0.addOrReplaceChild("spine0_28", CubeListBuilder.create().texOffs(56, 336).addBox(-9.5F, -2.5F, -2.5F, 19, 5, 5), PartPose.offsetAndRotation(-12, -9.5F, 52, 0, 0, -0.35F));
		spine0.addOrReplaceChild("spine0_29", CubeListBuilder.create().texOffs(222, 260).addBox(-2.5F, -7.5F, -2.5F, 5, 15, 5), PartPose.offsetAndRotation(-17, 24.5F, 52, 0, 0, -0.7F));
		spine0.addOrReplaceChild("spine0_30", CubeListBuilder.create().texOffs(56, 336).addBox(-9.5F, -2.5F, -2.5F, 19, 5, 5), PartPose.offsetAndRotation(12, -9.5F, 52, 0, 0, 0.35F));
		spine0.addOrReplaceChild("spine0_31", CubeListBuilder.create().texOffs(222, 260).addBox(-2.5F, -7.5F, -2.5F, 5, 15, 5), PartPose.offsetAndRotation(17, 24.5F, 52, 0, 0, 0.7F));
		PartDefinition spine1 = spine0.addOrReplaceChild("spine1", CubeListBuilder.create().texOffs(184, 214).addBox(-6, -16, 1.5F, 12, 11, 11).texOffs(230, 281).addBox(-2, -28, 3.5F, 4, 12, 7).texOffs(236, 138).addBox(-22.3F, -6, 4.5F, 5, 23, 5).texOffs(236, 138).addBox(17.3F, -6, 4.5F, 5, 23, 5).texOffs(206, 238).addBox(-5, -15, 16.5F, 10, 10, 11).texOffs(176, 301).addBox(-2, -25, 18.5F, 4, 10, 7).texOffs(236, 180).addBox(-20.1F, -6, 19.5F, 5, 21, 5).texOffs(236, 180).addBox(15.1F, -6, 19.5F, 5, 21, 5).texOffs(122, 281).addBox(-4.5F, -13, 31.5F, 9, 8, 11).texOffs(226, 301).addBox(-2, -22, 33.5F, 4, 9, 7).texOffs(164, 214).addBox(-17.9F, -6, 34.5F, 5, 18, 5).texOffs(164, 214).addBox(12.9F, -6, 34.5F, 5, 18, 5), PartPose.offset(0, 0, 60));
		spine1.addOrReplaceChild("spine1_33", CubeListBuilder.create().texOffs(104, 336).addBox(-8.5F, -2.5F, -2.5F, 17, 5, 5), PartPose.offsetAndRotation(-10.8F, -9.5F, 7, 0, 0, -0.35F));
		spine1.addOrReplaceChild("spine1_34", CubeListBuilder.create().texOffs(210, 281).addBox(-2.5F, -7, -2.5F, 5, 14, 5), PartPose.offsetAndRotation(-15.3F, 21, 7, 0, 0, -0.7F));
		spine1.addOrReplaceChild("spine1_35", CubeListBuilder.create().texOffs(104, 336).addBox(-8.5F, -2.5F, -2.5F, 17, 5, 5), PartPose.offsetAndRotation(10.8F, -9.5F, 7, 0, 0, 0.35F));
		spine1.addOrReplaceChild("spine1_36", CubeListBuilder.create().texOffs(210, 281).addBox(-2.5F, -7, -2.5F, 5, 14, 5), PartPose.offsetAndRotation(15.3F, 21, 7, 0, 0, 0.7F));
		spine1.addOrReplaceChild("spine1_37", CubeListBuilder.create().texOffs(148, 336).addBox(-7.5F, -2.5F, -2.5F, 15, 5, 5), PartPose.offsetAndRotation(-9.6F, -9.5F, 22, 0, 0, -0.35F));
		spine1.addOrReplaceChild("spine1_38", CubeListBuilder.create().texOffs(156, 301).addBox(-2.5F, -6, -2.5F, 5, 12, 5), PartPose.offsetAndRotation(-13.6F, 19, 22, 0, 0, -0.7F));
		spine1.addOrReplaceChild("spine1_39", CubeListBuilder.create().texOffs(148, 336).addBox(-7.5F, -2.5F, -2.5F, 15, 5, 5), PartPose.offsetAndRotation(9.6F, -9.5F, 22, 0, 0, 0.35F));
		spine1.addOrReplaceChild("spine1_40", CubeListBuilder.create().texOffs(156, 301).addBox(-2.5F, -6, -2.5F, 5, 12, 5), PartPose.offsetAndRotation(13.6F, 19, 22, 0, 0, 0.7F));
		spine1.addOrReplaceChild("spine1_41", CubeListBuilder.create().texOffs(188, 336).addBox(-6.5F, -2.5F, -2.5F, 13, 5, 5), PartPose.offsetAndRotation(-8.4F, -9.5F, 37, 0, 0, -0.35F));
		spine1.addOrReplaceChild("spine1_42", CubeListBuilder.create().texOffs(56, 320).addBox(-2.5F, -5, -2.5F, 5, 10, 5), PartPose.offsetAndRotation(-11.9F, 15, 37, 0, 0, -0.7F));
		spine1.addOrReplaceChild("spine1_43", CubeListBuilder.create().texOffs(188, 336).addBox(-6.5F, -2.5F, -2.5F, 13, 5, 5), PartPose.offsetAndRotation(8.4F, -9.5F, 37, 0, 0, 0.35F));
		spine1.addOrReplaceChild("spine1_44", CubeListBuilder.create().texOffs(56, 320).addBox(-2.5F, -5, -2.5F, 5, 10, 5), PartPose.offsetAndRotation(11.9F, 15, 37, 0, 0, 0.7F));
		PartDefinition spine2 = spine1.addOrReplaceChild("spine2", CubeListBuilder.create().texOffs(16, 301).addBox(-4, -12, 1.5F, 8, 7, 11).texOffs(92, 320).addBox(-2, -20, 3.5F, 4, 8, 7).texOffs(122, 301).addBox(-3, -11, 16.5F, 6, 6, 11).texOffs(174, 320).addBox(-2, -17, 18.5F, 4, 6, 7).texOffs(0, 320).addBox(-2.5F, -10, 31.5F, 5, 5, 11).texOffs(224, 320).addBox(-2, -15, 33.5F, 4, 5, 7), PartPose.offset(0, 0, 45));
		spine0.addOrReplaceChild("core", CubeListBuilder.create().texOffs(164, 80).addBox(-10, -14, -13, 20, 14, 26).texOffs(120, 138).addBox(-7, -16, -9, 14, 18, 18), PartPose.offset(0, 14, 34));
		PartDefinition crust0 = spine0.addOrReplaceChild("crust0", CubeListBuilder.create().texOffs(32, 238).addBox(-16, -22, 0.5F, 32, 6, 15).texOffs(32, 238).addBox(-16, -22, 20.5F, 32, 6, 15).texOffs(32, 238).addBox(-16, -22, 40.5F, 32, 6, 15), PartPose.offset(0, 0, 0));
		crust0.addOrReplaceChild("crust0_48", CubeListBuilder.create().texOffs(94, 301).addBox(-3.5F, -5, -3.5F, 7, 10, 7), PartPose.offsetAndRotation(-2.09F, -25, 9.71F, 0.19F, 0, 0.38F));
		crust0.addOrReplaceChild("crust0_49", CubeListBuilder.create().texOffs(48, 214).addBox(-2.5F, -9.5F, -2.5F, 5, 19, 5), PartPose.offsetAndRotation(-1.589F, -29.5F, 10.624F, -0.33F, 0, 0.02F));
		crust0.addOrReplaceChild("crust0_50", CubeListBuilder.create().texOffs(142, 260).addBox(-2, -8.5F, -2, 4, 17, 4), PartPose.offsetAndRotation(-5.796F, -28.5F, 7.524F, 0, 0, 0.21F));
		crust0.addOrReplaceChild("crust0_51", CubeListBuilder.create().texOffs(154, 320).addBox(-2.5F, -4, -2.5F, 5, 8, 5), PartPose.offsetAndRotation(0.977F, -24, 3.773F, 0.05F, 0, -0.28F));
		crust0.addOrReplaceChild("crust0_52", CubeListBuilder.create().texOffs(0, 301).addBox(-2, -7.5F, -2, 4, 15, 4), PartPose.offsetAndRotation(7.272F, -27.5F, 31.434F, -0.38F, 0, -0.18F));
		crust0.addOrReplaceChild("crust0_53", CubeListBuilder.create().texOffs(0, 281).addBox(-2.5F, -7.5F, -2.5F, 5, 15, 5), PartPose.offsetAndRotation(-0.771F, -27.5F, 26.213F, 0.22F, 0, -0.22F));
		crust0.addOrReplaceChild("crust0_54", CubeListBuilder.create().texOffs(32, 320).addBox(-3, -4.5F, -3, 6, 9, 6), PartPose.offsetAndRotation(-2.57F, -24.5F, 31.936F, 0.23F, 0, 0.26F));
		crust0.addOrReplaceChild("crust0_55", CubeListBuilder.create().texOffs(162, 281).addBox(-3, -6.5F, -3, 6, 13, 6), PartPose.offsetAndRotation(6.688F, -26.5F, 34.04F, 0.29F, 0, -0.05F));
		crust0.addOrReplaceChild("crust0_56", CubeListBuilder.create().texOffs(28, 214).addBox(-2.5F, -9.5F, -2.5F, 5, 19, 5), PartPose.offsetAndRotation(8.202F, -29.5F, 41.166F, -0.28F, 0, 0.05F));
		crust0.addOrReplaceChild("crust0_57", CubeListBuilder.create().texOffs(186, 281).addBox(-3, -6.5F, -3, 6, 13, 6), PartPose.offsetAndRotation(6.016F, -26.5F, 44.768F, -0.01F, 0, 0.35F));
		crust0.addOrReplaceChild("crust0_58", CubeListBuilder.create().texOffs(94, 260).addBox(-3.5F, -7, -3.5F, 7, 14, 7), PartPose.offsetAndRotation(1.809F, -27, 41.668F, 0.18F, 0, 0.03F));
		crust0.addOrReplaceChild("crust0_59", CubeListBuilder.create().texOffs(66, 260).addBox(-3.5F, -7, -3.5F, 7, 14, 7), PartPose.offsetAndRotation(4.931F, -27, 49.629F, -0.28F, 0, 0.04F));
		PartDefinition crust1 = spine1.addOrReplaceChild("crust1", CubeListBuilder.create().texOffs(126, 238).addBox(-12.5F, -18.92F, 0.5F, 25, 6, 15).texOffs(126, 238).addBox(-12.5F, -18.92F, 20.5F, 25, 6, 15), PartPose.offset(0, 0, 0));
		crust1.addOrReplaceChild("crust1_61", CubeListBuilder.create().texOffs(78, 301).addBox(-2, -7, -2, 4, 14, 4), PartPose.offsetAndRotation(-1.706F, -22.6F, 11.43F, -0.23F, 0, 0.29F));
		crust1.addOrReplaceChild("crust1_62", CubeListBuilder.create().texOffs(32, 336).addBox(-1.5F, -4.5F, -1.5F, 3, 9, 3), PartPose.offsetAndRotation(-0.94F, -20.1F, 8.702F, -0.34F, 0, -0.17F));
		crust1.addOrReplaceChild("crust1_63", CubeListBuilder.create().texOffs(212, 320).addBox(-1.5F, -5, -1.5F, 3, 10, 3), PartPose.offsetAndRotation(1.85F, -20.6F, 8.974F, 0.08F, 0, 0.22F));
		crust1.addOrReplaceChild("crust1_64", CubeListBuilder.create().texOffs(44, 336).addBox(-1.5F, -4, -1.5F, 3, 8, 3), PartPose.offsetAndRotation(4.878F, -19.6F, 10.615F, -0.36F, 0, -0.2F));
		crust1.addOrReplaceChild("crust1_65", CubeListBuilder.create().texOffs(230, 214).addBox(-2.5F, -8.5F, -2.5F, 5, 17, 5), PartPose.offsetAndRotation(0.925F, -24.1F, 23.421F, -0.13F, 0, -0.28F));
		crust1.addOrReplaceChild("crust1_66", CubeListBuilder.create().texOffs(16, 336).addBox(-2, -4, -2, 4, 8, 4), PartPose.offsetAndRotation(0.565F, -19.6F, 24.727F, 0.23F, 0, -0.4F));
		crust1.addOrReplaceChild("crust1_67", CubeListBuilder.create().texOffs(242, 260).addBox(-1.5F, -6.5F, -1.5F, 3, 13, 3), PartPose.offsetAndRotation(1.476F, -22.1F, 32.197F, 0.03F, 0, -0.01F));
		crust1.addOrReplaceChild("crust1_68", CubeListBuilder.create().texOffs(196, 320).addBox(-2, -4.5F, -2, 4, 9, 4), PartPose.offsetAndRotation(-0.282F, -20.1F, 27.174F, -0.13F, 0, -0.11F));
		PartDefinition crust2 = spine2.addOrReplaceChild("crust2", CubeListBuilder.create().texOffs(0, 260).addBox(-9, -15.84F, 0.5F, 18, 6, 15).texOffs(0, 260).addBox(-9, -15.84F, 20.5F, 18, 6, 15), PartPose.offset(0, 0, 0));
		crust2.addOrReplaceChild("crust2_70", CubeListBuilder.create().texOffs(0, 336).addBox(-2, -4, -2, 4, 8, 4), PartPose.offsetAndRotation(-3.923F, -15.2F, 11.272F, 0.02F, 0, 0.37F));
		crust2.addOrReplaceChild("crust2_71", CubeListBuilder.create().texOffs(76, 320).addBox(-2, -5.5F, -2, 4, 11, 4), PartPose.offsetAndRotation(-7.191F, -16.7F, 7.155F, 0.08F, 0, 0.25F));
		crust2.addOrReplaceChild("crust2_72", CubeListBuilder.create().texOffs(224, 336).addBox(-1.5F, -3.5F, -1.5F, 3, 7, 3), PartPose.offsetAndRotation(-5.572F, -14.7F, 9.621F, -0.12F, 0, 0.14F));
		crust2.addOrReplaceChild("crust2_73", CubeListBuilder.create().texOffs(210, 348).addBox(-1.5F, -2.5F, -1.5F, 3, 5, 3), PartPose.offsetAndRotation(-5.867F, -13.7F, 9.878F, -0.18F, 0, -0.26F));
		crust2.addOrReplaceChild("crust2_74", CubeListBuilder.create().texOffs(248, 238).addBox(-1, -5.5F, -1, 2, 11, 2), PartPose.offsetAndRotation(0.563F, -16.7F, 24.173F, 0.25F, 0, 0.12F));
		crust2.addOrReplaceChild("crust2_75", CubeListBuilder.create().texOffs(246, 320).addBox(-1, -4, -1, 2, 8, 2), PartPose.offsetAndRotation(0.574F, -15.2F, 24.685F, -0.17F, 0, 0.01F));
		crust2.addOrReplaceChild("crust2_76", CubeListBuilder.create().texOffs(246, 320).addBox(-1, -4, -1, 2, 8, 2), PartPose.offsetAndRotation(3.542F, -15.2F, 29.082F, 0.11F, 0, -0.11F));
		crust2.addOrReplaceChild("crust2_77", CubeListBuilder.create().texOffs(248, 301).addBox(-1, -4, -1, 2, 8, 2), PartPose.offsetAndRotation(-1.382F, -15.2F, 27.564F, 0.06F, 0, -0.03F));
		spine0.addOrReplaceChild("crust_side", CubeListBuilder.create().texOffs(156, 0).addBox(-28, -2, 10, 6, 24, 44).texOffs(156, 0).addBox(22, -2, 10, 6, 24, 44), PartPose.offset(0, 0, 0));
		PartDefinition fin_r = spine0.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(158, 260).addBox(-18, -4, -6, 20, 8, 12), PartPose.offsetAndRotation(-24, 10, 12, 0, 0, -0.35F));
		fin_r.addOrReplaceChild("fin_r_80", CubeListBuilder.create().texOffs(74, 348).addBox(-16, -2, -2, 32, 4, 4), PartPose.offset(-29, -0, -8));
		fin_r.addOrReplaceChild("fin_r_81", CubeListBuilder.create().texOffs(146, 348).addBox(-14, -2, -2, 28, 4, 4), PartPose.offsetAndRotation(-27, -0, -1, 0, 0.16F, 0));
		fin_r.addOrReplaceChild("fin_r_82", CubeListBuilder.create().texOffs(0, 357).addBox(-12, -2, -2, 24, 4, 4), PartPose.offsetAndRotation(-25, -0, 6, 0, 0.32F, 0));
		fin_r.addOrReplaceChild("fin_r_83", CubeListBuilder.create().texOffs(56, 357).addBox(-10, -2, -2, 20, 4, 4), PartPose.offsetAndRotation(-23, -0, 13, 0, 0.48F, 0));
		PartDefinition fin_l = spine0.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(158, 260).addBox(-2, -4, -6, 20, 8, 12), PartPose.offsetAndRotation(24, 10, 12, 0, 0, 0.35F));
		fin_l.addOrReplaceChild("fin_l_85", CubeListBuilder.create().texOffs(74, 348).addBox(-16, -2, -2, 32, 4, 4), PartPose.offset(29, -0, -8));
		fin_l.addOrReplaceChild("fin_l_86", CubeListBuilder.create().texOffs(146, 348).addBox(-14, -2, -2, 28, 4, 4), PartPose.offsetAndRotation(27, -0, -1, 0, -0.16F, 0));
		fin_l.addOrReplaceChild("fin_l_87", CubeListBuilder.create().texOffs(0, 357).addBox(-12, -2, -2, 24, 4, 4), PartPose.offsetAndRotation(25, -0, 6, 0, -0.32F, 0));
		fin_l.addOrReplaceChild("fin_l_88", CubeListBuilder.create().texOffs(56, 357).addBox(-10, -2, -2, 20, 4, 4), PartPose.offsetAndRotation(23, -0, 13, 0, -0.48F, 0));
		PartDefinition tail = spine2.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offset(0, -9, 46));
		tail.addOrReplaceChild("tail_90", CubeListBuilder.create().texOffs(0, 348).addBox(-16, -2, -2.5F, 32, 4, 5), PartPose.offsetAndRotation(-15, -2, 0, 0, 0.35F, 0));
		tail.addOrReplaceChild("tail_91", CubeListBuilder.create().texOffs(0, 348).addBox(-16, -2, -2.5F, 32, 4, 5), PartPose.offsetAndRotation(-15, -2, 7, 0, 0.47F, 0));
		tail.addOrReplaceChild("tail_92", CubeListBuilder.create().texOffs(0, 348).addBox(-16, -2, -2.5F, 32, 4, 5), PartPose.offsetAndRotation(-15, -2, 14, 0, 0.59F, 0));
		tail.addOrReplaceChild("tail_93", CubeListBuilder.create().texOffs(0, 348).addBox(-16, -2, -2.5F, 32, 4, 5), PartPose.offsetAndRotation(15, -2, 0, 0, -0.35F, 0));
		tail.addOrReplaceChild("tail_94", CubeListBuilder.create().texOffs(0, 348).addBox(-16, -2, -2.5F, 32, 4, 5), PartPose.offsetAndRotation(15, -2, 7, 0, -0.47F, 0));
		tail.addOrReplaceChild("tail_95", CubeListBuilder.create().texOffs(0, 348).addBox(-16, -2, -2.5F, 32, 4, 5), PartPose.offsetAndRotation(15, -2, 14, 0, -0.59F, 0));
		return LayerDefinition.create(mesh, 256, 512);
	}
}
