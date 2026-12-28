package de.derpvpclient.lostchapters.client.fjord;

import de.derpvpclient.lostchapters.fjord.entity.Troll;
import de.derpvpclient.lostchapters.fjord.entity.TrollStatue;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Bewegungen der Fjord-Figuren. Die Netze stehen in FjordMeshes. */
final class FjordModels {
	private FjordModels() {}

	/** Rentier: trabt mit nickendem Kopf, grast und steigt, wenn es jemanden abwirft. */
	static class ReindeerModel extends EntityModel<ReindeerModel.State> {
		static class State extends LivingEntityRenderState {
			float eat, stand;
			boolean saddled, redNose;
		}

		private final ModelPart body, neck, head, tail, nose;
		private final ModelPart[] legs = new ModelPart[4], antlers = new ModelPart[2];

		/** gear: Netz des Sattels, dem Beine, Geweih und Nase fehlen. */
		ReindeerModel(ModelPart root, boolean gear) {
			super(root);
			this.body = root.getChild("body");
			this.neck = this.body.getChild("neck");
			this.head = this.neck.getChild("head");
			this.tail = gear ? null : this.body.getChild("tail");
			this.nose = gear ? null : this.head.getChild("red_nose");
			if (gear) return;
			for (int i = 0; i < 4; i++) this.legs[i] = this.body.getChild("leg" + i);
			this.antlers[0] = this.head.getChild("antler_r");
			this.antlers[1] = this.head.getChild("antler_l");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float pace = Math.min(1, s.walkAnimationSpeed), step = s.walkAnimationPos * 0.6F;
			this.neck.xRot += s.eat * 1.45F + Mth.sin(step * 2) * 0.06F * pace;
			this.head.xRot += s.xRot * Mth.DEG_TO_RAD * (1 - s.eat) * 0.7F + s.eat * 0.15F + (s.eat > 0.9F ? Mth.sin(s.ageInTicks * 0.5F) * 0.06F : 0);
			this.neck.yRot += Math.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD * 0.45F * (1 - s.eat);
			this.head.yRot += Math.clamp(s.yRot, -50, 50) * Mth.DEG_TO_RAD * 0.4F;
			float up = s.stand * Mth.PI / 4;
			this.body.xRot -= up;
			this.body.y -= s.stand * 5;
			this.neck.xRot += up * 0.4F;
			if (this.tail == null) return;
			this.nose.visible = s.redNose;
			for (ModelPart a : this.antlers) a.visible = !s.isBaby;
			if (s.isBaby) this.head.xScale = this.head.yScale = this.head.zScale = 1.25F;
			this.tail.xRot += Mth.sin(s.ageInTicks * 0.1F) * 0.1F + pace * 0.4F;
			// Trab: Vorderbein und gegenüberliegendes Hinterbein gehen zusammen.
			for (int i = 0; i < 4; i++) {
				boolean front = i > 1;
				this.legs[i].xRot += Mth.cos(step + (i == 0 || i == 3 ? 0 : Mth.PI)) * 0.8F * pace * (1 - s.stand) + (front ? -0.9F * s.stand : up);
			}
		}
	}

	/** Orca: Der ganze Körper schlägt auf und ab, die Fluke zuletzt. */
	static class OrcaModel extends EntityModel<LivingEntityRenderState> {
		private final ModelPart body, head, tail, stem, fluke, right, left;

		OrcaModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			this.tail = this.body.getChild("tail");
			this.stem = this.tail.getChild("stem");
			this.fluke = this.stem.getChild("fluke");
			this.right = this.body.getChild("flipper_r");
			this.left = this.body.getChild("flipper_l");
		}

		@Override
		public void setupAnim(LivingEntityRenderState s) {
			super.setupAnim(s);
			float beat = s.ageInTicks * 0.16F, strong = 0.35F + 0.65F * Math.min(1, s.walkAnimationSpeed * 1.5F);
			this.body.xRot += s.xRot * Mth.DEG_TO_RAD + Mth.sin(beat) * 0.03F * strong;
			this.head.xRot -= Mth.sin(beat) * 0.05F * strong;
			this.head.yRot += Math.clamp(s.yRot, -20, 20) * Mth.DEG_TO_RAD * 0.5F;
			this.tail.xRot += Mth.sin(beat - 0.7F) * 0.14F * strong;
			this.stem.xRot += Mth.sin(beat - 1.3F) * 0.24F * strong;
			this.fluke.xRot += Mth.sin(beat - 2.0F) * 0.42F * strong;
			this.right.zRot += Mth.sin(beat * 0.6F) * 0.12F;
			this.left.zRot -= Mth.sin(beat * 0.6F) * 0.12F;
			this.right.yRot -= 0.15F * strong;
			this.left.yRot += 0.15F * strong;
		}
	}

	/** Troll und Trollstatue. */
	static class TrollModel extends EntityModel<TrollModel.State> {
		static class State extends LivingEntityRenderState {
			/** 1 zusammengerollt; 0 bis 1 zu Stein geworden; Schlag in Ticks, -1 keiner; Haltung der Statue. */
			float curl, stone, swing = -1;
			int statue;
			boolean shaking, awake;
		}

		private final ModelPart hips, torso, head, legR, legL, armR, armL, foreR, foreL;

		TrollModel(ModelPart root) {
			super(root);
			this.hips = root.getChild("hips");
			this.torso = this.hips.getChild("torso");
			this.head = this.torso.getChild("head");
			this.legR = root.getChild("leg_r");
			this.legL = root.getChild("leg_l");
			this.armR = this.torso.getChild("arm_r");
			this.armL = this.torso.getChild("arm_l");
			this.foreR = this.armR.getChild("fore_r");
			this.foreL = this.armL.getChild("fore_l");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float live = 1 - s.stone, pace = Math.min(1, s.walkAnimationSpeed) * live, step = s.walkAnimationPos * 0.45F;
			float breath = Mth.sin(s.ageInTicks * (s.curl > 0.9F ? 0.05F : 0.09F)) * live;
			this.head.xRot += s.xRot * Mth.DEG_TO_RAD * live;
			this.head.yRot += Math.clamp(s.yRot, -45, 45) * Mth.DEG_TO_RAD * live;
			// Wiegender Gang: Das Gewicht kippt von Bein zu Bein, die Arme pendeln schwer hinterher.
			this.legR.xRot += Mth.cos(step) * 0.7F * pace;
			this.legL.xRot -= Mth.cos(step) * 0.7F * pace;
			this.hips.zRot += Mth.sin(step) * 0.09F * pace;
			this.torso.yRot += Mth.cos(step) * 0.12F * pace;
			this.armR.xRot += -Mth.cos(step) * 0.55F * pace + breath * 0.02F;
			this.armL.xRot += Mth.cos(step) * 0.55F * pace + breath * 0.02F;
			this.torso.xRot += breath * 0.015F;
			this.armR.zRot += breath * 0.02F;
			this.armL.zRot -= breath * 0.02F;
			this.strike(s.swing);
			if (s.stone > 0) this.freeze(Math.min(1, s.stone * 1.6F), s.statue);
			this.curl(s.curl, breath);
			if (s.shaking) {
				this.root().x += Mth.sin(s.ageInTicks * 2.6F) * 0.5F;
				this.torso.zRot += Mth.sin(s.ageInTicks * 2.1F) * 0.02F;
			}
		}

		/** Beide Fäuste über den Kopf, dann mit dem ganzen Rücken nach unten. */
		private void strike(float t) {
			if (t < 0) return;
			float up = Math.clamp(t / (Troll.WINDUP - 4), 0, 1), down = Math.clamp((t - Troll.WINDUP + 3) / 3, 0, 1), back = Math.clamp((t - Troll.WINDUP - 5) / 9, 0, 1);
			up = up * up * (3 - 2 * up);
			back = back * back * (3 - 2 * back);
			float arm = Mth.lerp(back, Mth.lerp(down, -2.9F * up, -1.35F), 0), bend = Mth.lerp(back, Mth.lerp(down, -0.3F * up, 0.75F), 0);
			this.armR.xRot += arm;
			this.armL.xRot += arm;
			this.foreR.xRot += 0.25F * (up - down) * (1 - back);
			this.foreL.xRot += 0.25F * (up - down) * (1 - back);
			this.torso.xRot += bend;
			this.head.xRot -= bend * 0.7F;
		}

		private void freeze(float t, int statue) {
			if (statue == TrollStatue.STRIKES) {
				this.armR.xRot = Mth.lerp(t, this.armR.xRot, -2.5F);
				this.armL.xRot = Mth.lerp(t, this.armL.xRot, -2.7F);
				this.torso.xRot = Mth.lerp(t, this.torso.xRot, -0.12F);
				this.head.xRot = Mth.lerp(t, this.head.xRot, -0.1F);
			} else if (statue == TrollStatue.SHIELDS) {
				// Ein Arm schützend vor den Augen, der andere abwehrend zur Seite.
				this.armL.xRot = Mth.lerp(t, this.armL.xRot, -1.75F);
				this.armL.yRot = Mth.lerp(t, this.armL.yRot, 0.35F);
				this.foreL.yRot = Mth.lerp(t, this.foreL.yRot, 0.2F);
				this.foreL.zRot = Mth.lerp(t, this.foreL.zRot, 1.25F);
				this.foreL.xRot = Mth.lerp(t, this.foreL.xRot, 0);
				this.armR.xRot = Mth.lerp(t, this.armR.xRot, -0.5F);
				this.armR.zRot = Mth.lerp(t, this.armR.zRot, 0.7F);
				this.torso.yRot = Mth.lerp(t, this.torso.yRot, 0.25F);
				this.torso.xRot = Mth.lerp(t, this.torso.xRot, -0.1F);
				this.head.yRot = Mth.lerp(t, this.head.yRot, 0.2F);
				this.head.xRot = Mth.lerp(t, this.head.xRot, 0.1F);
			}
		}

		/** Zusammengerollt: Rücken nach oben, Kopf und Knie eingezogen, die Arme darum gelegt. */
		private void curl(float t, float breath) {
			if (t <= 0) return;
			t = t * t * (3 - 2 * t);
			this.hips.y += 9.5F * t - breath * 0.25F * t;
			this.hips.z += 6 * t;
			this.torso.xRot += 1.05F * t;
			this.head.xRot += 0.35F * t;
			this.head.y += 4 * t;
			this.head.z += 5 * t;
			for (ModelPart leg : new ModelPart[] {this.legR, this.legL}) {
				leg.xRot -= 1.5F * t;
				leg.y += 7.5F * t;
				leg.z += 5 * t;
			}
			this.armR.xRot -= 1.35F * t;
			this.armL.xRot -= 1.35F * t;
			this.armR.zRot -= 0.25F * t;
			this.armL.zRot += 0.25F * t;
			this.foreR.yRot -= 0.9F * t;
			this.foreL.yRot += 0.9F * t;
			this.foreR.xRot -= 0.6F * t;
			this.foreL.xRot -= 0.6F * t;
		}
	}

	/** Langboot: Ruder und Fahne. */
	static class LongshipModel extends EntityModel<LongshipModel.State> {
		static class State extends EntityRenderState {
			float yaw, hurt, bubble, row, hoist, speed;
			int hurtDir, rowers, sail;
		}

		private final ModelPart flag, rudder;
		private final ModelPart[] right = new ModelPart[3], left = new ModelPart[3];

		LongshipModel(ModelPart root) {
			super(root);
			ModelPart hull = root.getChild("hull");
			this.flag = hull.getChild("mast").getChild("flag");
			this.rudder = hull.getChild("rudder");
			for (int i = 0; i < 3; i++) {
				this.right[i] = hull.getChild("oar_r" + i);
				this.left[i] = hull.getChild("oar_l" + i);
			}
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			this.flag.yRot += Mth.sin(s.ageInTicks * 0.12F) * 0.25F;
			this.rudder.xRot += Mth.sin(s.ageInTicks * 0.05F) * 0.04F;
			for (int i = 0; i < 3; i++) {
				this.pose(this.right[i], -1, s, i);
				this.pose(this.left[i], 1, s, i);
			}
		}

		/** Im Takt: nach vorn holen, eintauchen, durchziehen. In Ruhe liegen die Ruder flach auf dem Wasser. */
		private void pose(ModelPart oar, int side, State s, int i) {
			boolean rows = s.row > 0;
			float t = rows ? s.row * 0.5F : 0, dip = rows ? 0.2F + 0.16F * Mth.sin(t) : 0.24F, reach = rows ? Mth.cos(t) * 0.45F : (i - 1) * -0.12F;
			oar.zRot += side * dip;
			oar.yRot += side * reach;
		}
	}

	/** Segel: wölbt sich mit der Fahrt und ist aufgerollt, wenn niemand an Bord ist. */
	static class SailModel extends EntityModel<LongshipModel.State> {
		private final ModelPart[] cloth = new ModelPart[4];

		SailModel(ModelPart root) {
			super(root);
			ModelPart p = root;
			for (int i = 0; i < 4; i++) this.cloth[i] = p = p.getChild("sail" + i);
		}

		@Override
		public void setupAnim(LongshipModel.State s) {
			super.setupAnim(s);
			this.cloth[0].yScale = 0.12F + 0.88F * s.hoist;
			float fill = 0.35F + Math.min(0.9F, s.speed * 2.2F);
			for (int i = 0; i < 4; i++) this.cloth[i].xRot = this.cloth[i].xRot * fill * s.hoist + Mth.sin(s.ageInTicks * 0.08F - i) * 0.03F;
		}
	}
}
