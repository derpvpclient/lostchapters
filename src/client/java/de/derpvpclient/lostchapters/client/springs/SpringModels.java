package de.derpvpclient.lostchapters.client.springs;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Bewegungen des Marderhunds. Die Netze stehen in SpringMeshes. */
final class SpringModels {
	private SpringModels() {}

	/** Marderhund: trottet mit wippendem Schwanz, sitzt im Bad aufrecht und schwankt behaglich. */
	static class TanukiModel extends EntityModel<TanukiModel.State> {
		static class State extends LivingEntityRenderState {
			float sit;
			/** Farbe des Blatts auf dem Kopf, 0 ohne. */
			int leaf;
		}

		private final ModelPart body, head, tail;
		private final ModelPart[] legs = new ModelPart[4], lids = new ModelPart[2];

		TanukiModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			this.tail = this.body.getChild("tail");
			for (int i = 0; i < 4; i++) this.legs[i] = this.body.getChild("leg" + i);
			this.lids[0] = this.head.getChild("lid_r");
			this.lids[1] = this.head.getChild("lid_l");
		}

		void toHead(PoseStack pose) {
			this.root().translateAndRotate(pose);
			this.body.translateAndRotate(pose);
			this.head.translateAndRotate(pose);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float pace = Math.min(1, s.walkAnimationSpeed), sit = Mth.sin(s.sit * Mth.HALF_PI);
			if (s.isBaby) this.head.xScale = this.head.yScale = this.head.zScale = 1.35F;
			this.head.xRot += s.xRot * Mth.DEG_TO_RAD * (1 - 0.6F * sit);
			this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.8F;
			for (int i = 0; i < 4; i++) this.legs[i].xRot = Mth.cos(s.walkAnimationPos * 0.9F + (i == 1 || i == 2 ? Mth.PI : 0)) * 0.9F * pace * (1 - sit);
			this.body.zRot += Mth.sin(s.walkAnimationPos * 0.9F) * 0.05F * pace * (1 - sit);
			this.tail.xRot += Mth.sin(s.walkAnimationPos * 0.9F) * 0.15F * pace;
			this.tail.yRot += Mth.sin(s.ageInTicks * 0.07F) * 0.12F;
			// Blinzelt ab und zu, im Bad sind die Augen fast immer zu.
			float blink = s.ageInTicks % 90;
			boolean shut = blink < 4 || sit > 0.9F && s.ageInTicks % 240 < 190;
			this.lids[0].visible = this.lids[1].visible = shut;
			if (sit <= 0) return;
			float breath = Mth.sin(s.ageInTicks * 0.06F) * 0.03F;
			this.root().y -= 2.5F * sit;
			this.body.xRot -= (1.05F + breath) * sit;
			this.body.zRot += Mth.sin(s.ageInTicks * 0.035F) * 0.04F * sit;
			this.head.xRot += (0.95F + breath) * sit;
			this.tail.xRot += 1.2F * sit;
			// Vorderpfoten auf dem Bauch, Hinterpfoten nach vorn.
			this.legs[2].xRot -= 1.0F * sit;
			this.legs[3].xRot -= 1.0F * sit;
			this.legs[0].xRot -= 0.5F * sit;
			this.legs[1].xRot -= 0.5F * sit;
		}
	}
}
