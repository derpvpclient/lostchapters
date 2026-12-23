package de.derpvpclient.lostchapters.client.shroom;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/** Modelle der Pilzwesen. Die UV-Felder stehen genauso in tools/shroom-textures.js, beides zusammen ändern. */
final class ShroomModels {
	private ShroomModels() {}

	private static CubeListBuilder box(int u, int v, float x, float y, float z, float w, float h, float d) {
		return CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d);
	}

	/** Pilzling: kleiner Stiel mit Gesicht und Knollennase, darüber ein viel zu großer Hut. Geduckt schauen nur Hut und Augen heraus. Jeder Beruf trägt sein eigenes Zubehör. */
	static class Mushling extends EntityModel<ShroomClient.State> {
		private final ModelPart body;
		private final ModelPart cap;
		private final ModelPart rightArm;
		private final ModelPart leftArm;
		private final ModelPart rightLeg;
		private final ModelPart leftLeg;
		private final ModelPart pouch;
		private final ModelPart spoon;
		private final ModelPart basket;
		private final ModelPart lantern;
		private final ModelPart flask;
		private final ModelPart scarf;
		private final ModelPart spool;

		Mushling(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.cap = this.body.getChild("cap");
			this.rightArm = this.body.getChild("right_arm");
			this.leftArm = this.body.getChild("left_arm");
			this.rightLeg = root.getChild("right_leg");
			this.leftLeg = root.getChild("left_leg");
			this.pouch = this.body.getChild("pouch");
			this.spoon = this.rightArm.getChild("spoon");
			this.basket = this.body.getChild("basket");
			this.lantern = this.rightArm.getChild("lantern");
			this.flask = this.body.getChild("flask");
			this.scarf = this.body.getChild("scarf");
			this.spool = this.body.getChild("spool");
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", box(0, 29, -3, -10, -2.5F, 6, 10, 5), PartPose.offset(0, 21, 0));
			body.addOrReplaceChild("nose", box(46, 29, -1, 0, -2, 2, 3, 2), PartPose.offset(0, -7, -2.5F));
			body.addOrReplaceChild("pouch", box(38, 29, 0, 0, -1, 3, 3, 1), PartPose.offset(-0.5F, -3, -2.5F));
			PartDefinition rightArm = body.addOrReplaceChild("right_arm", box(22, 29, -2, 0, -1, 2, 6, 2), PartPose.offset(-3, -5.5F, 0));
			body.addOrReplaceChild("left_arm", box(22, 29, 0, 0, -1, 2, 6, 2), PartPose.offset(3, -5.5F, 0));
			PartDefinition cap = body.addOrReplaceChild("cap", box(0, 0, -7, -5, -7, 14, 5, 14), PartPose.offset(0, -9, 0));
			cap.addOrReplaceChild("top", box(0, 19, -4, -2, -4, 8, 2, 8), PartPose.offset(0, -5, 0));
			root.addOrReplaceChild("right_leg", box(30, 29, -1, 0, -1, 2, 3, 2), PartPose.offset(-1.6F, 21, 0));
			root.addOrReplaceChild("left_leg", box(30, 29, -1, 0, -1, 2, 3, 2), PartPose.offset(1.6F, 21, 0));
			// Zubehör der Berufe, sichtbar je nach state.look.
			PartDefinition spoon = rightArm.addOrReplaceChild("spoon", box(0, 44, -0.5F, -0.5F, -6.5F, 1, 1, 7), PartPose.offset(-1, 5, 0));
			spoon.addOrReplaceChild("bowl", box(16, 44, -1.5F, -0.5F, -3, 3, 1, 3), PartPose.offset(0, 0, -6.5F));
			PartDefinition basket = body.addOrReplaceChild("basket", box(0, 52, -3, 0, -4, 6, 3, 4), PartPose.offset(0, -2, -2.4F));
			basket.addOrReplaceChild("sprouts", box(0, 60, -3, -2, 0, 6, 2, 0), PartPose.offset(0, 0, -2.2F));
			PartDefinition lantern = rightArm.addOrReplaceChild("lantern", box(20, 52, -1.5F, 1, -1.5F, 3, 4, 3), PartPose.offset(-1, 5.5F, 0));
			lantern.addOrReplaceChild("handle", box(20, 60, -1.5F, -1, 0, 3, 2, 0), PartPose.offset(0, 0, 0));
			PartDefinition flask = body.addOrReplaceChild("flask", box(32, 44, 0, 0, -2, 3, 3, 2), PartPose.offset(0.2F, -3, -2.4F));
			flask.addOrReplaceChild("neck", box(42, 44, 1, -2, -1.5F, 1, 2, 1), PartPose.offset(0, 0, 0));
			PartDefinition scarf = body.addOrReplaceChild("scarf", box(32, 52, -3.5F, 0, -3, 7, 2, 6), PartPose.offset(0, -5, 0));
			scarf.addOrReplaceChild("end", box(58, 52, 0, 0, -1, 2, 4, 1), PartPose.offset(1, 1, -2.7F));
			body.addOrReplaceChild("spool", box(46, 44, -2.5F, 0, 0, 5, 3, 3), PartPose.offset(0, -3, 2.4F));
			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(ShroomClient.State state) {
			super.setupAnim(state);
			float pos = state.walkAnimationPos, speed = state.walkAnimationSpeed;
			// Watschelt beim Gehen, der Hut wippt hinterher.
			this.body.zRot = Mth.cos(pos * 0.8F) * 0.12F * speed;
			this.body.yRot = state.yRot * Mth.DEG_TO_RAD * 0.7F;
			this.cap.zRot = -Mth.cos(pos * 0.8F - 0.6F) * 0.12F * speed;
			this.cap.xRot = -0.1F + state.xRot * Mth.DEG_TO_RAD * 0.25F + Mth.sin(state.ageInTicks * 0.06F) * 0.02F;
			this.rightLeg.xRot = Mth.cos(pos * 0.8F) * 1.1F * speed;
			this.leftLeg.xRot = -this.rightLeg.xRot;
			this.rightArm.xRot = -this.rightLeg.xRot * 0.8F;
			this.leftArm.xRot = -this.leftLeg.xRot * 0.8F;
			this.rightArm.zRot = 0.12F;
			this.leftArm.zRot = -0.12F;
			// Berufe in der Reihenfolge Koch, Gärtner, Lichtsammler, Sporenbrauer, Weber. Wer etwas trägt, hält den Arm vor dem Körper.
			int job = state.look / 3;
			if (job == 0) this.rightArm.xRot = -0.65F + this.rightArm.xRot * 0.2F;
			else if (job == 1) this.rightArm.xRot = this.leftArm.xRot = -0.7F;
			else if (job == 2) this.rightArm.xRot = -1.1F + this.rightArm.xRot * 0.2F;
			// Die Laterne hängt immer senkrecht.
			this.lantern.xRot = -this.rightArm.xRot;
			// Ducken: der Stiel verschwindet im Boden, der Hut bleibt.
			this.body.y += 9.0F * state.pose;
			this.cap.xRot *= 1.0F - state.pose;
			boolean limbs = state.pose < 0.5F;
			this.rightArm.visible = this.leftArm.visible = this.rightLeg.visible = this.leftLeg.visible = limbs;
			this.spoon.visible = job == 0;
			this.basket.visible = limbs && job == 1;
			this.lantern.visible = job == 2;
			this.pouch.visible = limbs && job == 2;
			this.flask.visible = limbs && job == 3;
			this.scarf.visible = this.spool.visible = limbs && job == 4;
		}
	}

	/** Rollbovist: runde Kugel aus drei sich kreuzenden Quadern auf vier Stummelfüßen. Beim Rollen zieht er die Füße ein. */
	static class Puffroller extends EntityModel<ShroomClient.State> {
		private final ModelPart ball;
		private final ModelPart[] feet = new ModelPart[4];

		Puffroller(ModelPart root) {
			super(root);
			this.ball = root.getChild("ball");
			for (int i = 0; i < 4; i++) this.feet[i] = root.getChild("foot" + i);
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild("ball", box(0, 0, -6, -6, -6, 12, 12, 12).texOffs(0, 24).addBox(-7, -4, -7, 14, 8, 14)
				.texOffs(56, 0).addBox(-4, -7, -4, 8, 14, 8).texOffs(64, 24).addBox(-2, -8, -2, 4, 1, 4), PartPose.offset(0, 15.5F, 0));
			for (int i = 0; i < 4; i++) root.addOrReplaceChild("foot" + i, box(64, 32, -1.5F, 0, -1.5F, 3, 3, 3),
				PartPose.offset(i % 2 == 0 ? -3.5F : 3.5F, 21, i < 2 ? -3.5F : 3.5F));
			return LayerDefinition.create(mesh, 128, 64);
		}

		@Override
		public void setupAnim(ShroomClient.State state) {
			super.setupAnim(state);
			boolean rolling = state.phase == de.derpvpclient.lostchapters.shroom.entity.Puffroller.ROLLING;
			boolean dizzy = state.phase == de.derpvpclient.lostchapters.shroom.entity.Puffroller.DIZZY;
			for (int i = 0; i < 4; i++) {
				this.feet[i].visible = !rolling;
				this.feet[i].xRot = Mth.cos(state.walkAnimationPos * 1.2F + (i == 0 || i == 3 ? 0 : Mth.PI)) * state.walkAnimationSpeed;
			}
			if (rolling) {
				this.ball.y = 16.5F;
				this.ball.xRot = state.ageInTicks * 0.9F % Mth.TWO_PI;
			} else if (dizzy) {
				this.ball.zRot = Mth.sin(state.ageInTicks * 0.35F) * 0.3F;
				this.ball.xRot = Mth.cos(state.ageInTicks * 0.35F) * 0.2F;
			} else {
				// Ausholen: duckt sich zusammen und zittert.
				this.ball.zRot = Mth.sin(state.ageInTicks * 2.4F) * 0.09F * state.pose + Mth.cos(state.walkAnimationPos * 0.6F) * 0.12F * state.walkAnimationSpeed;
				this.ball.xRot = -0.35F * state.pose;
				this.ball.y += state.pose;
				float breath = Mth.sin(state.ageInTicks * 0.09F) * 0.015F;
				this.ball.xScale = this.ball.zScale = 1.0F + breath + 0.06F * state.pose;
				this.ball.yScale = 1.0F - breath - 0.08F * state.pose;
			}
		}
	}

	/** Morchelschreck: Wabenhut auf blassem Stiel, lange Wurzelarme. Eingegraben ist nur der Hut zu sehen. */
	static class MorelLurker extends EntityModel<ShroomClient.State> {
		private final ModelPart body;
		private final ModelPart cap;
		private final ModelPart rightArm;
		private final ModelPart leftArm;
		private final ModelPart rightLeg;
		private final ModelPart leftLeg;

		MorelLurker(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.cap = this.body.getChild("cap");
			this.rightArm = this.body.getChild("right_arm");
			this.leftArm = this.body.getChild("left_arm");
			this.rightLeg = root.getChild("right_leg");
			this.leftLeg = root.getChild("left_leg");
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", box(0, 18, -3, -10, -3, 6, 10, 6), PartPose.offset(0, 20, 0));
			PartDefinition cap = body.addOrReplaceChild("cap", box(0, 0, -4, -9, -4, 8, 10, 8), PartPose.offset(0, -10, 0));
			cap.addOrReplaceChild("tip", box(32, 0, -3, -4, -3, 6, 4, 6), PartPose.offset(0, -9, 0));
			body.addOrReplaceChild("right_arm", box(24, 18, -2, -1, -1, 2, 12, 2), PartPose.offset(-3, -6, 0));
			body.addOrReplaceChild("left_arm", box(24, 18, 0, -1, -1, 2, 12, 2), PartPose.offset(3, -6, 0));
			root.addOrReplaceChild("right_leg", box(32, 18, -1.5F, 0, -1.5F, 3, 4, 3), PartPose.offset(-1.6F, 20, 0));
			root.addOrReplaceChild("left_leg", box(32, 18, -1.5F, 0, -1.5F, 3, 4, 3), PartPose.offset(1.6F, 20, 0));
			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(ShroomClient.State state) {
			super.setupAnim(state);
			float pos = state.walkAnimationPos, speed = state.walkAnimationSpeed;
			this.body.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6F;
			this.rightLeg.xRot = Mth.cos(pos * 0.8F) * 1.0F * speed;
			this.leftLeg.xRot = -this.rightLeg.xRot;
			// Die Arme sind immer halb erhoben und greifen beim Laufen abwechselnd nach vorn.
			this.rightArm.xRot = -1.2F + Mth.cos(pos * 0.8F) * 0.5F * speed + Mth.sin(state.ageInTicks * 0.1F) * 0.06F;
			this.leftArm.xRot = -1.2F - Mth.cos(pos * 0.8F) * 0.5F * speed - Mth.sin(state.ageInTicks * 0.1F) * 0.06F;
			this.rightArm.zRot = 0.15F;
			this.leftArm.zRot = -0.15F;
			this.cap.zRot = Mth.sin(state.ageInTicks * 0.08F) * 0.04F;
			float down = 1.0F - state.pose;
			this.body.y += 14.5F * down;
			this.rightLeg.visible = this.leftLeg.visible = this.rightArm.visible = this.leftArm.visible = down < 0.6F;
			if (state.phase == de.derpvpclient.lostchapters.shroom.entity.MorelLurker.TREMBLING) this.cap.zRot = Mth.sin(state.ageInTicks * 2.2F) * 0.1F;
			else if (down > 0.9F) this.cap.zRot = 0.0F;
		}
	}

	/** Schleierling: flacher Hut mit Netzschleier, darunter ein kleiner Körper mit leuchtenden Augen. Vor dem Regen zieht er den Schleier zusammen. */
	static class Veilcap extends EntityModel<ShroomClient.State> {
		private final ModelPart main;
		private final ModelPart cap;
		private final ModelPart threads;
		private final ModelPart[] veil = new ModelPart[4];

		Veilcap(ModelPart root) {
			super(root);
			this.main = root.getChild("main");
			this.cap = this.main.getChild("cap");
			this.threads = this.main.getChild("threads");
			for (int i = 0; i < 4; i++) this.veil[i] = this.cap.getChild("side" + i).getChild("veil");
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition main = root.addOrReplaceChild("main", box(24, 16, -2, 0, -2, 4, 7, 4), PartPose.offset(0, 11, 0));
			PartDefinition threads = main.addOrReplaceChild("threads", box(40, 16, -2, 0, 0, 4, 6, 0), PartPose.offset(0, 7, 0));
			threads.addOrReplaceChild("cross", box(40, 16, -2, 0, 0, 4, 6, 0), PartPose.rotation(0, Mth.HALF_PI, 0));
			PartDefinition cap = main.addOrReplaceChild("cap", box(0, 0, -6, -4, -6, 12, 4, 12), PartPose.offset(0, 1, 0));
			cap.addOrReplaceChild("crown", box(0, 16, -3, -3, -3, 6, 3, 6), PartPose.offset(0, -4, 0));
			for (int i = 0; i < 4; i++) {
				PartDefinition side = cap.addOrReplaceChild("side" + i, CubeListBuilder.create(), PartPose.rotation(0, Mth.HALF_PI * i, 0));
				side.addOrReplaceChild("veil", box(0, 27, -6, 0, 0, 12, 9, 0), PartPose.offset(0, 0, -5.9F));
			}
			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(ShroomClient.State state) {
			super.setupAnim(state);
			float beat = Mth.sin(state.ageInTicks * 0.12F);
			this.main.y += beat * 0.8F;
			this.main.yRot = state.yRot * Mth.DEG_TO_RAD * 0.5F;
			this.threads.xRot = beat * 0.12F;
			// Offen weht der Schleier nach außen, geschlossen liegt er eng am Körper.
			float open = Mth.lerp(state.pose, -0.22F - beat * 0.08F, 0.42F);
			for (ModelPart part : this.veil) part.xRot = open;
			this.cap.yScale = 1.0F + 0.35F * state.pose;
			this.cap.zRot = Mth.sin(state.ageInTicks * 2.0F) * 0.06F * state.pose;
		}
	}
}
