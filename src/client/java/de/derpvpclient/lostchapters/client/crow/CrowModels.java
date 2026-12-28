package de.derpvpclient.lostchapters.client.crow;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.object.armorstand.ArmorStandArmorModel;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.ArmorStandRenderState;
import net.minecraft.client.renderer.entity.state.HoldingEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Bewegungen von Krähe, Strohmann und Windspiel. Die Netze stehen in CrowMeshes. */
final class CrowModels {
	private CrowModels() {}

	/** Krähe: hüpft statt zu laufen, nickt beim Sitzen und faltet die Flügel nach dem Landen zusammen. */
	static class CrowModel extends EntityModel<CrowModel.State> {
		static class State extends HoldingEntityRenderState {
			boolean flying, sitting;
			float flap, peck;
		}

		private final ModelPart body, head, tail, wingR, wingL, handR, handL, foldedR, foldedL, legR, legL;

		CrowModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			this.tail = this.body.getChild("tail");
			this.wingR = this.body.getChild("wing_r");
			this.wingL = this.body.getChild("wing_l");
			this.handR = this.wingR.getChild("hand_r");
			this.handL = this.wingL.getChild("hand_l");
			this.foldedR = this.body.getChild("folded_r");
			this.foldedL = this.body.getChild("folded_l");
			this.legR = root.getChild("leg_r");
			this.legL = root.getChild("leg_l");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			this.wingR.visible = this.wingL.visible = s.flying;
			this.foldedR.visible = this.foldedL.visible = !s.flying;
			if (s.isBaby) this.head.xScale = this.head.yScale = this.head.zScale = 1.4F;
			this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.8F;
			this.head.yRot += s.yRot * Mth.DEG_TO_RAD;
			if (s.flying) {
				// Kräftiger Schlag aus der Schulter, die Hand schwingt nach.
				float beat = Mth.sin(s.flap), late = Mth.sin(s.flap - 0.9F);
				this.body.xRot += 0.3F;
				this.head.xRot -= 0.2F;
				this.tail.xRot -= 0.1F + beat * 0.08F;
				this.body.y -= beat * 0.6F;
				this.wingR.zRot = beat * 0.75F;
				this.wingL.zRot = -this.wingR.zRot;
				this.handR.zRot = late * 0.55F - 0.1F;
				this.handL.zRot = -this.handR.zRot;
				this.legR.xRot = this.legL.xRot = 1.2F;
				return;
			}
			float hop = Mth.abs(Mth.sin(s.walkAnimationPos * 0.8F)) * Math.min(1, s.walkAnimationSpeed) * 1.6F;
			this.root().y -= hop;
			this.legR.xRot = this.legL.xRot = hop * 0.35F;
			this.head.xRot += Mth.sin(s.ageInTicks * 0.09F) * 0.05F;
			this.tail.xRot += Mth.sin(s.ageInTicks * 0.09F + 1) * 0.04F;
			if (s.sitting) {
				this.root().y += 2;
				this.legR.visible = this.legL.visible = false;
			} else this.legR.visible = this.legL.visible = true;
			if (s.peck > 0) {
				float dip = s.peck * (0.75F + Mth.sin(s.ageInTicks * 0.65F) * 0.25F);
				this.body.xRot += dip * 0.75F;
				this.head.xRot += dip * 0.7F;
				this.tail.xRot -= dip * 0.2F;
			}
		}
	}

	/** Vogelscheuche: dieselben Haltungen wie ein Rüstungsständer, damit Kleidung passt. */
	static class ScarecrowModel extends ArmorStandArmorModel {
		ScarecrowModel(ModelPart root) {
			super(root);
		}
	}

	/** Strohmann: schlafend nicht von der Vogelscheuche zu unterscheiden, wach mit erhobenen Armen auf seinem Pfahl hüpfend. */
	static class StrawmanModel extends EntityModel<StrawmanModel.State> {
		static class State extends LivingEntityRenderState {
			float awake;
		}

		private final ModelPart head, body, armR, armL, pole;

		StrawmanModel(ModelPart root) {
			super(root);
			this.head = root.getChild("head");
			this.body = root.getChild("body");
			this.armR = root.getChild("right_arm");
			this.armL = root.getChild("left_arm");
			this.pole = root.getChild("right_leg");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float rest = 86 * Mth.DEG_TO_RAD, pace = Math.min(1, s.walkAnimationSpeed) * s.awake, step = s.walkAnimationPos * 0.7F;
			// Schräg nach oben und außen, damit die Arme die glühenden Augen nicht verdecken.
			this.armR.zRot = Mth.lerp(s.awake, rest, 2.4F) + Mth.sin(step) * 0.12F * pace;
			this.armL.zRot = -Mth.lerp(s.awake, rest, 2.4F) + Mth.sin(step) * 0.12F * pace;
			this.armR.xRot = this.armL.xRot = s.awake * -0.45F;
			this.head.zRot = Mth.sin(step) * 0.14F * pace + s.awake * 0.12F;
			this.head.xRot = s.xRot * Mth.DEG_TO_RAD * s.awake;
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD * s.awake;
			this.body.zRot = Mth.sin(step) * 0.07F * pace;
			this.body.xRot = 0.12F * pace;
			this.pole.xRot = Mth.sin(step * 2) * 0.3F * pace;
			this.root().y -= Mth.abs(Mth.sin(step)) * 2.2F * pace;
		}
	}

	/** Windspiel: jedes Teil pendelt für sich, damit es nicht wie ein Block schaukelt. */
	static class ChimeModel extends Model<ChimeModel.State> {
		static class State extends BlockEntityRenderState {
			float strength, time;
			String material = "bamboo";
			Identifier texture;
		}

		private final ModelPart[] tubes;

		ChimeModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			int count = 0;
			while (root.hasChild("tube" + count)) count++;
			this.tubes = new ModelPart[count];
			for (int i = 0; i < count; i++) this.tubes[i] = root.getChild("tube" + i);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			for (int i = 0; i < this.tubes.length; i++) {
				float phase = i * 1.9F, speed = 0.16F + 0.017F * i;
				this.tubes[i].xRot = Mth.sin(s.time * speed + phase) * 0.42F * s.strength;
				this.tubes[i].zRot = Mth.cos(s.time * speed * 0.83F + phase) * 0.36F * s.strength;
			}
		}
	}
}
