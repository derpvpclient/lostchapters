package de.derpvpclient.lostchapters.client.silkwood;

import de.derpvpclient.lostchapters.silkwood.queen.NightQueen;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Bewegung der Königin der Nacht und ihrer Falter. Die Quader stehen in QueenLayers. */
final class QueenModels {
	private QueenModels() {}

	static class State extends LivingEntityRenderState {
		int action;
		float time, flat, fold, gaze, dark, bank, beat;
	}

	/** Weicher Verlauf von 0 nach 1 zwischen a und b. */
	private static float ease(float t, float a, float b) {
		float f = Math.clamp((t - a) / (b - a), 0.0F, 1.0F);
		return f * f * (3 - 2 * f);
	}

	static class Queen extends EntityModel<State> {
		private final ModelPart body, head, collar;
		private final ModelPart[] tail = new ModelPart[5], wing = new ModelPart[2], hind = new ModelPart[2], eye = new ModelPart[2], hindEye = new ModelPart[2], antenna = new ModelPart[2];
		private final ModelPart[][] leg = new ModelPart[2][3], foot = new ModelPart[2][3];

		Queen(ModelPart root) {
			// Flache Flügel: nur die zugewandte Seite zeichnen, sonst flimmern Vorder- und Rückseite.
			super(root, net.minecraft.client.renderer.rendertype.RenderTypes::entityCutoutCull);
			this.body = root.getChild("all").getChild("body");
			this.head = this.body.getChild("head");
			this.collar = this.body.getChild("collar");
			ModelPart at = this.body;
			for (int i = 0; i < 5; i++) at = this.tail[i] = at.getChild("tail" + i);
			String[] sides = {"r", "l"};
			for (int s = 0; s < 2; s++) {
				this.wing[s] = this.body.getChild("wing_" + sides[s]);
				this.eye[s] = this.wing[s].getChild("eye_" + sides[s]);
				this.hind[s] = this.body.getChild("hind_" + sides[s]);
				this.hindEye[s] = this.hind[s].getChild("hind_eye_" + sides[s]);
				this.antenna[s] = this.head.getChild("antenna_" + sides[s]);
				for (int i = 0; i < 3; i++) {
					this.leg[s][i] = this.body.getChild("leg_" + sides[s] + i);
					this.foot[s][i] = this.leg[s][i].getChild("foot_" + sides[s] + i);
				}
			}
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float age = s.ageInTicks, lie = s.action == NightQueen.STUNNED ? s.flat : 0, dying = Math.min(1, s.deathTime / 70);
			float air = 1 - lie, wave = Mth.sin(s.beat), after = Mth.sin(s.beat - 0.7F);
			// Aufrecht schwebend, im Flug flach nach vorn gekippt, benommen auf dem Bauch
			this.body.xRot = s.flat * 1.42F - (1 - s.flat) * 0.08F + s.fold * 0.2F;
			this.body.zRot = s.bank * Mth.DEG_TO_RAD * (1 - s.flat);
			this.body.y += s.flat * 27 + lie * 9.5F - wave * 3 * air * (1 - s.fold);
			this.head.xRot = -s.flat * 0.95F + (1 - s.flat) * 0.12F + s.fold * 0.5F + lie * 0.75F + Mth.sin(age * 0.07F) * 0.04F;
			this.head.zRot = lie * Mth.sin(age * 0.22F) * 0.12F;
			this.collar.yScale = 1 + Mth.sin(age * 0.1F) * 0.03F;
			float amp = (0.55F - s.gaze * 0.45F) * (1 - s.fold), rest = 0.22F - s.gaze * 0.2F;
			// Benommen liegen die Flügel am Boden und zittern nur; sterbend klappen sie zusammen.
			float fore = Mth.lerp(lie, rest + wave * amp + s.fold * 1.15F, -0.13F + Mth.sin(age * 0.9F) * 0.02F * (1 - dying) + dying * 1.2F);
			float back = Mth.lerp(lie, rest + 0.08F + after * amp * 0.8F + s.fold * 1.2F, -0.1F + Mth.sin(age * 0.9F + 1) * 0.02F * (1 - dying) + dying * 1.1F);
			// Halb geschlossene Flügelaugen, die beim Blick aufreißen
			float open = Mth.lerp(Math.max(s.gaze, s.dark * 0.6F), 0.72F, 1.0F) * (1 - lie * 0.92F), wide = 1 + s.gaze * (0.16F + Mth.sin(age * 0.6F) * 0.06F);
			for (int i = 0; i < 2; i++) {
				int side = i == 0 ? 1 : -1;
				this.wing[i].yRot = side * fore;
				this.wing[i].zRot = side * (s.gaze * 0.12F - s.fold * 0.35F + wave * 0.05F * air);
				this.hind[i].yRot = side * back;
				this.hind[i].zRot = side * (-s.gaze * 0.1F - s.fold * 0.1F);
				this.eye[i].xScale = this.hindEye[i].xScale = wide;
				this.eye[i].yScale = this.hindEye[i].yScale = open * wide;
				this.antenna[i].xRot += Mth.sin(age * 0.09F + i) * 0.07F - s.flat * air * 0.9F - s.fold * 0.4F + lie * 0.5F;
				this.antenna[i].zRot += side * Mth.sin(age * 0.07F) * 0.05F;
				for (int k = 0; k < 3; k++) {
					this.leg[i][k].xRot += Mth.sin(age * 0.11F + k * 0.9F + i) * 0.07F + s.fold * 0.5F;
					this.leg[i][k].zRot += side * lie * 0.5F;
					this.foot[i][k].xRot += Mth.sin(age * 0.11F + k * 0.9F) * 0.08F;
				}
			}
			for (int i = 0; i < 5; i++) {
				this.tail[i].xRot = Mth.sin(age * 0.1F - i * 0.5F) * 0.04F * air + (1 - s.flat) * 0.05F - lie * 0.02F;
				this.tail[i].yRot = Mth.sin(age * 0.08F - i * 0.6F) * 0.04F + lie * Mth.sin(age * 0.3F - i) * 0.05F;
			}
			if (dying > 0) this.body.xScale = this.body.yScale = this.body.zScale = 1 - ease(s.deathTime, 55, 82) * 0.85F;
			else this.body.xScale = this.body.yScale = this.body.zScale = 1;
		}
	}

	static class Moth extends EntityModel<State> {
		private final ModelPart body, wingR, wingL, tail;

		Moth(ModelPart root) {
			super(root);
			this.body = root.getChild("all").getChild("body");
			this.wingR = this.body.getChild("wing_r");
			this.wingL = this.body.getChild("wing_l");
			this.tail = this.body.getChild("tail");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float flap = Mth.sin(s.ageInTicks * 1.5F) * 0.85F + 0.15F;
			this.wingR.zRot = flap;
			this.wingL.zRot = -flap;
			this.body.y -= Mth.sin(s.ageInTicks * 1.5F) * 0.7F;
			this.body.xRot = -0.2F + Mth.sin(s.ageInTicks * 0.2F) * 0.1F;
			this.tail.xRot = -0.25F + Mth.sin(s.ageInTicks * 0.3F) * 0.12F;
		}
	}
}
