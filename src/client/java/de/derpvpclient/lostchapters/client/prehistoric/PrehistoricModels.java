package de.derpvpclient.lostchapters.client.prehistoric;

import de.derpvpclient.lostchapters.prehistoric.Brachiosaurus;
import de.derpvpclient.lostchapters.prehistoric.GiantMillipede;
import de.derpvpclient.lostchapters.prehistoric.Raptor;
import de.derpvpclient.lostchapters.prehistoric.Triceratops;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/** Modelle der Urzeittiere. Die UV-Plätze gehören zu tools/prehistoric-textures.js. */
final class PrehistoricModels {
	private PrehistoricModels() {}

	static class State extends LivingEntityRenderState {
		/** Zustand aus PrehistoricAnimal.action() und wie viele Ticks er schon dauert. */
		int action;
		float actionTime;
		boolean perched;
	}

	/** 0 bis 1 in den ersten Ticks eines Zustands, sonst 0. */
	private static float ease(State state, int action, float ticks) {
		return state.action == action ? Math.clamp(state.actionTime / ticks, 0.0F, 1.0F) : 0.0F;
	}

	/** Jungtiere haben einen größeren Kopf. */
	private static void babyHead(ModelPart head, State state, float size) {
		if (state.isBaby) head.xScale = head.yScale = head.zScale = size;
	}

	private static void walk(ModelPart[] legs, State state, float pace, float swing) {
		for (int i = 0; i < 4; i++) legs[i].xRot = Mth.cos(state.walkAnimationPos * pace + (i == 0 || i == 3 ? 0.0F : Mth.PI)) * swing * state.walkAnimationSpeed;
	}

	static class BrachiosaurusModel extends EntityModel<State> {
		private final ModelPart body;
		private final ModelPart neck;
		private final ModelPart upperNeck;
		private final ModelPart head;
		private final ModelPart tail;
		private final ModelPart tailTip;
		private final ModelPart[] legs = new ModelPart[4];

		BrachiosaurusModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.neck = this.body.getChild("neck");
			this.upperNeck = this.neck.getChild("upper_neck");
			this.head = this.upperNeck.getChild("head");
			this.tail = this.body.getChild("tail");
			this.tailTip = this.tail.getChild("tail_tip");
			for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -11.0F, -18.0F, 24.0F, 22.0F, 36.0F), PartPose.offset(0.0F, -9.0F, 0.0F));
			PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(152, 0).addBox(-5.0F, -20.0F, -5.0F, 10.0F, 22.0F, 10.0F), PartPose.offset(0.0F, -5.0F, -15.0F));
			PartDefinition upper = neck.addOrReplaceChild("upper_neck", CubeListBuilder.create().texOffs(192, 0).addBox(-4.0F, -20.0F, -4.0F, 8.0F, 21.0F, 8.0F), PartPose.offset(0.0F, -19.0F, 0.0F));
			upper.addOrReplaceChild("head", CubeListBuilder.create().texOffs(120, 34).addBox(-4.5F, -5.0F, -7.0F, 9.0F, 7.0F, 10.0F)
				.texOffs(160, 34).addBox(-3.5F, -2.0F, -13.0F, 7.0F, 4.0F, 6.0F).texOffs(188, 34).addBox(-2.5F, -8.0F, -5.0F, 5.0F, 3.0F, 6.0F), PartPose.offset(0.0F, -19.0F, 0.0F));
			PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 60).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 20.0F), PartPose.offset(0.0F, -4.0F, 16.0F));
			tail.addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(60, 60).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 22.0F), PartPose.offset(0.0F, 0.0F, 18.0F));
			CubeListBuilder leg = CubeListBuilder.create().texOffs(120, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 24.0F, 8.0F);
			for (int i = 0; i < 4; i++) root.addOrReplaceChild("leg" + i, leg, PartPose.offset(i % 2 == 0 ? -7.5F : 7.5F, 0.0F, i < 2 ? -12.0F : 12.0F));
			return LayerDefinition.create(mesh, 256, 128);
		}

		@Override
		public void setupAnim(State state) {
			super.setupAnim(state);
			walk(this.legs, state, 0.45F, 0.7F);
			float breath = Mth.sin(state.ageInTicks * 0.05F);
			float look = state.yRot * Mth.DEG_TO_RAD;
			this.neck.xRot = 0.55F + breath * 0.02F + Mth.cos(state.walkAnimationPos * 0.45F) * 0.05F * state.walkAnimationSpeed;
			this.upperNeck.xRot = -0.25F + breath * 0.02F;
			// Beim Zupfen streckt er den Hals hoch und rupft mit dem Kopf.
			float browse = ease(state, Brachiosaurus.BROWSE, 15.0F);
			this.neck.xRot = Mth.lerp(browse, this.neck.xRot, 0.2F);
			this.upperNeck.xRot = Mth.lerp(browse, this.upperNeck.xRot, 0.1F);
			this.neck.yRot = look * 0.3F;
			this.upperNeck.yRot = look * 0.3F;
			this.head.yRot = look * 0.4F;
			this.head.xRot = -this.neck.xRot - this.upperNeck.xRot + 0.1F + browse * (-0.25F + Mth.sin(state.ageInTicks * 0.8F) * 0.12F);
			this.tail.xRot = -0.4F;
			this.tailTip.xRot = 0.15F;
			this.tail.yRot = Mth.sin(state.ageInTicks * 0.04F) * 0.12F;
			this.tailTip.yRot = Mth.sin(state.ageInTicks * 0.04F - 0.8F) * 0.2F;
			babyHead(this.head, state, 1.5F);
			// Aufstampfen: Vorderkörper hebt sich 15 Ticks lang und fällt dann.
			if (state.action == Brachiosaurus.STOMP) {
				float t = state.actionTime;
				float up = t < 11 ? Mth.sin(t / 11.0F * Mth.HALF_PI) : Math.max(0.0F, 1.0F - (t - 11.0F) / 4.0F);
				this.body.xRot = -0.3F * up;
				this.body.y -= 4.0F * up;
				for (int i = 0; i < 2; i++) {
					this.legs[i].y -= 9.0F * up;
					this.legs[i].xRot = -0.7F * up;
				}
			}
		}
	}

	static class TriceratopsModel extends EntityModel<State> {
		private final ModelPart body;
		private final ModelPart head;
		private final ModelPart tail;
		private final ModelPart[] legs = new ModelPart[4];

		TriceratopsModel(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = root.getChild("head");
			this.tail = this.body.getChild("tail");
			for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -8.0F, -12.0F, 18.0F, 15.0F, 24.0F), PartPose.offset(0.0F, 9.0F, 0.0F));
			PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 82).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 14.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 10.0F, -0.4F, 0.0F, 0.0F));
			tail.addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(44, 82).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -0.5F, 13.0F, 0.15F, 0.0F, 0.0F));
			PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 40).addBox(-6.0F, -5.0F, -10.0F, 12.0F, 10.0F, 10.0F)
				.texOffs(44, 40).addBox(-3.0F, -1.0F, -16.0F, 6.0F, 6.0F, 6.0F).texOffs(68, 40).addBox(-1.0F, -4.0F, -15.0F, 2.0F, 3.0F, 2.0F), PartPose.offset(0.0F, 7.0F, -11.0F));
			CubeListBuilder horn = CubeListBuilder.create().texOffs(78, 36).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 11.0F);
			head.addOrReplaceChild("right_horn", horn, PartPose.offsetAndRotation(-4.0F, -4.0F, -6.0F, -0.55F, 0.12F, 0.0F));
			head.addOrReplaceChild("left_horn", horn, PartPose.offsetAndRotation(4.0F, -4.0F, -6.0F, -0.55F, -0.12F, 0.0F));
			PartDefinition frill = head.addOrReplaceChild("frill", CubeListBuilder.create().texOffs(0, 62).addBox(-11.0F, -14.0F, -1.0F, 22.0F, 16.0F, 2.0F), PartPose.offsetAndRotation(0.0F, -1.0F, -1.0F, -0.5F, 0.0F, 0.0F));
			// Knochenzacken am Rand des Schilds.
			CubeListBuilder studs = CubeListBuilder.create().texOffs(50, 62);
			for (int i = 0; i < 5; i++) studs.addBox(-11.0F + i * 5.0F, -16.0F, -1.0F, 2.0F, 2.0F, 2.0F);
			for (int i = 0; i < 2; i++) studs.addBox(-13.0F, -12.0F + i * 6.0F, -1.0F, 2.0F, 2.0F, 2.0F).addBox(11.0F, -12.0F + i * 6.0F, -1.0F, 2.0F, 2.0F, 2.0F);
			frill.addOrReplaceChild("studs", studs, PartPose.ZERO);
			CubeListBuilder leg = CubeListBuilder.create().texOffs(84, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F);
			for (int i = 0; i < 4; i++) root.addOrReplaceChild("leg" + i, leg, PartPose.offset(i % 2 == 0 ? -5.5F : 5.5F, 15.0F, i < 2 ? -8.0F : 8.0F));
			return LayerDefinition.create(mesh, 128, 128);
		}

		@Override
		public void setupAnim(State state) {
			super.setupAnim(state);
			walk(this.legs, state, 0.6662F, state.action == Triceratops.CHARGE ? 1.1F : 0.9F);
			this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.6F;
			this.head.xRot = state.xRot * Mth.DEG_TO_RAD * 0.5F + 0.1F;
			this.tail.yRot = Mth.sin(state.ageInTicks * 0.06F) * 0.15F;
			// Kopf runter vor und während des Sturms, ein Vorderbein scharrt.
			float lower = state.action == Triceratops.CHARGE ? 1.0F : ease(state, Triceratops.SCRAPE, 8.0F);
			this.head.xRot += 0.5F * lower;
			this.head.y += 2.0F * lower;
			if (state.action == Triceratops.SCRAPE) this.legs[0].xRot = -0.5F + Mth.sin(state.actionTime * 0.9F) * 0.7F;
			if (state.action == Triceratops.STUNNED) {
				this.head.zRot = Mth.sin(state.actionTime * 0.35F) * 0.25F;
				this.head.xRot = 0.6F + Mth.cos(state.actionTime * 0.35F) * 0.1F;
			}
			babyHead(this.head, state, 1.25F);
		}
	}

	static class RaptorModel extends EntityModel<State> {
		private final ModelPart body;
		private final ModelPart neck;
		private final ModelPart head;
		private final ModelPart jaw;
		private final ModelPart crest;
		private final ModelPart tail;
		private final ModelPart rightArm;
		private final ModelPart leftArm;
		private final ModelPart[] thighs = new ModelPart[2];
		private final ModelPart[] shins = new ModelPart[2];
		private final ModelPart[] feet = new ModelPart[2];

		RaptorModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			this.body = root.getChild("body");
			this.neck = this.body.getChild("neck");
			this.head = this.neck.getChild("head");
			this.jaw = this.head.getChild("jaw");
			this.crest = this.head.getChild("crest");
			this.tail = this.body.getChild("tail");
			this.rightArm = this.body.getChild("right_arm");
			this.leftArm = this.body.getChild("left_arm");
			for (int i = 0; i < 2; i++) {
				this.thighs[i] = root.getChild("thigh" + i);
				this.shins[i] = this.thighs[i].getChild("shin");
				this.feet[i] = this.shins[i].getChild("foot");
			}
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 7.0F, 13.0F), PartPose.offset(0.0F, 11.0F, 1.0F));
			PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(38, 0).addBox(-1.5F, -7.0F, -2.0F, 3.0F, 8.0F, 4.0F), PartPose.offset(0.0F, -2.0F, -6.5F));
			PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 20).addBox(-2.5F, -3.0F, -4.0F, 5.0F, 5.0F, 6.0F)
				.texOffs(22, 20).addBox(-1.5F, -1.0F, -9.0F, 3.0F, 2.0F, 5.0F), PartPose.offset(0.0F, -7.0F, 0.0F));
			head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(38, 20).addBox(-1.5F, 0.0F, -5.0F, 3.0F, 1.0F, 5.0F), PartPose.offset(0.0F, 1.0F, -3.5F));
			head.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(50, 12).addBox(0.0F, -5.0F, 0.0F, 0.0F, 5.0F, 7.0F), PartPose.offset(0.0F, -2.5F, -3.0F));
			body.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(0, 32).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 5.0F, 7.0F), PartPose.offset(-3.0F, -2.0F, -7.0F));
			body.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 32).mirror().addBox(0.0F, 0.0F, 0.0F, 1.0F, 5.0F, 7.0F), PartPose.offset(3.0F, -2.0F, -7.0F));
			PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 46).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 13.0F), PartPose.offset(0.0F, -2.0F, 4.0F));
			tail.addOrReplaceChild("fan", CubeListBuilder.create().texOffs(24, 46).addBox(-4.0F, 0.0F, 0.0F, 8.0F, 0.0F, 8.0F), PartPose.offset(0.0F, -0.5F, 9.0F));
			for (int i = 0; i < 2; i++) {
				PartDefinition thigh = root.addOrReplaceChild("thigh" + i, CubeListBuilder.create().texOffs(18, 32).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 6.0F, 4.0F), PartPose.offset(i == 0 ? -3.0F : 3.0F, 13.0F, 2.0F));
				PartDefinition shin = thigh.addOrReplaceChild("shin", CubeListBuilder.create().texOffs(34, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offset(0.0F, 4.5F, 0.5F));
				shin.addOrReplaceChild("foot", CubeListBuilder.create().texOffs(44, 32).addBox(-1.5F, 0.0F, -4.0F, 3.0F, 1.0F, 5.0F), PartPose.offset(0.0F, 5.5F, 0.0F));
			}
			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(State state) {
			super.setupAnim(state);
			float pos = state.walkAnimationPos * 0.8F, speed = Math.min(state.walkAnimationSpeed, 1.0F);
			for (int i = 0; i < 2; i++) {
				float step = Mth.cos(pos + i * Mth.PI) * speed;
				this.thighs[i].xRot = -0.35F + step * 0.9F;
				this.shins[i].xRot = 0.6F + Math.max(0.0F, -Mth.sin(pos + i * Mth.PI)) * speed * 0.9F;
				this.feet[i].xRot = -this.thighs[i].xRot - this.shins[i].xRot;
			}
			float sneak = ease(state, Raptor.SNEAK, 6.0F), threat = ease(state, Raptor.THREATEN, 6.0F);
			float crouch = state.action == Raptor.POUNCE && state.actionTime < 10 ? 1.0F : sneak * 0.6F;
			boolean leap = state.action == Raptor.POUNCE && state.actionTime >= 10;
			this.body.xRot = 0.05F + crouch * 0.15F - (leap ? 0.4F : 0.0F);
			this.body.y += crouch * 1.5F + Math.abs(Mth.cos(pos)) * speed * 0.6F;
			this.neck.xRot = 0.35F + crouch * 0.7F - threat * 0.25F;
			this.head.xRot = -this.neck.xRot - this.body.xRot + state.xRot * Mth.DEG_TO_RAD * 0.7F;
			this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.8F;
			// Federkamm: angelegt, beim Drohen und Springen steil aufgestellt.
			this.crest.xRot = -0.75F + Math.max(threat, leap || crouch == 1.0F ? 1.0F : 0.0F) * 0.9F;
			this.jaw.xRot = threat * (0.35F + Mth.sin(state.ageInTicks * 0.6F) * 0.08F) + (state.action == Raptor.POUNCE ? 0.6F : 0.0F);
			float spread = threat * 0.7F + (leap ? 1.2F : 0.0F);
			this.rightArm.xRot = this.leftArm.xRot = -0.35F;
			this.rightArm.zRot = spread;
			this.leftArm.zRot = -spread;
			this.tail.xRot = 0.05F + crouch * 0.1F;
			this.tail.yRot = Mth.sin(pos) * 0.2F * speed + Mth.sin(state.ageInTicks * 0.08F) * 0.1F;
			if (leap) for (int i = 0; i < 2; i++) {
				this.thighs[i].xRot = -1.1F;
				this.shins[i].xRot = 0.7F;
				this.feet[i].xRot = -0.3F;
			}
			babyHead(this.head, state, 1.45F);
		}
	}

	static class GiantMillipedeModel extends EntityModel<State> {
		private static final int SEGMENTS = 7;
		private final ModelPart[] segments = new ModelPart[SEGMENTS];
		private final ModelPart[] rightLegs = new ModelPart[SEGMENTS];
		private final ModelPart[] leftLegs = new ModelPart[SEGMENTS];
		private final ModelPart head;

		GiantMillipedeModel(ModelPart root) {
			super(root, RenderTypes::entityCutout);
			ModelPart part = root;
			for (int i = 0; i < SEGMENTS; i++) {
				part = part.getChild("segment");
				this.segments[i] = part;
				this.rightLegs[i] = part.getChild("right_legs");
				this.leftLegs[i] = part.getChild("left_legs");
			}
			this.head = this.segments[0].getChild("head");
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition part = mesh.getRoot();
			for (int i = 0; i < SEGMENTS; i++) {
				// Jedes zweite Rückenschild ist etwas kleiner, damit sich die Platten überlappen, ohne zu flackern.
				part = part.addOrReplaceChild("segment", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -6.0F, 0.0F, 12.0F, 6.0F, 8.0F, new CubeDeformation(i % 2 == 0 ? 0.0F : -0.3F)),
					i == 0 ? PartPose.offset(0.0F, 22.0F, -22.0F) : PartPose.offset(0.0F, 0.0F, 7.0F));
				part.addOrReplaceChild("right_legs", CubeListBuilder.create().texOffs(0, 16).addBox(-5.0F, 0.0F, 0.0F, 5.0F, 0.0F, 7.0F), PartPose.offset(-5.5F, -1.0F, 0.5F));
				part.addOrReplaceChild("left_legs", CubeListBuilder.create().texOffs(0, 16).mirror().addBox(0.0F, 0.0F, 0.0F, 5.0F, 0.0F, 7.0F), PartPose.offset(5.5F, -1.0F, 0.5F));
				if (i > 0) continue;
				PartDefinition head = part.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 26).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 5.0F, 5.0F), PartPose.offset(0.0F, -2.0F, 0.5F));
				head.addOrReplaceChild("right_antenna", CubeListBuilder.create().texOffs(28, 26).addBox(0.0F, -6.0F, -5.0F, 0.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(-2.0F, -1.0F, -4.0F, 0.0F, 0.35F, 0.0F));
				head.addOrReplaceChild("left_antenna", CubeListBuilder.create().texOffs(28, 26).addBox(0.0F, -6.0F, -5.0F, 0.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(2.0F, -1.0F, -4.0F, 0.0F, -0.35F, 0.0F));
			}
			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(State state) {
			super.setupAnim(state);
			float pos = state.walkAnimationPos * 1.2F, speed = Math.min(state.walkAnimationSpeed * 2.0F, 1.0F);
			for (int i = 0; i < SEGMENTS; i++) {
				// Der Leib schlängelt, die Beine laufen in Wellen von vorn nach hinten.
				if (i > 0) this.segments[i].yRot = Mth.sin(pos * 0.5F - i * 0.9F) * 0.22F * speed + Mth.sin(state.ageInTicks * 0.03F - i * 0.7F) * 0.05F;
				float wave = Mth.sin(pos * 2.0F - i * 1.1F) * speed;
				this.rightLegs[i].yRot = wave * 0.35F;
				this.leftLegs[i].yRot = wave * 0.35F;
				this.rightLegs[i].zRot = -0.35F + Math.max(0.0F, wave) * 0.2F;
				this.leftLegs[i].zRot = 0.35F - Math.max(0.0F, -wave) * 0.2F;
			}
			this.head.yRot = state.yRot * Mth.DEG_TO_RAD * 0.4F;
			if (state.action == GiantMillipede.MUNCH) this.head.xRot = 0.35F + Mth.sin(state.actionTime * 0.9F) * 0.15F;
			babyHead(this.head, state, 1.3F);
		}
	}

	static class MeganeuraModel extends EntityModel<State> {
		private final ModelPart body;
		private final ModelPart abdomen;
		private final ModelPart tip;
		private final ModelPart[] right = new ModelPart[2];
		private final ModelPart[] left = new ModelPart[2];

		MeganeuraModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			this.body = root.getChild("body");
			this.abdomen = this.body.getChild("abdomen");
			this.tip = this.abdomen.getChild("tip");
			for (int i = 0; i < 2; i++) {
				this.right[i] = this.body.getChild("right_wing" + i);
				this.left[i] = this.body.getChild("left_wing" + i);
			}
		}

		static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 6.0F)
				.texOffs(22, 0).addBox(-3.0F, -2.0F, -6.0F, 6.0F, 4.0F, 3.0F)
				.texOffs(0, 30).addBox(-2.0F, 2.5F, -2.0F, 4.0F, 3.0F, 0.0F).texOffs(0, 30).addBox(-2.0F, 2.5F, 1.0F, 4.0F, 3.0F, 0.0F), PartPose.offset(0.0F, 18.5F, -4.0F));
			PartDefinition abdomen = body.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 11).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 9.0F), PartPose.offset(0.0F, -0.5F, 3.0F));
			abdomen.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(24, 11).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 9.0F), PartPose.offset(0.0F, 0.0F, 9.0F));
			CubeListBuilder right = CubeListBuilder.create().texOffs(0, 24).addBox(-16.0F, 0.0F, 0.0F, 16.0F, 0.0F, 5.0F);
			CubeListBuilder left = CubeListBuilder.create().texOffs(0, 24).mirror().addBox(0.0F, 0.0F, 0.0F, 16.0F, 0.0F, 5.0F);
			for (int i = 0; i < 2; i++) {
				// Vordere Flügel leicht nach vorn, hintere nach hinten gestellt.
				float sweep = i == 0 ? -0.14F : 0.2F;
				body.addOrReplaceChild("right_wing" + i, right, PartPose.offsetAndRotation(-1.5F, -2.6F + i * 0.2F, i == 0 ? -3.0F : 0.5F, 0.0F, -sweep, 0.0F));
				body.addOrReplaceChild("left_wing" + i, left, PartPose.offsetAndRotation(1.5F, -2.6F + i * 0.2F, i == 0 ? -3.0F : 0.5F, 0.0F, sweep, 0.0F));
			}
			return LayerDefinition.create(mesh, 64, 64);
		}

		@Override
		public void setupAnim(State state) {
			super.setupAnim(state);
			for (int i = 0; i < 2; i++) {
				// Vorder- und Hinterflügel schlagen gegeneinander, im Sitzen liegen sie still und hängen etwas.
				float beat = state.perched ? -0.12F : Mth.sin(state.ageInTicks * 2.4F + i * Mth.PI) * 0.45F;
				this.right[i].zRot = beat;
				this.left[i].zRot = -beat;
			}
			float breath = Mth.sin(state.ageInTicks * 0.12F);
			this.body.xRot = state.perched ? -0.08F : Math.clamp(state.walkAnimationSpeed, 0.0F, 1.0F) * 0.2F;
			this.abdomen.xRot = -0.05F + breath * 0.05F;
			this.tip.xRot = breath * 0.06F;
		}
	}
}
