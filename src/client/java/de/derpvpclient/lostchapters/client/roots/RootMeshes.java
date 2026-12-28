package de.derpvpclient.lostchapters.client.roots;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Netze der Wurzelhöhlen-Figuren. Erzeugt von tools/roots-mobs.py, dort ändern. */
final class RootMeshes {
	private RootMeshes() {}

	static LayerDefinition mole() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -3, -3, 8, 6, 9), PartPose.offset(0, 20.4F, 0));
		PartDefinition rump = body.addOrReplaceChild("rump", CubeListBuilder.create().texOffs(0, 15).addBox(-3, -2.2F, 0, 6, 5, 2), PartPose.offset(0, 0, 6));
		rump.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(50, 15).addBox(-0.5F, -0.5F, 0, 1, 1, 3), PartPose.offsetAndRotation(0, 0, 1.6F, 0.5F, 0, 0));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(34, 0).addBox(-3, -2.4F, -4, 6, 5, 4), PartPose.offset(0, 0.4F, -3));
		PartDefinition snout = head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(16, 15).addBox(-1.5F, -1.6F, -2, 3, 3, 2), PartPose.offset(0, 0.8F, -4));
		snout.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(8, 22).addBox(-1.5F, -1, -1, 3, 2, 1).texOffs(16, 22).addBox(-4.5F, -1.5F, -0.2F, 9, 3, 0), PartPose.offset(0, 0, -2));
		body.addOrReplaceChild("hand_r", CubeListBuilder.create().texOffs(0, 22).addBox(-1.6F, -1, -1, 2, 2, 2).texOffs(26, 15).addBox(-5.7F, -1.6F, -0.9F, 5, 4, 1), PartPose.offsetAndRotation(-4, 1.2F, -1.6F, 0, 0, 0.35F));
		root.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(38, 15).addBox(-1.4F, 0, -2.8F, 2, 1, 4), PartPose.offset(-2.4F, 23, 4));
		body.addOrReplaceChild("hand_l", CubeListBuilder.create().texOffs(0, 22).addBox(-0.4F, -1, -1, 2, 2, 2).texOffs(26, 15).addBox(0.7F, -1.6F, -0.9F, 5, 4, 1), PartPose.offsetAndRotation(4, 1.2F, -1.6F, 0, 0, -0.35F));
		root.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(38, 15).addBox(-0.6F, 0, -2.8F, 2, 1, 4), PartPose.offset(2.4F, 23, 4));
		return LayerDefinition.create(mesh, 64, 32);
	}

	static LayerDefinition ember_beetle() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 13).addBox(-1.5F, -1, -2.5F, 3, 2, 3), PartPose.offset(0, 21.4F, 0));
		body.addOrReplaceChild("ember", CubeListBuilder.create().texOffs(0, 0).addBox(-2, -1.4F, 0, 4, 3, 4), PartPose.offset(0, 0, 0.5F));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(12, 13).addBox(-1.5F, -0.9F, -2, 3, 2, 2).texOffs(22, 13).addBox(-2.5F, -3.8F, -1.6F, 5, 3, 0), PartPose.offset(0, -0.1F, -2.5F));
		body.addOrReplaceChild("shell_r", CubeListBuilder.create().texOffs(0, 7).addBox(-2.4F, -0.4F, -0.3F, 2.4F, 1, 5), PartPose.offset(-0.1F, -1.5F, 0.4F));
		body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 18).addBox(-6, 0, -0.9F, 6, 0, 3), PartPose.offset(-0.3F, -1.2F, 0.4F));
		body.addOrReplaceChild("legs_r", CubeListBuilder.create().texOffs(16, 0).addBox(-2, -0.2F, -1, 2, 2, 5), PartPose.offset(-1.5F, 0.8F, -1));
		body.addOrReplaceChild("shell_l", CubeListBuilder.create().texOffs(16, 7).addBox(0, -0.4F, -0.3F, 2.4F, 1, 5), PartPose.offset(0.1F, -1.5F, 0.4F));
		body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 18).addBox(0, 0, -0.9F, 6, 0, 3), PartPose.offset(0.3F, -1.2F, 0.4F));
		body.addOrReplaceChild("legs_l", CubeListBuilder.create().texOffs(16, 0).addBox(0, -0.2F, -1, 2, 2, 5), PartPose.offset(1.5F, 0.8F, -1));
		return LayerDefinition.create(mesh, 32, 32);
	}

	static LayerDefinition root_spider() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0, 17, 0));
		body.addOrReplaceChild("hump", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -4, -1, 10, 7, 10).texOffs(16, 17).addBox(-1.5F, -6, 2, 5, 3, 5), PartPose.offset(0, -1, 1));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(40, 0).addBox(-3.5F, -2.4F, -4, 7, 5, 5), PartPose.offset(0, 0, -3.5F));
		head.addOrReplaceChild("fang_r", CubeListBuilder.create().texOffs(40, 17).addBox(-0.5F, 0, -0.5F, 1, 3, 1), PartPose.offset(-1.7F, 2, -3.8F));
		PartDefinition hip_r0 = body.addOrReplaceChild("hip_r0", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.4F, -0.4F, -2.6F, 0, -0.75F, 0));
		PartDefinition leg_r0 = hip_r0.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(0, 17).addBox(-1, 0, -1, 2, 8, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.95F));
		leg_r0.addOrReplaceChild("shin_r0", CubeListBuilder.create().texOffs(8, 17).addBox(-0.8F, 0, -0.8F, 1.6F, 7, 1.6F).texOffs(36, 17).addBox(-0.5F, 7, -0.5F, 1, 4.5F, 1), PartPose.offsetAndRotation(0, 7.5F, 0, 0, 0, -1.75F));
		PartDefinition hip_r1 = body.addOrReplaceChild("hip_r1", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.4F, -0.4F, -0.8F, 0, -0.25F, 0));
		PartDefinition leg_r1 = hip_r1.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(0, 17).addBox(-1, 0, -1, 2, 8, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.95F));
		leg_r1.addOrReplaceChild("shin_r1", CubeListBuilder.create().texOffs(8, 17).addBox(-0.8F, 0, -0.8F, 1.6F, 7, 1.6F).texOffs(36, 17).addBox(-0.5F, 7, -0.5F, 1, 4.5F, 1), PartPose.offsetAndRotation(0, 7.5F, 0, 0, 0, -1.75F));
		PartDefinition hip_r2 = body.addOrReplaceChild("hip_r2", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.4F, -0.4F, 1.2F, 0, 0.25F, 0));
		PartDefinition leg_r2 = hip_r2.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(0, 17).addBox(-1, 0, -1, 2, 8, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.95F));
		leg_r2.addOrReplaceChild("shin_r2", CubeListBuilder.create().texOffs(8, 17).addBox(-0.8F, 0, -0.8F, 1.6F, 7, 1.6F).texOffs(36, 17).addBox(-0.5F, 7, -0.5F, 1, 4.5F, 1), PartPose.offsetAndRotation(0, 7.5F, 0, 0, 0, -1.75F));
		PartDefinition hip_r3 = body.addOrReplaceChild("hip_r3", CubeListBuilder.create(), PartPose.offsetAndRotation(-3.4F, -0.4F, 3.4F, 0, 0.8F, 0));
		PartDefinition leg_r3 = hip_r3.addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(0, 17).addBox(-1, 0, -1, 2, 8, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 1.95F));
		leg_r3.addOrReplaceChild("shin_r3", CubeListBuilder.create().texOffs(8, 17).addBox(-0.8F, 0, -0.8F, 1.6F, 7, 1.6F).texOffs(36, 17).addBox(-0.5F, 7, -0.5F, 1, 4.5F, 1), PartPose.offsetAndRotation(0, 7.5F, 0, 0, 0, -1.75F));
		head.addOrReplaceChild("fang_l", CubeListBuilder.create().texOffs(40, 17).addBox(-0.5F, 0, -0.5F, 1, 3, 1), PartPose.offset(1.7F, 2, -3.8F));
		PartDefinition hip_l0 = body.addOrReplaceChild("hip_l0", CubeListBuilder.create(), PartPose.offsetAndRotation(3.4F, -0.4F, -2.6F, 0, 0.75F, 0));
		PartDefinition leg_l0 = hip_l0.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(0, 17).addBox(-1, 0, -1, 2, 8, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.95F));
		leg_l0.addOrReplaceChild("shin_l0", CubeListBuilder.create().texOffs(8, 17).addBox(-0.8F, 0, -0.8F, 1.6F, 7, 1.6F).texOffs(36, 17).addBox(-0.5F, 7, -0.5F, 1, 4.5F, 1), PartPose.offsetAndRotation(0, 7.5F, 0, 0, 0, 1.75F));
		PartDefinition hip_l1 = body.addOrReplaceChild("hip_l1", CubeListBuilder.create(), PartPose.offsetAndRotation(3.4F, -0.4F, -0.8F, 0, 0.25F, 0));
		PartDefinition leg_l1 = hip_l1.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(0, 17).addBox(-1, 0, -1, 2, 8, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.95F));
		leg_l1.addOrReplaceChild("shin_l1", CubeListBuilder.create().texOffs(8, 17).addBox(-0.8F, 0, -0.8F, 1.6F, 7, 1.6F).texOffs(36, 17).addBox(-0.5F, 7, -0.5F, 1, 4.5F, 1), PartPose.offsetAndRotation(0, 7.5F, 0, 0, 0, 1.75F));
		PartDefinition hip_l2 = body.addOrReplaceChild("hip_l2", CubeListBuilder.create(), PartPose.offsetAndRotation(3.4F, -0.4F, 1.2F, 0, -0.25F, 0));
		PartDefinition leg_l2 = hip_l2.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(0, 17).addBox(-1, 0, -1, 2, 8, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.95F));
		leg_l2.addOrReplaceChild("shin_l2", CubeListBuilder.create().texOffs(8, 17).addBox(-0.8F, 0, -0.8F, 1.6F, 7, 1.6F).texOffs(36, 17).addBox(-0.5F, 7, -0.5F, 1, 4.5F, 1), PartPose.offsetAndRotation(0, 7.5F, 0, 0, 0, 1.75F));
		PartDefinition hip_l3 = body.addOrReplaceChild("hip_l3", CubeListBuilder.create(), PartPose.offsetAndRotation(3.4F, -0.4F, 3.4F, 0, -0.8F, 0));
		PartDefinition leg_l3 = hip_l3.addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(0, 17).addBox(-1, 0, -1, 2, 8, 2), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -1.95F));
		leg_l3.addOrReplaceChild("shin_l3", CubeListBuilder.create().texOffs(8, 17).addBox(-0.8F, 0, -0.8F, 1.6F, 7, 1.6F).texOffs(36, 17).addBox(-0.5F, 7, -0.5F, 1, 4.5F, 1), PartPose.offsetAndRotation(0, 7.5F, 0, 0, 0, 1.75F));
		return LayerDefinition.create(mesh, 64, 32);
	}
}
