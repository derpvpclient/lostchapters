package de.derpvpclient.lostchapters.client.silkwood;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Quader und UV-Felder der Königin der Nacht und ihrer Falter. Erzeugt von tools/silkwood-queen-textures.py, nicht von Hand ändern. */
final class QueenLayers {
	private QueenLayers() {}

	static LayerDefinition night_queen() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(76, 158).addBox(-8.5F, -13, -7.5F, 17, 18, 15), PartPose.offset(0, -46, 0));
		body.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(140, 158).addBox(-13, -8, -10.5F, 26, 6, 21).texOffs(164, 196).addBox(-11, -3, -9.5F, 22, 6, 18), PartPose.offset(0, -9, 0));
		PartDefinition tail0 = body.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(0, 223).addBox(-7.5F, -1, -6.5F, 15, 9, 13), PartPose.offset(0, 5, 0));
		PartDefinition tail1 = tail0.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(208, 84).addBox(-6.5F, -1, -5.5F, 13, 9, 11), PartPose.offset(0, 8, 1));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(124, 223).addBox(-5.5F, -1, -4.5F, 11, 9, 9), PartPose.offset(0, 8, 1));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(192, 223).addBox(-4.5F, -1, -3.5F, 9, 9, 7), PartPose.offset(0, 8, 1));
		tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(224, 223).addBox(-3.5F, -1, -2.5F, 7, 9, 5), PartPose.offset(0, 8, 1));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 196).addBox(-8, -13, -7, 16, 13, 14).texOffs(164, 223).addBox(-8.9F, -10.5F, -7.7F, 5, 8, 9).texOffs(164, 223).mirror().addBox(3.9F, -10.5F, -7.7F, 5, 8, 9).mirror(false), PartPose.offset(0, -16, -3));
		head.addOrReplaceChild("antenna_r", CubeListBuilder.create().texOffs(208, 0).mirror().addBox(-11, -30, 0, 18, 30, 0).mirror(false), PartPose.offsetAndRotation(-4, -14, -3, 0.25F, 0, -0.5F));
		PartDefinition wing_r = body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 84).mirror().addBox(-104, -54, 0, 104, 74, 0).mirror(false), PartPose.offset(-7, -5, 6));
		wing_r.addOrReplaceChild("eye_r", CubeListBuilder.create().texOffs(132, 0).mirror().addBox(-19, -19, -0.35F, 38, 38, 0).mirror(false).texOffs(0, 158).mirror().addBox(-19, -19, 0.35F, 38, 38, 0).mirror(false), PartPose.offset(-66, -23, 0));
		PartDefinition hind_r = body.addOrReplaceChild("hind_r", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-66, -2, 0, 66, 84, 0).mirror(false), PartPose.offset(-7, -2, 7.5F));
		hind_r.addOrReplaceChild("hind_eye_r", CubeListBuilder.create().texOffs(60, 196).mirror().addBox(-13, -13, -0.35F, 26, 26, 0).mirror(false).texOffs(112, 196).mirror().addBox(-13, -13, 0.35F, 26, 26, 0).mirror(false), PartPose.offset(-39, 23, 0));
		PartDefinition leg_r0 = body.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(244, 0).addBox(-1.5F, -1, -1.5F, 3, 17, 3), PartPose.offsetAndRotation(-7, -5, -6, -0.7F, 0, 0.9F));
		leg_r0.addOrReplaceChild("foot_r0", CubeListBuilder.create().texOffs(234, 158).addBox(-1, -1, -1, 2, 16, 2), PartPose.offsetAndRotation(0, 16, 0, 0.8F, 0, -0.7F));
		PartDefinition leg_r1 = body.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(244, 0).addBox(-1.5F, -1, -1.5F, 3, 17, 3), PartPose.offsetAndRotation(-7, -1, -3, -0.45F, 0, 0.78F));
		leg_r1.addOrReplaceChild("foot_r1", CubeListBuilder.create().texOffs(234, 158).addBox(-1, -1, -1, 2, 16, 2), PartPose.offsetAndRotation(0, 16, 0, 0.8F, 0, -0.7F));
		PartDefinition leg_r2 = body.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(244, 0).addBox(-1.5F, -1, -1.5F, 3, 17, 3), PartPose.offsetAndRotation(-7, 3, 0, -0.2F, 0, 0.66F));
		leg_r2.addOrReplaceChild("foot_r2", CubeListBuilder.create().texOffs(234, 158).addBox(-1, -1, -1, 2, 16, 2), PartPose.offsetAndRotation(0, 16, 0, 0.8F, 0, -0.7F));
		head.addOrReplaceChild("antenna_l", CubeListBuilder.create().texOffs(208, 0).addBox(-7, -30, 0, 18, 30, 0), PartPose.offsetAndRotation(4, -14, -3, 0.25F, 0, 0.5F));
		PartDefinition wing_l = body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 84).addBox(0, -54, 0, 104, 74, 0), PartPose.offset(7, -5, 6));
		wing_l.addOrReplaceChild("eye_l", CubeListBuilder.create().texOffs(132, 0).addBox(-19, -19, -0.35F, 38, 38, 0).texOffs(0, 158).addBox(-19, -19, 0.35F, 38, 38, 0), PartPose.offset(66, -23, 0));
		PartDefinition hind_l = body.addOrReplaceChild("hind_l", CubeListBuilder.create().texOffs(0, 0).addBox(0, -2, 0, 66, 84, 0), PartPose.offset(7, -2, 7.5F));
		hind_l.addOrReplaceChild("hind_eye_l", CubeListBuilder.create().texOffs(60, 196).addBox(-13, -13, -0.35F, 26, 26, 0).texOffs(112, 196).addBox(-13, -13, 0.35F, 26, 26, 0), PartPose.offset(39, 23, 0));
		PartDefinition leg_l0 = body.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(244, 0).addBox(-1.5F, -1, -1.5F, 3, 17, 3), PartPose.offsetAndRotation(7, -5, -6, -0.7F, 0, -0.9F));
		leg_l0.addOrReplaceChild("foot_l0", CubeListBuilder.create().texOffs(234, 158).addBox(-1, -1, -1, 2, 16, 2), PartPose.offsetAndRotation(0, 16, 0, 0.8F, 0, 0.7F));
		PartDefinition leg_l1 = body.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(244, 0).addBox(-1.5F, -1, -1.5F, 3, 17, 3), PartPose.offsetAndRotation(7, -1, -3, -0.45F, 0, -0.78F));
		leg_l1.addOrReplaceChild("foot_l1", CubeListBuilder.create().texOffs(234, 158).addBox(-1, -1, -1, 2, 16, 2), PartPose.offsetAndRotation(0, 16, 0, 0.8F, 0, 0.7F));
		PartDefinition leg_l2 = body.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(244, 0).addBox(-1.5F, -1, -1.5F, 3, 17, 3), PartPose.offsetAndRotation(7, 3, 0, -0.2F, 0, -0.66F));
		leg_l2.addOrReplaceChild("foot_l2", CubeListBuilder.create().texOffs(234, 158).addBox(-1, -1, -1, 2, 16, 2), PartPose.offsetAndRotation(0, 16, 0, 0.8F, 0, 0.7F));
		head.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(56, 223).addBox(-9, -4, -8, 18, 4, 16).texOffs(0, 245).addBox(-8.5F, -9, -8, 3, 5, 3).texOffs(244, 196).addBox(-5, -12, -8, 3, 8, 3).texOffs(242, 158).addBox(-1.5F, -16, -8, 3, 12, 3).texOffs(244, 196).addBox(2, -12, -8, 3, 8, 3).texOffs(0, 245).addBox(5.5F, -9, -8, 3, 5, 3).texOffs(12, 245).addBox(-2, -7, -9.2F, 4, 4, 2), PartPose.offset(0, -12, 0));
		return LayerDefinition.create(mesh, 256, 256);
	}

	static LayerDefinition night_moth() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
		PartDefinition body = all.addOrReplaceChild("body", CubeListBuilder.create().texOffs(42, 0).addBox(-2.5F, -3, -3.5F, 5, 5, 5), PartPose.offset(0, -5, 0));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 10).addBox(-2, -2, 0, 4, 4, 5), PartPose.offset(0, -0.5F, 1.5F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(18, 10).addBox(-2, -2, -3, 4, 4, 3), PartPose.offset(0, -0.5F, -3.5F));
		head.addOrReplaceChild("feeler_r", CubeListBuilder.create().texOffs(32, 10).addBox(-1.5F, -5, 0, 3, 5, 0), PartPose.offsetAndRotation(-1.2F, -2, -2, 0.4F, 0, -0.5F));
		body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 0).mirror().addBox(-11, 0, -4.5F, 11, 0, 10).mirror(false), PartPose.offset(-2, -2.6F, -1));
		head.addOrReplaceChild("feeler_l", CubeListBuilder.create().texOffs(32, 10).addBox(-1.5F, -5, 0, 3, 5, 0), PartPose.offsetAndRotation(1.2F, -2, -2, 0.4F, 0, 0.5F));
		body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(0, 0).addBox(0, 0, -4.5F, 11, 0, 10), PartPose.offset(2, -2.6F, -1));
		return LayerDefinition.create(mesh, 64, 32);
	}
}
