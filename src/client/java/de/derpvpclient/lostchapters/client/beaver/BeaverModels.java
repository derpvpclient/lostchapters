package de.derpvpclient.lostchapters.client.beaver;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Bewegungen von Biber, Otter und Floß. Die Netze stehen in BeaverMeshes. */
final class BeaverModels {
	private BeaverModels() {}

	private static ModelPart[] legs(ModelPart a, ModelPart b) {
		return new ModelPart[] {a.getChild("leg0"), a.getChild("leg1"), b.getChild("leg2"), b.getChild("leg3")};
	}

	private static void walk(ModelPart[] legs, LivingEntityRenderState s, float speed, float amount) {
		for (int i = 0; i < 4; i++) legs[i].xRot = Mth.cos(s.walkAnimationPos * speed + (i == 1 || i == 2 ? Mth.PI : 0)) * amount * Math.min(1, s.walkAnimationSpeed);
	}

	/** Biber: watschelt, steht beim Nagen auf den Hinterbeinen und paddelt mit der Kelle. */
	static class BeaverModel extends EntityModel<BeaverModel.State> {
		static class State extends LivingEntityRenderState {
			boolean sitting, inWater, log;
			float gnaw;
		}

		private final ModelPart body, head, tail, log;
		private final ModelPart[] legs;

		BeaverModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			this.tail = this.body.getChild("tail");
			this.log = this.head.getChild("log");
			this.legs = legs(root, this.body);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float pace = Math.min(1, s.walkAnimationSpeed);
			this.log.visible = s.log;
			this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.7F;
			this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.8F;
			if (s.isBaby) this.head.xScale = this.head.yScale = this.head.zScale = 1.35F;
			walk(this.legs, s, 0.9F, 0.9F);
			this.body.zRot += Mth.sin(s.walkAnimationPos * 0.9F) * 0.06F * pace;
			this.tail.xRot += Mth.sin(s.walkAnimationPos * 0.9F) * 0.15F * pace;
			if (s.inWater) {
				this.tail.xRot += Mth.sin(s.ageInTicks * 0.35F) * 0.35F;
				for (int i = 0; i < 4; i++) this.legs[i].xRot += 0.6F + Mth.sin(s.ageInTicks * 0.35F + i * Mth.PI) * 0.4F;
			}
			if (s.gnaw > 0) {
				this.body.xRot -= s.gnaw * 0.75F;
				this.tail.xRot += s.gnaw * 0.7F;
				this.legs[2].xRot -= s.gnaw * 0.7F;
				this.legs[3].xRot -= s.gnaw * 0.7F;
				this.head.xRot += s.gnaw * (0.55F + Mth.sin(s.ageInTicks * 1.1F) * 0.14F);
			}
			if (s.sitting) {
				this.root().y += 2;
				this.body.xRot -= 0.25F;
				this.tail.xRot += 0.2F;
				this.legs[0].xRot = this.legs[1].xRot = -0.9F;
				this.legs[2].xRot = this.legs[3].xRot = 0.1F;
			}
		}
	}

	/** Otter: schlängelt beim Schwimmen und dreht sich zum Treiben auf den Rücken. */
	static class OtterModel extends EntityModel<OtterModel.State> {
		static class State extends LivingEntityRenderState {
			boolean inWater;
			float back, crack;
		}

		private final ModelPart body, head, tail, tip, mussel;
		private final ModelPart[] legs;

		OtterModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			this.tail = this.body.getChild("tail");
			this.tip = this.tail.getChild("tail_tip");
			this.mussel = this.body.getChild("mussel");
			this.legs = legs(this.body, this.body);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float pace = Math.min(1, s.walkAnimationSpeed), belly = 1 - s.back;
			if (s.isBaby) this.head.xScale = this.head.yScale = this.head.zScale = 1.4F;
			this.head.xRot += s.xRot * Mth.DEG_TO_RAD * 0.5F * belly;
			this.head.yRot += s.yRot * Mth.DEG_TO_RAD * 0.7F * belly;
			walk(this.legs, s, 0.8F, 1.0F);
			if (s.inWater) {
				float wave = s.ageInTicks * 0.3F;
				this.body.xRot += s.xRot * Mth.DEG_TO_RAD * belly;
				this.tail.xRot += Mth.sin(wave) * (0.12F + 0.25F * pace) * belly;
				this.tip.xRot += Mth.sin(wave - 1) * (0.15F + 0.35F * pace) * belly;
				for (int i = 0; i < 4; i++) this.legs[i].xRot += (0.9F + Mth.sin(wave * 1.4F + i * Mth.PI) * 0.4F) * belly;
			} else {
				this.tail.xRot += 0.25F;
				this.tail.yRot += Mth.sin(s.ageInTicks * 0.08F) * 0.15F;
			}
			this.mussel.visible = s.crack > 0.01F;
			if (s.back <= 0) return;
			this.body.zRot += Mth.PI * s.back;
			this.body.xRot += Mth.sin(s.ageInTicks * 0.07F) * 0.05F * s.back;
			this.tail.yRot += Mth.sin(s.ageInTicks * 0.09F) * 0.25F * s.back;
			// Kopf angehoben, damit er über den Bauch schaut.
			this.head.xRot += 0.35F * s.back;
			float tap = s.crack * Mth.abs(Mth.sin(s.ageInTicks * 0.225F));
			for (int i = 2; i < 4; i++) {
				this.legs[i].xRot = -0.3F * s.back - tap * 0.5F;
				this.legs[i].zRot += (i == 2 ? -1 : 1) * (0.5F * s.back + 0.25F * s.crack);
			}
			for (int i = 0; i < 2; i++) this.legs[i].xRot = 0.6F * s.back + Mth.sin(s.ageInTicks * 0.11F + i * 2) * 0.15F * s.back;
		}
	}

	/** Floß: das Ruder am Heck schwingt beim Fahren hin und her. */
	static class RaftModel extends EntityModel<RaftModel.State> {
		static class State extends EntityRenderState {
			float yaw, hurt, row, bubble;
			int hurtDir;
			boolean chest;
		}

		private final ModelPart oar, chest;

		RaftModel(ModelPart root) {
			super(root);
			this.oar = root.getChild("deck").getChild("oar");
			this.chest = root.getChild("deck").getChild("chest");
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			this.chest.visible = s.chest;
			this.oar.yRot += Mth.sin(s.row) * 0.4F;
		}
	}
}
