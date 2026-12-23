package de.derpvpclient.lostchapters.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.coast.CoastClient;
import de.derpvpclient.lostchapters.entity.BossHazard;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Zeichnet Wurzeln, Glutsäulen, Lavabrocken, Welle, Anker samt Kette und Druckringe der Bosse. Textur 128x128, gemalt in tools/boss-textures.js.
 * UV-Felder: Wurzel 0,0 (5x10x5) · 20,0 (3x10x3) · 32,0 (2x9x2) · Kettenglied 40,0 (2x5x2) · Schlammklumpen 48,0 (8x8x8) · Glutklumpen 80,0 (8x8x8)
 * · Lavasäule 0,16 (6x22x6) · Lavaspritzer 24,16 (10x5x10) · Säulenspitze 0,92 (4x9x4) · Lavabrocken 64,16 (10x10x10) · Welle 0,48 (48x9x8) · 0,68 (48x7x5) · 0,82 (48x3x4).
 */
public class BossHazardRenderer extends EntityRenderer<BossHazard, BossHazardRenderer.State> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("boss_hazard"), "main");
	private static final Identifier TEXTURE = Ids.of("textures/entity/boss_hazard.png");
	private static final Identifier ANCHOR_TEXTURE = Ids.of("textures/entity/storm_warden.png");
	private static final int FULL_BRIGHT = 0xF000F0;
	private final ModelPart parts;
	private final ModelPart anchor;

	public BossHazardRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.parts = context.bakeLayer(LAYER);
		this.anchor = context.bakeLayer(CoastClient.STORM_WARDEN).getChild("right_arm").getChild("anchor");
		// Die Flunken liegen am Ursprung, der Schaft zeigt nach hinten.
		this.anchor.setInitialPose(PartPose.offset(0.0F, 25.0F, 0.0F));
		this.anchor.resetPose();
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		PartDefinition spike = root.addOrReplaceChild("root", CubeListBuilder.create().texOffs(0, 0).addBox(-2.5F, -10.0F, -2.5F, 5.0F, 10.0F, 5.0F), PartPose.rotation(0.12F, 0.0F, 0.0F));
		spike.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(20, 0).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.35F, 0.0F, 0.1F));
		CubeListBuilder side = CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F);
		spike.addOrReplaceChild("side0", side, PartPose.offsetAndRotation(3.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.5F));
		spike.addOrReplaceChild("side1", side, PartPose.offsetAndRotation(-3.0F, 1.0F, 2.0F, -0.3F, 0.0F, -0.45F));
		spike.addOrReplaceChild("side2", side, PartPose.offsetAndRotation(0.0F, 1.0F, -3.0F, 0.55F, 0.0F, 0.0F));
		PartDefinition lava = root.addOrReplaceChild("lava", CubeListBuilder.create().texOffs(0, 16).addBox(-3.0F, -22.0F, -3.0F, 6.0F, 22.0F, 6.0F), PartPose.ZERO);
		lava.addOrReplaceChild("crown", CubeListBuilder.create().texOffs(24, 16).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 5.0F, 10.0F), PartPose.ZERO);
		lava.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(0, 92).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 9.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.1F, 0.4F, 0.1F));
		root.addOrReplaceChild("bomb", CubeListBuilder.create().texOffs(64, 16).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 10.0F), PartPose.ZERO);
		PartDefinition wave = root.addOrReplaceChild("wave", CubeListBuilder.create().texOffs(0, 48).addBox(-24.0F, -9.0F, -4.0F, 48.0F, 9.0F, 8.0F), PartPose.ZERO);
		PartDefinition crest = wave.addOrReplaceChild("crest", CubeListBuilder.create().texOffs(0, 68).addBox(-24.0F, -7.0F, -2.5F, 48.0F, 7.0F, 5.0F),
			PartPose.offsetAndRotation(0.0F, -8.0F, 1.0F, 0.35F, 0.0F, 0.0F));
		crest.addOrReplaceChild("lip", CubeListBuilder.create().texOffs(0, 82).addBox(-24.0F, -3.0F, -4.0F, 48.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -5.5F, -1.5F, 0.5F, 0.0F, 0.0F));
		root.addOrReplaceChild("link", CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.ZERO);
		root.addOrReplaceChild("mud", CubeListBuilder.create().texOffs(48, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
		root.addOrReplaceChild("ember", CubeListBuilder.create().texOffs(80, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.ZERO);
		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public void submit(State state, PoseStack stack, SubmitNodeCollector out, CameraRenderState camera) {
		RenderType type = RenderTypes.entityCutout(TEXTURE);
		stack.pushPose();
		switch (state.kind) {
			case ROOT, LAVA -> {
				if (state.rise > 0) {
					stack.rotateDegrees(Axis.YP, state.yaw);
					stack.scale(-1.5F, -1.5F * state.rise, 1.5F);
					this.part(state.kind == BossHazard.Kind.ROOT ? "root" : "lava", stack, out, type, state.lightCoords);
				}
			}
			case BOMB -> {
				// Der Brocken fällt die letzten 24 Ticks auf seine Stelle.
				if (state.fall < 24) {
					stack.translate(0.0F, Math.max(0, state.fall) * 0.8F + 0.5F, 0.0F);
					stack.rotateDegrees(Axis.YP, state.yaw + state.ageInTicks * 12);
					stack.rotateDegrees(Axis.XP, state.ageInTicks * 17);
					stack.scale(1.6F, 1.6F, 1.6F);
					this.part("bomb", stack, out, type, state.lightCoords);
				}
			}
			case WAVE -> {
				stack.rotateDegrees(Axis.YP, 180.0F - state.yaw);
				float grow = Math.min(1.0F, 0.3F + state.ageInTicks * 0.2F);
				stack.scale(-1.0F, -1.2F * grow - Mth.sin(state.ageInTicks * 0.6F) * 0.08F, 1.5F);
				this.part("wave", stack, out, type, state.lightCoords);
			}
			case ANCHOR -> {
				stack.pushPose();
				stack.rotateDegrees(Axis.YP, 180.0F - state.yaw);
				stack.scale(-2.4F, -2.4F, 2.4F);
				stack.rotateDegrees(Axis.XP, 90.0F + state.pitch);
				out.submitModelPart(this.anchor, stack, RenderTypes.entityCutout(ANCHOR_TEXTURE), state.lightCoords, OverlayTexture.NO_OVERLAY, null);
				stack.popPose();
				this.chain(state, stack, out, type);
			}
			default -> {
				float r = 1.0F + state.ageInTicks * BossHazard.RING_SPEED;
				int count = Math.max(6, (int) (r * 5));
				// Die Klumpen heben sich und sinken, je weiter draußen, desto flacher.
				float size = 1.1F * Math.max(0.25F, 1.0F - r / 14.0F);
				for (int i = 0; i < count; i++) {
					float a = Mth.TWO_PI * i / count;
					stack.pushPose();
					stack.translate(Mth.cos(a) * r, -0.15F + (i % 3) * 0.06F, Mth.sin(a) * r);
					stack.rotateDegrees(Axis.YP, i * 67.0F);
					stack.rotateDegrees(Axis.XP, 20.0F - (i % 4) * 12.0F);
					stack.scale(-size, -size, size);
					this.part(state.kind == BossHazard.Kind.MUD_RING ? "mud" : "ember", stack, out, type, state.lightCoords);
					stack.popPose();
				}
			}
		}
		stack.popPose();
		super.submit(state, stack, out, camera);
	}

	/** Kettenglieder vom Ring des Ankers bis zur Schere des Wrackkrebses. */
	private void chain(State state, PoseStack stack, SubmitNodeCollector out, RenderType type) {
		Vec3 from = Vec3.directionFromRotation(state.pitch, state.yaw).scale(-4.8), way = state.hand.subtract(from);
		double length = way.length();
		// Steckt der Schaft schon in seiner Faust, gibt es keine Kette zu sehen.
		if (length < 0.6 || way.dot(from) < 0) return;
		float yaw = (float) Math.toDegrees(Math.atan2(way.x, way.z)), pitch = (float) Math.toDegrees(Math.atan2(way.y, way.horizontalDistance()));
		for (int i = 0; i * 0.5 < length; i++) {
			Vec3 p = from.add(way.scale(i * 0.5 / length));
			stack.pushPose();
			stack.translate(p.x, p.y, p.z);
			stack.rotateDegrees(Axis.YP, yaw);
			stack.rotateDegrees(Axis.XP, 90.0F - pitch);
			stack.rotateDegrees(Axis.YP, i % 2 * 90.0F);
			stack.scale(1.8F, 1.8F, 1.8F);
			this.part("link", stack, out, type, state.lightCoords);
			stack.popPose();
		}
	}

	private void part(String name, PoseStack stack, SubmitNodeCollector out, RenderType type, int light) {
		out.submitModelPart(this.parts.getChild(name), stack, type, light, OverlayTexture.NO_OVERLAY, null);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(BossHazard entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		state.kind = entity.kind();
		state.yaw = entity.getYRot();
		state.pitch = entity.getXRot();
		state.rise = entity.rise(partialTicks);
		state.fall = entity.delay() - entity.tickCount - partialTicks;
		LivingEntity owner = entity.owner();
		if (state.kind == BossHazard.Kind.ANCHOR && owner != null) {
			float yaw = owner.yBodyRot * Mth.DEG_TO_RAD;
			state.hand = owner.getPosition(partialTicks).add(-Mth.cos(yaw) * 1.3 - Mth.sin(yaw) * 3.6, 1.2, -Mth.sin(yaw) * 1.3 + Mth.cos(yaw) * 3.6).subtract(entity.getPosition(partialTicks));
		}
		if (state.kind == BossHazard.Kind.LAVA || state.kind == BossHazard.Kind.BOMB || state.kind == BossHazard.Kind.EMBER_RING) state.lightCoords = FULL_BRIGHT;
	}

	/** Ring, Kette und fallender Brocken ragen weit über die Trefferbox hinaus. */
	@Override
	protected boolean affectedByCulling(BossHazard entity) {
		return false;
	}

	public static class State extends EntityRenderState {
		BossHazard.Kind kind = BossHazard.Kind.ROOT;
		float yaw;
		float pitch;
		float rise;
		float fall;
		Vec3 hand = Vec3.ZERO;
	}
}
