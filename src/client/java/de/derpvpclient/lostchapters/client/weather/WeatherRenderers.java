package de.derpvpclient.lostchapters.client.weather;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.weather.WeatherEntities;
import de.derpvpclient.lostchapters.weather.entity.Deer;
import de.derpvpclient.lostchapters.weather.entity.DustDevil;
import de.derpvpclient.lostchapters.weather.entity.TreeFrog;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemDisplayContext;

/** Renderer der Tiere, des Staubteufels und der Geschosse. */
final class WeatherRenderers {
	private WeatherRenderers() {}

	private static final ModelLayerLocation DEER = layer("deer", WeatherModels.DeerModel::layer);
	private static final ModelLayerLocation TREE_FROG = layer("tree_frog", WeatherModels.TreeFrogModel::layer);
	private static final ModelLayerLocation DUST_DEVIL = layer("dust_devil", WeatherModels.DustDevilModel::layer);

	static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, WeatherEntities.DEER, DeerRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, WeatherEntities.TREE_FROG, TreeFrogRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, WeatherEntities.DUST_DEVIL, DustDevilRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, WeatherEntities.HAILSTONE, ThrownItemRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, WeatherEntities.CLOUD_ROCKET, c -> new ThrownItemRenderer<>(c, 1.5F, false));
	}

	private abstract static class Simple<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<S>> extends MobRenderer<T, S, M> {
		private final Identifier texture;
		private final float scale;

		Simple(EntityRendererProvider.Context c, M model, String texture, float shadow, float scale) {
			super(c, model, shadow);
			this.texture = MonsterClient.tex(texture);
			this.scale = scale;
		}

		@Override
		public Identifier getTextureLocation(S state) {
			return this.texture;
		}

		@Override
		protected void scale(S state, PoseStack pose) {
			float s = state.isBaby ? this.scale * 0.5F : this.scale;
			pose.scale(s, s, s);
		}
	}

	private static class DeerRenderer extends Simple<Deer, WeatherModels.DeerModel.State, WeatherModels.DeerModel> {
		DeerRenderer(EntityRendererProvider.Context c) {
			super(c, new WeatherModels.DeerModel(c.bakeLayer(DEER)), "deer", 0.6F, 1);
		}

		@Override
		public WeatherModels.DeerModel.State createRenderState() {
			return new WeatherModels.DeerModel.State();
		}

		@Override
		public void extractRenderState(Deer e, WeatherModels.DeerModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.antlers = e.hasAntlers();
			// Grast in ruhigen Momenten, jeder Hirsch in seinem eigenen Takt.
			float wave = Mth.sin((e.tickCount + partial + e.getId() * 97) * 0.012F);
			s.graze = Math.clamp((wave - 0.2F) * 6, 0.0F, 1.0F) * Math.clamp(1 - s.walkAnimationSpeed * 8, 0.0F, 1.0F);
		}
	}

	private static class TreeFrogRenderer extends Simple<TreeFrog, WeatherModels.TreeFrogModel.State, WeatherModels.TreeFrogModel> {
		TreeFrogRenderer(EntityRendererProvider.Context c) {
			super(c, new WeatherModels.TreeFrogModel(c.bakeLayer(TREE_FROG)), "tree_frog", 0.2F, 0.65F);
		}

		@Override
		public WeatherModels.TreeFrogModel.State createRenderState() {
			return new WeatherModels.TreeFrogModel.State();
		}

		@Override
		public void extractRenderState(TreeFrog e, WeatherModels.TreeFrogModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			float t = Math.max(0, e.croakTicks - partial) / 24F;
			s.croak = t <= 0 ? 0 : Math.abs(Mth.sin(t * Mth.PI * 3));
			s.climb = Mth.lerp(partial, e.oClimb, e.climb);
		}
	}

	private static class DustDevilRenderer extends Simple<DustDevil, WeatherModels.DustDevilModel.State, WeatherModels.DustDevilModel> {
		private static final RenderType GLOW = RenderTypes.eyes(MonsterClient.tex("dust_devil_eyes"));
		private final ItemModelResolver items;

		DustDevilRenderer(EntityRendererProvider.Context c) {
			super(c, new WeatherModels.DustDevilModel(c.bakeLayer(DUST_DEVIL)), "dust_devil", 0.9F, 1);
			this.items = c.getItemModelResolver();
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public RenderType renderType() {
					return GLOW;
				}
			});
		}

		@Override
		public WeatherModels.DustDevilModel.State createRenderState() {
			return new WeatherModels.DustDevilModel.State();
		}

		@Override
		public void extractRenderState(DustDevil e, WeatherModels.DustDevilModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.spin = Mth.lerp(partial, e.oSpin, e.spin);
			s.rush = Mth.lerp(partial, e.oRush, e.rush);
			for (int i = 0; i < s.items.length; i++) this.items.updateForNonLiving(s.items[i], e.shown(i), ItemDisplayContext.GROUND, e);
		}

		/** Eingesaugte Gegenstände kreisen außen um den Wirbel. */
		@Override
		public void submit(WeatherModels.DustDevilModel.State s, PoseStack stack, SubmitNodeCollector out, CameraRenderState camera) {
			super.submit(s, stack, out, camera);
			for (int i = 0; i < s.items.length; i++) {
				if (s.items[i].isEmpty()) continue;
				float a = s.spin * 0.6F + i * Mth.HALF_PI, r = 1.0F + i * 0.12F;
				stack.pushPose();
				stack.translate(Mth.cos(a) * r, 0.8F + i * 0.5F + Mth.sin(a * 2) * 0.1F, Mth.sin(a) * r);
				stack.rotateDegrees(Axis.YP, -a * Mth.RAD_TO_DEG);
				stack.rotateDegrees(Axis.XP, s.spin * 25);
				s.items[i].submit(stack, out, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
				stack.popPose();
			}
		}
	}
}
