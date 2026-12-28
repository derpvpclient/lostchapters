package de.derpvpclient.lostchapters.client.silkwood;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.silkwood.entity.BallBeetle;
import de.derpvpclient.lostchapters.silkwood.entity.EmptyHusk;
import de.derpvpclient.lostchapters.silkwood.entity.LightEater;
import de.derpvpclient.lostchapters.silkwood.entity.MoonMoth;
import de.derpvpclient.lostchapters.silkwood.entity.ShroudedEnderman;
import de.derpvpclient.lostchapters.silkwood.entity.SilkMobs;
import de.derpvpclient.lostchapters.silkwood.entity.SilkSpinner;
import de.derpvpclient.lostchapters.silkwood.entity.Silkworm;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;

/** Darstellung der Tiere und Gegner des Seidenwalds. */
final class SilkMobClient {
	private SilkMobClient() {}

	/** Liest aus dem Wesen, was das Modell braucht. */
	interface Reader<T> {
		void read(T entity, SilkMobModels.State state, float partial);
	}

	static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	static void init() {
		register(SilkMobs.SILKWORM, "silkworm", SilkMobLayers::silkworm, SilkMobModels.Worm::new, 0.55F, false, 2, (Silkworm e, SilkMobModels.State s, float p) -> {
			s.main = Mth.lerp(p, e.oWrap, e.wrap);
			s.flag = e.isSilky();
		});
		register(SilkMobs.MOON_MOTH, "moon_moth", SilkMobLayers::moon_moth, SilkMobModels.Moth::new, 0.35F, false, 1, (MoonMoth e, SilkMobModels.State s, float p) -> s.main = Mth.lerp(p, e.oCalm, e.calm));
		register(SilkMobs.BALL_BEETLE, "ball_beetle", SilkMobLayers::ball_beetle, SilkMobModels.Beetle::new, 0.6F, false, 2, (BallBeetle e, SilkMobModels.State s, float p) -> {
			s.main = Mth.lerp(p, e.oSize, e.size);
			s.extra = Mth.lerp(p, e.oRoll, e.roll);
		});
		register(SilkMobs.LIGHT_EATER, "light_eater", SilkMobLayers::light_eater, SilkMobModels.Eater::new, 0.5F, true, 2, (LightEater e, SilkMobModels.State s, float p) -> s.main = Mth.lerp(p, e.oGape, e.gape));
		register(SilkMobs.SILK_SPINNER, "silk_spinner", SilkMobLayers::silk_spinner, SilkMobModels.Spinner::new, 0.5F, true, 24, (SilkSpinner e, SilkMobModels.State s, float p) -> {
			s.main = Mth.lerp(p, e.oFlip, e.flip);
			s.extra = e.thread();
			s.flag = e.mode() == SilkSpinner.WARN;
		});
		register(SilkMobs.EMPTY_HUSK, "empty_husk", SilkMobLayers::empty_husk, SilkMobModels.Husk::new, 0.6F, false, 2, (EmptyHusk e, SilkMobModels.State s, float p) -> {
			s.main = Mth.lerp(p, e.oOpen, e.open);
			s.extra = Mth.lerp(p, e.oThrust, e.thrust);
		});
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, SilkMobs.SHROUDED_ENDERMAN, SilkEndermanRenderer.provider());
		Registry.register(BuiltInClientRegistries.BLOCK_ENTITY_RENDERER, Ids.of("drained_lamp"), SilkMobLampRenderer.PROVIDER);
	}

	private static <T extends Mob> void register(EntityType<T> type, String name, Supplier<LayerDefinition> make, Function<ModelPart, EntityModel<SilkMobModels.State>> model, float shadow,
		boolean glow, float reach, Reader<T> reader) {
		ModelLayerLocation layer = layer(name, make);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, c -> new Simple<>(c, model.apply(c.bakeLayer(layer)), name, shadow, glow, reach, reader));
	}

	private static class Simple<T extends Mob> extends MobRenderer<T, SilkMobModels.State, EntityModel<SilkMobModels.State>> {
		private final Identifier texture;
		private final Reader<T> reader;
		private final float reach;

		Simple(EntityRendererProvider.Context c, EntityModel<SilkMobModels.State> model, String name, float shadow, boolean glow, float reach, Reader<T> reader) {
			super(c, model, shadow);
			this.texture = MonsterClient.tex("silkwood/" + name);
			this.reader = reader;
			this.reach = reach;
			if (!glow) return;
			RenderType type = RenderTypes.eyes(MonsterClient.tex("silkwood/" + name + "_glow"));
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public void submit(PoseStack pose, SubmitNodeCollector out, int light, SilkMobModels.State state, float yRot, float xRot) {
					if (state.deathTime <= 0) super.submit(pose, out, light, state, yRot, xRot);
				}

				@Override
				public RenderType renderType() {
					return type;
				}
			});
		}

		@Override
		public Identifier getTextureLocation(SilkMobModels.State state) {
			return this.texture;
		}

		@Override
		public SilkMobModels.State createRenderState() {
			return new SilkMobModels.State();
		}

		@Override
		public void extractRenderState(T e, SilkMobModels.State s, float partial) {
			super.extractRenderState(e, s, partial);
			this.reader.read(e, s, partial);
		}

		@Override
		protected void scale(SilkMobModels.State state, PoseStack pose) {
			if (state.isBaby) pose.scale(0.55F, 0.55F, 0.55F);
		}

		/** Flügel, Kugel, Lanze und Faden ragen über die Trefferbox hinaus. */
		@Override
		protected AABB getBoundingBoxForCulling(T e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(Math.min(this.reach, 2)).expandTowards(0, this.reach, 0);
		}
	}
}
