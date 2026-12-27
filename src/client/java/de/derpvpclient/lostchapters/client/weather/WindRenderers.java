package de.derpvpclient.lostchapters.client.weather;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.weather.WeatherBlocks;
import de.derpvpclient.lostchapters.weather.block.WeatherVaneBlock;
import de.derpvpclient.lostchapters.weather.block.WindBlockEntity;
import de.derpvpclient.lostchapters.weather.block.WindmillSailsBlock;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Unit;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Zeichnet den drehbaren Hahn und die Windmühlenflügel. Die Texturen malt tools/weather-mobs.py. */
final class WindRenderers implements BlockEntityRenderer<WindBlockEntity, WindRenderers.State> {
	private static final ModelLayerLocation VANE = WeatherRenderers.layer("weather_vane", WindRenderers::vane);
	private static final ModelLayerLocation SAILS = WeatherRenderers.layer("windmill_sails", WindRenderers::sails);
	private static final Identifier SAILS_TEXTURE = Ids.of("textures/entity/windmill_sails.png");

	private final Shape vane, sails;

	private WindRenderers(BlockEntityRendererProvider.Context context) {
		this.vane = new Shape(context.bakeLayer(VANE));
		this.sails = new Shape(context.bakeLayer(SAILS));
	}

	static void init() {
		BlockEntityRendererProvider<WindBlockEntity, State> renderer = WindRenderers::new;
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Ids.of("wind"), renderer);
	}

	static class State extends BlockEntityRenderState {
		float angle;
		/** Richtung der Flügel, beim Hahn leer. */
		@Nullable Direction facing;
		Identifier texture = SAILS_TEXTURE;
	}

	private static class Shape extends Model<Unit> {
		Shape(ModelPart root) {
			super(root, RenderTypes::entityCutout);
		}
	}

	private static CubeListBuilder box(int u, int v, float x, float y, float z, float w, float h, float d) {
		return CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d);
	}

	/** Hahn auf dem Pfeil, 64x32, blickt nach -Z. */
	private static LayerDefinition vane() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("rod", box(0, 0, -0.5F, -8, -8, 1, 1, 15), PartPose.ZERO);
		root.addOrReplaceChild("arrow", box(34, 0, -0.5F, -9, -9, 1, 3, 2), PartPose.ZERO);
		root.addOrReplaceChild("body", box(0, 16, -1, -12, -2, 2, 4, 6), PartPose.ZERO);
		root.addOrReplaceChild("neck", box(16, 16, -1, -15, -4, 2, 5, 3), PartPose.ZERO);
		root.addOrReplaceChild("beak", box(28, 16, -0.5F, -14, -6, 1, 1, 2), PartPose.ZERO);
		root.addOrReplaceChild("comb", box(34, 8, -0.5F, -17, -4, 1, 2, 3), PartPose.ZERO);
		root.addOrReplaceChild("wattle", box(44, 0, -0.5F, -13, -5, 1, 2, 1), PartPose.ZERO);
		int[][] uv = {{28, 20}, {40, 20}, {44, 12}};
		for (int i = 0; i < 3; i++) root.addOrReplaceChild("tail" + i, box(uv[i][0], uv[i][1], -0.5F, -1, 0, 1, 2, 5), PartPose.offsetAndRotation(0, -9.5F - i, 3 - i * 0.6F, 0.35F + i * 0.35F, 0, 0));
		return LayerDefinition.create(mesh, 64, 32);
	}

	/** Vier Flügel aus Balken und Segeltuch, 64x96, Achse nach -Z. */
	private static LayerDefinition sails() {
		MeshDefinition mesh = new MeshDefinition();
		for (int i = 0; i < 4; i++) {
			PartDefinition arm = mesh.getRoot().addOrReplaceChild("arm" + i, box(44, 0, -1, -92, -1, 2, 92, 2), PartPose.offsetAndRotation(0, 0, -5, 0, 0, i * Mth.HALF_PI));
			arm.addOrReplaceChild("cloth", box(0, 0, 0, -90, 0, 20, 76, 0), PartPose.offsetAndRotation(1, 0, 0, 0, 0.14F, 0));
		}
		return LayerDefinition.create(mesh, 64, 96);
	}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(WindBlockEntity wind, State state, float partial, Vec3 camera, ModelFeatureRenderer.@Nullable CrumblingOverlay breaking) {
		BlockEntityRenderer.super.extractRenderState(wind, state, partial, camera, breaking);
		BlockState block = wind.getBlockState();
		state.angle = Mth.lerp(partial, wind.oAngle, wind.angle);
		state.facing = block.getValueOrElse(WindmillSailsBlock.FACING, null);
		state.texture = block.getBlock() instanceof WeatherVaneBlock vane ? Ids.of("textures/entity/weather_vane/" + vane.age.getSerializedName() + ".png") : SAILS_TEXTURE;
	}

	@Override
	public void submit(State state, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
		pose.pushPose();
		if (state.facing == null) {
			pose.translate(0.5F, 0, 0.5F);
			pose.rotateDegrees(Axis.YP, 180 - state.angle);
		} else {
			pose.translate(0.5F, 0.5F, 0.5F);
			pose.rotateDegrees(Axis.YP, 180 - state.facing.toYRot());
			pose.rotateDegrees(Axis.ZP, state.angle);
		}
		pose.scale(-1, -1, 1);
		out.submitModel(state.facing == null ? this.vane : this.sails, Unit.INSTANCE, pose, state.texture, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);
		pose.popPose();
	}

	/** Die Flügel ragen weit über ihren Block hinaus und sollen von weitem zu sehen sein. */
	@Override
	public boolean shouldRenderOffScreen() {
		return true;
	}

	@Override
	public int getViewDistance() {
		return 160;
	}
}
