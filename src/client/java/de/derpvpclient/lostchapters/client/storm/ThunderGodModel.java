package de.derpvpclient.lostchapters.client.storm;

import de.derpvpclient.lostchapters.storm.entity.ThunderGod;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/**
 * Der Donnergott, Textur 256x128 (tools/storm-boss.py, dort stehen auch die UV-Felder), im Spiel doppelt so groß.
 * Am Rücken hängt der Bogen mit vier Trommeln. Jede hat drei Felle übereinander: ruhig, leuchtend und zerrissen, davon ist immer eines sichtbar.
 */
public class ThunderGodModel extends EntityModel<ThunderGodModel.State> {
	public static class State extends LivingEntityRenderState {
		public int phase = 1, attack = -1;
		public float time, stun;
		public final boolean[] broken = new boolean[4];
	}

	private static final String[] DRUMS = {"blue", "yellow", "red", "green"};
	private static final float[] ANGLES = {168, 122, 58, 12};
	/** Armhaltungen des rechten Arms: Oberarm x und z, Unterarm x und z, Schlägel x und y. Der linke Arm ist gespiegelt. */
	private static final float[] RAISED = {-0.35F, 2.15F, -0.45F, 0, 1.35F, 0};
	private static final float[] LOWERED = {-0.5F, 0.34F, -0.8F, 0, 0.45F, 0};
	/** Schlägel auf dem Fell der unteren (blau, grün) und der oberen Trommel (gelb, rot). */
	private static final float[] HIT_LOW = {-0.18F, 2.84F, -1.69F, 0.54F, -0.91F, -0.34F};
	private static final float[] HIT_HIGH = {-0.19F, 1.51F, -2.34F, -0.73F, 0.12F, 0.23F};
	private static final float[] FISTS_IDLE = {-0.25F, 0.3F, -0.7F, 0, 0, 0};
	private static final float[] FISTS_UP = {-2.75F, 0.15F, -0.5F, 0, 0, 0};
	private static final float[] FISTS_DOWN = {-0.95F, -0.1F, -0.15F, 0, 0, 0};
	private static final float[] LIMP = {-0.75F, 0.1F, -0.15F, 0, 1.2F, 0};

	private final ModelPart torso, head, arc, legR, legL;
	private final ModelPart[] arm = new ModelPart[2], fore = new ModelPart[2], stick = new ModelPart[2], drums = new ModelPart[4];

	public ThunderGodModel(ModelPart root) {
		super(root);
		this.torso = root.getChild("torso");
		this.head = this.torso.getChild("head");
		this.arc = this.torso.getChild("arc");
		this.legR = root.getChild("leg_r");
		this.legL = root.getChild("leg_l");
		for (int i = 0; i < 2; i++) {
			this.arm[i] = this.torso.getChild(i == 0 ? "arm_r" : "arm_l");
			this.fore[i] = this.arm[i].getChild("fore");
			this.stick[i] = this.fore[i].getChild("stick");
		}
		for (int i = 0; i < 4; i++) this.drums[i] = this.arc.getChild(DRUMS[i]);
	}

	private static CubeListBuilder box(int u, int v, float x, float y, float z, float w, float h, float d) {
		return CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d);
	}

	public static LayerDefinition layer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		for (int s = -1; s <= 1; s += 2)
			root.addOrReplaceChild(s < 0 ? "leg_r" : "leg_l", CubeListBuilder.create().texOffs(0, 24).addBox(-3.5F, 0, -3.5F, 7, 9, 7).texOffs(28, 24).addBox(-4, 6.2F, -5, 8, 3, 9), PartPose.offset(s * 5, 14.8F, 0));
		root.addOrReplaceChild("belt", CubeListBuilder.create().texOffs(124, 0).addBox(-10, -1, -6, 20, 9, 12).texOffs(188, 0).addBox(-3, 0, -6.8F, 6, 5, 1), PartPose.offset(0, 11.5F, 0));
		PartDefinition torso = root.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(72, 0).addBox(-8, -6, -5, 16, 6, 10).texOffs(0, 0).addBox(-11.5F, -16.5F, -6.5F, 23, 11, 13), PartPose.offset(0, 12, 0));
		for (int s = -1; s <= 1; s += 2) torso.addOrReplaceChild("shoulder" + s, CubeListBuilder.create().texOffs(62, 24).addBox(-4.5F, -5, -7, 9, 5, 14).texOffs(108, 24).addBox(-3.5F, -7.5F, -5, 7, 3, 10), PartPose.offset(s * 11, -14.5F, 0));

		// Trommelbogen
		PartDefinition arc = torso.addOrReplaceChild("arc", CubeListBuilder.create(), PartPose.offset(0, -11, 9.5F));
		for (int i = 0; i <= 13; i++) {
			float a = (-12 + i * 204 / 13.0F) * Mth.DEG_TO_RAD;
			arc.addOrReplaceChild("arc" + i, box(186, 57, -1, -4, -1, 2, 8, 2), PartPose.offsetAndRotation(Mth.cos(a) * 23.5F, -Mth.sin(a) * 23.5F, 0, 0, 0, -a));
		}
		for (int i = 0; i < 4; i++) {
			float a = ANGLES[i] * Mth.DEG_TO_RAD;
			PartDefinition drum = arc.addOrReplaceChild(DRUMS[i], CubeListBuilder.create().texOffs(194, 57).addBox(-6, -4.5F, -2.5F, 12, 9, 5).texOffs(228, 57).addBox(-4.5F, -6, -2.5F, 9, 12, 5),
				PartPose.offsetAndRotation(Mth.cos(a) * 23.5F, -Mth.sin(a) * 23.5F, -0.5F, 0, 0, -(a - Mth.HALF_PI) * 0.5F));
			drum.addOrReplaceChild("calm", box(i * 30, 78, -4.5F, -4.5F, -3, 9, 9, 6), PartPose.ZERO);
			drum.addOrReplaceChild("lit", box(i * 30, 94, -4.5F, -4.5F, -3, 9, 9, 6), PartPose.ZERO);
			drum.addOrReplaceChild("torn", box(120, 78, -4.5F, -4.5F, -3, 9, 9, 6), PartPose.ZERO);
		}

		PartDefinition head = torso.addOrReplaceChild("head", CubeListBuilder.create().texOffs(142, 24).addBox(-5, -9, -4.5F, 10, 9, 9).texOffs(180, 24).addBox(-5.5F, -8.4F, -5.2F, 11, 2, 2)
			.texOffs(206, 24).addBox(-1.5F, -5.5F, -6, 3, 3, 2).texOffs(0, 43).addBox(-6, -11.5F, -5, 12, 4, 10).texOffs(44, 43).addBox(-5, -13.5F, -3, 9, 3, 8)
			.texOffs(78, 43).addBox(-6, -8, 3, 12, 8, 3), PartPose.offset(0, -15.5F, -6.5F));
		head.addOrReplaceChild("beard", CubeListBuilder.create().texOffs(108, 43).addBox(-5.5F, -3, -6, 11, 4, 4).texOffs(138, 43).addBox(-5, 1, -6, 10, 4, 4)
			.texOffs(166, 43).addBox(-3.5F, 5, -5.8F, 7, 4, 4).texOffs(188, 43).addBox(-2.5F, 9, -5.5F, 4, 3, 3), PartPose.ZERO);
		for (int s = -1; s <= 1; s += 2) {
			head.addOrReplaceChild("whisker" + s, box(202, 43, -1.5F, -1, -4.5F, 3, 4, 3), PartPose.offset(s * 5.5F, 0, 0));
			head.addOrReplaceChild("horn" + s, CubeListBuilder.create().texOffs(214, 43).addBox(s < 0 ? -10 : 4, -8.5F, -2, 6, 4, 4).texOffs(234, 43).addBox(s < 0 ? -11 : 8, -13.5F, -1.5F, 3, 6, 3)
				.texOffs(246, 43).addBox(s < 0 ? -10 : 8, -16, -1, 2, 3, 2), PartPose.ZERO);
			PartDefinition arm = torso.addOrReplaceChild(s < 0 ? "arm_r" : "arm_l", box(0, 57, -3.5F, -1, -3.5F, 7, 11, 7), PartPose.offset(s * 14.5F, -14.5F, 0));
			PartDefinition fore = arm.addOrReplaceChild("fore", CubeListBuilder.create().texOffs(28, 57).addBox(-4, 0, -4, 8, 10, 8).texOffs(60, 57).addBox(-4.5F, 2.5F, -4.5F, 9, 5, 9)
				.texOffs(96, 57).addBox(-4, 9, -4, 8, 5, 8), PartPose.offset(0, 9.5F, 0));
			fore.addOrReplaceChild("stick", CubeListBuilder.create().texOffs(128, 57).addBox(-1, -1, -15.5F, 2, 2, 17).texOffs(166, 57).addBox(-2.5F, -2.5F, -19, 5, 5, 5), PartPose.offset(0, 11, 0));
		}
		return LayerDefinition.create(mesh, 256, 128);
	}

	private static float smooth(float f) {
		f = Math.clamp(f, 0.0F, 1.0F);
		return f * f * (3 - 2 * f);
	}

	private static float[] mix(float f, float[] a, float[] b) {
		float[] r = new float[6];
		for (int i = 0; i < 6; i++) r[i] = a[i] + (b[i] - a[i]) * f;
		return r;
	}

	private void pose(int i, float[] p) {
		float m = i == 0 ? 1 : -1;
		this.arm[i].xRot = p[0];
		this.arm[i].zRot = p[1] * m;
		this.fore[i].xRot = p[2];
		this.fore[i].zRot = p[3] * m;
		this.stick[i].xRot = p[4];
		this.stick[i].yRot = p[5] * m;
	}

	@Override
	public void setupAnim(State s) {
		super.setupAnim(s);
		boolean fists = s.phase == 3;
		float breathe = Mth.sin(s.ageInTicks * 0.06F);
		this.arc.visible = !fists;
		for (int i = 0; i < 2; i++) this.stick[i].visible = !fists;

		float swing = Mth.cos(s.walkAnimationPos * 0.35F) * 0.8F * s.walkAnimationSpeed;
		this.legR.xRot = swing;
		this.legL.xRot = -swing;
		float lean = 0.12F + breathe * 0.015F, sway = Mth.sin(s.walkAnimationPos * 0.35F) * 0.05F * s.walkAnimationSpeed, turn = 0;

		float[][] at = {mix(0.5F + breathe * 0.5F, fists ? FISTS_IDLE : RAISED, fists ? new float[] {-0.3F, 0.33F, -0.75F, 0, 0, 0} : new float[] {-0.4F, 2.08F, -0.5F, 0, 1.3F, 0}), fists ? FISTS_IDLE.clone() : LOWERED.clone()};
		int lit = -1;
		if (s.attack >= 0) {
			int[] times = ThunderGod.times(s.attack, s.phase);
			int last = times[times.length - 1];
			int next = 0;
			while (next < times.length - 1 && s.time > times[next] + 1) next++;
			float from = next == 0 ? 0 : times[next - 1], len = times[next] - from;
			// Ausholen bis kurz vor dem Takt, dann fällt der Schlägel. Nach dem letzten Schlag zurück in die Ruhe.
			float u = (s.time - from) / len;
			float hit = s.time > last ? 1 - smooth((s.time - last) / 6) : u < 0.25F && next > 0 ? 1 - smooth(u / 0.25F) : (float) Math.pow(Math.clamp((u - 0.45F) / 0.55F, 0.0F, 1.0F), 3);
			float weight = Math.min(smooth(s.time / 5), smooth((last + 10 - s.time) / 8));
			for (int t : times) if (s.time >= t - 0.5F && s.time < t + 5) lit = s.attack;
			if (s.attack >= ThunderGod.POUND) {
				float[] p = mix(hit, FISTS_UP, FISTS_DOWN);
				at[0] = mix(weight, at[0], p);
				at[1] = mix(weight, at[1], p);
				lean += weight * (hit * 0.75F - (1 - hit) * 0.15F);
			} else {
				int side = s.attack < 2 ? 0 : 1;
				float[] target = s.attack == ThunderGod.BLUE || s.attack == ThunderGod.GREEN ? HIT_LOW : HIT_HIGH;
				// Zurückgeschwungen steht der Schlägel halb zwischen Ruhe und Fell, weiter außen.
				float[] back = mix(0.35F, RAISED, target);
				back[4] += 0.5F;
				at[side] = mix(weight, at[side], mix(hit, back, target));
				if (side == 1) at[0] = mix(weight * 0.4F, at[0], LOWERED);
				turn = weight * (side == 0 ? 0.12F : -0.12F) * (1 - hit);
				lean -= weight * 0.08F * (1 - hit);
			}
		}
		if (s.stun > 0) {
			float k = smooth(s.stun);
			float[] limp = LIMP.clone();
			limp[0] += Mth.sin(s.ageInTicks * 0.15F) * 0.05F;
			at[0] = mix(k, at[0], limp);
			at[1] = mix(k, at[1], limp);
			lean += k * 0.6F;
		}
		this.pose(0, at[0]);
		this.pose(1, at[1]);
		this.torso.xRot = lean;
		this.torso.zRot = sway;
		this.torso.yRot = turn;
		this.head.yRot = Math.clamp(s.yRot, -40, 40) * Mth.DEG_TO_RAD * (1 - s.stun);
		this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.6F - lean * 0.7F + s.stun * 0.6F;
		for (int i = 0; i < 4; i++) {
			boolean broken = s.broken[i], on = i == lit && !broken;
			this.drums[i].getChild("torn").visible = broken;
			this.drums[i].getChild("lit").visible = on;
			this.drums[i].getChild("calm").visible = !broken && !on;
			if (on) this.drums[i].xScale = this.drums[i].yScale = 1.06F;
		}
	}
}
