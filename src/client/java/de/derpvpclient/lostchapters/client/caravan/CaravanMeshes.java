package de.derpvpclient.lostchapters.client.caravan;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Netze der Karawanen-Figuren. Erzeugt von tools/caravan-mobs.py, dort ändern. */
final class CaravanMeshes {
	private CaravanMeshes() {}

	static LayerDefinition load_giant() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-23, -76, -37, 46, 34, 74).texOffs(0, 108).addBox(-19, -85, -30, 38, 9, 60).texOffs(192, 294).addBox(-24.5F, -45, 28.5F, 3, 9, 7).texOffs(230, 267).addBox(-24.5F, -45, 20.5F, 3, 14, 7).texOffs(40, 294).addBox(-24.5F, -45, 12.5F, 3, 12, 7).texOffs(172, 294).addBox(-24.5F, -45, 4.5F, 3, 10, 7).texOffs(148, 267).addBox(-24.5F, -45, -3.5F, 3, 15, 7).texOffs(20, 294).addBox(-24.5F, -45, -11.5F, 3, 13, 7).texOffs(128, 294).addBox(-24.5F, -45, -19.5F, 3, 11, 7).texOffs(212, 294).addBox(-24.5F, -45, -27.5F, 3, 9, 7).texOffs(0, 294).addBox(-24.5F, -45, -35.5F, 3, 14, 7).texOffs(192, 294).addBox(21.5F, -45, 28.5F, 3, 9, 7).texOffs(230, 267).addBox(21.5F, -45, 20.5F, 3, 14, 7).texOffs(40, 294).addBox(21.5F, -45, 12.5F, 3, 12, 7).texOffs(172, 294).addBox(21.5F, -45, 4.5F, 3, 10, 7).texOffs(148, 267).addBox(21.5F, -45, -3.5F, 3, 15, 7).texOffs(20, 294).addBox(21.5F, -45, -11.5F, 3, 13, 7).texOffs(128, 294).addBox(21.5F, -45, -19.5F, 3, 11, 7).texOffs(212, 294).addBox(21.5F, -45, -27.5F, 3, 9, 7).texOffs(0, 294).addBox(21.5F, -45, -35.5F, 3, 14, 7).texOffs(94, 315).addBox(-22, -44, -37.5F, 8, 9, 3).texOffs(0, 315).addBox(-13, -47, -37.5F, 8, 12, 3).texOffs(72, 315).addBox(-4, -45, -37.5F, 8, 10, 3).texOffs(232, 294).addBox(5, -48, -37.5F, 8, 13, 3).texOffs(50, 315).addBox(14, -46, -37.5F, 8, 11, 3), PartPose.offset(0, 24, 0));
		body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(168, 235).addBox(-3, 0, -1, 6, 24, 4).texOffs(22, 315).addBox(-4, 23, -2, 8, 9, 6), PartPose.offsetAndRotation(0, -68, 37, 0.15F, 0, 0));
		body.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(0, 177).addBox(-12, -17, -12, 24, 34, 24), PartPose.offsetAndRotation(0, -75, -40, 0.75F, 0, 0));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(150, 177).addBox(-12, -18, -15, 24, 24, 22).texOffs(188, 235).addBox(-10, -9, -23, 20, 15, 12).texOffs(0, 235).addBox(-13, -22, -17.5F, 26, 7, 25).texOffs(158, 315).addBox(-12.5F, -21, -19, 5, 6, 2).texOffs(116, 315).addBox(-7.5F, -21, -19, 5, 10, 2).texOffs(144, 315).addBox(-2.5F, -21, -19, 5, 8, 2).texOffs(172, 315).addBox(2.5F, -21, -19, 5, 6, 2).texOffs(130, 315).addBox(7.5F, -21, -19, 5, 10, 2), PartPose.offset(0, -84, -58));
		PartDefinition trunk = head.addOrReplaceChild("trunk", CubeListBuilder.create().texOffs(84, 267).addBox(-5, 0, -4.5F, 10, 14, 9), PartPose.offsetAndRotation(0, -3, -22, 0.2F, 0, 0));
		trunk.addOrReplaceChild("trunk_tip", CubeListBuilder.create().texOffs(60, 294).addBox(-4, 0, -4, 8, 11, 8), PartPose.offsetAndRotation(0, 13, 0, -0.35F, 0, 0));
		head.addOrReplaceChild("horn_r", CubeListBuilder.create().texOffs(92, 294).addBox(-8.5F, -5, -4.5F, 9, 10, 9).texOffs(0, 267).addBox(-14.5F, -1, -6.5F, 9, 18, 9).texOffs(36, 267).addBox(-14, 14, -17, 8, 8, 16).texOffs(148, 294).addBox(-13, 7, -21, 6, 12, 6), PartPose.offset(-12, -12, -2));
		head.addOrReplaceChild("ear_r", CubeListBuilder.create().texOffs(122, 267).addBox(-2.5F, 0, -5, 3, 13, 10), PartPose.offsetAndRotation(-12, -10, 3, 0, 0, 0.45F));
		head.addOrReplaceChild("horn_l", CubeListBuilder.create().texOffs(92, 294).addBox(-0.5F, -5, -4.5F, 9, 10, 9).texOffs(0, 267).addBox(5.5F, -1, -6.5F, 9, 18, 9).texOffs(36, 267).addBox(6, 14, -17, 8, 8, 16).texOffs(148, 294).addBox(7, 7, -21, 6, 12, 6), PartPose.offset(12, -12, -2));
		head.addOrReplaceChild("ear_l", CubeListBuilder.create().texOffs(122, 267).addBox(-0.5F, 0, -5, 3, 13, 10), PartPose.offsetAndRotation(12, -10, 3, 0, 0, -0.45F));
		root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(96, 177).addBox(-6.5F, 0, -7, 13, 40, 14).texOffs(102, 235).addBox(-8, 0, -8.5F, 16, 14, 17).texOffs(168, 267).addBox(-7.5F, 40, -8, 15, 6, 16), PartPose.offset(-14, -22, -24));
		root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(96, 177).addBox(-6.5F, 0, -7, 13, 40, 14).texOffs(102, 235).addBox(-8, 0, -8.5F, 16, 14, 17).texOffs(168, 267).addBox(-7.5F, 40, -8, 15, 6, 16), PartPose.offset(14, -22, -24));
		root.addOrReplaceChild("leg2", CubeListBuilder.create().texOffs(96, 177).addBox(-6.5F, 0, -7, 13, 40, 14).texOffs(102, 235).addBox(-8, 0, -8.5F, 16, 14, 17).texOffs(168, 267).addBox(-7.5F, 40, -8, 15, 6, 16), PartPose.offset(-14, -22, 25));
		root.addOrReplaceChild("leg3", CubeListBuilder.create().texOffs(96, 177).addBox(-6.5F, 0, -7, 13, 40, 14).texOffs(102, 235).addBox(-8, 0, -8.5F, 16, 14, 17).texOffs(168, 267).addBox(-7.5F, 40, -8, 15, 6, 16), PartPose.offset(14, -22, 25));
		return LayerDefinition.create(mesh, 256, 512);
	}

	static LayerDefinition load_giant_gear() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition gear = root.addOrReplaceChild("gear", CubeListBuilder.create().texOffs(0, 77).addBox(-25, -86, -23, 50, 18, 50), PartPose.offset(0, 24, 0));
		PartDefinition shop = gear.addOrReplaceChild("shop", CubeListBuilder.create().texOffs(200, 77).addBox(-31, -88, -31, 62, 4, 62).texOffs(108, 205).addBox(-29, -134, 25, 4, 46, 4).texOffs(108, 205).addBox(-29, -134, -29, 4, 46, 4).texOffs(108, 205).addBox(25, -134, 25, 4, 46, 4).texOffs(108, 205).addBox(25, -134, -29, 4, 46, 4).texOffs(140, 0).addBox(-33, -137, -35, 66, 5, 70).texOffs(0, 145).addBox(-25, -143, -27, 50, 6, 54).texOffs(304, 205).addBox(-17, -149, -19, 34, 6, 38).texOffs(210, 259).addBox(-8, -155, -9, 16, 6, 18).texOffs(0, 0).addBox(-33, -133, -35, 0, 7, 70).texOffs(0, 291).addBox(-33, -133, 35, 66, 7, 0).texOffs(0, 0).addBox(33, -133, -35, 0, 7, 70).texOffs(0, 291).addBox(-33, -133, -35, 66, 7, 0).texOffs(208, 145).addBox(-30, -97, -25, 1, 9, 50).texOffs(208, 145).addBox(29, -97, -25, 1, 9, 50).texOffs(322, 259).addBox(15, -99, 15, 12, 11, 12).texOffs(370, 259).addBox(15, -108, 16, 10, 9, 10).texOffs(150, 259).addBox(2, -104, 16, 12, 16, 12).texOffs(486, 259).addBox(-28.5F, -128, -28.5F, 5, 6, 5).texOffs(486, 259).addBox(-28.5F, -128, 23.5F, 5, 6, 5).texOffs(310, 145).addBox(-34, -80, -20, 10, 10, 44).texOffs(278, 259).addBox(-35.5F, -70, -23.5F, 11, 13, 11).texOffs(486, 259).addBox(23.5F, -128, -28.5F, 5, 6, 5).texOffs(486, 259).addBox(23.5F, -128, 23.5F, 5, 6, 5).texOffs(0, 205).addBox(24, -80, -20, 10, 10, 44).texOffs(278, 259).addBox(24.5F, -70, -23.5F, 11, 13, 11).texOffs(198, 259).addBox(-1.5F, -179, 12.5F, 3, 24, 3), PartPose.offset(0, 0, 0));
		shop.addOrReplaceChild("flag", CubeListBuilder.create().texOffs(0, 259).addBox(-0.5F, -12, 0, 1, 12, 20), PartPose.offset(0, -167, 15.5F));
		PartDefinition collar = gear.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(42, 259).addBox(-14, 4, -17, 28, 5, 26), PartPose.offset(0, -84, -58));
		collar.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(410, 259).addBox(-3.5F, 2, -4.5F, 7, 8, 7).texOffs(140, 291).addBox(-1.5F, 9, -2.5F, 3, 3, 3), PartPose.offset(0, 8, -18));
		gear.addOrReplaceChild("pack", CubeListBuilder.create().texOffs(124, 205).addBox(-22, -87, -23, 44, 2, 46).texOffs(438, 259).addBox(-18, -89, -20, 12, 2, 12).texOffs(438, 259).addBox(-18, -89, 7, 12, 2, 12).texOffs(438, 259).addBox(6, -89, -20, 12, 2, 12).texOffs(438, 259).addBox(6, -89, 7, 12, 2, 12), PartPose.offset(0, 0, 0));
		gear.addOrReplaceChild("chest0", CubeListBuilder.create().texOffs(448, 205).addBox(-6, -6, -10, 12, 14, 20).texOffs(132, 291).addBox(6, -1, -1.5F, 1, 4, 3), PartPose.offset(30, -66, -12));
		gear.addOrReplaceChild("chest1", CubeListBuilder.create().texOffs(448, 205).addBox(-6, -6, -10, 12, 14, 20).texOffs(132, 291).addBox(-7, -1, -1.5F, 1, 4, 3), PartPose.offset(-30, -66, -12));
		gear.addOrReplaceChild("chest2", CubeListBuilder.create().texOffs(448, 205).addBox(-6, -6, -10, 12, 14, 20).texOffs(132, 291).addBox(6, -1, -1.5F, 1, 4, 3), PartPose.offset(30, -66, 14));
		gear.addOrReplaceChild("chest3", CubeListBuilder.create().texOffs(448, 205).addBox(-6, -6, -10, 12, 14, 20).texOffs(132, 291).addBox(-7, -1, -1.5F, 1, 4, 3), PartPose.offset(-30, -66, 14));
		return LayerDefinition.create(mesh, 512, 512);
	}

	static LayerDefinition ostrich() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-7, -13, -10.5F, 14, 13, 21).texOffs(70, 0).addBox(-9, -11, -7.5F, 2, 10, 17).texOffs(70, 0).addBox(7, -11, -7.5F, 2, 10, 17), PartPose.offset(0, 4, 1));
		body.addOrReplaceChild("body_1", CubeListBuilder.create().texOffs(12, 34).addBox(-5.5F, -4, -3, 11, 8, 6), PartPose.offsetAndRotation(0, -10, 12, -0.5F, 0, 0));
		body.addOrReplaceChild("body_2", CubeListBuilder.create().texOffs(0, 52).addBox(-3.5F, -3, -2, 7, 6, 4), PartPose.offsetAndRotation(0, -14, 14, -0.8F, 0, 0));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(94, 34).addBox(-3, -4, -3, 6, 5, 6).texOffs(108, 0).addBox(-2, -23, -2, 4, 20, 4), PartPose.offset(0, -9, -10));
		neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(46, 34).addBox(-3.5F, -6, -4.5F, 7, 6, 7).texOffs(44, 52).addBox(-2.5F, -2, -9.5F, 5, 2, 5).texOffs(64, 52).addBox(-2.5F, -9, 0, 5, 3, 0), PartPose.offset(0, -23, 0));
		root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(74, 34).addBox(-2.5F, -1, -2.5F, 5, 7, 5).texOffs(0, 34).addBox(-1.5F, 6, -1.5F, 3, 15, 3).texOffs(22, 52).addBox(-2, 19, -5.5F, 4, 2, 7), PartPose.offset(-4.5F, 3, 1));
		root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(74, 34).addBox(-2.5F, -1, -2.5F, 5, 7, 5).texOffs(0, 34).addBox(-1.5F, 6, -1.5F, 3, 15, 3).texOffs(22, 52).addBox(-2, 19, -5.5F, 4, 2, 7), PartPose.offset(4.5F, 3, 1));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition jerboa() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3, -6, -4, 6, 6, 8), PartPose.offset(0, 20, 0));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 14).addBox(-3, -5, -4, 6, 5, 6).texOffs(16, 25).addBox(-1.5F, -2, -6, 3, 2, 2), PartPose.offset(0, -4, -3));
		head.addOrReplaceChild("ear0", CubeListBuilder.create().texOffs(24, 14).addBox(-2.6F, -8, -0.5F, 4, 8, 1), PartPose.offsetAndRotation(-2, -4, 1, -0.2F, 0, -0.3F));
		root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(34, 14).addBox(-1, -1, -2, 2, 4, 4).texOffs(46, 14).addBox(-1, 4, -5.5F, 2, 1, 7), PartPose.offset(-3, 19, 1.5F));
		body.addOrReplaceChild("arm0", CubeListBuilder.create().texOffs(26, 25).addBox(-0.5F, -0.5F, -0.9F, 1, 3, 1), PartPose.offset(-2, -2, -4));
		head.addOrReplaceChild("ear1", CubeListBuilder.create().texOffs(24, 14).addBox(-1.4F, -8, -0.5F, 4, 8, 1), PartPose.offsetAndRotation(2, -4, 1, -0.2F, 0, 0.3F));
		root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(34, 14).addBox(-1, -1, -2, 2, 4, 4).texOffs(46, 14).addBox(-1, 4, -5.5F, 2, 1, 7), PartPose.offset(3, 19, 1.5F));
		body.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(26, 25).addBox(-0.5F, -0.5F, -0.9F, 1, 3, 1), PartPose.offset(2, -2, -4));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(28, 0).addBox(-0.5F, -1, -0.5F, 1, 1, 11), PartPose.offsetAndRotation(0, -2, 4, -0.35F, 0, 0));
		tail.addOrReplaceChild("tuft", CubeListBuilder.create().texOffs(0, 25).addBox(-1.5F, -1.5F, -0.5F, 3, 3, 5), PartPose.offsetAndRotation(0, -0.5F, 10, -0.4F, 0, 0));
		return LayerDefinition.create(mesh, 64, 64);
	}

	static LayerDefinition jar_crawler() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition crab = root.addOrReplaceChild("crab", CubeListBuilder.create().texOffs(56, 0).addBox(-5, -8, -6, 10, 5, 10), PartPose.offset(0, 24, 0));
		PartDefinition head = crab.addOrReplaceChild("head", CubeListBuilder.create().texOffs(96, 0).addBox(-4.5F, -4, -4, 9, 6, 6), PartPose.offset(0, -6, -6));
		head.addOrReplaceChild("stalk0", CubeListBuilder.create().texOffs(82, 35).addBox(-0.5F, -4, -0.5F, 1, 4, 1).texOffs(70, 35).addBox(-1.5F, -7, -1.5F, 3, 3, 3), PartPose.offsetAndRotation(-2.5F, -4, -2, 0.1F, 0, -0.25F));
		crab.addOrReplaceChild("leg00", CubeListBuilder.create().texOffs(86, 35).addBox(-6, -2, -1, 6, 2, 2).texOffs(22, 35).addBox(-7, -1, -1, 2, 6, 2), PartPose.offsetAndRotation(-5, -5, -4, 0, -0.35F, 0));
		crab.addOrReplaceChild("leg01", CubeListBuilder.create().texOffs(86, 35).addBox(-6, -2, -1, 6, 2, 2).texOffs(22, 35).addBox(-7, -1, -1, 2, 6, 2), PartPose.offset(-5, -5, 0));
		crab.addOrReplaceChild("leg02", CubeListBuilder.create().texOffs(86, 35).addBox(-6, -2, -1, 6, 2, 2).texOffs(22, 35).addBox(-7, -1, -1, 2, 6, 2), PartPose.offsetAndRotation(-5, -5, 4, 0, 0.35F, 0));
		crab.addOrReplaceChild("claw0", CubeListBuilder.create().texOffs(30, 35).addBox(-2.5F, -3, -4.5F, 3, 3, 5).texOffs(0, 35).addBox(-4, -4, -8.5F, 6, 5, 5).texOffs(46, 35).addBox(-4, -3.5F, -12, 2, 4, 4).texOffs(58, 35).addBox(0, -3.5F, -12, 2, 4, 4), PartPose.offsetAndRotation(-5, -4, -6, 0, -0.3F, 0));
		head.addOrReplaceChild("stalk1", CubeListBuilder.create().texOffs(82, 35).addBox(-0.5F, -4, -0.5F, 1, 4, 1).texOffs(70, 35).addBox(-1.5F, -7, -1.5F, 3, 3, 3), PartPose.offsetAndRotation(2.5F, -4, -2, 0.1F, 0, 0.25F));
		crab.addOrReplaceChild("leg10", CubeListBuilder.create().texOffs(86, 35).addBox(0, -2, -1, 6, 2, 2).texOffs(22, 35).addBox(5, -1, -1, 2, 6, 2), PartPose.offsetAndRotation(5, -5, -4, 0, 0.35F, 0));
		crab.addOrReplaceChild("leg11", CubeListBuilder.create().texOffs(86, 35).addBox(0, -2, -1, 6, 2, 2).texOffs(22, 35).addBox(5, -1, -1, 2, 6, 2), PartPose.offset(5, -5, 0));
		crab.addOrReplaceChild("leg12", CubeListBuilder.create().texOffs(86, 35).addBox(0, -2, -1, 6, 2, 2).texOffs(22, 35).addBox(5, -1, -1, 2, 6, 2), PartPose.offsetAndRotation(5, -5, 4, 0, -0.35F, 0));
		crab.addOrReplaceChild("claw1", CubeListBuilder.create().texOffs(30, 35).addBox(-0.5F, -3, -4.5F, 3, 3, 5).texOffs(0, 35).addBox(-2, -4, -8.5F, 6, 5, 5).texOffs(46, 35).addBox(-2, -3.5F, -12, 2, 4, 4).texOffs(58, 35).addBox(2, -3.5F, -12, 2, 4, 4), PartPose.offsetAndRotation(5, -4, -6, 0, 0.3F, 0));
		PartDefinition jar = root.addOrReplaceChild("jar", CubeListBuilder.create().texOffs(0, 23).addBox(-5, -2, -5, 10, 2, 10).texOffs(0, 0).addBox(-7, -11, -7, 14, 9, 14).texOffs(80, 23).addBox(-4, -14, -4, 8, 3, 8).texOffs(40, 23).addBox(-5, -16, -5, 10, 2, 10), PartPose.offset(0, 24, 0));
		jar.addOrReplaceChild("eyes", CubeListBuilder.create().texOffs(102, 35).addBox(-3, -13, -4.3F, 2, 2, 1).texOffs(102, 35).addBox(1, -13, -4.3F, 2, 2, 1), PartPose.offset(0, 0, 0));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition sand_scorpion() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-8, -6, -10, 16, 6, 20).texOffs(72, 0).addBox(-6, -8, -7, 12, 2, 16).texOffs(0, 57).addBox(-6, -5, -16, 12, 5, 6), PartPose.offset(0, 20, 0));
		body.addOrReplaceChild("leg00", CubeListBuilder.create().texOffs(92, 57).addBox(-9, -2, -1, 9, 2, 2).texOffs(76, 57).addBox(-10, -1, -1, 2, 7, 2), PartPose.offsetAndRotation(-8, -2, -7, 0, -0.45F, 0));
		body.addOrReplaceChild("leg01", CubeListBuilder.create().texOffs(92, 57).addBox(-9, -2, -1, 9, 2, 2).texOffs(76, 57).addBox(-10, -1, -1, 2, 7, 2), PartPose.offsetAndRotation(-8, -2, -2, 0, -0.15F, 0));
		body.addOrReplaceChild("leg02", CubeListBuilder.create().texOffs(92, 57).addBox(-9, -2, -1, 9, 2, 2).texOffs(76, 57).addBox(-10, -1, -1, 2, 7, 2), PartPose.offsetAndRotation(-8, -2, 3, 0, 0.15F, 0));
		body.addOrReplaceChild("leg03", CubeListBuilder.create().texOffs(92, 57).addBox(-9, -2, -1, 9, 2, 2).texOffs(76, 57).addBox(-10, -1, -1, 2, 7, 2), PartPose.offsetAndRotation(-8, -2, 8, 0, 0.45F, 0));
		PartDefinition claw0 = body.addOrReplaceChild("claw0", CubeListBuilder.create().texOffs(88, 26).addBox(-3.5F, -3, -10.5F, 3, 3, 11), PartPose.offsetAndRotation(-7, -2, -11, 0, -0.35F, 0));
		PartDefinition hand0 = claw0.addOrReplaceChild("hand0", CubeListBuilder.create().texOffs(52, 43).addBox(-4, -3, -6.5F, 8, 6, 7).texOffs(36, 57).addBox(-4, -2, -13.5F, 3, 4, 7), PartPose.offsetAndRotation(-2, -1, -11, 0, 0.3F, 0));
		hand0.addOrReplaceChild("pinch0", CubeListBuilder.create().texOffs(56, 57).addBox(-1.5F, -2, -7.5F, 3, 4, 7), PartPose.offset(2.5F, 0, -6));
		body.addOrReplaceChild("leg10", CubeListBuilder.create().texOffs(92, 57).addBox(0, -2, -1, 9, 2, 2).texOffs(76, 57).addBox(8, -1, -1, 2, 7, 2), PartPose.offsetAndRotation(8, -2, -7, 0, 0.45F, 0));
		body.addOrReplaceChild("leg11", CubeListBuilder.create().texOffs(92, 57).addBox(0, -2, -1, 9, 2, 2).texOffs(76, 57).addBox(8, -1, -1, 2, 7, 2), PartPose.offsetAndRotation(8, -2, -2, 0, 0.15F, 0));
		body.addOrReplaceChild("leg12", CubeListBuilder.create().texOffs(92, 57).addBox(0, -2, -1, 9, 2, 2).texOffs(76, 57).addBox(8, -1, -1, 2, 7, 2), PartPose.offsetAndRotation(8, -2, 3, 0, -0.15F, 0));
		body.addOrReplaceChild("leg13", CubeListBuilder.create().texOffs(92, 57).addBox(0, -2, -1, 9, 2, 2).texOffs(76, 57).addBox(8, -1, -1, 2, 7, 2), PartPose.offsetAndRotation(8, -2, 8, 0, -0.45F, 0));
		PartDefinition claw1 = body.addOrReplaceChild("claw1", CubeListBuilder.create().texOffs(88, 26).addBox(0.5F, -3, -10.5F, 3, 3, 11), PartPose.offsetAndRotation(7, -2, -11, 0, 0.35F, 0));
		PartDefinition hand1 = claw1.addOrReplaceChild("hand1", CubeListBuilder.create().texOffs(52, 43).addBox(-4, -3, -6.5F, 8, 6, 7).texOffs(36, 57).addBox(-4, -2, -13.5F, 3, 4, 7), PartPose.offsetAndRotation(2, -1, -11, 0, -0.3F, 0));
		hand1.addOrReplaceChild("pinch1", CubeListBuilder.create().texOffs(56, 57).addBox(-1.5F, -2, -7.5F, 3, 4, 7), PartPose.offset(2.5F, 0, -6));
		PartDefinition tail0 = body.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(0, 26).addBox(-4, -9, -4, 8, 9, 8), PartPose.offsetAndRotation(0, -4, 9, -0.75F, 0, 0));
		PartDefinition tail1 = tail0.addOrReplaceChild("tail1", CubeListBuilder.create().texOffs(32, 26).addBox(-3.5F, -9, -3.5F, 7, 9, 7), PartPose.offsetAndRotation(0, -8, 0, 0.35F, 0, 0));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(60, 26).addBox(-3.5F, -9, -3.5F, 7, 9, 7), PartPose.offsetAndRotation(0, -8, 0, 0.6F, 0, 0));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(0, 43).addBox(-3, -8, -3, 6, 8, 6), PartPose.offsetAndRotation(0, -8, 0, 0.75F, 0, 0));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create().texOffs(82, 43).addBox(-2.5F, -7, -2.5F, 5, 7, 5), PartPose.offsetAndRotation(0, -7, 0, 0.65F, 0, 0));
		PartDefinition sting = tail4.addOrReplaceChild("sting", CubeListBuilder.create().texOffs(24, 43).addBox(-3.5F, -7, -3.5F, 7, 7, 7), PartPose.offsetAndRotation(0, -6, 0, 0.7F, 0, 0));
		sting.addOrReplaceChild("sting_21", CubeListBuilder.create().texOffs(84, 57).addBox(-1, -3, -1, 2, 6, 2), PartPose.offsetAndRotation(0, -10, -1, 0.35F, 0, 0));
		return LayerDefinition.create(mesh, 128, 128);
	}

	static LayerDefinition caravan_trader() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(60, 0).addBox(-4, -9, -4, 8, 9, 8).texOffs(0, 27).addBox(-5, -10, -5, 10, 4, 10).texOffs(96, 27).addBox(-4, -13, -4, 8, 3, 8).texOffs(0, 41).addBox(-4, -8, 4.5F, 8, 10, 1), PartPose.offset(0, 0, 0));
		head.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(42, 41).addBox(-1, -1, -2, 2, 4, 2), PartPose.offset(0, -4, -4));
		root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(32, 0).addBox(-4, -24, -3, 8, 12, 6).texOffs(0, 0).addBox(-4.5F, -23, -3.5F, 9, 20, 7, new CubeDeformation(0.25F)).texOffs(58, 27).addBox(-5, -24, -4.5F, 10, 3, 9), PartPose.offset(0, 24, 0));
		root.addOrReplaceChild("arms", CubeListBuilder.create().texOffs(40, 27).addBox(-8, -2, -2.5F, 4, 8, 5).texOffs(40, 27).addBox(4, -2, -2.5F, 4, 8, 5).texOffs(18, 41).addBox(-4, 2, -2, 8, 4, 4), PartPose.offsetAndRotation(0, 3, -1, -0.75F, 0, 0));
		root.addOrReplaceChild("leg0", CubeListBuilder.create().texOffs(92, 0).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-2, 12, 0));
		root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(92, 0).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(2, 12, 0));
		return LayerDefinition.create(mesh, 128, 64);
	}

	static LayerDefinition sand_sailer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition hull = root.addOrReplaceChild("hull", CubeListBuilder.create().texOffs(12, 0).addBox(-12, -3, -23, 4, 3, 46).texOffs(138, 153).addBox(-11.5F, -8, 12.5F, 3, 5, 3).texOffs(138, 153).addBox(-11.5F, -8, -11.5F, 3, 5, 3).texOffs(12, 0).addBox(8, -3, -23, 4, 3, 46).texOffs(138, 153).addBox(8.5F, -8, 12.5F, 3, 5, 3).texOffs(138, 153).addBox(8.5F, -8, -11.5F, 3, 5, 3).texOffs(88, 69).addBox(-13, -10, -16, 26, 3, 38).texOffs(72, 153).addBox(-11, -17, 19.5F, 22, 7, 3).texOffs(122, 153).addBox(-2, -15, -11, 4, 5, 4), PartPose.offset(0, 24, 0));
		hull.addOrReplaceChild("hull_1", CubeListBuilder.create().texOffs(44, 153).addBox(-2, -1.5F, -5, 4, 3, 10), PartPose.offsetAndRotation(-10, -4.5F, -25, -0.6F, 0, 0));
		hull.addOrReplaceChild("hull_2", CubeListBuilder.create().texOffs(44, 153).addBox(-2, -1.5F, -5, 4, 3, 10), PartPose.offsetAndRotation(10, -4.5F, -25, -0.6F, 0, 0));
		PartDefinition mast = hull.addOrReplaceChild("mast", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -66, -1.5F, 3, 66, 3).texOffs(0, 69).addBox(-1, -16, -1, 2, 2, 42), PartPose.offset(0, -10, -9));
		mast.addOrReplaceChild("sail", CubeListBuilder.create().texOffs(112, 0).addBox(-0.5F, -8, 1, 1, 7, 38).texOffs(0, 113).addBox(-0.5F, -15, 1, 1, 7, 33).texOffs(68, 113).addBox(-0.5F, -22, 1, 1, 7, 28).texOffs(126, 113).addBox(-0.5F, -29, 1, 1, 7, 23).texOffs(174, 113).addBox(-0.5F, -36, 1, 1, 7, 18).texOffs(212, 113).addBox(-0.5F, -43, 1, 1, 7, 13).texOffs(26, 153).addBox(-0.5F, -50, 1, 1, 7, 8), PartPose.offset(0, -15, 1));
		mast.addOrReplaceChild("pennant", CubeListBuilder.create().texOffs(0, 153).addBox(-0.5F, -6, 0, 1, 6, 12), PartPose.offset(0, -60, 1.5F));
		return LayerDefinition.create(mesh, 256, 256);
	}
}
