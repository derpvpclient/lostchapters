package de.derpvpclient.lostchapters.client.dungeon;

import de.derpvpclient.lostchapters.dungeon.CryptKnight;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;

/**
 * Gruftritter, der „Hohle König“: hoher, schlanker Harnisch mit Hörnerkrone, aufgebrochener Brust voller Seelenlicht,
 * Königsmantel und dem Großschwert Zackenkrone in der rechten Hand (tools/knight-blade.js). Textur 128 x 128 plus Leuchtbild,
 * gemalt in tools/knight-designs.js; die Waffe liegt ab 0,64.
 */
public class CryptKnightModel extends HumanoidModel<CryptKnightModel.State> {
	public static class State extends HumanoidRenderState {
		public byte mode;
		public float modeAge;
	}

	private final ModelPart cape;
	private final ModelPart sword;

	public CryptKnightModel(ModelPart root) {
		super(root);
		this.cape = root.getChild("body").getChild("cape");
		this.sword = root.getChild("right_arm").getChild("sword");
	}

	private static CubeListBuilder c() {
		return CubeListBuilder.create();
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
		PartDefinition root = mesh.getRoot();
		// Helm mit Kronreif: vier Zacken an den Ecken und einer in der Mitte.
		PartDefinition head = root.addOrReplaceChild("head", c().texOffs(0, 0).addBox(-4, -9, -4, 8, 9, 8)
			.texOffs(32, 0).addBox(-4, -12, -4, 1, 3, 1).addBox(3, -12, -4, 1, 3, 1).addBox(-4, -12, 3, 1, 3, 1).addBox(3, -12, 3, 1, 3, 1)
			.addBox(-0.5F, -13, -4.5F, 1, 4, 1), PartPose.offset(0, -10, 0));
		head.addOrReplaceChild("hat", c(), PartPose.ZERO);
		// Hörner: ein Stück waagerecht aus der Helmseite, dann nach oben gebogen.
		for (int side = 0; side < 2; side++) {
			float s = side == 0 ? -1 : 1;
			CubeListBuilder base = (side == 0 ? c() : c().mirror()).texOffs(40, 0).addBox(side == 0 ? -3 : 0, -1, -1, 3, 2, 2);
			PartDefinition horn = head.addOrReplaceChild(side == 0 ? "horn_r" : "horn_l", base, PartPose.offsetAndRotation(s * 4, -6, 0, 0, 0, s * 0.2F));
			horn.addOrReplaceChild("tip", (side == 0 ? c() : c().mirror()).texOffs(50, 0).addBox(-1, -5, -1, 2, 5, 2),
				PartPose.offsetAndRotation(s * 2.5F, 0, 0, 0, 0, s * 0.35F));
		}
		PartDefinition body = root.addOrReplaceChild("body", c().texOffs(0, 17).addBox(-6, 0, -3.5F, 12, 10, 7)
			.texOffs(38, 17).addBox(-4, 10, -2.5F, 8, 8, 5), PartPose.offset(0, -10, 0));
		// Mantelkragen über den Schultern, damit der Königsmantel auch von vorn zu sehen ist.
		body.addOrReplaceChild("mantle", c().texOffs(0, 56).addBox(-6.5F, -1.5F, -4, 13, 2, 6), PartPose.ZERO);
		body.addOrReplaceChild("cape", c().texOffs(64, 17).addBox(-6, 0, 0, 12, 30, 1), PartPose.offsetAndRotation(0, 0.5F, 3.5F, 0.08F, 0, 0));
		PartDefinition rightArm = root.addOrReplaceChild("right_arm", c().texOffs(0, 34).addBox(-2, -2, -2, 4, 16, 4)
			.texOffs(16, 34).addBox(-4, -4, -4, 7, 3, 8).texOffs(16, 45).addBox(-3.5F, -1, -3.5F, 6, 3, 7), PartPose.offset(-8, -8, 0));
		root.addOrReplaceChild("left_arm", c().mirror().texOffs(0, 34).addBox(-2, -2, -2, 4, 16, 4)
			.texOffs(16, 34).addBox(-3, -4, -4, 7, 3, 8).texOffs(16, 45).addBox(-2.5F, -1, -3.5F, 6, 3, 7), PartPose.offset(8, -8, 0));
		// Großschwert Zackenkrone: Griff, Knauf, Kronenreif mit fünf Zacken, gezinkte Klinge, Runenleiste (eine Spur dicker,
		// damit sie im Item allein leuchtet). Maße und Textur wie PARTS in tools/knight-blade.js.
		rightArm.addOrReplaceChild("sword", c()
			.texOffs(0, 64).addBox(-1, -4, -1, 2, 8, 2)
			.texOffs(8, 64).addBox(-1.5F, 4, -1.5F, 3, 3, 3)
			.texOffs(20, 64).addBox(-7, -7, -1.5F, 14, 3, 3)
			.texOffs(20, 70).addBox(-7, -9, -1.5F, 14, 2, 3)
			.texOffs(0, 80).addBox(-5, -34, -0.5F, 10, 28, 1)
			.texOffs(24, 80).addBox(-1, -31, -0.5F, 2, 21, 1, new CubeDeformation(0, 0, 0.1F)),
			PartPose.offset(0, 13, 0));
		// Kräftige Beine mit Kniebuckel und Eisenschuh.
		for (int side = 0; side < 2; side++) {
			CubeListBuilder leg = (side == 0 ? c() : c().mirror()).texOffs(94, 10).addBox(-2.5F, 0, -2.5F, 5, 16, 5)
				.texOffs(46, 54).addBox(-2.5F, 5, -3.1F, 5, 3, 2).texOffs(60, 54).addBox(-3, 13, -4, 6, 3, 7);
			root.addOrReplaceChild(side == 0 ? "right_leg" : "left_leg", leg, PartPose.offset(side == 0 ? -2.6F : 2.6F, 8, 0));
		}
		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void setupAnim(State state) {
		super.setupAnim(state);
		float t = state.ageInTicks, a = state.modeAge, walk = Math.min(1.0F, state.walkAnimationSpeed);
		float breathe = Mth.sin(t * 0.08F);
		// Schwerer Gang: kürzere Schritte, dafür wippt der Oberkörper; im Stand atmet er sichtbar.
		this.rightLeg.xRot *= 0.7F;
		this.leftLeg.xRot *= 0.7F;
		float bob = Math.abs(Mth.cos(state.walkAnimationPos * 0.6662F)) * walk * 1.0F + breathe * 0.4F;
		this.body.y += bob;
		this.head.y += bob;
		this.rightArm.y += bob;
		this.leftArm.y += bob;
		this.body.yRot = Mth.cos(state.walkAnimationPos * 0.6662F) * walk * 0.12F;
		this.head.xRot += 0.08F; // leicht gesenkter Königsblick
		// Kampfhaltung: Klinge schräg vor dem Körper nach oben, gut in der Faust zu sehen; die Linke leicht vorgestreckt.
		this.rightArm.xRot = this.rightArm.xRot * 0.25F - 0.75F + breathe * 0.03F;
		this.rightArm.yRot = -0.15F;
		this.rightArm.zRot = 0.08F;
		this.sword.xRot = 1.05F;
		this.sword.zRot = -0.25F;
		this.leftArm.xRot = this.leftArm.xRot * 0.6F - 0.25F;
		this.leftArm.zRot = -0.12F;
		this.cape.xRot = 0.08F + walk * 0.55F + breathe * 0.03F;

		switch (state.mode) {
			case CryptKnight.MODE_DORMANT -> {
				// Wacht: Kopf gesenkt, beide Hände auf dem Knauf, Klinge senkrecht vor sich.
				this.head.xRot = 0.55F;
				this.rightArm.xRot = -0.95F;
				this.rightArm.yRot = 0.35F;
				this.leftArm.xRot = -0.95F;
				this.leftArm.yRot = -0.55F;
				this.sword.xRot = 0.95F; // Klinge senkrecht vor dem Gesicht, wie ein Gruß
				this.cape.xRot = 0.04F;
			}
			case CryptKnight.MODE_DASH_WINDUP -> {
				this.body.xRot = 0.25F;
				this.rightArm.xRot = 0.5F;
				this.sword.xRot = 1.9F;
				this.leftArm.xRot = -1.0F;
			}
			case CryptKnight.MODE_DASH -> {
				this.body.xRot = 0.35F;
				this.rightArm.xRot = -1.25F;
				this.sword.xRot = 2.8F;
				this.cape.xRot = 1.1F;
				this.rightLeg.xRot *= 1.6F;
				this.leftLeg.xRot *= 1.6F;
			}
			case CryptKnight.MODE_STUN -> {
				this.head.xRot = 0.7F;
				this.body.xRot = 0.3F;
				this.body.zRot = Mth.sin(t * 0.25F) * 0.08F;
				this.rightArm.xRot = 0.2F;
				this.leftArm.xRot = 0.2F;
				this.sword.xRot = 2.4F;
			}
			case CryptKnight.MODE_SLAM_WINDUP -> {
				// Schwert hoch über den Kopf, beide Hände am Griff.
				float up = Math.min(1.0F, a / 8.0F);
				this.rightArm.xRot = Mth.lerp(up, -0.6F, -2.9F);
				this.leftArm.xRot = Mth.lerp(up, 0.0F, -2.9F);
				this.leftArm.yRot = -0.5F * up;
				this.rightArm.yRot = 0.3F * up;
				this.sword.xRot = Mth.lerp(up, 0.2F, 2.9F); // Klinge senkrecht in den Himmel, auch von vorn gut zu sehen
				this.body.xRot = -0.15F * up;
				this.head.xRot -= 0.2F * up;
			}
			case CryptKnight.MODE_SLAM -> {
				// Eingeschlagen: Klinge steckt vorn im Boden, er braucht einen Moment.
				float down = Math.min(1.0F, a / 2.0F);
				this.rightArm.xRot = Mth.lerp(down, -2.9F, -1.0F);
				this.leftArm.xRot = Mth.lerp(down, -2.9F, -1.0F);
				this.leftArm.yRot = -0.5F;
				this.rightArm.yRot = 0.3F;
				this.sword.xRot = 3.4F;
				this.body.xRot = 0.45F * down;
				this.head.xRot += 0.2F;
			}
			case CryptKnight.MODE_SPIN_WINDUP -> {
				float back = Math.min(1.0F, a / 6.0F);
				this.body.yRot = 0.9F * back;
				this.rightArm.xRot = -1.45F;
				this.rightArm.yRot = 1.2F * back;
				this.sword.xRot = 1.5F;
				this.leftArm.xRot = -0.6F;
			}
			case CryptKnight.MODE_SPIN -> {
				this.rightArm.xRot = -1.55F;
				this.rightArm.yRot = -0.3F;
				this.sword.xRot = 1.5F;
				this.leftArm.xRot = -0.3F;
				this.leftArm.zRot = -0.6F;
				this.cape.xRot = 0.9F;
			}
			default -> {
			}
		}
	}
}
