package de.derpvpclient.lostchapters.client.deadsea;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Bewegungen der Tiere und Gegner. Die Quader stehen in DeadSeaLayers, das tools/deadsea-mobs.py erzeugt. */
final class DeadSeaModels {
	private DeadSeaModels() {}

	/** main: wie weit eingezogen, aufgewacht oder herausgekommen (0 bis 1). strike: laufender Schlag oder Schnapper. */
	static class State extends LivingEntityRenderState {
		float main, strike;
		boolean glow;
	}

	/** Salzrochen: Flügelschlag läuft vom Ansatz zur Spitze, der Schwanz pendelt nach. */
	static class Ray extends EntityModel<State> {
		private final ModelPart body, wingR, wingL, tipR, tipL, tail, tail2;

		Ray(ModelPart root) {
			super(root);
			this.body = root.getChild("all").getChild("body");
			this.wingR = this.body.getChild("wing_r");
			this.wingL = this.body.getChild("wing_l");
			this.tipR = this.wingR.getChild("tip_r");
			this.tipL = this.wingL.getChild("tip_l");
			this.tail = this.body.getChild("tail");
			this.tail2 = this.tail.getChild("tail2");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float t = s.ageInTicks * 0.13F + s.walkAnimationPos * 0.35F, power = 0.28F + 0.3F * Math.min(1, s.walkAnimationSpeed);
			float up = Mth.sin(t) * power, tip = Mth.sin(t - 0.9F) * (power + 0.2F);
			this.wingR.zRot = 0.12F + up;
			this.wingL.zRot = -this.wingR.zRot;
			this.tipR.zRot = -0.1F + tip;
			this.tipL.zRot = -this.tipR.zRot;
			this.body.y -= Mth.sin(t - 1.2F) * 1.6F;
			this.body.xRot = s.xRot * Mth.DEG_TO_RAD * 0.35F - 0.05F * s.walkAnimationSpeed;
			this.body.zRot = -Math.clamp(s.yRot, -20.0F, 20.0F) * Mth.DEG_TO_RAD * 0.5F;
			this.tail.yRot = Mth.sin(t * 0.6F) * 0.18F;
			this.tail2.yRot = Mth.sin(t * 0.6F - 0.8F) * 0.3F;
			this.tail.xRot = 0.08F + Mth.sin(t - 1.5F) * 0.08F;
		}
	}

	/** Ammonit: kriecht wellenförmig; beim Verstecken gleitet der Körper ins Haus und das Haus sinkt zu Boden. */
	static class AmmoniteModel extends EntityModel<State> {
		private final ModelPart foot, head, shell;
		private final ModelPart[] arms = new ModelPart[4];

		AmmoniteModel(ModelPart root) {
			super(root);
			ModelPart all = root.getChild("all");
			this.foot = all.getChild("foot");
			this.head = this.foot.getChild("head");
			this.shell = all.getChild("shell");
			for (int i = 0; i < 4; i++) this.arms[i] = this.head.getChild("arm" + i);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float in = s.main * s.main * (3 - 2 * s.main), crawl = Mth.sin(s.walkAnimationPos * 1.6F) * Math.min(1, s.walkAnimationSpeed * 3);
			this.foot.zScale = (1 + crawl * 0.07F) * (1 - in * 0.55F);
			this.foot.z += in * 1.5F;
			this.head.z += in * 6;
			this.head.visible = in < 0.8F;
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.5F;
			this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.4F;
			for (int i = 0; i < 4; i++) {
				this.arms[i].xRot += Mth.sin(s.ageInTicks * 0.11F + i * 1.3F) * 0.18F;
				this.arms[i].yRot = Mth.sin(s.ageInTicks * 0.08F + i * 2.1F) * 0.15F - (i - 1.5F) * 0.08F;
			}
			this.shell.y += in * 3 - crawl * 0.5F;
			this.shell.xRot = crawl * 0.04F + in * 0.12F;
			this.shell.zRot = Mth.sin(s.walkAnimationPos * 0.8F) * 0.05F * Math.min(1, s.walkAnimationSpeed * 3);
			if (s.isBaby) this.shell.xScale = this.shell.yScale = this.shell.zScale = 0.8F;
		}
	}

	/** Salzling: als Kristall liegt der Körper auf dem Boden, Beine und Gesicht sind verborgen. */
	static class SaltlingModel extends EntityModel<State> {
		private final ModelPart body, face;
		private final ModelPart[] legs = new ModelPart[4];

		SaltlingModel(ModelPart root) {
			super(root);
			ModelPart all = root.getChild("all");
			this.body = all.getChild("body");
			this.face = this.body.getChild("face");
			for (int i = 0; i < 4; i++) this.legs[i] = all.getChild("leg" + i);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float up = s.main, swing = Mth.cos(s.walkAnimationPos * 1.3F) * 1.1F * s.walkAnimationSpeed;
			this.body.y += (1 - up) * 3.5F - Math.abs(swing) * 0.8F;
			this.body.zRot = swing * 0.12F;
			this.body.yRot = up > 0 && up < 1 ? Mth.sin(s.ageInTicks * 2.2F) * 0.09F : 0;
			this.body.xRot = s.strike > 0 ? -Mth.sin(s.strike * Mth.PI) * 0.5F : 0;
			this.face.visible = up > 0.3F;
			for (int i = 0; i < 4; i++) {
				this.legs[i].visible = up > 0.05F;
				this.legs[i].xRot = i == 0 || i == 3 ? swing : -swing;
			}
		}
	}

	/** Gepökelter Piglin: steht mitten im Schlag erstarrt da und taut ruckartig auf. */
	static class PiglinModel extends EntityModel<State> {
		private final ModelPart body, head, armR, armL, legR, legL, earR, earL;

		PiglinModel(ModelPart root) {
			super(root);
			ModelPart all = root.getChild("all");
			this.body = all.getChild("body");
			this.legR = all.getChild("leg_r");
			this.legL = all.getChild("leg_l");
			this.head = this.body.getChild("head");
			this.armR = this.body.getChild("arm_r");
			this.armL = this.body.getChild("arm_l");
			this.earR = this.head.getChild("ear_r");
			this.earL = this.head.getChild("ear_l");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float a = s.main, swing = Mth.cos(s.walkAnimationPos * 0.6662F) * 1.2F * s.walkAnimationSpeed * a;
			this.legR.xRot = swing - 0.25F * (1 - a);
			this.legL.xRot = -swing + 0.25F * (1 - a);
			// Starr: Spitzhacke halb erhoben, Kopf zur Seite.
			this.armR.xRot = Mth.lerp(a, -1.5F, -swing * 0.8F - 0.35F) - (s.strike > 0 ? Mth.sin(s.strike * Mth.PI) * 1.6F : 0);
			this.armL.xRot = Mth.lerp(a, 0.35F, swing * 0.8F);
			this.armL.zRot = -0.05F - 0.15F * (1 - a);
			this.head.yRot = Mth.lerp(a, 0.35F, s.yRot * Mth.DEG_TO_RAD);
			this.head.xRot = Mth.lerp(a, 0.2F, s.xRot * Mth.DEG_TO_RAD);
			this.body.yRot = s.strike > 0 ? Mth.sin(Mth.sqrt(s.strike) * Mth.TWO_PI) * 0.2F : 0;
			// Beim Auftauen schüttelt er sich.
			if (a > 0 && a < 1) this.body.zRot = Mth.sin(s.ageInTicks * 2.5F) * 0.1F;
			float ear = Mth.sin(s.ageInTicks * 0.2F) * 0.08F * a;
			this.earR.zRot += ear;
			this.earL.zRot -= ear;
		}
	}

	/** Riffmuräne: steigt aus dem Loch, die Glieder biegen sich zum Schnapper nach vorn. */
	static class MorayModel extends EntityModel<State> {
		private final ModelPart neck, head, jaw;
		private final ModelPart[] segments = new ModelPart[4];

		MorayModel(ModelPart root) {
			super(root);
			ModelPart at = this.neck = root.getChild("all").getChild("neck");
			for (int i = 0; i < 4; i++) at = this.segments[i] = at.getChild("seg" + i);
			this.head = at.getChild("head");
			this.jaw = this.head.getChild("jaw");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float out = s.main * s.main * (3 - 2 * s.main), snap = Mth.sin(s.strike * Mth.HALF_PI);
			this.neck.y += (1 - out) * 47;
			this.neck.visible = s.main > 0.02F;
			float[] bend = {-0.3F, -0.2F, 0.35F, 0.25F}, lunge = {0.5F, 0.6F, 0.35F, 0.1F};
			float sum = 0;
			for (int i = 0; i < 4; i++) {
				float x = Mth.lerp(snap, bend[i], lunge[i]) * out + Mth.sin(s.ageInTicks * 0.08F + i) * 0.04F * out;
				this.segments[i].xRot = x;
				this.segments[i].zRot = Mth.sin(s.ageInTicks * 0.06F + i * 0.8F) * 0.07F * out;
				sum += x;
			}
			this.head.xRot = -sum + 0.05F;
			// Vor dem Biss reißt sie das Maul auf, beim Schnapper klappt es zu.
			this.jaw.xRot = s.strike > 0.6F ? 0.05F : 0.25F + (s.glow ? 0.45F : 0) + Mth.sin(s.ageInTicks * 0.1F) * 0.06F;
		}
	}
}
