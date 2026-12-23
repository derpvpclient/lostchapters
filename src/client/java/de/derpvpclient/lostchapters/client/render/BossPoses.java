package de.derpvpclient.lostchapters.client.render;

import de.derpvpclient.lostchapters.entity.BossMonster;
import de.derpvpclient.lostchapters.entity.BossPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Bewegungen zu den {@link BossPose}n, gemeinsam für Moorwächter, Sturmwächter und Kraterfürst. Läuft nach der normalen Animation. */
public final class BossPoses {
	private BossPoses() {}

	/** Ticks seit Beginn der Haltung, weich zwischen zwei Ticks. */
	public static float time(BossMonster boss, float partial) {
		return boss.bossPose == BossPose.NONE ? 0 : boss.poseTicks + partial;
	}

	/** Gibt zurück, wie weit eine getragene Waffe nach vorn kippt (0 = aufrecht, Bogenmaß). */
	public static float apply(BossPose pose, float t, ModelPart root, ModelPart head, ModelPart rightArm, ModelPart leftArm) {
		if (pose == BossPose.NONE) return 0;
		float up = pose.windup == 0 ? 1 : smooth(t / pose.windup);
		float hit = pose.windup == 0 ? 0 : smooth((t - pose.windup) / 3.0F);
		float weight = Math.min(smooth(t / 4.0F), smooth((pose.length - t) / 6.0F));
		float right = 0, left = 0, spread = 0, lean = 0, nod = 0, turn = 0, weapon = 0;
		switch (pose) {
			case SLAM -> {
				right = left = mix(hit, -2.9F * up, -0.7F);
				lean = mix(hit, -0.2F * up, 0.45F);
				weapon = mix(hit, -0.4F * up, 1.6F);
			}
			case LEAP -> {
				right = left = mix(hit, 0.9F * up, -2.7F);
				lean = mix(hit, 0.4F * up, -0.15F);
				nod = -0.3F * up;
			}
			case THROW -> {
				right = mix(hit, -3.3F * up, -1.2F);
				left = mix(hit, -1.2F * up, 0.6F);
				turn = mix(hit, 0.7F * up, -0.4F);
				weapon = -0.5F * up * (1 - hit);
			}
			case SPREAD -> {
				right = left = mix(hit, -0.4F * up, -1.5F);
				spread = mix(hit, 1.4F * up, -0.2F);
				lean = mix(hit, -0.25F * up, 0.35F);
				nod = mix(hit, -0.5F * up, 0.2F);
			}
			case RAISE -> {
				float shake = Mth.sin(t * 1.8F) * 0.08F * up;
				right = -3.0F * up + shake;
				left = -2.6F * up - shake;
				spread = 0.35F * up;
				lean = -0.15F * up;
				nod = -0.6F * up;
			}
			case SPIN -> {
				spread = 1.4F * up;
				weapon = 0;
				float f = t / pose.length;
				// Langsam los, am Ende genau vier volle Drehungen.
				turn = Mth.TWO_PI * 4 * f * f * (3 - 2 * f);
			}
			case SPIT -> {
				right = left = mix(hit, 0.7F * up, 0.9F);
				lean = mix(hit, -0.3F * up, 0.35F);
				nod = mix(hit, -0.8F * up, 0.2F);
			}
			case CHARGE -> {
				right = left = 0.9F * up;
				lean = mix(hit, 0.35F * up, 0.6F);
				nod = -0.5F * up;
				weapon = 0.9F * up;
			}
			case STUNNED -> {
				right = left = 0.1F;
				lean = 0.45F;
				nod = 0.6F + Mth.sin(t * 0.4F) * 0.15F;
				turn = Mth.sin(t * 0.3F) * 0.15F;
			}
			default -> {}
		}
		rightArm.xRot = mix(weight, rightArm.xRot, right);
		leftArm.xRot = mix(weight, leftArm.xRot, left);
		rightArm.zRot = mix(weight, rightArm.zRot, 0.1F + spread);
		leftArm.zRot = mix(weight, leftArm.zRot, -0.1F - spread);
		head.xRot += nod * weight;
		// Der ganze Körper neigt sich um die Füße, sonst reißen die Arme von den Schultern.
		root.xRot = lean * weight;
		root.y = 24.0F - 24.0F * Mth.cos(root.xRot);
		root.z = -24.0F * Mth.sin(root.xRot);
		root.yRot = pose == BossPose.SPIN ? turn : turn * weight;
		return weapon * weight;
	}

	private static float smooth(float f) {
		f = Math.clamp(f, 0.0F, 1.0F);
		return f * f * (3 - 2 * f);
	}

	private static float mix(float t, float a, float b) {
		return a + (b - a) * t;
	}
}
