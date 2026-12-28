package de.derpvpclient.lostchapters.client.deadsea;

import de.derpvpclient.lostchapters.deadsea.entity.Leviathan;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Der Leviathan. Die Quader stehen in DeadSeaLayers, das tools/deadsea-mobs.py erzeugt. Die Wirbel folgen dem Weg, den der Kopf genommen hat. */
class LeviathanModel extends EntityModel<LeviathanModel.State> {
	static class State extends LivingEntityRenderState {
		int action;
		float time, crust;
		/** Gier und Neigung vor 0, 5, 10 und 15 Ticks. */
		final float[] yaws = new float[4], pitches = new float[4];
	}

	/** Die Rippen reichen so weit unter den Ursprung des Modells. */
	private static final float RIBS = 31;
	private final ModelPart all, root, head, jaw, core, crustSide, finR, finL, tail;
	private final ModelPart[] spine = new ModelPart[3], crust = new ModelPart[3];

	LeviathanModel(ModelPart root) {
		super(root);
		this.all = root.getChild("all");
		this.root = this.all.getChild("root");
		this.head = this.root.getChild("head");
		this.jaw = this.head.getChild("jaw");
		ModelPart at = this.root;
		for (int i = 0; i < 3; i++) {
			at = this.spine[i] = at.getChild("spine" + i);
			this.crust[i] = at.getChild("crust" + i);
		}
		this.core = this.spine[0].getChild("core");
		this.crustSide = this.spine[0].getChild("crust_side");
		this.finR = this.spine[0].getChild("fin_r");
		this.finL = this.spine[0].getChild("fin_l");
		this.tail = this.spine[2].getChild("tail");
	}

	/** Weicher Verlauf von 0 nach 1 zwischen a und b. */
	private static float ease(float t, float a, float b) {
		float f = Math.clamp((t - a) / (b - a), 0.0F, 1.0F);
		return f * f * (3 - 2 * f);
	}

	@Override
	public void setupAnim(State s) {
		super.setupAnim(s);
		this.all.y -= RIBS;
		boolean swims = s.action == Leviathan.CRUISE || s.action == Leviathan.WARN || s.action == Leviathan.STALK || s.action == Leviathan.LEAP;
		float age = s.ageInTicks, t = s.time, sway = swims ? 0.13F : 0.05F, speed = swims ? 0.22F : 0.09F;
		this.root.xRot = s.pitches[0] * Mth.DEG_TO_RAD;
		for (int i = 0; i < 3; i++) {
			this.spine[i].yRot = Math.clamp(Mth.wrapDegrees(s.yaws[i + 1] - s.yaws[i]), -32.0F, 32.0F) * Mth.DEG_TO_RAD + Mth.sin(age * speed - 0.9F * (i + 1)) * sway;
			this.spine[i].xRot = Math.clamp(s.pitches[i + 1] - s.pitches[i], -30.0F, 30.0F) * Mth.DEG_TO_RAD * 0.8F;
		}
		this.tail.yRot = Mth.sin(age * speed - 3.6F) * sway * 2;
		float flap = Mth.sin(age * speed) * (swims ? 0.3F : 0.08F);
		float jaw = 0.05F + Mth.sin(age * 0.07F) * 0.05F, head = Mth.sin(age * 0.07F) * 0.03F, fins = flap, roll = 0;
		switch (s.action) {
			case Leviathan.LEAP -> {
				jaw = 0.75F;
				fins = -0.5F + flap;
			}
			case Leviathan.SNAP -> {
				float open = ease(t, 2, 14) - ease(t, Leviathan.SNAP_LUNGE + 1, Leviathan.SNAP_LUNGE + 5), lunge = ease(t, Leviathan.SNAP_LUNGE - 2, Leviathan.SNAP_LUNGE + 2);
				jaw = 0.05F + open * 0.85F;
				head = -0.3F * ease(t, 2, 14) + 0.35F * lunge;
				this.root.z += 14 * ease(t, 4, 16) - 14 * lunge;
				fins = 0.3F * open;
			}
			case Leviathan.RAIN -> {
				float up = ease(t, 6, 16) - ease(t, 64, 74);
				head = -0.6F * up;
				jaw = 0.05F + up * (0.7F + Mth.sin(age * 1.4F) * 0.08F);
				this.root.xRot -= 0.18F * up;
				fins = -0.5F * up;
			}
			case Leviathan.WAVE -> {
				float up = ease(t, 6, 18), down = ease(t, Leviathan.WAVE_HIT - 4, Leviathan.WAVE_HIT);
				fins = -1.35F * up + 1.6F * down - 0.25F * ease(t, Leviathan.WAVE_HIT + 6, Leviathan.WAVE_HIT + 20);
				this.root.xRot -= 0.12F * (up - down);
				head = -0.2F * (up - down);
			}
			case Leviathan.BEACHED -> {
				float lie = ease(t, 0, 12) - ease(t, 104, 120), kick = Mth.sin(age * 0.5F) * 0.12F * lie;
				roll = 0.3F * lie + kick * 0.3F;
				jaw = 0.05F + 0.45F * lie + kick;
				head = 0.12F * lie;
				fins = kick * 2;
				this.tail.xRot = kick;
			}
			default -> {}
		}
		if (s.deathTime > 0) {
			float f = Math.min(1, s.deathTime / 60);
			f *= f;
			roll = 0.5F * f;
			jaw = 0.05F + 0.6F * f;
			head = 0.25F * f;
			fins = 0.5F * f;
			this.all.y += 14 * f;
			for (int i = 0; i < 3; i++) this.spine[i].zRot = 0.25F * f;
		}
		this.root.zRot = roll;
		this.head.xRot = head;
		this.jaw.xRot = jaw;
		this.finL.zRot += fins;
		this.finR.zRot -= fins;
		this.core.xScale = this.core.yScale = this.core.zScale = 0.9F + 0.1F * Mth.sin(age * 0.22F) - (s.deathTime > 0 ? Math.min(0.8F, s.deathTime / 50) : 0);
		boolean salted = s.crust > 0.02F;
		this.crustSide.visible = salted;
		for (ModelPart c : this.crust) {
			c.visible = salted;
			c.yScale = 0.4F + 0.6F * s.crust;
		}
	}
}
