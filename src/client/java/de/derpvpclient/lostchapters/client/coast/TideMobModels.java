package de.derpvpclient.lostchapters.client.coast;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;

/** Modelle der Wassermobs aus den Prielen. Alle Texturen 64x32, UV-Felder stehen bei jedem Modell. */
public final class TideMobModels {
	private TideMobModels() {}

	/** Feuerqualle. UV: Schirm 0,0 (8x4x8) · Kuppel 32,0 (6x2x6) · Nesselfäden 0,14 (1x8x1) · Mundarme 8,14 (2x6x2). */
	public static class Jellyfish extends EntityModel<LivingEntityRenderState> {
		private final ModelPart bell;
		private final ModelPart[] strands = new ModelPart[6];

		public Jellyfish(ModelPart root) {
			super(root);
			this.bell = root.getChild("bell");
			for (int i = 0; i < 6; i++) this.strands[i] = root.getChild("strand" + i);
		}

		public static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 4.0F, 8.0F)
				.texOffs(32, 0).addBox(-3.0F, -6.0F, -3.0F, 6.0F, 2.0F, 6.0F), PartPose.offset(0.0F, 15.0F, 0.0F));
			for (int i = 0; i < 4; i++) {
				float a = i * Mth.HALF_PI + Mth.PI / 4;
				root.addOrReplaceChild("strand" + i, CubeListBuilder.create().texOffs(0, 14).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F),
					PartPose.offset(Mth.cos(a) * 3.2F, 15.0F, Mth.sin(a) * 3.2F));
			}
			for (int i = 4; i < 6; i++) {
				root.addOrReplaceChild("strand" + i, CubeListBuilder.create().texOffs(8, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
					PartPose.offset(i == 4 ? -0.8F : 0.8F, 15.0F, 0.0F));
			}
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			// Der Schirm zieht sich zusammen, die Fäden schwingen nach.
			float pulse = Mth.sin(state.ageInTicks * 0.15F);
			this.bell.xScale = this.bell.zScale = 1.0F - pulse * 0.1F;
			this.bell.yScale = 1.0F + pulse * 0.08F;
			for (int i = 0; i < 6; i++) {
				float sway = Mth.sin(state.ageInTicks * 0.15F - 1.0F - i) * 0.25F;
				this.strands[i].xRot = sway;
				this.strands[i].zRot = Mth.cos(state.ageInTicks * 0.1F + i) * 0.2F;
			}
		}
	}

	/** Prielaal. UV: Kopf 0,0 (3x3x4) · Schwanzflosse 20,0 (1x3x5) · Körperstück 0,8 (3x3x6). */
	public static class Eel extends EntityModel<LivingEntityRenderState> {
		private final ModelPart[] segments = new ModelPart[4];

		public Eel(ModelPart root) {
			super(root);
			this.segments[0] = root.getChild("body0");
			for (int i = 1; i < 4; i++) this.segments[i] = this.segments[i - 1].getChild(i < 3 ? "body" + i : "tail");
		}

		public static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			CubeListBuilder seg = CubeListBuilder.create().texOffs(0, 8).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 6.0F);
			PartDefinition b0 = root.addOrReplaceChild("body0", seg, PartPose.offset(0.0F, 22.5F, -8.0F));
			b0.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -4.0F, 3.0F, 3.0F, 4.0F), PartPose.ZERO);
			PartDefinition b1 = b0.addOrReplaceChild("body1", seg, PartPose.offset(0.0F, 0.0F, 6.0F));
			PartDefinition b2 = b1.addOrReplaceChild("body2", seg, PartPose.offset(0.0F, 0.0F, 6.0F));
			b2.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(20, 0).addBox(-0.5F, -1.5F, 0.0F, 1.0F, 3.0F, 5.0F), PartPose.offset(0.0F, 0.0F, 6.0F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			// Schlängeln: eine Welle läuft vom Kopf zum Schwanz, schneller, wenn er schwimmt.
			float speed = 0.25F + state.walkAnimationSpeed * 0.6F;
			for (int i = 0; i < 4; i++) this.segments[i].yRot = Mth.sin(state.ageInTicks * speed - i * 1.1F) * (0.15F + i * 0.1F);
		}
	}

	/** Seepferdchen. UV: Rumpf 0,0 (3x5x2) · Kopf 12,0 (2x2x3) · Schnauze 24,0 (1x1x2) · Schwanz 0,8 (2x3x2) · Schwanzspitze 10,8 (1x2x2) · Flosse 18,8 (1x2x1). */
	public static class Seahorse extends EntityModel<LivingEntityRenderState> {
		private final ModelPart body;
		private final ModelPart fin;

		public Seahorse(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.fin = this.body.getChild("fin");
		}

		public static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -5.0F, -1.0F, 3.0F, 5.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, 0.15F, 0.0F, 0.0F));
			PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(12, 0).addBox(-1.0F, -2.0F, -2.0F, 2.0F, 2.0F, 3.0F),
				PartPose.offsetAndRotation(0.0F, -5.0F, 0.0F, 0.35F, 0.0F, 0.0F));
			head.addOrReplaceChild("snout", CubeListBuilder.create().texOffs(24, 0).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F), PartPose.offset(0.0F, -1.0F, -2.0F));
			PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 8).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.35F, 0.0F, 0.0F));
			tail.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(10, 8).addBox(-0.5F, 0.0F, -1.0F, 1.0F, 2.0F, 2.0F),
				PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -1.3F, 0.0F, 0.0F));
			body.addOrReplaceChild("fin", CubeListBuilder.create().texOffs(18, 8).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 1.0F), PartPose.offset(0.0F, -3.0F, 1.0F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			// Aufrecht schaukeln, die Rückenflosse flattert.
			this.body.y = 19.0F + Mth.sin(state.ageInTicks * 0.1F) * 0.6F;
			this.fin.zRot = Mth.sin(state.ageInTicks * 1.2F) * 0.5F;
		}
	}

	/** Scholle: flacher Plattfisch, liegt waagerecht. UV: Körper 0,0 (7x1x9) · Saum 0,10 (9x0x11) · Schwanz 32,0 (5x0x3). */
	public static class Plaice extends EntityModel<LivingEntityRenderState> {
		private final ModelPart body;
		private final ModelPart tail;

		public Plaice(ModelPart root) {
			super(root);
			this.body = root.getChild("body");
			this.tail = this.body.getChild("tail");
		}

		public static LayerDefinition createBodyLayer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -1.0F, -4.5F, 7.0F, 1.0F, 9.0F)
				.texOffs(0, 10).addBox(-4.5F, -0.5F, -5.5F, 9.0F, 0.0F, 11.0F), PartPose.offset(0.0F, 23.9F, 0.0F));
			body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(32, 0).addBox(-2.5F, 0.0F, 0.0F, 5.0F, 0.0F, 3.0F), PartPose.offset(0.0F, -0.5F, 5.5F));
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			super.setupAnim(state);
			// Plattfische schwimmen mit Wellen des ganzen Körpers: Schwanz und Saum schlagen auf und ab.
			float beat = Mth.sin(state.ageInTicks * (0.2F + state.walkAnimationSpeed * 0.8F));
			this.tail.xRot = beat * 0.5F;
			this.body.xRot = beat * 0.06F;
		}
	}
}
