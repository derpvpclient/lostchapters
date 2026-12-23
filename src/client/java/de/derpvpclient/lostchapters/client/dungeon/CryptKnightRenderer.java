package de.derpvpclient.lostchapters.client.dungeon;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.dungeon.CryptKnight;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;

/** Gruftritter: eigenes Modell mit eingebautem Großschwert; der Schild kommt als Gegenstand in die linke Hand. */
public class CryptKnightRenderer extends HumanoidMobRenderer<CryptKnight, CryptKnightModel.State, CryptKnightModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Ids.of("crypt_knight"), "main");
	private static final Identifier TEXTURE = Ids.of("textures/entity/crypt_knight.png");
	private static final RenderType GLOW = RenderTypes.eyes(Ids.of("textures/entity/crypt_knight_glow.png"));

	public CryptKnightRenderer(EntityRendererProvider.Context context) {
		super(context, new CryptKnightModel(context.bakeLayer(LAYER)), 0.9F);
		this.addLayer(new EyesLayer<>(this) {
			@Override
			public RenderType renderType() {
				return GLOW;
			}
		});
	}

	@Override
	protected HumanoidModel.ArmPose getArmPose(CryptKnight knight, HumanoidArm arm) {
		if (arm != knight.getMainArm() && knight.isBlocking()) return HumanoidModel.ArmPose.BLOCK;
		return HumanoidModel.ArmPose.EMPTY;
	}

	@Override
	public void extractRenderState(CryptKnight knight, CryptKnightModel.State state, float partialTicks) {
		super.extractRenderState(knight, state, partialTicks);
		state.mode = knight.mode();
		state.modeAge = knight.modeAge + partialTicks;
		// Das Schwert ist Teil des Modells; den Gegenstand in der Hand nicht noch einmal zeichnen.
		state.getMainHandItemState().clear();
	}

	@Override
	protected void scale(CryptKnightModel.State state, PoseStack poseStack) {
		poseStack.scale(1.25F, 1.25F, 1.25F); // Hoher König, so groß wie die anderen Bosse
	}

	@Override
	protected void setupRotations(CryptKnightModel.State state, PoseStack poseStack, float bodyRot, float entityScale) {
		super.setupRotations(state, poseStack, bodyRot, entityScale);
		// Wirbel: einmal ganz herum.
		if (state.mode == CryptKnight.MODE_SPIN) poseStack.rotate(Axis.YP.rotationDegrees(-Math.min(1.0F, state.modeAge / 8.0F) * 360.0F));
	}

	@Override
	public CryptKnightModel.State createRenderState() {
		return new CryptKnightModel.State();
	}

	@Override
	public Identifier getTextureLocation(CryptKnightModel.State state) {
		return TEXTURE;
	}
}
