package de.derpvpclient.lostchapters.client.fjord;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Netze der Fjord-Figuren. Erzeugt von tools/fjord-mobs.py, dort ändern. */
final class FjordMeshes {
	private FjordMeshes() {}

	static LayerDefinition reindeer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -9, -9.5F, 10, 10, 19), PartPose.offset(0, 12, 0));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 29).addBox(-3, -12, -3.5F, 6, 13, 7), PartPose.offsetAndRotation(0, -6, -7.5F, 0.55F, 0, 0));
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(42, 29).addBox(-3, -5, -6.5F, 6, 6, 9).texOffs(0, 49).addBox(-2.5F, -3, -10, 5, 4, 4), PartPose.offsetAndRotation(0, -10.5F, -1, -0.4F, 0, 0));
		neck.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(72, 29).addBox(0, -3, -3, 0, 7, 4), PartPose.offset(0, -3, -3.5F));
		head.addOrReplaceChild("red_nose", CubeListBuilder.create().texOffs(50, 49).addBox(-1.5F, -1.5F, -1.5F, 3, 3, 2), PartPose.offset(0, -1.4F, -10));
		head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(60, 49).addBox(-4, -1, -0.5F, 4, 2, 1), PartPose.offsetAndRotation(-3, -3.5F, 1, 0, 0, -0.35F));
		head.addOrReplaceChild("antler_r", CubeListBuilder.create().texOffs(58, 0).addBox(0, -14, -4.5F, 0, 14, 14), PartPose.offsetAndRotation(-1.8F, -4.5F, 0, 0, -0.35F, -0.42F));
		head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(60, 49).addBox(0, -1, -0.5F, 4, 2, 1), PartPose.offsetAndRotation(3, -3.5F, 1, 0, 0, 0.35F));
		head.addOrReplaceChild("antler_l", CubeListBuilder.create().texOffs(58, 0).addBox(0, -14, -4.5F, 0, 14, 14), PartPose.offsetAndRotation(1.8F, -4.5F, 0, 0, 0.35F, 0.42F));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(18, 49).addBox(-2, 0, 0, 4, 5, 2), PartPose.offsetAndRotation(0, -6.5F, 9, 0.5F, 0, 0));
		body.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(26, 29).addBox(-2, 0, -2, 4, 12, 4).texOffs(30, 49).addBox(-2.5F, 10, -2.8F, 5, 2, 5), PartPose.offset(-3, 0, 7.5F));
		body.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(26, 29).addBox(-2, 0, -2, 4, 12, 4).texOffs(30, 49).addBox(-2.5F, 10, -2.8F, 5, 2, 5), PartPose.offset(3, 0, 7.5F));
		body.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(26, 29).addBox(-2, 0, -2, 4, 12, 4).texOffs(30, 49).addBox(-2.5F, 10, -2.8F, 5, 2, 5), PartPose.offset(-3, 0, -7.5F));
		body.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(26, 29).addBox(-2, 0, -2, 4, 12, 4).texOffs(30, 49).addBox(-2.5F, 10, -2.8F, 5, 2, 5), PartPose.offset(3, 0, -7.5F));
		return LayerDefinition.create(mesh, 96, 64);
	}

	static LayerDefinition reindeer_saddle() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -9, -5, 10, 7, 10, new CubeDeformation(0.4F)).texOffs(0, 17).addBox(-4, -11, -4, 8, 2, 8).texOffs(32, 17).addBox(-4, -13, 2, 8, 2, 2).texOffs(52, 17).addBox(-2, -13, -4, 4, 2, 1).texOffs(70, 0).addBox(-5, -9, -3, 10, 10, 2, new CubeDeformation(0.5F)), PartPose.offset(0, 12, 0));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offsetAndRotation(0, -6, -7.5F, 0.55F, 0, 0));
		neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(40, 0).addBox(-3, -5, -6.5F, 6, 6, 9, new CubeDeformation(0.25F)), PartPose.offsetAndRotation(0, -10.5F, -1, -0.4F, 0, 0));
		return LayerDefinition.create(mesh, 96, 32);
	}

	static LayerDefinition orca() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8, -6, -14, 16, 14, 28), PartPose.offset(0, 14, 0));
		body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 42).addBox(-7, -6.5F, -11.5F, 14, 12, 12).texOffs(34, 66).addBox(-5, -3.2F, -15, 10, 8, 4), PartPose.offset(0, 1.5F, -13.5F));
		body.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(88, 0).addBox(-0.5F, -17, -3, 1, 17, 10), PartPose.offsetAndRotation(0, -5.5F, 1, -0.32F, 0, 0));
		body.addOrReplaceChild("flipper_r", CubeListBuilder.create().texOffs(62, 66).addBox(-12, -1, -3, 12, 2, 8), PartPose.offsetAndRotation(-7.5F, 5.5F, -8, 0, 0.35F, -0.45F));
		body.addOrReplaceChild("flipper_l", CubeListBuilder.create().texOffs(0, 83).addBox(0, -1, -3, 12, 2, 8), PartPose.offsetAndRotation(7.5F, 5.5F, -8, 0, -0.35F, 0.45F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(52, 42).addBox(-5.5F, -5, -0.5F, 11, 10, 14), PartPose.offset(0, 0.5F, 13));
		PartDefinition stem = tail.addOrReplaceChild("stem", CubeListBuilder.create().texOffs(0, 66).addBox(-3, -3, -0.5F, 6, 6, 11), PartPose.offset(0, 0, 13));
		stem.addOrReplaceChild("fluke", CubeListBuilder.create().texOffs(40, 83).addBox(-13, 0, -2, 26, 0, 10), PartPose.offset(0, 0, 9));
		return LayerDefinition.create(mesh, 128, 128);
	}

	static LayerDefinition troll() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition hips = root.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(64, 42).addBox(-12, -4, -8, 24, 9, 16), PartPose.offset(0, 10, 0));
		PartDefinition torso = hips.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(0, 0).addBox(-13, -25, -8.5F, 26, 25, 17), PartPose.offsetAndRotation(0, -1, 0, 0.16F, 0, 0));
		torso.addOrReplaceChild("torso_2", CubeListBuilder.create().texOffs(68, 95).addBox(-6.5F, -4, -4.5F, 13, 8, 9), PartPose.offsetAndRotation(-5, -24, 8, 0.1F, -0.3F, -0.15F));
		torso.addOrReplaceChild("torso_3", CubeListBuilder.create().texOffs(112, 95).addBox(-5, -4.5F, -4, 10, 9, 8), PartPose.offsetAndRotation(6, -16.5F, 10, -0.2F, 0.2F, 0.1F));
		torso.addOrReplaceChild("torso_4", CubeListBuilder.create().texOffs(0, 113).addBox(-4.5F, -3, -3.5F, 9, 6, 7), PartPose.offsetAndRotation(-5, -8, 10, 0.2F, -0.1F, -0.2F));
		PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 42).addBox(-9.5F, -7, -12.5F, 19, 15, 13).texOffs(0, 95).addBox(-10, -10, -12.6F, 20, 4, 14).texOffs(32, 113).addBox(-2.5F, -1.5F, -16.5F, 5, 6, 5), PartPose.offsetAndRotation(0, -23, -9, -0.12F, 0, 0));
		head.addOrReplaceChild("tusk_r", CubeListBuilder.create().texOffs(70, 113).addBox(-1, -4, -1, 2, 4, 2), PartPose.offsetAndRotation(-5.5F, 7.5F, -13, 0, 0, -0.12F));
		head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(52, 113).addBox(-7, -2.5F, -1, 7, 5, 2), PartPose.offsetAndRotation(-9.5F, 0, -5, 0, -0.4F, 0.3F));
		PartDefinition arm_r = torso.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(86, 0).addBox(-5, -4, -5.5F, 10, 18, 11), PartPose.offsetAndRotation(-17.5F, -21, 0, -0.16F, 0, 0.16F));
		arm_r.addOrReplaceChild("fore_r", CubeListBuilder.create().texOffs(42, 70).addBox(-4.5F, 0, -5, 9, 13, 10).texOffs(80, 70).addBox(-6, 11, -7.3F, 12, 9, 13), PartPose.offsetAndRotation(0, 14, 0, -0.3F, 0, 0));
		root.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(0, 70).addBox(-5, 0, -5.5F, 10, 14, 11), PartPose.offset(-7, 10, 0));
		head.addOrReplaceChild("tusk_l", CubeListBuilder.create().texOffs(70, 113).addBox(-1, -4, -1, 2, 4, 2), PartPose.offsetAndRotation(5.5F, 7.5F, -13, 0, 0, 0.12F));
		head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(52, 113).addBox(0, -2.5F, -1, 7, 5, 2), PartPose.offsetAndRotation(9.5F, 0, -5, 0, 0.4F, -0.3F));
		PartDefinition arm_l = torso.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(86, 0).addBox(-5, -4, -5.5F, 10, 18, 11), PartPose.offsetAndRotation(17.5F, -21, 0, -0.16F, 0, -0.16F));
		arm_l.addOrReplaceChild("fore_l", CubeListBuilder.create().texOffs(42, 70).addBox(-4.5F, 0, -5, 9, 13, 10).texOffs(80, 70).addBox(-6, 11, -7.3F, 12, 9, 13), PartPose.offsetAndRotation(0, 14, 0, -0.3F, 0, 0));
		root.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(0, 70).addBox(-5, 0, -5.5F, 10, 14, 11), PartPose.offset(7, 10, 0));
		return LayerDefinition.create(mesh, 160, 128);
	}

	static LayerDefinition longship() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition hull = root.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(0, 133).addBox(-10, -5, -28, 20, 3, 56).texOffs(0, 73).addBox(-13, -10, -29, 26, 2, 58).texOffs(128, 192).addBox(-7.5F, -10, -40, 15, 2, 12).texOffs(34, 210).addBox(-4, -10, -45, 8, 2, 6).texOffs(128, 192).addBox(-7.5F, -10, 28, 15, 2, 12).texOffs(34, 210).addBox(-4, -10, 39, 8, 2, 6).texOffs(66, 210).addBox(-12.5F, -13, 8, 25, 2, 5).texOffs(66, 210).addBox(-12.5F, -13, -13, 25, 2, 5).texOffs(126, 210).addBox(-6, -13, -28.5F, 12, 2, 5).texOffs(0, 210).addBox(-6, -14, 25.5F, 12, 4, 5), PartPose.offset(0, 24, 0));
		hull.addOrReplaceChild("side_r", CubeListBuilder.create().texOffs(16, 0).addBox(-1, -13, -26, 2, 13, 52), PartPose.offsetAndRotation(-13.5F, -3, 0, 0, 0, -0.08F));
		hull.addOrReplaceChild("side_l", CubeListBuilder.create().texOffs(16, 0).addBox(-1, -13, -26, 2, 13, 52), PartPose.offsetAndRotation(13.5F, -3, 0, 0, 0, 0.08F));
		hull.addOrReplaceChild("bow_r", CubeListBuilder.create().texOffs(152, 133).addBox(-1, -14, -24.5F, 2, 14, 25), PartPose.offsetAndRotation(-13.3F, -3, -25.5F, 0, -0.52F, -0.05F));
		hull.addOrReplaceChild("bow_l", CubeListBuilder.create().texOffs(152, 133).addBox(-1, -14, -24.5F, 2, 14, 25), PartPose.offsetAndRotation(13.3F, -3, -25.5F, 0, 0.52F, 0.05F));
		hull.addOrReplaceChild("stern_r", CubeListBuilder.create().texOffs(152, 133).addBox(-1, -14, -0.5F, 2, 14, 25), PartPose.offsetAndRotation(-13.3F, -3, 25.5F, 0, 0.52F, -0.05F));
		hull.addOrReplaceChild("stern_l", CubeListBuilder.create().texOffs(152, 133).addBox(-1, -14, -0.5F, 2, 14, 25), PartPose.offsetAndRotation(13.3F, -3, 25.5F, 0, -0.52F, 0.05F));
		PartDefinition prow = hull.addOrReplaceChild("prow", CubeListBuilder.create().texOffs(230, 133).addBox(-2, -16, -2.5F, 4, 16, 5), PartPose.offsetAndRotation(0, -4, -46, 0.35F, 0, 0));
		PartDefinition prow_neck = prow.addOrReplaceChild("prow_neck", CubeListBuilder.create().texOffs(0, 192).addBox(-2, -14, -2, 4, 14, 4).texOffs(16, 192).addBox(0, -15, 2, 0, 14, 4), PartPose.offsetAndRotation(0, -15, 0, -0.3F, 0, 0));
		PartDefinition dragon = prow_neck.addOrReplaceChild("dragon", CubeListBuilder.create().texOffs(24, 192).addBox(-3, -6, -8.5F, 6, 7, 11).texOffs(182, 192).addBox(0, -11, -4.5F, 0, 5, 9), PartPose.offsetAndRotation(0, -14, 0, -0.05F, 0, 0));
		dragon.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(62, 210).addBox(-0.5F, -6, -0.5F, 1, 6, 1), PartPose.offsetAndRotation(-2.4F, -5, 1, -0.7F, 0, -0.3F));
		dragon.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(62, 210).addBox(-0.5F, -6, -0.5F, 1, 6, 1), PartPose.offsetAndRotation(2.4F, -5, 1, -0.7F, 0, 0.3F));
		PartDefinition post = hull.addOrReplaceChild("post", CubeListBuilder.create().texOffs(214, 133).addBox(-2, -18, -2, 4, 18, 4), PartPose.offsetAndRotation(0, -4, 46, -0.4F, 0, 0));
		PartDefinition post_tail = post.addOrReplaceChild("post_tail", CubeListBuilder.create().texOffs(200, 192).addBox(-1.5F, -9, -1.5F, 3, 9, 3), PartPose.offsetAndRotation(0, -17, 0, 0.75F, 0, 0));
		post_tail.addOrReplaceChild("post_curl", CubeListBuilder.create().texOffs(236, 192).addBox(-1.5F, -6, -1.5F, 3, 6, 3), PartPose.offsetAndRotation(0, -8, 0, 1.1F, 0, 0));
		PartDefinition mast = hull.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(0, 0).addBox(-2, -69, -2, 4, 69, 4).texOffs(212, 192).addBox(-3, -4, -3, 6, 4, 6), PartPose.offset(0, -9, 0));
		mast.addOrReplaceChild("yard", CubeListBuilder.create().texOffs(0, 219).addBox(-25, -3, -1.5F, 50, 3, 3), PartPose.offset(0, -62, -2.8F));
		mast.addOrReplaceChild("flag", CubeListBuilder.create().texOffs(94, 192).addBox(0, -4, 0, 0, 5, 10), PartPose.offset(0, -65, 2));
		hull.addOrReplaceChild("shield_r00", CubeListBuilder.create().texOffs(58, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(-15.3F, -8.5F, 21.2F, 0, 0, -0.12F));
		hull.addOrReplaceChild("shield_r01", CubeListBuilder.create().texOffs(76, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(-15.3F, -8.5F, 12.8F, 0, 0, -0.12F));
		hull.addOrReplaceChild("oar_r0", CubeListBuilder.create().texOffs(132, 219).addBox(-28, -1, -0.5F, 34, 1, 1).texOffs(106, 219).addBox(-36.5F, -1, -2, 9, 1, 4), PartPose.offset(-13, -14.5F, 17));
		hull.addOrReplaceChild("shield_r10", CubeListBuilder.create().texOffs(58, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(-15.3F, -8.5F, 4.2F, 0, 0, -0.12F));
		hull.addOrReplaceChild("shield_r11", CubeListBuilder.create().texOffs(76, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(-15.3F, -8.5F, -4.2F, 0, 0, -0.12F));
		hull.addOrReplaceChild("oar_r1", CubeListBuilder.create().texOffs(132, 219).addBox(-28, -1, -0.5F, 34, 1, 1).texOffs(106, 219).addBox(-36.5F, -1, -2, 9, 1, 4), PartPose.offset(-13, -14.5F, 0));
		hull.addOrReplaceChild("shield_r20", CubeListBuilder.create().texOffs(58, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(-15.3F, -8.5F, -12.8F, 0, 0, -0.12F));
		hull.addOrReplaceChild("shield_r21", CubeListBuilder.create().texOffs(76, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(-15.3F, -8.5F, -21.2F, 0, 0, -0.12F));
		hull.addOrReplaceChild("oar_r2", CubeListBuilder.create().texOffs(132, 219).addBox(-28, -1, -0.5F, 34, 1, 1).texOffs(106, 219).addBox(-36.5F, -1, -2, 9, 1, 4), PartPose.offset(-13, -14.5F, -17));
		hull.addOrReplaceChild("shield_l00", CubeListBuilder.create().texOffs(58, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(15.3F, -8.5F, 21.2F, 0, 0, 0.12F));
		hull.addOrReplaceChild("shield_l01", CubeListBuilder.create().texOffs(76, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(15.3F, -8.5F, 12.8F, 0, 0, 0.12F));
		hull.addOrReplaceChild("oar_l0", CubeListBuilder.create().texOffs(132, 219).addBox(-6, -1, -0.5F, 34, 1, 1).texOffs(106, 219).addBox(27.5F, -1, -2, 9, 1, 4), PartPose.offset(13, -14.5F, 17));
		hull.addOrReplaceChild("shield_l10", CubeListBuilder.create().texOffs(58, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(15.3F, -8.5F, 4.2F, 0, 0, 0.12F));
		hull.addOrReplaceChild("shield_l11", CubeListBuilder.create().texOffs(76, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(15.3F, -8.5F, -4.2F, 0, 0, 0.12F));
		hull.addOrReplaceChild("oar_l1", CubeListBuilder.create().texOffs(132, 219).addBox(-6, -1, -0.5F, 34, 1, 1).texOffs(106, 219).addBox(27.5F, -1, -2, 9, 1, 4), PartPose.offset(13, -14.5F, 0));
		hull.addOrReplaceChild("shield_l20", CubeListBuilder.create().texOffs(58, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(15.3F, -8.5F, -12.8F, 0, 0, 0.12F));
		hull.addOrReplaceChild("shield_l21", CubeListBuilder.create().texOffs(76, 192).addBox(-0.5F, -8, -4, 1, 8, 8), PartPose.offsetAndRotation(15.3F, -8.5F, -21.2F, 0, 0, 0.12F));
		hull.addOrReplaceChild("oar_l2", CubeListBuilder.create().texOffs(132, 219).addBox(-6, -1, -0.5F, 34, 1, 1).texOffs(106, 219).addBox(27.5F, -1, -2, 9, 1, 4), PartPose.offset(13, -14.5F, -17));
		hull.addOrReplaceChild("rudder", CubeListBuilder.create().texOffs(206, 133).addBox(-1, -8, -1, 2, 22, 2).texOffs(114, 192).addBox(-0.5F, 6, -1.5F, 1, 9, 6), PartPose.offsetAndRotation(-10.5F, -14, 36, 0, -0.5F, 0));
		return LayerDefinition.create(mesh, 256, 256);
	}

	static LayerDefinition longship_sail() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition sail0 = root.addOrReplaceChild("sail0", CubeListBuilder.create().texOffs(0, 0).addBox(-23, 0, 0, 46, 9, 0), PartPose.offsetAndRotation(0, 24, 0, -0.32F, 0, 0));
		PartDefinition sail1 = sail0.addOrReplaceChild("sail1", CubeListBuilder.create().texOffs(0, 9).addBox(-23, 0, 0, 46, 9, 0), PartPose.offsetAndRotation(0, 9, 0, 0.2F, 0, 0));
		PartDefinition sail2 = sail1.addOrReplaceChild("sail2", CubeListBuilder.create().texOffs(0, 18).addBox(-23, 0, 0, 46, 9, 0), PartPose.offsetAndRotation(0, 9, 0, 0.32F, 0, 0));
		sail2.addOrReplaceChild("sail3", CubeListBuilder.create().texOffs(0, 27).addBox(-23, 0, 0, 46, 9, 0), PartPose.offsetAndRotation(0, 9, 0, 0.14F, 0, 0));
		return LayerDefinition.create(mesh, 128, 64);
	}
}
