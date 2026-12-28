package de.derpvpclient.lostchapters.client.springs;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Netze der Heiße-Quellen-Figuren. Erzeugt von tools/springs-mobs.py, dort ändern. */
final class SpringMeshes {
	private SpringMeshes() {}

	static LayerDefinition tanuki() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -7, -10, 8, 7, 12), PartPose.offset(0, 20, 4));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(28, 19).addBox(-4.5F, -3.5F, -5, 9, 6, 6).texOffs(12, 33).addBox(-1.5F, 0.5F, -7, 3, 2, 2), PartPose.offset(0, -4.5F, -9.5F));
		head.addOrReplaceChild("beard_r", CubeListBuilder.create().texOffs(22, 33).addBox(-2, -2.2F, 0, 2, 4, 0), PartPose.offsetAndRotation(-4.5F, 1, -2.5F, 0, 0.5F, 0));
		head.addOrReplaceChild("beard_l", CubeListBuilder.create().texOffs(22, 33).addBox(0, -2.2F, 0, 2, 4, 0), PartPose.offsetAndRotation(4.5F, 1, -2.5F, 0, -0.5F, 0));
		head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(26, 33).addBox(-1.5F, -1.7F, -0.5F, 3, 2, 1), PartPose.offsetAndRotation(-3.2F, -3.5F, -1.5F, 0, 0, -0.12F));
		head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(26, 33).addBox(-1.5F, -1.7F, -0.5F, 3, 2, 1), PartPose.offsetAndRotation(3.2F, -3.5F, -1.5F, 0, 0, 0.12F));
		head.addOrReplaceChild("lid_r", CubeListBuilder.create().texOffs(34, 33).addBox(-0.5F, -1, 0, 1, 2, 0), PartPose.offset(-3, -0.5F, -5.06F));
		head.addOrReplaceChild("lid_l", CubeListBuilder.create().texOffs(34, 33).addBox(-0.5F, -1, 0, 1, 2, 0), PartPose.offset(3, -0.5F, -5.06F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 19).addBox(-2.5F, -2, -0.5F, 5, 5, 9), PartPose.offsetAndRotation(0, -4, 2, -0.35F, 0, 0));
		body.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(0, 33).addBox(-1.5F, 0, -1.5F, 3, 5, 3), PartPose.offset(-2.4F, -1, 0));
		body.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(0, 33).addBox(-1.5F, 0, -1.5F, 3, 5, 3), PartPose.offset(2.4F, -1, 0));
		body.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(0, 33).addBox(-1.5F, 0, -1.5F, 3, 5, 3), PartPose.offset(-2.4F, -1, -8));
		body.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(0, 33).addBox(-1.5F, 0, -1.5F, 3, 5, 3), PartPose.offset(2.4F, -1, -8));
		return LayerDefinition.create(mesh, 64, 64);
	}

	static LayerDefinition tanuki_leaf() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition spine = root.addOrReplaceChild("spine", CubeListBuilder.create(), PartPose.offsetAndRotation(0.6F, -3.85F, -1.6F, 0.06F, -0.5F, -0.05F));
		spine.addOrReplaceChild("half_r", CubeListBuilder.create().texOffs(0, 0).addBox(-5, 0, -5.5F, 5, 0, 11), PartPose.offsetAndRotation(0, 0, 0, 0, 0, 0.16F));
		spine.addOrReplaceChild("half_l", CubeListBuilder.create().texOffs(0, 11).addBox(0, 0, -5.5F, 5, 0, 11), PartPose.offsetAndRotation(0, 0, 0, 0, 0, -0.16F));
		return LayerDefinition.create(mesh, 32, 32);
	}
}
