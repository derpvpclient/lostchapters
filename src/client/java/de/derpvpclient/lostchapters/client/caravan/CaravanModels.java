package de.derpvpclient.lostchapters.client.caravan;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Bewegungen der Karawanen-Figuren. Die Netze stehen in CaravanMeshes. */
public final class CaravanModels {
	private CaravanModels() {}

	private static float swing(LivingEntityRenderState s, float speed, float amount) {
		return Mth.cos(s.walkAnimationPos * speed) * amount * Math.min(1, s.walkAnimationSpeed);
	}

	private static void scale(ModelPart p, float f) {
		p.xScale = p.yScale = p.zScale = f;
	}

	/** Lastriese: schwerer Gang, der Kopf wippt nach, der Rüssel pendelt. */
	public static class Giant extends EntityModel<Giant.State> {
		public static class State extends LivingEntityRenderState {
			public boolean caravan, tame;
			public int chests;
			/** Ausschlag der Glocke am Hals, 0 bis 1. */
			public float bell;
		}

		private final ModelPart body, head, trunk, tip, tail, earR, earL, hornR, hornL;
		private final ModelPart[] legs = new ModelPart[4];

		public Giant(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			this.trunk = this.head.getChild("trunk");
			this.tip = this.trunk.getChild("trunk_tip");
			this.tail = this.body.getChild("tail");
			this.earR = this.head.getChild("ear_r");
			this.earL = this.head.getChild("ear_l");
			this.hornR = this.head.getChild("horn_r");
			this.hornL = this.head.getChild("horn_l");
			for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float pace = s.isBaby ? 0.55F : 0.3F;
			for (int i = 0; i < 4; i++) this.legs[i].xRot = Mth.cos(s.walkAnimationPos * pace + new float[] {0, Mth.PI, Mth.PI * 1.5F, Mth.PI * 0.5F}[i]) * 0.42F * Math.min(1, s.walkAnimationSpeed);
			this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.5F;
			this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.4F + Mth.sin(s.ageInTicks * 0.05F) * 0.02F + swing(s, pace * 2, 0.05F);
			this.trunk.xRot += Mth.sin(s.ageInTicks * 0.06F) * 0.1F + swing(s, pace, 0.18F);
			this.trunk.zRot += Mth.sin(s.ageInTicks * 0.043F) * 0.08F;
			this.tip.xRot += Mth.sin(s.ageInTicks * 0.06F - 0.8F) * 0.18F;
			this.tail.zRot += Mth.sin(s.ageInTicks * 0.07F) * 0.15F;
			float flap = Math.max(0, Mth.sin(s.ageInTicks * 0.035F) - 0.9F) * 3 * Mth.sin(s.ageInTicks * 0.8F);
			this.earR.zRot += flap;
			this.earL.zRot -= flap;
			// Jungtiere: großer Kopf, kurze Beine, die Hörner sind erst Stummel.
			scale(this.head, s.isBaby ? 1.45F : 1);
			scale(this.hornR, s.isBaby ? 0.4F : 1);
			scale(this.hornL, s.isBaby ? 0.4F : 1);
			this.body.y += s.isBaby ? 10 : 0;
			for (ModelPart leg : this.legs) {
				leg.y += s.isBaby ? 11.5F : 0;
				leg.yScale = s.isBaby ? 0.75F : 1;
			}
		}
	}

	/** Laden der Karawane oder Sattelzeug des gezähmten Riesen. */
	public static class GiantGear extends EntityModel<Giant.State> {
		private final ModelPart shop, flag, collar, bell, pack;
		private final ModelPart[] chests = new ModelPart[4];

		public GiantGear(ModelPart root) {
			super(root);
			ModelPart base = root.getChild("gear");
			this.shop = base.getChild("shop");
			this.flag = this.shop.getChild("flag");
			this.collar = base.getChild("collar");
			this.bell = this.collar.getChild("bell");
			this.pack = base.getChild("pack");
			for (int i = 0; i < 4; i++) this.chests[i] = base.getChild("chest" + i);
		}

		@Override
		public void setupAnim(Giant.State s) {
			super.setupAnim(s);
			this.shop.visible = this.collar.visible = s.caravan;
			this.pack.visible = s.tame;
			for (int i = 0; i < 4; i++) this.chests[i].visible = s.tame && i < s.chests;
			this.flag.yRot += Mth.sin(s.ageInTicks * 0.11F) * 0.25F;
			// Halsband geht mit dem Kopf mit, die Glocke schwingt beim Läuten weit aus.
			this.collar.yRot += s.yRot * Mth.DEG_TO_RAD * 0.5F;
			this.collar.xRot += s.xRot * Mth.DEG_TO_RAD * 0.4F + Mth.sin(s.ageInTicks * 0.05F) * 0.02F + swing(s, 0.6F, 0.05F);
			this.bell.zRot += swing(s, 0.3F, 0.2F) + Mth.sin(s.ageInTicks * 0.6F) * 0.8F * s.bell;
		}
	}

	public static class OstrichModel extends EntityModel<OstrichModel.State> {
		public static class State extends LivingEntityRenderState {
			public float peck, stomp;
		}

		private final ModelPart body, neck, head;
		private final ModelPart[] legs = new ModelPart[2];

		public OstrichModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.neck = this.body.getChild("neck");
			this.head = this.neck.getChild("head");
			for (int i = 0; i < 2; i++) this.legs[i] = root.getChild("leg" + i);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float walk = Math.min(1, s.walkAnimationSpeed), run = Math.max(0, walk - 0.45F) * 1.8F;
			this.legs[0].xRot = swing(s, 0.55F, 0.95F) - s.stomp * Math.max(0, Mth.sin(s.ageInTicks * 0.32F)) * 1.1F;
			this.legs[1].xRot = -swing(s, 0.55F, 0.95F);
			this.body.y += Mth.sin(s.walkAnimationPos * 1.1F) * walk * 0.8F;
			// Beim Rennen streckt er den Hals nach vorn, beim Picken geht der Kopf bis zum Boden.
			float down = s.peck * (2.25F + Mth.sin(s.ageInTicks * 0.5F) * 0.12F);
			this.neck.xRot += 0.05F + run * 0.5F + swing(s, 1.1F, 0.1F) + down - s.stomp * 0.2F;
			this.head.xRot += -run * 0.5F - s.peck * 0.9F + s.xRot * Mth.DEG_TO_RAD * (1 - s.peck) * 0.7F;
			this.neck.yRot += s.yRot * Mth.DEG_TO_RAD * 0.3F * (1 - s.peck);
			this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.6F * (1 - s.peck);
			// Küken: kurzer Hals, kurze Beine, großer Kopf.
			scale(this.head, s.isBaby ? 1.7F : 1);
			this.neck.yScale = s.isBaby ? 0.6F : 1;
			this.body.y += s.isBaby ? 7 : 0;
			for (ModelPart leg : this.legs) {
				leg.y += s.isBaby ? 7 : 0;
				leg.yScale = s.isBaby ? 0.667F : 1;
			}
		}
	}

	public static class JerboaModel extends EntityModel<JerboaModel.State> {
		public static class State extends LivingEntityRenderState {
			public float hop, dig;
		}

		private final ModelPart body, head, tail, tuft;
		private final ModelPart[] ears = new ModelPart[2], legs = new ModelPart[2], arms = new ModelPart[2];

		public JerboaModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			this.tail = this.body.getChild("tail");
			this.tuft = this.tail.getChild("tuft");
			for (int i = 0; i < 2; i++) {
				this.ears[i] = this.head.getChild("ear" + i);
				this.legs[i] = root.getChild("leg" + i);
				this.arms[i] = this.body.getChild("arm" + i);
			}
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.7F + s.dig * 0.5F - s.hop * 0.15F;
			this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.8F;
			this.body.xRot += -s.hop * 0.35F + s.dig * 0.4F;
			this.tail.xRot += s.hop * 0.5F + Mth.sin(s.ageInTicks * 0.12F) * 0.06F;
			this.tuft.xRot += Mth.sin(s.ageInTicks * 0.12F - 0.8F) * 0.15F;
			for (int i = 0; i < 2; i++) {
				this.legs[i].xRot = s.hop * 1.1F;
				this.ears[i].xRot += s.hop * -0.7F + Mth.sin(s.ageInTicks * 0.17F + i) * 0.05F;
				this.arms[i].xRot = s.dig * (Mth.sin(s.ageInTicks * 1.3F + i * Mth.PI) * 0.9F - 0.4F);
			}
			scale(this.head, s.isBaby ? 1.35F : 1);
		}
	}

	/** Krugkriecher: im Versteck steht nur der Krug da, sonst trägt er ihn schräg auf dem Rücken. */
	public static class JarModel extends EntityModel<JarModel.State> {
		public static class State extends LivingEntityRenderState {
			public boolean naked, alert;
			public float hide, eyes, attack;
		}

		private final ModelPart crab, head, jar, glow;
		private final ModelPart[] stalks = new ModelPart[2], claws = new ModelPart[2];
		private final ModelPart[][] legs = new ModelPart[2][3];

		public JarModel(ModelPart root) {
			super(root);
			this.crab = root.getChild("crab");
			this.head = this.crab.getChild("head");
			this.jar = root.getChild("jar");
			this.glow = this.jar.getChild("eyes");
			for (int i = 0; i < 2; i++) {
				this.stalks[i] = this.head.getChild("stalk" + i);
				this.claws[i] = this.crab.getChild("claw" + i);
				for (int n = 0; n < 3; n++) this.legs[i][n] = this.crab.getChild("leg" + i + n);
			}
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float out = 1 - s.hide;
			this.crab.visible = out > 0.05F;
			this.jar.visible = !s.naked;
			this.glow.visible = s.hide > 0.5F && s.eyes > 0.4F;
			this.jar.y -= 9 * out;
			this.jar.z += 5 * out;
			this.jar.xRot = -0.75F * out;
			if (s.hide > 0.9F && s.alert) this.jar.zRot = Mth.sin(s.ageInTicks * 0.9F) * 0.05F * Math.max(0, Mth.sin(s.ageInTicks * 0.12F));
			this.crab.y += 6 * (1 - out);
			this.crab.y += Mth.sin(s.walkAnimationPos * 1.6F) * 0.5F * Math.min(1, s.walkAnimationSpeed);
			for (int i = 0; i < 2; i++) {
				int side = i == 0 ? -1 : 1;
				for (int n = 0; n < 3; n++) {
					float step = s.walkAnimationPos * 1.4F + n * 2.1F + i * Mth.PI;
					this.legs[i][n].yRot += Mth.cos(step) * 0.4F * Math.min(1, s.walkAnimationSpeed);
					this.legs[i][n].zRot -= side * Math.max(0, Mth.sin(step)) * 0.4F * Math.min(1, s.walkAnimationSpeed);
				}
				this.claws[i].xRot -= Mth.sin(s.attack * Mth.PI) * 0.9F + Mth.sin(s.ageInTicks * 0.1F + i) * 0.05F;
				this.stalks[i].zRot += Mth.sin(s.ageInTicks * 0.13F + i * 2) * 0.1F;
				this.stalks[i].xRot += s.naked ? 0.25F : 0;
			}
			this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.5F;
		}
	}

	/** Sandskorpion: vergraben ragt nur der Stachel heraus. */
	public static class ScorpionModel extends EntityModel<ScorpionModel.State> {
		public static class State extends LivingEntityRenderState {
			public float buried, warn, strike;
		}

		private final ModelPart body;
		private final ModelPart[] tail = new ModelPart[5], claws = new ModelPart[2], pinch = new ModelPart[2];
		private final ModelPart[][] legs = new ModelPart[2][4];

		public ScorpionModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			ModelPart at = this.body;
			for (int i = 0; i < 5; i++) this.tail[i] = at = at.getChild("tail" + i);
			for (int i = 0; i < 2; i++) {
				this.claws[i] = this.body.getChild("claw" + i);
				this.pinch[i] = this.claws[i].getChild("hand" + i).getChild("pinch" + i);
				for (int n = 0; n < 4; n++) this.legs[i][n] = this.body.getChild("leg" + i + n);
			}
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			this.body.y += s.buried * 13;
			// Eingegraben steht der Schwanz fast gerade nach oben, zum Stich schnellt er über den Kopf nach vorn.
			float up = Math.max(s.buried * 0.6F, s.warn * 0.35F);
			this.tail[0].xRot += -up * 0.4F + s.strike * 0.75F + s.buried * 0.35F;
			for (int i = 1; i < 5; i++) this.tail[i].xRot += -up * 0.5F + s.strike * 0.12F + Mth.sin(s.ageInTicks * 0.08F - i * 0.5F) * 0.03F;
			for (int i = 0; i < 2; i++) {
				int side = i == 0 ? -1 : 1;
				this.claws[i].xRot -= s.warn * 0.5F;
				this.claws[i].yRot += side * s.warn * -0.25F;
				this.pinch[i].yRot += s.warn * Math.max(0, Mth.sin(s.ageInTicks * 1.4F)) * -0.6F;
				for (int n = 0; n < 4; n++) {
					float step = s.walkAnimationPos * 1.3F + n * 1.6F + i * Mth.PI;
					this.legs[i][n].yRot += Mth.cos(step) * 0.35F * Math.min(1, s.walkAnimationSpeed);
					this.legs[i][n].zRot -= side * Math.max(0, Mth.sin(step)) * 0.35F * Math.min(1, s.walkAnimationSpeed);
				}
			}
		}
	}

	public static class TraderModel extends EntityModel<TraderModel.State> {
		public static class State extends LivingEntityRenderState {
			public int robe;
			public boolean riding;
		}

		private final ModelPart head;
		private final ModelPart[] legs = new ModelPart[2];

		public TraderModel(ModelPart root) {
			super(root);
			this.head = root.getChild("head");
			for (int i = 0; i < 2; i++) this.legs[i] = root.getChild("leg" + i);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
			this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
			this.legs[0].xRot = swing(s, 0.6662F, 0.7F);
			this.legs[1].xRot = -this.legs[0].xRot;
		}
	}

	public static class SailerModel extends EntityModel<SailerModel.State> {
		public static class State extends EntityRenderState {
			public float yaw, lean, sail, hurt;
			public int hurtDir;
		}

		private final ModelPart sail, pennant;

		public SailerModel(ModelPart root) {
			super(root);
			ModelPart mast = root.getChild("hull").getChild("mast");
			this.sail = mast.getChild("sail");
			this.pennant = mast.getChild("pennant");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			this.sail.yRot += 0.12F + s.sail * 0.45F + Mth.sin(s.ageInTicks * 0.09F) * 0.05F;
			this.pennant.yRot += 0.2F + Mth.sin(s.ageInTicks * 0.2F) * 0.3F;
		}
	}
}
