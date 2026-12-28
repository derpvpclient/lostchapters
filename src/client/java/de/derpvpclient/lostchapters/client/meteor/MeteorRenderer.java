package de.derpvpclient.lostchapters.client.meteor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.meteor.Meteor;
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
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Leuchtender Würfel mit Schweif aus zwei gekreuzten Flächen. Textur 64 x 128 aus tools/meteor-textures.js: oben Sternschnuppe, unten Meteorit. */
public class MeteorRenderer extends EntityRenderer<Meteor, MeteorRenderer.State> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("meteor"), "main");
	private static final RenderType TYPE = RenderTypes.eyes(Ids.of("textures/entity/meteor.png"));
	private static final RenderType PURPLE = RenderTypes.eyes(Ids.of("textures/entity/purple_meteor.png"));
	private static final int FULL_BRIGHT = 0xF000F0;
	private final ModelPart parts;

	public MeteorRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.parts = context.bakeLayer(LAYER);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		for (int i = 0; i < 2; i++) {
			String kind = i == 0 ? "star" : "rock";
			root.addOrReplaceChild(kind, CubeListBuilder.create().texOffs(0, i * 64).addBox(-4, -4, -4, 8, 8, 8), PartPose.ZERO);
			PartDefinition tail = root.addOrReplaceChild(kind + "_tail", CubeListBuilder.create().texOffs(40, i * 64).addBox(-4, 0, 0, 8, 48, 0), PartPose.ZERO);
			tail.addOrReplaceChild("cross", CubeListBuilder.create().texOffs(40, i * 64).addBox(-4, 0, 0, 8, 48, 0), PartPose.rotation(0, Mth.HALF_PI, 0));
		}
		return LayerDefinition.create(mesh, 64, 128);
	}

	@Override
	public void submit(State state, PoseStack stack, SubmitNodeCollector out, CameraRenderState camera) {
		if (state.glow > 0) {
			String kind = state.falling ? "rock" : "star";
			RenderType type = state.purple ? PURPLE : TYPE;
			float size = state.falling ? 2.2F : 3.6F * state.glow;
			stack.pushPose();
			// Der Schweif (Modellachse +Y) zeigt entgegen der Flugrichtung.
			stack.rotateDegrees(Axis.YP, state.yaw);
			stack.rotateDegrees(Axis.XP, state.pitch);
			stack.pushPose();
			stack.scale(size, size * (state.falling ? 2.0F : 3.0F) * state.glow, size);
			out.submitModelPart(this.parts.getChild(kind + "_tail"), stack, type, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null);
			stack.popPose();
			float head = state.falling ? size : size * 0.6F;
			stack.scale(head, head, head);
			if (state.falling) stack.rotateDegrees(Axis.YP, state.ageInTicks * 15.0F);
			out.submitModelPart(this.parts.getChild(kind), stack, type, FULL_BRIGHT, OverlayTexture.NO_OVERLAY, null);
			stack.popPose();
		}
		super.submit(state, stack, out, camera);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(Meteor entity, State state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
		Vec3 back = entity.getDeltaMovement().scale(-1);
		state.falling = entity.isFalling();
		state.purple = entity.isPurple();
		state.glow = entity.glow(partialTicks);
		state.yaw = (float) Math.toDegrees(Math.atan2(back.x, back.z));
		state.pitch = (float) Math.toDegrees(Math.atan2(back.horizontalDistance(), back.y));
	}

	/** Der Schweif ragt weit über die Trefferbox hinaus. */
	@Override
	protected boolean affectedByCulling(Meteor entity) {
		return false;
	}

	public static class State extends EntityRenderState {
		boolean falling;
		boolean purple;
		float glow;
		float yaw;
		float pitch;
	}
}
