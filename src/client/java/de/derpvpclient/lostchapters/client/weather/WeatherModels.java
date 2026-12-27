package de.derpvpclient.lostchapters.client.weather;

import java.util.Arrays;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;

/** Modelle von Hirsch, Laubfrosch und Staubteufel. Die Texturen malt tools/weather-mobs.py mit denselben UV-Feldern. */
public final class WeatherModels {
	private WeatherModels() {}

	private static CubeListBuilder box(int u, int v, float x, float y, float z, float w, float h, float d) {
		return CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d);
	}

	/** Hirsch, 128x64: langer heller Bauch, aufrechter Hals mit dunkler Mähne, hohes Geweih. */
	public static class DeerModel extends EntityModel<DeerModel.State> {
		public static class State extends LivingEntityRenderState {
			public boolean antlers;
			/** 0 = Kopf oben, 1 = grast. */
			public float graze;
		}

		private static final float LEAN = 0.42F;
		private final ModelPart neck, head, tail;
		private final ModelPart[] legs = new ModelPart[4], antlers = new ModelPart[2];

		public DeerModel(ModelPart root) {
			super(root);
			this.neck = root.getChild("neck");
			this.head = this.neck.getChild("head");
			this.tail = root.getChild("tail");
			for (int i = 0; i < 4; i++) this.legs[i] = root.getChild("leg" + i);
			for (int i = 0; i < 2; i++) this.antlers[i] = this.head.getChild("antler" + i);
		}

		public static LayerDefinition layer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			root.addOrReplaceChild("body", box(0, 0, -5, -5, -12, 10, 11, 24), PartPose.offset(0, 3, 1));
			root.addOrReplaceChild("tail", box(44, 0, -1.5F, 0, 0, 3, 6, 2), PartPose.offsetAndRotation(0, -1.5F, 12.5F, 0.35F, 0, 0));
			PartDefinition neck = root.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(68, 0).addBox(-3, -14, -4, 6, 18, 7).texOffs(94, 0).addBox(-3.5F, -3, -6, 7, 9, 3), PartPose.offsetAndRotation(0, 1.5F, -9.5F, LEAN, 0, 0));
			PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 35).addBox(-3.5F, -5.5F, -6, 7, 7, 8).texOffs(30, 35).addBox(-2.5F, -2.5F, -11, 5, 4, 5), PartPose.offsetAndRotation(0, -13, -0.5F, -LEAN, 0, 0));
			for (int s = -1; s <= 1; s += 2) {
				head.addOrReplaceChild("ear" + (s < 0 ? 0 : 1), box(50, 35, s < 0 ? -5 : 0, -1.5F, -0.5F, 5, 3, 1), PartPose.offsetAndRotation(s * 3, -4, 0, 0, s * 0.25F, s * -0.3F));
				// Stange nach außen, darauf zwei Gabeln.
				PartDefinition antler = head.addOrReplaceChild("antler" + (s < 0 ? 0 : 1), box(62, 35, -1, -11, -1, 2, 11, 2), PartPose.offsetAndRotation(s * 2, -5, -1, 0.22F, 0, s * 0.5F));
				antler.addOrReplaceChild("brow", box(70, 35, -0.5F, -6, -0.5F, 1, 6, 1), PartPose.offsetAndRotation(0, -2.5F, 0, 1.0F, 0, 0));
				PartDefinition top = antler.addOrReplaceChild("top", box(74, 35, -1, -9, -1, 2, 9, 2), PartPose.offsetAndRotation(0, -10, 0, 0, 0, s * -0.6F));
				top.addOrReplaceChild("side", box(70, 35, -0.5F, -6, -0.5F, 1, 6, 1), PartPose.offsetAndRotation(0, -1.5F, 0, 0, 0, s * 0.95F));
				top.addOrReplaceChild("back", box(70, 35, -0.5F, -6, -0.5F, 1, 6, 1), PartPose.offsetAndRotation(0, -5, 0, 0.9F, 0, 0));
			}
			for (int i = 0; i < 4; i++) root.addOrReplaceChild("leg" + i, box(i < 2 ? 0 : 16, 50 - (i < 2 ? 0 : 0), -1.5F, 0, -1.5F, 3, 11, 3).texOffs(i < 2 ? 82 : 98, 35).addBox(-2, -6, -2, 4, 7, 4),
				PartPose.offset(i % 2 == 0 ? -3.4F : 3.4F, 13, i < 2 ? -8.5F : 10));
			return LayerDefinition.create(mesh, 128, 64);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			float speed = s.walkAnimationSpeed, swing = Mth.cos(s.walkAnimationPos * 0.55F) * 1.2F * speed;
			// Schnell galoppiert er: Vorder- und Hinterbeine arbeiten paarweise.
			float gallop = Math.clamp((speed - 0.55F) * 3, 0.0F, 1.0F);
			for (int i = 0; i < 4; i++) {
				float walk = i == 0 || i == 3 ? swing : -swing, run = i < 2 ? swing : -swing;
				this.legs[i].xRot = Mth.lerp(gallop, walk, run);
			}
			this.root().y -= gallop * Math.abs(Mth.sin(s.walkAnimationPos * 0.55F)) * 2.5F;
			float down = s.graze;
			this.neck.xRot = LEAN + 1.55F * down - 0.1F * gallop + Mth.cos(s.ageInTicks * 0.05F) * 0.02F;
			this.head.xRot = -LEAN - 0.85F * down + s.xRot * Mth.DEG_TO_RAD * 0.6F * (1 - down) + (down > 0.9F ? Mth.sin(s.ageInTicks * 0.5F) * 0.06F : 0);
			this.head.yRot = s.yRot * Mth.DEG_TO_RAD * 0.6F * (1 - down);
			this.neck.yRot = s.yRot * Mth.DEG_TO_RAD * 0.3F * (1 - down);
			this.tail.xRot = 0.35F + gallop * 1.6F;
			this.tail.zRot = Mth.sin(s.ageInTicks * 0.3F) * (Mth.sin(s.ageInTicks * 0.031F) > 0.7F ? 0.3F : 0);
			for (ModelPart a : this.antlers) a.visible = s.antlers;
			if (s.isBaby) this.head.xScale = this.head.yScale = this.head.zScale = 1.3F;
		}
	}

	/** Laubfrosch, 64x32: runder Körper, abstehende Haftzehen, dunkler Seitenstreif, goldene Augen obenauf. */
	public static class TreeFrogModel extends EntityModel<TreeFrogModel.State> {
		public static class State extends LivingEntityRenderState {
			public float croak, climb;
		}

		private final ModelPart all, sac;
		private final ModelPart[] legs = new ModelPart[4];

		public TreeFrogModel(ModelPart root) {
			super(root);
			this.all = root.getChild("all");
			this.sac = this.all.getChild("sac");
			for (int i = 0; i < 4; i++) this.legs[i] = this.all.getChild("leg" + i);
		}

		public static LayerDefinition layer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition all = mesh.getRoot().addOrReplaceChild("all", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -5, -4, 8, 4, 8).texOffs(0, 12).addBox(-4, -7, -4, 8, 2, 5), PartPose.offset(0, 24, 0));
			all.addOrReplaceChild("eye0", box(26, 12, -1.5F, -2, -1, 3, 2, 3), PartPose.offset(-3, -7, -2.5F));
			all.addOrReplaceChild("eye1", box(26, 12, -1.5F, -2, -1, 3, 2, 3), PartPose.offset(3, -7, -2.5F));
			all.addOrReplaceChild("sac", box(38, 12, -2.5F, -1.5F, -2, 5, 3, 3), PartPose.offset(0, -2.8F, -3));
			for (int s = -1; s <= 1; s += 2) {
				int i = s < 0 ? 0 : 1;
				all.addOrReplaceChild("leg" + i, CubeListBuilder.create().texOffs(0, 19).addBox(-1, 0, -1, 2, 3, 2).texOffs(8, 19).addBox(-2, 3, -3, 4, 0, 4), PartPose.offset(s * 3.6F, -3, -3));
				all.addOrReplaceChild("leg" + (i + 2), CubeListBuilder.create().texOffs(24, 19).addBox(-1.5F, -1, -2.5F, 3, 3, 5).texOffs(8, 24).addBox(s < 0 ? -4 : 0, 2, -3, 4, 0, 4), PartPose.offset(s * 4, -2, 2.5F));
			}
			return LayerDefinition.create(mesh, 64, 32);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			// Hüpft beim Laufen, statt zu gehen.
			float hop = Math.max(0, Mth.sin(s.walkAnimationPos * 0.8F)) * Math.min(1, s.walkAnimationSpeed * 2.2F);
			this.all.y -= hop * 3;
			this.all.xRot = -hop * 0.25F - s.climb * Mth.HALF_PI;
			if (s.climb > 0) {
				this.all.y -= 5 * s.climb;
				this.all.z -= 2.5F * s.climb;
			}
			this.legs[2].xRot = this.legs[3].xRot = hop * 1.2F;
			this.legs[0].xRot = this.legs[1].xRot = -hop * 0.7F;
			float puff = 0.35F + 1.05F * s.croak;
			this.sac.xScale = this.sac.yScale = this.sac.zScale = puff;
			this.sac.visible = s.croak > 0;
			if (s.isBaby) this.all.xScale = this.all.yScale = this.all.zScale = 1.1F;
		}
	}

	/** Staubteufel, 256x128: neun flache Sandringe, nach oben breiter, jeder dreht sich für sich. Das Gesicht bleibt vorn. */
	public static class DustDevilModel extends EntityModel<DustDevilModel.State> {
		public static class State extends LivingEntityRenderState {
			public float spin, rush;
			public final ItemStackRenderState[] items = {new ItemStackRenderState(), new ItemStackRenderState(), new ItemStackRenderState(), new ItemStackRenderState()};
		}

		static final int[] WIDTHS = {7, 10, 13, 16, 19, 22, 25, 28, 31};
		private static final int[][] UV = {{0, 0}, {28, 0}, {68, 0}, {120, 0}, {0, 21}, {76, 21}, {0, 48}, {100, 48}, {0, 81}};
		private final ModelPart[] rings = new ModelPart[WIDTHS.length];
		private final ModelPart face;

		public DustDevilModel(ModelPart root) {
			super(root, RenderTypes::entityTranslucent);
			Arrays.setAll(this.rings, i -> root.getChild("ring" + i));
			this.face = root.getChild("face");
		}

		public static LayerDefinition layer() {
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot();
			for (int i = 0; i < WIDTHS.length; i++) {
				int w = WIDTHS[i];
				root.addOrReplaceChild("ring" + i, box(UV[i][0], UV[i][1], -w / 2F, -5, -w / 2F, w, 5, w), PartPose.offset(0, 24 - i * 5.2F, 0));
			}
			PartDefinition face = root.addOrReplaceChild("face", CubeListBuilder.create(), PartPose.offset(0, 24 - 27, -13.5F));
			face.addOrReplaceChild("eye0", box(190, 0, -3, -2, 0, 6, 4, 1), PartPose.offsetAndRotation(-5.5F, -5, 0, 0, 0, 0.3F));
			face.addOrReplaceChild("eye1", box(204, 0, -3, -2, 0, 6, 4, 1), PartPose.offsetAndRotation(5.5F, -5, 0, 0, 0, -0.3F));
			face.addOrReplaceChild("mouth", box(190, 6, -5, 0, 1, 10, 6, 1), PartPose.offset(0, 0, 0));
			return LayerDefinition.create(mesh, 256, 128);
		}

		@Override
		public void setupAnim(State s) {
			super.setupAnim(s);
			for (int i = 0; i < this.rings.length; i++) {
				float lag = i * 0.9F, reach = 1.5F + 1.3F * s.rush;
				this.rings[i].yRot = s.spin * (1.25F - i * 0.07F) + lag;
				this.rings[i].x = Mth.sin(s.spin * 0.45F - lag) * reach * (0.4F + i * 0.1F);
				this.rings[i].z = Mth.cos(s.spin * 0.45F - lag) * reach * (0.4F + i * 0.1F);
			}
			this.face.x = Mth.sin(s.spin * 0.45F - 4) * 0.8F;
			this.face.getChild("mouth").yScale = 0.7F + 0.6F * s.rush;
		}
	}
}
