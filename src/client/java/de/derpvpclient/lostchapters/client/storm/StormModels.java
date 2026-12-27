package de.derpvpclient.lostchapters.client.storm;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Modelle des Gewitter-Updates (ohne den Donnergott). Die Texturen malt tools/storm-mobs.py mit denselben UV-Feldern. */
public final class StormModels {
	private StormModels() {}

	private static CubeListBuilder box(int u, int v, float x, float y, float z, float w, float h, float d) {
		return CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d);
	}

	/** Gewitterbison, 128x64: riesiger dunkler Buckel vorn, schmales helles Hinterteil, tief getragener Kopf. */
	public static class Bison extends EntityModel<Bison.State> {
		public static class State extends LivingEntityRenderState {
			public float lie;
			public boolean charged;
		}

		private final ModelPart body, head, tail;
		private final ModelPart[] legs = new ModelPart[4];

		public Bison(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			this.tail = this.body.getChild("tail");
			for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
		}

		public static LayerDefinition layer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -6, 0, 12, 12, 13).texOffs(50, 0).addBox(-7, -10, -11, 14, 16, 11), PartPose.offset(0, 8, 1));
			PartDefinition head = body.addOrReplaceChild("head", box(0, 27, -4.5F, -4, -8, 9, 10, 8), PartPose.offset(0, 0, -11));
			head.addOrReplaceChild("tuft", box(34, 27, -3.5F, -6, -7, 7, 3, 6), PartPose.ZERO);
			head.addOrReplaceChild("beard", box(68, 27, -2.5F, 6, -6, 5, 5, 2), PartPose.ZERO);
			head.addOrReplaceChild("horn_r", box(84, 27, -1, -4, -1, 2, 4, 2), PartPose.offsetAndRotation(-4.5F, -1, -4, 0, 0, -0.9F));
			head.addOrReplaceChild("horn_r2", box(84, 27, -1, -4, -1, 2, 4, 2), PartPose.offset(-7, -3, -4));
			head.addOrReplaceChild("horn_l", box(94, 27, -1, -4, -1, 2, 4, 2), PartPose.offsetAndRotation(4.5F, -1, -4, 0, 0, 0.9F));
			head.addOrReplaceChild("horn_l2", box(94, 27, -1, -4, -1, 2, 4, 2), PartPose.offset(7, -3, -4));
			body.addOrReplaceChild("tail", box(84, 34, -1, 0, 0, 2, 8, 1), PartPose.offsetAndRotation(0, -4, 13, 0.15F, 0, 0));
			root.addOrReplaceChild("leg0", box(0, 46, -2.5F, 0, -2.5F, 5, 11, 5), PartPose.offset(-4, 13, -5.5F));
			root.addOrReplaceChild("leg1", box(0, 46, -2.5F, 0, -2.5F, 5, 11, 5), PartPose.offset(4, 13, -5.5F));
			root.addOrReplaceChild("leg2", box(20, 46, -2, 0, -2, 4, 10, 4), PartPose.offset(-3.9F, 14, 11));
			root.addOrReplaceChild("leg3", box(20, 46, -2, 0, -2, 4, 10, 4), PartPose.offset(3.9F, 14, 11));
			return LayerDefinition.create(mesh, 128, 64);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float swing = Mth.cos(s.walkAnimationPos * 0.6662F) * 1.1F * s.walkAnimationSpeed;
			for (int i = 0; i < 4; i++) {
				this.legs[i].xRot = (i == 0 || i == 3 ? swing : -swing) * (1 - s.lie);
				// Im Liegen klappen die Beine flach unter den Körper.
				this.legs[i].y += 7.5F * s.lie;
				this.legs[i].xRot += (i < 2 ? -1.45F : -1.35F) * s.lie;
				this.legs[i].x += (i % 2 == 0 ? -1.2F : 1.2F) * s.lie;
			}
			this.body.y += 9.0F * s.lie;
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.7F;
			this.head.xRot = s.xRot * Mth.DEG_TO_RAD * 0.7F + 0.12F - 0.25F * s.lie;
			this.tail.zRot = Mth.sin(s.ageInTicks * 0.09F) * 0.18F;
			if (s.isBaby) {
				this.head.xScale = this.head.yScale = this.head.zScale = 1.35F;
				for (String horn : new String[] {"horn_r", "horn_r2", "horn_l", "horn_l2", "beard"}) this.head.getChild(horn).visible = false;
			} else for (String horn : new String[] {"horn_r", "horn_r2", "horn_l", "horn_l2", "beard"}) this.head.getChild(horn).visible = true;
		}
	}

	/** Murmeltier, 64x32. Richtet sich zum Wachestehen um die Hüfte auf. */
	public static class MarmotModel extends EntityModel<MarmotModel.State> {
		public static class State extends LivingEntityRenderState {
			public float guard, sink;
		}

		private final ModelPart all, body, head, tail, armR, armL, legR, legL;

		public MarmotModel(ModelPart root) {
			super(root);
			this.all = root.getChild("all");
			this.body = this.all.getChild("body");
			this.head = this.body.getChild("head");
			this.tail = this.body.getChild("tail");
			this.armR = this.body.getChild("arm_r");
			this.armL = this.body.getChild("arm_l");
			this.legR = this.all.getChild("leg_r");
			this.legL = this.all.getChild("leg_l");
		}

		public static LayerDefinition layer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create(), PartPose.offset(0, 24, 0));
			PartDefinition body = all.addOrReplaceChild("body", box(0, 0, -3, -4, -9, 6, 5, 9), PartPose.offset(0, -3, 4));
			PartDefinition head = body.addOrReplaceChild("head", box(30, 0, -2.5F, -3, -4, 5, 4, 5), PartPose.offset(0, -2.5F, -9));
			head.addOrReplaceChild("ear_r", box(50, 0, -1, -2, 0, 2, 2, 1), PartPose.offset(-2, -2.5F, -0.5F));
			head.addOrReplaceChild("ear_l", box(50, 0, -1, -2, 0, 2, 2, 1), PartPose.offset(2, -2.5F, -0.5F));
			head.addOrReplaceChild("snout", box(50, 4, -1.5F, -1, -5, 3, 2, 1), PartPose.ZERO);
			body.addOrReplaceChild("tail", box(0, 15, -1.5F, -1, 0, 3, 2, 5), PartPose.offsetAndRotation(0, -1, 0, -0.2F, 0, 0));
			body.addOrReplaceChild("arm_r", box(30, 10, -1, 0, -1, 2, 3, 2), PartPose.offset(-2, 0, -7));
			body.addOrReplaceChild("arm_l", box(30, 10, -1, 0, -1, 2, 3, 2), PartPose.offset(2, 0, -7));
			all.addOrReplaceChild("leg_r", box(30, 10, -1, 0, -1, 2, 3, 2), PartPose.offset(-2, -3, 2.5F));
			all.addOrReplaceChild("leg_l", box(30, 10, -1, 0, -1, 2, 3, 2), PartPose.offset(2, -3, 2.5F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float swing = Mth.cos(s.walkAnimationPos * 1.2F) * 1.2F * s.walkAnimationSpeed, up = s.guard * 1.4F;
			this.all.y += s.sink * 14;
			this.body.xRot = -up;
			this.head.xRot = s.xRot * Mth.DEG_TO_RAD + up;
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD * (1 - s.guard * 0.3F) + s.guard * Mth.sin(s.ageInTicks * 0.07F) * 0.5F;
			// Aufrecht hängen die Pfoten vor dem Bauch.
			this.armR.xRot = swing * (1 - s.guard) + s.guard * 0.7F;
			this.armL.xRot = -swing * (1 - s.guard) + s.guard * 0.7F;
			this.legR.xRot = -swing;
			this.legL.xRot = swing;
			this.tail.xRot += up;
			if (s.isBaby) this.head.xScale = this.head.yScale = this.head.zScale = 1.3F;
		}
	}

	/** Kugelblitz, 64x32: heller Kern, darum drei Ebenen mit Entladungen. */
	public static class Ball extends EntityModel<LivingEntityRenderState> {
		private final ModelPart core;
		private final ModelPart[] arcs = new ModelPart[3];

		public Ball(ModelPart root) {
			super(root);
			this.core = root.getChild("core");
			for (int i = 0; i < 3; i++) this.arcs[i] = root.getChild("arc" + i);
		}

		public static LayerDefinition layer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild("core", box(0, 0, -3, -3, -3, 6, 6, 6), PartPose.offset(0, 18.4F, 0));
			for (int i = 0; i < 3; i++) root.addOrReplaceChild("arc" + i, box(24, 0, -7, -7, 0, 14, 14, 0), PartPose.offset(0, 18.4F, 0));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState s) {
			super.setupAnim(s);
			float t = s.ageInTicks;
			this.core.yRot = t * 0.15F;
			this.core.xRot = t * 0.11F;
			// Die Entladungen springen alle paar Ticks in eine neue Lage, statt sich gleichmäßig zu drehen.
			int step = (int) (t / 3);
			for (int i = 0; i < 3; i++) {
				this.arcs[i].yRot = i * 2.1F + step * 1.7F;
				this.arcs[i].xRot = i * 1.3F + step * 0.9F;
				this.arcs[i].zRot = step * (1.1F + i);
			}
		}
	}

	/** Tempelwache, 128x64. */
	public static class Guard extends EntityModel<Guard.State> {
		public static class State extends LivingEntityRenderState {
			public float act;
			public boolean strike;
		}

		private final ModelPart body, head, armR, armL, legR, legL;

		public Guard(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.head = this.body.getChild("head");
			this.armR = this.body.getChild("arm_r");
			this.armL = this.body.getChild("arm_l");
			this.legR = root.getChild("leg_r");
			this.legL = root.getChild("leg_l");
		}

		public static LayerDefinition layer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 18).addBox(-6, -13, -3, 12, 13, 6).texOffs(36, 18).addBox(-6.5F, -2, -3.5F, 13, 5, 7), PartPose.offset(0, 12, 0));
			PartDefinition head = body.addOrReplaceChild("head", box(0, 0, -4, -9, -4, 8, 9, 8), PartPose.offset(0, -13, 0));
			head.addOrReplaceChild("helmet", CubeListBuilder.create().texOffs(32, 0).addBox(-5, -10, -5, 10, 4, 10).texOffs(72, 0).addBox(-1, -13, -5, 2, 4, 10), PartPose.ZERO);
			PartDefinition arm = body.addOrReplaceChild("arm_r", box(0, 38, -4, -2, -2, 4, 13, 4), PartPose.offset(-6, -11, 0));
			arm.addOrReplaceChild("club", CubeListBuilder.create().texOffs(40, 38).addBox(-1, -14, -1, 2, 14, 2).texOffs(50, 38).addBox(-2.5F, -20, -2.5F, 5, 8, 5), PartPose.offsetAndRotation(-2, 10, 0, 1.35F, 0, 0));
			body.addOrReplaceChild("arm_l", box(0, 38, 0, -2, -2, 4, 13, 4), PartPose.offset(6, -11, 0));
			root.addOrReplaceChild("leg_r", box(16, 38, -2.5F, 0, -2.5F, 5, 12, 5), PartPose.offset(-3, 12, 0));
			root.addOrReplaceChild("leg_l", box(16, 38, -2.5F, 0, -2.5F, 5, 12, 5), PartPose.offset(3, 12, 0));
			return LayerDefinition.create(mesh, 128, 64);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			this.armR.xRot = -0.35F;
			if (s.act >= 1) return;
			if (s.strike) {
				// Ausholen bis zur Mitte, dann ein schneller Hieb.
				float up = s.act < 0.5F ? s.act * 2 : 1 - Math.min(1, (s.act - 0.5F) * 7);
				float after = s.act < 0.65F ? 0 : 1 - (s.act - 0.65F) / 0.35F;
				this.armR.xRot = -0.35F - 2.3F * up - 0.5F * after;
				this.body.xRot = -0.15F * up + 0.3F * after;
				this.armL.xRot = 0.5F * up;
			} else {
				float swing = Mth.sin(s.act * Mth.TWO_PI) * 0.7F;
				this.legR.xRot = swing;
				this.legL.xRot = -swing;
				this.armL.xRot = swing * 0.6F;
				this.body.zRot = Mth.sin(s.act * Mth.TWO_PI) * 0.06F;
			}
		}
	}

	/** Sturmforscher, 128x64: abstehende weiße Haare, Schutzbrille, blauer Mantel, Rucksack mit kleinem Blitzableiter. */
	public static class Researcher extends EntityModel<LivingEntityRenderState> {
		private final ModelPart head, nose, arms, legR, legL;

		public Researcher(ModelPart root) {
			super(root);
			this.head = root.getChild("head");
			this.nose = this.head.getChild("nose");
			this.arms = root.getChild("arms");
			this.legR = root.getChild("leg_r");
			this.legL = root.getChild("leg_l");
		}

		public static LayerDefinition layer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -10, -4, 8, 10, 8).texOffs(32, 0).addBox(-5, -12, -5, 10, 7, 10)
				.texOffs(72, 0).addBox(-4.5F, -9.6F, -4.5F, 9, 3, 9), PartPose.ZERO);
			head.addOrReplaceChild("nose", box(24, 0, -1, -1, -6, 2, 4, 2), PartPose.offset(0, -2, 0));
			root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 18).addBox(-4, 0, -3, 8, 12, 6).texOffs(28, 18).addBox(-4.5F, 0, -3.5F, 9, 18, 7)
				.texOffs(60, 30).addBox(-4, 1, 3.5F, 8, 9, 4).texOffs(84, 34).addBox(-5, -2, 4, 10, 3, 3).texOffs(112, 34).addBox(2.5F, -9, 7, 1, 9, 1), PartPose.ZERO);
			root.addOrReplaceChild("arms", CubeListBuilder.create().texOffs(60, 18).addBox(-8, -2, -2, 4, 8, 4).texOffs(60, 18).mirror().addBox(4, -2, -2, 4, 8, 4).mirror(false)
				.texOffs(76, 18).addBox(-4, 2, -2, 8, 4, 4), PartPose.offsetAndRotation(0, 3, -1, -0.75F, 0, 0));
			root.addOrReplaceChild("leg_r", box(100, 18, -2, 0, -2, 4, 12, 4), PartPose.offset(-2, 12, 0));
			root.addOrReplaceChild("leg_l", box(100, 18, -2, 0, -2, 4, 12, 4), PartPose.offset(2, 12, 0));
			return LayerDefinition.create(mesh, 128, 64);
		}

		@Override
		public void setupAnim(LivingEntityRenderState s) {
			super.setupAnim(s);
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD;
			this.head.xRot = s.xRot * Mth.DEG_TO_RAD;
			float swing = Mth.cos(s.walkAnimationPos * 0.6662F) * 0.7F * s.walkAnimationSpeed;
			this.legR.xRot = swing;
			this.legL.xRot = -swing;
			this.nose.zRot = Mth.sin(s.ageInTicks * 0.02F) * 0.05F;
		}
	}
}
