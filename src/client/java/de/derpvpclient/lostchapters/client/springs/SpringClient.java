package de.derpvpclient.lostchapters.client.springs;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.client.springs.SpringModels.TanukiModel;
import de.derpvpclient.lostchapters.springs.SpringParticles;
import de.derpvpclient.lostchapters.springs.entity.FloatingLantern;
import de.derpvpclient.lostchapters.springs.entity.SpringEntities;
import de.derpvpclient.lostchapters.springs.entity.Tanuki;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/** Darstellung des Heiße-Quellen-Updates. */
public final class SpringClient {
	private SpringClient() {}

	private static final ModelLayerLocation TANUKI = layer("tanuki", SpringMeshes::tanuki), LEAF = layer("tanuki_leaf", SpringMeshes::tanuki_leaf);

	private static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	public static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, SpringEntities.TANUKI, TanukiRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, SpringEntities.FLOATING_LANTERN, LanternRenderer::new);
		ParticleProviderRegistry.getInstance().register(SpringParticles.STEAM, sprites -> (options, level, x, y, z, xa, ya, za, random) -> new Steam(level, x, y, z, ya, sprites));
	}

	private static class TanukiRenderer extends MobRenderer<Tanuki, TanukiModel.State, TanukiModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("tanuki");

		TanukiRenderer(EntityRendererProvider.Context c) {
			super(c, new TanukiModel(c.bakeLayer(TANUKI)), 0.4F);
			ModelPart leaf = c.bakeLayer(LEAF);
			RenderType look = RenderTypes.entityCutout(MonsterClient.tex("tanuki_leaf"));
			this.addLayer(new RenderLayer<>(this) {
				@Override
				public void submit(PoseStack pose, SubmitNodeCollector out, int light, TanukiModel.State s, float yRot, float xRot) {
					if (s.leaf == 0 || s.isInvisible) return;
					pose.pushPose();
					this.getParentModel().toHead(pose);
					out.submitModelPart(leaf, pose, look, light, LivingEntityRenderer.getOverlayCoords(s, 0), null, s.leaf);
					pose.popPose();
				}
			});
		}

		@Override
		public Identifier getTextureLocation(TanukiModel.State s) {
			return TEXTURE;
		}

		@Override
		public TanukiModel.State createRenderState() {
			return new TanukiModel.State();
		}

		@Override
		public void extractRenderState(Tanuki e, TanukiModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.sit = Mth.lerp(partial, e.oSit, e.sit);
			s.leaf = leafColour(e);
		}

		/** Färbt das Blatt wie das Laub, aus dem es stammt. */
		private static int leafColour(Tanuki e) {
			BlockState leaf = e.leaf();
			if (leaf == null) return 0;
			MapColor c = leaf.getMapColor(e.level(), BlockPos.ZERO);
			return ARGB.opaque(c == MapColor.PLANT ? 0x7CC142 : ARGB.srgbLerp(0.15F, c.col, 0xFFFFFF));
		}

		@Override
		protected void scale(TanukiModel.State s, PoseStack pose) {
			if (!s.isBaby) return;
			// Kleine sitzen höher im Wasser, sonst schaut nichts heraus.
			pose.translate(0, -0.42F * s.sit, 0);
			pose.scale(0.55F, 0.55F, 0.55F);
		}
	}

	/** Schwebende Laterne: gezeichnet wie der angezündete Block, immer hell. */
	private static class LanternRenderer extends EntityRenderer<FloatingLantern, LanternRenderer.State> {
		static class State extends EntityRenderState {
			final BlockModelRenderState block = new BlockModelRenderState();
			float turn, tiltX, tiltZ;
		}

		private static final BlockDisplayContext CONTEXT = BlockDisplayContext.create();
		private final BlockModelResolver resolver;

		LanternRenderer(EntityRendererProvider.Context c) {
			super(c);
			this.resolver = c.getBlockModelResolver();
			this.shadowRadius = 0;
		}

		@Override
		public State createRenderState() {
			return new State();
		}

		@Override
		protected int getBlockLightLevel(FloatingLantern e, BlockPos pos) {
			return 15;
		}

		@Override
		public void extractRenderState(FloatingLantern e, State s, float partial) {
			super.extractRenderState(e, s, partial);
			this.resolver.update(s.block, e.look(), CONTEXT);
			float t = s.ageInTicks + e.getId() * 13;
			s.turn = t * 0.6F;
			// Neigt sich in Flugrichtung und schaukelt leicht.
			s.tiltX = Mth.sin(t * 0.05F) * 4;
			s.tiltZ = Mth.cos(t * 0.043F) * 4;
		}

		@Override
		public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
			pose.pushPose();
			pose.translate(0, 0.4F, 0);
			pose.rotateDegrees(com.mojang.math.Axis.XP, s.tiltX);
			pose.rotateDegrees(com.mojang.math.Axis.ZP, s.tiltZ);
			pose.rotateDegrees(com.mojang.math.Axis.YP, s.turn);
			pose.translate(-0.5F, -0.4F, -0.5F);
			s.block.submit(pose, out, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, s.outlineColor);
			pose.popPose();
			super.submit(s, pose, out, camera);
		}
	}

	/** Dampf: kleine Wölkchen, die langsamer werden, wachsen und verblassen. */
	private static class Steam extends SingleQuadParticle {
		private final float size;

		Steam(ClientLevel level, double x, double y, double z, double up, SpriteSet sprites) {
			super(level, x, y, z, sprites.get(level.getRandom()));
			this.yd = up;
			this.xd = (this.random.nextDouble() - 0.5) * 0.01;
			this.zd = (this.random.nextDouble() - 0.5) * 0.01;
			this.lifetime = 50 + this.random.nextInt(50);
			this.size = 0.12F + this.random.nextFloat() * 0.14F;
			this.quadSize = this.size * 0.5F;
			this.alpha = 0;
		}

		@Override
		protected Layer getLayer() {
			return Layer.TRANSLUCENT;
		}

		@Override
		public void tick() {
			this.xo = this.x;
			this.yo = this.y;
			this.zo = this.z;
			if (this.age++ >= this.lifetime) {
				this.remove();
				return;
			}
			float t = (float) this.age / this.lifetime;
			this.alpha = 0.6F * Mth.sin(t * Mth.PI);
			this.quadSize = this.size * (0.5F + t);
			this.setPos(this.x + this.xd, this.y + this.yd, this.z + this.zd);
		}
	}
}
