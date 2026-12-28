package de.derpvpclient.lostchapters.client.roots;

import de.derpvpclient.lostchapters.roots.entity.Mole;
import de.derpvpclient.lostchapters.roots.entity.RootSpider;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Bewegungen von Maulwurf, Glutkäfer und Wurzelspinne. Die Netze stehen in RootMeshes. */
final class RootModels {
	private RootModels() {}

	/** Maulwurf: watschelt, schnuppert ständig, schaufelt mit beiden Händen und richtet sich auf, wenn er Erz gefunden hat. */
	static class MoleModel extends EntityModel<MoleModel.State> {
		static class State extends LivingEntityRenderState {
			byte mode;
			float sunk, digs;
			boolean rising;
		}

		private final ModelPart body, head, snout, handR, handL, footR, footL;

		MoleModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			this.snout = this.head.getChild("snout");
			this.handR = this.body.getChild("hand_r");
			this.handL = this.body.getChild("hand_l");
			this.footR = root.getChild("foot_r");
			this.footL = root.getChild("foot_l");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			if (s.isBaby) this.head.xScale = this.head.yScale = this.head.zScale = 1.35F;
			this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5F;
			this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.6F;
			this.snout.xRot += Mth.sin(s.ageInTicks * 0.9F) * 0.06F;
			this.snout.yRot += Mth.sin(s.ageInTicks * 0.37F) * 0.12F;
			float step = s.walkAnimationPos * 1.1F, pace = Math.min(1, s.walkAnimationSpeed * 1.6F);
			this.body.zRot += Mth.sin(step) * 0.09F * pace;
			this.handR.yRot += Mth.cos(step) * 0.6F * pace;
			this.handL.yRot += Mth.cos(step) * 0.6F * pace;
			this.footR.xRot -= Mth.cos(step) * 0.6F * pace;
			this.footL.xRot += Mth.cos(step) * 0.6F * pace;
			if (s.digs > 0) {
				// Abwechselnd nach vorn greifen und die Erde nach hinten schaufeln.
				float r = Mth.sin(s.ageInTicks * 0.8F), l = Mth.sin(s.ageInTicks * 0.8F + Mth.PI);
				this.handR.yRot += (r * 0.9F - 0.35F) * s.digs;
				this.handL.yRot -= (l * 0.9F - 0.35F) * s.digs;
				this.handR.xRot += Mth.cos(s.ageInTicks * 0.8F) * 0.5F * s.digs;
				this.handL.xRot -= Mth.cos(s.ageInTicks * 0.8F) * 0.5F * s.digs;
				this.head.zRot += r * 0.1F * s.digs;
			}
			if (s.sunk > 0) {
				this.root().y += s.sunk * 9;
				this.root().xRot += Mth.sin(s.sunk * Mth.PI) * (s.rising ? -0.7F : 0.7F);
			}
			this.root().visible = s.sunk < 1;
			if (s.mode == Mole.POINTING) {
				this.body.xRot -= 0.4F;
				this.body.y -= 1.2F;
				this.head.xRot += 0.15F;
				this.snout.yRot += Mth.sin(s.ageInTicks * 1.7F) * 0.2F;
				this.handR.yRot -= 1.1F;
				this.handR.y -= 0.5F;
				this.handL.zRot += 0.25F;
			}
		}
	}

	/** Glutkäfer: im Flug klappen die Flügeldecken hoch, sitzend liegen sie über der Glut. */
	static class BeetleModel extends EntityModel<BeetleModel.State> {
		static class State extends LivingEntityRenderState {
			boolean resting;
		}

		private final ModelPart body, shellR, shellL, wingR, wingL, legsR, legsL;

		BeetleModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.shellR = this.body.getChild("shell_r");
			this.shellL = this.body.getChild("shell_l");
			this.wingR = this.body.getChild("wing_r");
			this.wingL = this.body.getChild("wing_l");
			this.legsR = this.body.getChild("legs_r");
			this.legsL = this.body.getChild("legs_l");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			this.wingR.visible = this.wingL.visible = !s.resting;
			if (s.resting) return;
			float beat = Mth.sin(s.ageInTicks * 2.6F);
			this.body.xRot -= 0.35F;
			this.shellR.zRot = 0.75F + beat * 0.05F;
			this.shellL.zRot = -this.shellR.zRot;
			this.shellR.yRot = 0.55F;
			this.shellL.yRot = -0.55F;
			this.wingR.zRot = 0.25F + beat * 0.6F;
			this.wingL.zRot = -this.wingR.zRot;
			this.legsR.zRot = -0.5F;
			this.legsL.zRot = 0.5F;
		}
	}

	/** Wurzelspinne: eingeklappt hängen die Beine wie Wurzeln herab, im Fall wehen sie nach oben, festgesteckt zappelt sie kopfüber. */
	static class SpiderModel extends EntityModel<SpiderModel.State> {
		static class State extends LivingEntityRenderState {
			byte mode;
			float fold, stuck, shade, floor, ceiling;
		}

		private static final float LEG = 1.95F, SHIN = -1.75F;
		private final ModelPart body, head;
		private final ModelPart[] hips = new ModelPart[8], legs = new ModelPart[8], shins = new ModelPart[8];

		SpiderModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			for (int i = 0; i < 8; i++) {
				String name = (i < 4 ? "r" : "l") + i % 4;
				this.hips[i] = this.body.getChild("hip_" + name);
				this.legs[i] = this.hips[i].getChild("leg_" + name);
				this.shins[i] = this.legs[i].getChild("shin_" + name);
			}
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			boolean falls = s.mode == RootSpider.DROP, warns = s.mode == RootSpider.WARN;
			float pace = Math.min(1, s.walkAnimationSpeed) * (1 - s.fold);
			this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5F * (1 - s.fold) + s.fold * 0.35F;
			this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.5F * (1 - s.fold);
			this.body.xRot += s.stuck * 0.95F;
			this.body.y += s.stuck * 0.5F;
			if (warns) this.body.zRot += Mth.sin(s.ageInTicks * 1.9F) * 0.07F;
			if (s.mode == RootSpider.STUCK) this.body.zRot += Mth.sin(s.ageInTicks * 0.9F) * 0.12F;
			for (int i = 0; i < 8; i++) {
				int side = i < 4 ? 1 : -1;
				float turn = i % 4 * 1.7F + (i < 4 ? 0 : Mth.PI), own = Mth.sin(i * 2.4F);
				float leg = LEG, shin = SHIN;
				float step = s.walkAnimationPos * 1.3F + turn;
				leg += Math.max(0, Mth.sin(step)) * 0.35F * pace;
				this.hips[i].yRot += Mth.cos(step) * 0.35F * pace;
				if (falls) {
					leg = 2.75F + own * 0.12F;
					shin = -0.35F;
				}
				// Eingeklappt: jedes Bein hängt etwas anders, damit es nach Wurzeln aussieht.
				leg = Mth.lerp(s.fold, leg, 0.32F + own * 0.2F);
				shin = Mth.lerp(s.fold, shin, -0.25F - own * 0.22F);
				if (warns) leg += Mth.sin(s.ageInTicks * 1.3F + turn) * 0.12F;
				if (s.stuck > 0) {
					leg = Mth.lerp(s.stuck, leg, 2.1F + Mth.sin(s.ageInTicks * 0.8F + turn) * 0.3F);
					shin = Mth.lerp(s.stuck, shin, -1.1F + Mth.cos(s.ageInTicks * 0.8F + turn) * 0.3F);
				}
				this.legs[i].zRot = side * leg;
				this.shins[i].zRot = side * shin;
			}
		}
	}
}
