package de.derpvpclient.lostchapters.client.silkwood;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Bewegungen der Tiere und Gegner des Seidenwalds. Die Quader stehen in SilkMobLayers, das tools/silkwood-mobs.py erzeugt. */
final class SilkMobModels {
	private SilkMobModels() {}

	/** main: eingesponnen, ruhig, Kugelgröße, Maul, umgekippt oder Schild offen (0 bis 1). extra: Drehung der Kugel, Fadenlänge oder Stoß. */
	static class State extends LivingEntityRenderState {
		float main, extra;
		boolean flag;
	}

	private static void size(ModelPart p, float s) {
		p.xScale = p.yScale = p.zScale = s;
	}

	private static float smooth(float t) {
		return t * t * (3 - 2 * t);
	}

	/** Seidenraupe: ein Buckel läuft vom Schwanz zum Kopf durch die Glieder. */
	static class Worm extends EntityModel<State> {
		private final ModelPart head, feelR, feelL, cocoon;
		private final ModelPart[] seg = new ModelPart[5], legR = new ModelPart[5], legL = new ModelPart[5], silk = new ModelPart[4];

		Worm(ModelPart root) {
			super(root);
			ModelPart all = root.getChild("all");
			for (int i = 0; i < 5; i++) {
				this.seg[i] = all.getChild("seg" + i);
				this.legR[i] = this.seg[i].getChild("leg_r" + i);
				this.legL[i] = this.seg[i].getChild("leg_l" + i);
				if (i > 0 && i < 4) this.silk[i] = this.seg[i].getChild("silk" + i);
			}
			this.head = this.seg[0].getChild("head");
			this.feelR = this.head.getChild("feel_r");
			this.feelL = this.head.getChild("feel_l");
			this.cocoon = all.getChild("cocoon");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			boolean wrapped = s.main >= 1;
			float pace = Math.min(1, s.walkAnimationSpeed * 4), in = smooth(s.main);
			for (int i = 0; i < 5; i++) {
				ModelPart p = this.seg[i];
				// Jungtiere haben drei Glieder und einen großen Kopf.
				p.visible = !wrapped && (!s.isBaby || i < 3);
				float wave = Mth.sin(s.walkAnimationPos * 1.5F + i * 1.35F), hump = Math.max(0, wave) * pace;
				float breath = Mth.sin(s.ageInTicks * 0.09F + i * 0.9F) * 0.25F;
				p.y -= hump * 3.2F + (i == 2 ? 1.2F : i == 1 || i == 3 ? 0.6F : 0) + breath;
				p.z += wave * pace * 0.9F + (2 - i) * in * 5;
				p.zRot = Mth.sin(s.ageInTicks * 0.05F + i) * 0.02F;
				this.legR[i].xRot = this.legL[i].xRot = wave * pace * 0.5F;
				this.legR[i].yScale = this.legL[i].yScale = 1 + (hump * 3.2F + 0.6F) / 4;
				if (this.silk[i % 4] != null && i < 4) this.silk[i].visible = s.flag || s.main > 0.05F;
			}
			if (s.isBaby) {
				size(this.head, 1.3F);
				for (int i = 0; i < 3; i++) this.seg[i].z -= 2;
			}
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.5F;
			this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.4F + (s.flag ? Mth.sin(s.ageInTicks * 0.35F) * 0.12F : 0);
			float feel = Mth.sin(s.ageInTicks * 0.13F) * 0.14F;
			this.feelR.zRot += feel;
			this.feelL.zRot -= feel;
			this.feelR.xRot += Mth.sin(s.ageInTicks * 0.1F) * 0.1F;
			this.feelL.xRot += Mth.sin(s.ageInTicks * 0.1F + 1.5F) * 0.1F;
			this.cocoon.visible = s.main > 0.02F;
			size(this.cocoon, 0.35F + 0.65F * in);
			// Im Kokon zuckt es ab und zu.
			float beat = Math.max(0, Mth.sin(s.ageInTicks * 0.045F) - 0.82F) * 5;
			this.cocoon.zRot = Mth.sin(s.ageInTicks * 1.4F) * 0.05F * beat;
		}
	}

	/** Mondfalter: weiter Flügelschlag im Flug, in Ruhe öffnet und schließt er die Flügel langsam. */
	static class Moth extends EntityModel<State> {
		private final ModelPart body, head, tail, wingR, wingL, hindR, hindL, feelR, feelL;

		Moth(ModelPart root) {
			super(root);
			this.body = root.getChild("all").getChild("body");
			this.head = this.body.getChild("head");
			this.tail = this.body.getChild("tail");
			this.wingR = this.body.getChild("wing_r");
			this.wingL = this.body.getChild("wing_l");
			this.hindR = this.body.getChild("hind_r");
			this.hindL = this.body.getChild("hind_l");
			this.feelR = this.head.getChild("feel_r");
			this.feelL = this.head.getChild("feel_l");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float t = s.ageInTicks * 0.75F, rest = smooth(s.main);
			float beat = Mth.sin(t) * 0.95F + 0.25F, late = Mth.sin(t - 0.6F) * 0.8F + 0.15F, slow = 0.42F + Mth.sin(s.ageInTicks * 0.06F) * 0.32F;
			this.wingR.zRot = Mth.lerp(rest, beat, slow);
			this.wingL.zRot = -this.wingR.zRot;
			this.hindR.zRot = Mth.lerp(rest, late, slow - 0.12F);
			this.hindL.zRot = -this.hindR.zRot;
			this.wingR.yRot = -0.15F * (1 - rest);
			this.wingL.yRot = 0.15F * (1 - rest);
			this.body.y += Mth.sin(t + 2.2F) * 1.1F * (1 - rest) + rest * 1.8F;
			this.body.xRot = -0.22F * (1 - rest);
			this.tail.xRot = 0.3F * (1 - rest) + Mth.sin(t - 1) * 0.08F * (1 - rest);
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.5F;
			float feel = Mth.sin(s.ageInTicks * 0.12F) * 0.12F;
			this.feelR.zRot += feel;
			this.feelL.zRot -= feel;
		}
	}

	/** Kugelkäfer: die Kugel dreht sich mit dem Weg, die Beine trippeln. */
	static class Beetle extends EntityModel<State> {
		private final ModelPart body, head, ball, caseR, caseL;
		private final ModelPart[] legR = new ModelPart[3], legL = new ModelPart[3];

		Beetle(ModelPart root) {
			super(root);
			ModelPart all = root.getChild("all");
			this.body = all.getChild("body");
			this.head = this.body.getChild("head");
			this.caseR = this.body.getChild("case_r");
			this.caseL = this.body.getChild("case_l");
			this.ball = all.getChild("ball");
			for (int i = 0; i < 3; i++) {
				this.legR[i] = all.getChild("leg_r" + i);
				this.legL[i] = all.getChild("leg_l" + i);
			}
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float size = s.main, pace = Math.min(1, s.walkAnimationSpeed * 3), none = 1 - Math.min(1, size * 4);
			this.ball.visible = size > 0.02F;
			this.ball.y += (1 - size) * 8;
			this.ball.z += (1 - size) * 5;
			size(this.ball, Math.max(0.05F, size));
			this.ball.xRot = -s.extra;
			// Ohne Kugel rückt er in die Mitte.
			this.body.z -= none * 7;
			this.body.y += Mth.sin(s.walkAnimationPos * 2.2F) * 0.4F * pace;
			this.body.zRot = Mth.cos(s.walkAnimationPos * 1.1F) * 0.05F * pace;
			this.head.xRot = Mth.sin(s.ageInTicks * 0.1F) * 0.05F + (size > 0.02F && size < 0.98F ? Mth.sin(s.ageInTicks * 0.8F) * 0.3F : 0);
			for (int i = 0; i < 3; i++) {
				float step = Mth.cos(s.walkAnimationPos * 1.7F + i * 2.1F) * pace, lift = Math.max(0, Mth.sin(s.walkAnimationPos * 1.7F + i * 2.1F)) * pace;
				this.legR[i].z -= none * 7;
				this.legL[i].z -= none * 7;
				this.legR[i].yRot += step * 0.4F;
				this.legL[i].yRot += step * 0.4F;
				this.legR[i].zRot = lift * 0.3F;
				this.legL[i].zRot = -lift * 0.3F;
			}
			// Die Flügeldecken heben sich kurz, als wollte er losfliegen.
			float open = Math.max(0, Mth.sin(s.ageInTicks * 0.03F) - 0.93F) * 6;
			this.caseR.yRot = open * 0.6F;
			this.caseL.yRot = -open * 0.6F;
			if (s.isBaby) size(this.head, 1.4F);
		}
	}

	/** Lichtfresser: der ganze Unterkiefer klappt auf, die Flügel schlagen träge. */
	static class Eater extends EntityModel<State> {
		private final ModelPart body, jaw, wingR, wingL, feelR, feelL;
		private final ModelPart[] feet = new ModelPart[3];

		Eater(ModelPart root) {
			super(root);
			this.body = root.getChild("all").getChild("body");
			this.jaw = this.body.getChild("jaw");
			this.wingR = this.body.getChild("wing_r");
			this.wingL = this.body.getChild("wing_l");
			this.feelR = this.body.getChild("feel_r");
			this.feelL = this.body.getChild("feel_l");
			for (int i = 0; i < 3; i++) this.feet[i] = this.jaw.getChild("foot" + i);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float t = s.ageInTicks * 0.42F, flap = Mth.sin(t), open = smooth(s.main);
			this.body.y += Mth.sin(t - 0.7F) * 0.9F;
			this.body.xRot = -open * 0.3F;
			this.jaw.xRot = open * 0.75F + Mth.sin(s.ageInTicks * 0.09F) * 0.02F;
			this.wingR.yRot = -0.35F - flap * 0.55F;
			this.wingL.yRot = 0.35F + flap * 0.55F;
			this.wingR.zRot = 0.12F + flap * 0.12F;
			this.wingL.zRot = -this.wingR.zRot;
			float shake = open * Mth.sin(s.ageInTicks * 1.7F) * 0.06F;
			this.body.zRot = shake;
			this.feelR.zRot += Mth.sin(t * 0.4F) * 0.1F - open * 0.3F;
			this.feelL.zRot -= Mth.sin(t * 0.4F) * 0.1F - open * 0.3F;
			for (int i = 0; i < 3; i++) this.feet[i].xRot = 0.2F + Mth.sin(t * 0.5F + i) * 0.18F;
		}
	}

	/** Fadenspinner: am Faden hängt er kopfüber mit gespreizten Beinen, am Boden trägt er den Hinterleib hinter sich. */
	static class Spinner extends EntityModel<State> {
		private final ModelPart body, head, back, thread, glint;
		private final ModelPart[] legR = new ModelPart[3], legL = new ModelPart[3], shinR = new ModelPart[3], shinL = new ModelPart[3];

		Spinner(ModelPart root) {
			super(root);
			ModelPart all = root.getChild("all");
			this.body = all.getChild("body");
			this.head = this.body.getChild("head");
			this.back = this.body.getChild("back");
			this.thread = all.getChild("thread");
			this.glint = all.getChild("glint");
			for (int i = 0; i < 3; i++) {
				this.legR[i] = this.body.getChild("leg_r" + i);
				this.legL[i] = this.body.getChild("leg_l" + i);
				this.shinR[i] = this.legR[i].getChild("shin_r" + i);
				this.shinL[i] = this.legL[i].getChild("shin_l" + i);
			}
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			boolean hangs = s.extra > 0;
			float flip = smooth(s.main), pace = Math.min(1, s.walkAnimationSpeed * 2);
			if (!hangs) {
				this.body.y -= 3 * (1 - flip);
				this.head.z -= 5;
				this.head.y -= 1;
				this.back.z += 6;
				this.back.y += 6;
				this.back.xRot = -0.25F;
			} else {
				this.body.yRot = Mth.sin(s.ageInTicks * 0.05F) * 0.12F;
				this.body.zRot = Mth.sin(s.ageInTicks * 0.09F) * 0.04F;
			}
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.5F;
			this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.5F;
			for (int i = 0; i < 3; i++) {
				float step = Mth.cos(s.walkAnimationPos * 1.4F + i * 2.1F) * pace, lift = Math.max(0, Mth.sin(s.walkAnimationPos * 1.4F + i * 2.1F)) * pace;
				float idle = Mth.sin(s.ageInTicks * 0.12F + i * 1.7F) * (hangs ? 0.12F : 0.03F), panic = flip * Mth.sin(s.ageInTicks * 0.9F + i * 2) * 0.35F;
				float spread = s.flag ? 0.35F : 0;
				this.legR[i].yRot += step * 0.45F;
				this.legL[i].yRot += step * 0.45F;
				this.legR[i].zRot += lift * 0.4F + idle + panic + spread;
				this.legL[i].zRot -= lift * 0.4F + idle - panic + spread;
				this.shinR[i].zRot += idle + panic - spread;
				this.shinL[i].zRot -= idle - panic - spread;
			}
			// Nach dem Sturz liegt er auf dem Rücken und strampelt.
			this.body.zRot += flip * Mth.PI;
			this.body.y -= flip * 13;
			this.thread.visible = this.glint.visible = hangs;
			if (!hangs) return;
			float length = s.extra * 16 + 4;
			this.thread.y = 24 - 17;
			this.thread.yScale = length / 16;
			this.thread.xScale = this.thread.zScale = 0.55F;
			// Ein Lichtpunkt gleitet am Faden hinab, vor dem Angriff viel schneller.
			float run = s.ageInTicks * (s.flag ? 0.09F : 0.018F) % 1;
			this.glint.y = 24 - 17 - length * (1 - run);
			this.glint.yRot = s.ageInTicks * 0.2F;
			size(this.glint, s.flag ? 1.1F : 0.75F);
		}
	}

	/** Leere Hülle: Schild vor der Brust; zum Stoß schwingt er zur Seite und die Lanze senkt sich. */
	static class Husk extends EntityModel<State> {
		private final ModelPart body, head, armR, armL, legR, legL, shield, lance;

		Husk(ModelPart root) {
			super(root);
			ModelPart all = root.getChild("all");
			this.body = all.getChild("body");
			this.head = this.body.getChild("head");
			this.armR = this.body.getChild("arm_r");
			this.armL = this.body.getChild("arm_l");
			this.shield = this.body.getChild("shield");
			this.lance = this.body.getChild("lance");
			this.legR = all.getChild("leg_r");
			this.legL = all.getChild("leg_l");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float open = smooth(s.main), stab = Mth.sin(s.extra * Mth.HALF_PI), swing = Mth.cos(s.walkAnimationPos * 0.6F) * 1.0F * s.walkAnimationSpeed;
			this.legR.xRot = swing;
			this.legL.xRot = -swing;
			this.body.y += Math.abs(swing) * 0.7F;
			this.body.zRot = swing * 0.06F;
			this.body.yRot = open * (0.35F - stab * 0.6F);
			this.body.xRot = stab * 0.18F;
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.6F - this.body.yRot;
			this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.5F;
			// Der leere Helm sitzt locker und wackelt.
			this.head.zRot = Mth.sin(s.ageInTicks * 0.07F) * 0.05F;
			this.head.y -= 0.3F + Mth.sin(s.ageInTicks * 0.09F) * 0.3F;
			this.armL.xRot = -0.7F + open * 0.5F;
			this.armL.zRot = -open * 0.9F;
			this.shield.x += open * 8;
			this.shield.z += open * 5;
			this.shield.yRot += -open * 1.35F;
			this.shield.y += Mth.sin(s.ageInTicks * 0.08F) * 0.2F;
			this.armR.xRot = -0.35F + open * 0.65F - stab * 1.5F;
			this.lance.xRot = open * 1.5F;
			this.lance.y -= open * 5;
			this.lance.z += open * 9 - stab * 19;
		}
	}
}
