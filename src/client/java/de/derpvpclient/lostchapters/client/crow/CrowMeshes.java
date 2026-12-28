package de.derpvpclient.lostchapters.client.crow;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Netze der Krähenfelder-Figuren. Erzeugt von tools/crow-mobs.py, dort ändern. */
final class CrowMeshes {
	private CrowMeshes() {}

	static LayerDefinition crow() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2, -2, -3.5F, 4, 4, 7), PartPose.offsetAndRotation(0, 19, 0, -0.35F, 0, 0));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(40, 0).addBox(-1.5F, -3, -2.6F, 3, 3, 4).texOffs(28, 25).addBox(-0.5F, -2, -5.5F, 1, 1, 3), PartPose.offsetAndRotation(0, -1.6F, -2.8F, 0.35F, 0, 0));
		head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(40, 25).addBox(-0.5F, 0, -2, 1, 1, 2), PartPose.offset(0, -1, -2.6F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 11).addBox(-2.5F, -0.5F, 0, 5, 1, 6), PartPose.offset(0, -0.8F, 3));
		body.addOrReplaceChild("folded_r", CubeListBuilder.create().texOffs(22, 0).addBox(-1, 0, -0.4F, 1, 3, 8), PartPose.offsetAndRotation(-2, -1.8F, -2.5F, 0.08F, 0, 0));
		PartDefinition wing_r = body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(22, 11).addBox(-6, 0, -2, 6, 0, 7), PartPose.offset(-1.8F, -1.6F, -2));
		wing_r.addOrReplaceChild("hand_r", CubeListBuilder.create().texOffs(0, 18).addBox(-7, 0, -2, 7, 0, 7), PartPose.offset(-6, 0, 0));
		root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(36, 25).addBox(-0.5F, 0, -0.5F, 1, 3, 1).texOffs(46, 25).addBox(-1.5F, 2.95F, -2.3F, 3, 0, 3), PartPose.offset(-1.1F, 21, 0.3F));
		body.addOrReplaceChild("folded_l", CubeListBuilder.create().texOffs(22, 0).addBox(0, 0, -0.4F, 1, 3, 8), PartPose.offsetAndRotation(2, -1.8F, -2.5F, 0.08F, 0, 0));
		PartDefinition wing_l = body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(28, 18).addBox(0, 0, -2, 6, 0, 7), PartPose.offset(1.8F, -1.6F, -2));
		wing_l.addOrReplaceChild("hand_l", CubeListBuilder.create().texOffs(0, 25).addBox(0, 0, -2, 7, 0, 7), PartPose.offset(6, 0, 0));
		root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(36, 25).addBox(-0.5F, 0, -0.5F, 1, 3, 1).texOffs(46, 25).addBox(-1.5F, 2.95F, -2.3F, 3, 0, 3), PartPose.offset(1.1F, 21, 0.3F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	static LayerDefinition scarecrow() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8), PartPose.offset(0, 1, 0));
		head.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0, 0, 0));
		head.addOrReplaceChild("tuft_1", CubeListBuilder.create().texOffs(48, 28).addBox(-3.5F, -3, 0, 7, 3, 0), PartPose.offsetAndRotation(0, -8, 0, 0, -0.785F, 0));
		head.addOrReplaceChild("tuft_0", CubeListBuilder.create().texOffs(48, 28).addBox(-3.5F, -3, 0, 7, 3, 0), PartPose.offsetAndRotation(0, -8, 0, 0, 0.785F, 0));
		head.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(12, 16).addBox(-4.5F, -0.4F, -4.5F, 9, 2, 9), PartPose.offset(0, 0, 0));
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 0).addBox(-4, 0, -2, 8, 12, 4).texOffs(0, 28).addBox(-4.5F, 10, -2.5F, 9, 4, 5), PartPose.offset(0, 0, 0));
		root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 16).addBox(-2.5F, -2, -1.5F, 3, 9, 3).texOffs(28, 28).addBox(-3, 6.5F, -2, 4, 4, 4).texOffs(44, 28).addBox(-1.5F, 8.5F, -0.5F, 1, 4, 1), PartPose.offset(-5, 2, 0));
		root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 16).addBox(-0.5F, -2, -1.5F, 3, 9, 3).texOffs(28, 28).addBox(-1, 6.5F, -2, 4, 4, 4).texOffs(44, 28).addBox(0.5F, 8.5F, -0.5F, 1, 4, 1), PartPose.offset(5, 2, 0));
		root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(56, 0).addBox(0.9F, 0, -1, 2, 12, 2), PartPose.offset(-1.9F, 12, 0));
		root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12, 0));
		return LayerDefinition.create(mesh, 64, 64);
	}

	static LayerDefinition bamboo_wind_chime() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("top", CubeListBuilder.create().texOffs(24, 11).addBox(-0.5F, -16, -0.5F, 1, 3, 1).texOffs(0, 11).addBox(-3, -13, -3, 6, 1, 6), PartPose.offset(0, 24, 0));
		root.addOrReplaceChild("tube0", CubeListBuilder.create().texOffs(28, 11).addBox(-0.5F, 0, -0.5F, 1, 1, 1).texOffs(16, 0).addBox(-1, 1, -1, 2, 7, 2), PartPose.offset(-2, 12, 2));
		root.addOrReplaceChild("tube1", CubeListBuilder.create().texOffs(28, 11).addBox(-0.5F, 0, -0.5F, 1, 1, 1).texOffs(0, 0).addBox(-1, 1, -1, 2, 9, 2), PartPose.offset(2, 12, 2));
		root.addOrReplaceChild("tube2", CubeListBuilder.create().texOffs(28, 11).addBox(-0.5F, 0, -0.5F, 1, 1, 1).texOffs(24, 0).addBox(-1, 1, -1, 2, 6, 2), PartPose.offset(2, 12, -2));
		root.addOrReplaceChild("tube3", CubeListBuilder.create().texOffs(28, 11).addBox(-0.5F, 0, -0.5F, 1, 1, 1).texOffs(8, 0).addBox(-1, 1, -1, 2, 8, 2), PartPose.offset(-2, 12, -2));
		return LayerDefinition.create(mesh, 32, 32);
	}

	static LayerDefinition copper_wind_chime() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("top", CubeListBuilder.create().texOffs(0, 18).addBox(-0.5F, -16, -0.5F, 1, 3, 1).texOffs(0, 11).addBox(-3, -13, -3, 6, 1, 6), PartPose.offset(0, 24, 0));
		root.addOrReplaceChild("tube0", CubeListBuilder.create().texOffs(16, 18).addBox(-0.5F, 0, -0.5F, 1, 1, 1).texOffs(4, 0).addBox(-0.5F, 1, -0.5F, 1, 9, 1), PartPose.offset(-2.4F, 12, 1));
		root.addOrReplaceChild("tube1", CubeListBuilder.create().texOffs(16, 18).addBox(-0.5F, 0, -0.5F, 1, 1, 1).texOffs(12, 0).addBox(-0.5F, 1, -0.5F, 1, 7, 1), PartPose.offset(-0.6F, 12, 2.4F));
		root.addOrReplaceChild("tube2", CubeListBuilder.create().texOffs(16, 18).addBox(-0.5F, 0, -0.5F, 1, 1, 1).texOffs(0, 0).addBox(-0.5F, 1, -0.5F, 1, 10, 1), PartPose.offset(2, 12, 1.6F));
		root.addOrReplaceChild("tube3", CubeListBuilder.create().texOffs(16, 18).addBox(-0.5F, 0, -0.5F, 1, 1, 1).texOffs(24, 11).addBox(-0.5F, 1, -0.5F, 1, 6, 1), PartPose.offset(2.2F, 12, -1.4F));
		root.addOrReplaceChild("tube4", CubeListBuilder.create().texOffs(16, 18).addBox(-0.5F, 0, -0.5F, 1, 1, 1).texOffs(8, 0).addBox(-0.5F, 1, -0.5F, 1, 8, 1), PartPose.offset(-1.2F, 12, -2.2F));
		root.addOrReplaceChild("tube5", CubeListBuilder.create().texOffs(28, 11).addBox(-0.5F, 0, -0.5F, 1, 6, 1).texOffs(4, 18).addBox(-1, 6, -1, 2, 1, 2).texOffs(12, 18).addBox(-0.5F, 7, -0.5F, 1, 2, 1), PartPose.offset(0, 12, -0.2F));
		return LayerDefinition.create(mesh, 32, 32);
	}

	static LayerDefinition amethyst_wind_chime() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("top", CubeListBuilder.create().texOffs(0, 13).addBox(-0.5F, -16, -0.5F, 1, 3, 1).texOffs(0, 0).addBox(-3, -13, -3, 6, 1, 6), PartPose.offset(0, 24, 0));
		root.addOrReplaceChild("tube0", CubeListBuilder.create().texOffs(4, 13).addBox(-0.5F, 0, -0.5F, 1, 2, 1).texOffs(0, 7).addBox(-1, 2, -1, 2, 4, 2).texOffs(8, 13).addBox(-0.5F, 6, -0.5F, 1, 2, 1), PartPose.offset(-2, 12, 1.6F));
		root.addOrReplaceChild("tube1", CubeListBuilder.create().texOffs(12, 13).addBox(-0.5F, 0, -0.5F, 1, 1, 1).texOffs(24, 0).addBox(-1, 1, -1, 2, 5, 2).texOffs(8, 13).addBox(-0.5F, 6, -0.5F, 1, 2, 1), PartPose.offset(1.8F, 12, 2));
		root.addOrReplaceChild("tube2", CubeListBuilder.create().texOffs(20, 7).addBox(-0.5F, 0, -0.5F, 1, 4, 1).texOffs(24, 7).addBox(-1, 4, -1, 2, 3, 2).texOffs(8, 13).addBox(-0.5F, 7, -0.5F, 1, 2, 1), PartPose.offset(2, 12, -1.8F));
		root.addOrReplaceChild("tube3", CubeListBuilder.create().texOffs(8, 7).addBox(-0.5F, 0, -0.5F, 1, 5, 1).texOffs(12, 7).addBox(-1, 5, -1, 2, 4, 2).texOffs(8, 13).addBox(-0.5F, 9, -0.5F, 1, 2, 1), PartPose.offset(-1.6F, 12, -2));
		return LayerDefinition.create(mesh, 32, 32);
	}
}
