package de.derpvpclient.lostchapters.client.beaver;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Netze der Biberfluss-Figuren. Erzeugt von tools/beaver-mobs.py, dort ändern. */
final class BeaverMeshes {
	private BeaverMeshes() {}

	static LayerDefinition beaver() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -7, -9.5F, 9, 8, 12).texOffs(28, 20).addBox(-3.5F, -8, -7.5F, 7, 1, 9), PartPose.offset(0, 21, 4));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 20).addBox(-4, -4, -5.5F, 8, 7, 6).texOffs(48, 43).addBox(-2.5F, -0.5F, -7, 5, 3, 2).texOffs(12, 49).addBox(-1, 2.2F, -6.8F, 2, 2, 1), PartPose.offset(0, -4, -9));
		head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(18, 49).addBox(-1, -1.5F, -0.5F, 2, 2, 1), PartPose.offset(-3, -4, -1));
		head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(18, 49).addBox(-1, -1.5F, -0.5F, 2, 2, 1), PartPose.offset(3, -4, -1));
		head.addOrReplaceChild("log", CubeListBuilder.create().texOffs(0, 43).addBox(-7.5F, -2.5F, -2.5F, 15, 3, 3), PartPose.offset(0, 3, -6));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 49).addBox(-2, -1.5F, 0, 4, 2, 2).texOffs(0, 33).addBox(-3.5F, -1, 1.5F, 7, 1, 9), PartPose.offsetAndRotation(0, -1, 2.5F, -0.12F, 0, 0));
		root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(36, 43).addBox(-1.5F, 0, -1.5F, 3, 3, 3).texOffs(24, 49).addBox(-1.5F, 2, -3, 3, 1, 2), PartPose.offset(-3, 21, 4));
		root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(36, 43).addBox(-1.5F, 0, -1.5F, 3, 3, 3).texOffs(24, 49).addBox(-1.5F, 2, -3, 3, 1, 2), PartPose.offset(3, 21, 4));
		body.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(36, 43).addBox(-1.5F, 0, -1.5F, 3, 3, 3).texOffs(24, 49).addBox(-1.5F, 2, -3, 3, 1, 2), PartPose.offset(-3, 0, -8));
		body.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(36, 43).addBox(-1.5F, 0, -1.5F, 3, 3, 3).texOffs(24, 49).addBox(-1.5F, 2, -3, 3, 1, 2), PartPose.offset(3, 0, -8));
		return LayerDefinition.create(mesh, 64, 64);
	}

	static LayerDefinition otter() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2, -6.5F, 5, 4, 13), PartPose.offset(0, 20, 0));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(36, 0).addBox(-2.5F, -2, -5, 5, 4, 5).texOffs(40, 17).addBox(-1.5F, 0, -7, 3, 2, 2).texOffs(0, 25).addBox(-4.5F, 0, -5.9F, 9, 2, 0), PartPose.offset(0, -0.5F, -6.5F));
		head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(18, 25).addBox(-0.5F, -1, -0.5F, 1, 1, 1), PartPose.offset(-2.3F, -1.5F, -1.5F));
		head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(18, 25).addBox(-0.5F, -1, -0.5F, 1, 1, 1), PartPose.offset(2.3F, -1.5F, -1.5F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 17).addBox(-1.5F, -1, 0, 3, 2, 6), PartPose.offset(0, 0, 6.5F));
		tail.addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(18, 17).addBox(-1, -0.5F, 0, 2, 1, 5), PartPose.offset(0, 0, 6));
		body.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(32, 17).addBox(-1, -0.5F, -1, 2, 3, 2), PartPose.offset(-2, 1.5F, 4.5F));
		body.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(32, 17).addBox(-1, -0.5F, -1, 2, 3, 2), PartPose.offset(2, 1.5F, 4.5F));
		body.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(32, 17).addBox(-1, -0.5F, -1, 2, 3, 2), PartPose.offset(-2, 1.5F, -4.5F));
		body.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(32, 17).addBox(-1, -0.5F, -1, 2, 3, 2), PartPose.offset(2, 1.5F, -4.5F));
		body.addOrReplaceChild("mussel", CubeListBuilder.create().texOffs(50, 17).addBox(-1.5F, 0, -1, 3, 2, 2), PartPose.offset(0, 2, -2.2F));
		return LayerDefinition.create(mesh, 64, 32);
	}

	static LayerDefinition log_raft() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition deck = root.addOrReplaceChild("deck", CubeListBuilder.create().texOffs(0, 103).addBox(-12.7F, -6, -13.5F, 5, 5, 27).texOffs(0, 0).addBox(-7.6F, -6, -15.5F, 5, 5, 30).texOffs(0, 70).addBox(-2.5F, -6, -13.5F, 5, 5, 28).texOffs(0, 35).addBox(2.6F, -6, -16, 5, 5, 30).texOffs(64, 103).addBox(7.7F, -6, -13, 5, 5, 26).texOffs(0, 160).addBox(-13.5F, -7.4F, 8.5F, 27, 2, 2).texOffs(0, 160).addBox(-13.5F, -7.4F, -11.5F, 27, 2, 2), PartPose.offset(0, 24, 0));
		deck.addOrReplaceChild("oar", CubeListBuilder.create().texOffs(0, 135).addBox(-0.5F, -1, -12, 1, 1, 24).texOffs(96, 135).addBox(-2, -1, 11, 4, 1, 6), PartPose.offsetAndRotation(12, -6.5F, 11, -0.5F, 0, 0));
		deck.addOrReplaceChild("post", CubeListBuilder.create().texOffs(116, 135).addBox(-1, -2.5F, -1, 2, 3, 2), PartPose.offset(12, -6, 11));
		deck.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(50, 135).addBox(-6, -10, -5.5F, 12, 10, 11), PartPose.offset(0, -6, 8));
		return LayerDefinition.create(mesh, 128, 256);
	}
}
