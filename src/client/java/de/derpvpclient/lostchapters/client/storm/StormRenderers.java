package de.derpvpclient.lostchapters.client.storm;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.storm.StormEntities;
import de.derpvpclient.lostchapters.storm.entity.BallLightning;
import de.derpvpclient.lostchapters.storm.entity.Marmot;
import de.derpvpclient.lostchapters.storm.entity.StormBison;
import de.derpvpclient.lostchapters.storm.entity.StormResearcher;
import de.derpvpclient.lostchapters.storm.entity.TempleGuard;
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
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

/** Renderer der Tiere, Gegner und des Forschers. */
final class StormRenderers {
	private StormRenderers() {}

	private static final ModelLayerLocation BISON = layer("storm_bison", StormModels.Bison::layer);
	private static final ModelLayerLocation MARMOT = layer("marmot", StormModels.MarmotModel::layer);
	private static final ModelLayerLocation BALL = layer("ball_lightning", StormModels.Ball::layer);
	private static final ModelLayerLocation GUARD = layer("temple_guard", StormModels.Guard::layer);
	private static final ModelLayerLocation RESEARCHER = layer("storm_researcher", StormModels.Researcher::layer);

	static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, StormEntities.BISON, BisonRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, StormEntities.MARMOT, MarmotRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, StormEntities.BALL_LIGHTNING, BallRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, StormEntities.TEMPLE_GUARD, GuardRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, StormEntities.RESEARCHER, ResearcherRenderer::new);
		MonsterClient.skeleton(StormEntities.STORM_SKELETON, "storm_skeleton");
		MonsterClient.creeper(StormEntities.STORM_CREEPER, "storm_creeper");
		MonsterClient.spider(StormEntities.STORM_SPIDER, "storm_spider");
		Identifier zombie = MonsterClient.tex("storm_zombie");
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, StormEntities.STORM_ZOMBIE, c -> new ZombieRenderer(c) {
			@Override
			public Identifier getTextureLocation(ZombieRenderState state) {
				return zombie;
			}
		});
	}

	private abstract static class Simple<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<S>> extends MobRenderer<T, S, M> {
		private final Identifier texture;

		Simple(EntityRendererProvider.Context c, M model, String texture, float shadow) {
			super(c, model, shadow);
			this.texture = MonsterClient.tex(texture);
		}

		@Override
		public Identifier getTextureLocation(S state) {
			return this.texture;
		}

		@Override
		protected void scale(S state, PoseStack pose) {
			if (state.isBaby) pose.scale(0.5F, 0.5F, 0.5F);
		}
	}

	private static class BisonRenderer extends Simple<StormBison, StormModels.Bison.State, StormModels.Bison> {
		private static final RenderType GLOW = RenderTypes.eyes(MonsterClient.tex("storm_bison_charged"));

		BisonRenderer(EntityRendererProvider.Context c) {
			super(c, new StormModels.Bison(c.bakeLayer(BISON)), "storm_bison", 0.9F);
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public void submit(PoseStack pose, SubmitNodeCollector out, int light, StormModels.Bison.State state, float yRot, float xRot) {
					if (state.charged) super.submit(pose, out, light, state, yRot, xRot);
				}

				@Override
				public RenderType renderType() {
					return GLOW;
				}
			});
		}

		@Override
		public StormModels.Bison.State createRenderState() {
			return new StormModels.Bison.State();
		}

		@Override
		public void extractRenderState(StormBison e, StormModels.Bison.State s, float partial) {
			super.extractRenderState(e, s, partial);
			float lie = Mth.lerp(partial, e.oLieAmount, e.lieAmount);
			s.lie = lie * lie * (3 - 2 * lie);
			s.charged = e.isCharged();
		}
	}

	private static class MarmotRenderer extends Simple<Marmot, StormModels.MarmotModel.State, StormModels.MarmotModel> {
		MarmotRenderer(EntityRendererProvider.Context c) {
			super(c, new StormModels.MarmotModel(c.bakeLayer(MARMOT)), "marmot", 0.3F);
		}

		@Override
		public StormModels.MarmotModel.State createRenderState() {
			return new StormModels.MarmotModel.State();
		}

		@Override
		public void extractRenderState(Marmot e, StormModels.MarmotModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.guard = Mth.lerp(partial, e.oGuard, e.guard);
			s.sink = Mth.lerp(partial, e.oSink, e.sink);
		}

		@Override
		protected float getShadowRadius(StormModels.MarmotModel.State s) {
			return super.getShadowRadius(s) * (1 - s.sink);
		}
	}

	private static class BallRenderer extends Simple<BallLightning, LivingEntityRenderState, StormModels.Ball> {
		BallRenderer(EntityRendererProvider.Context c) {
			super(c, new StormModels.Ball(c.bakeLayer(BALL)), "ball_lightning", 0.0F);
		}

		@Override
		public LivingEntityRenderState createRenderState() {
			return new LivingEntityRenderState();
		}

		@Override
		protected int getBlockLightLevel(BallLightning e, BlockPos pos) {
			return 15;
		}
	}

	private static class GuardRenderer extends Simple<TempleGuard, StormModels.Guard.State, StormModels.Guard> {
		GuardRenderer(EntityRendererProvider.Context c) {
			super(c, new StormModels.Guard(c.bakeLayer(GUARD)), "temple_guard", 0.6F);
		}

		@Override
		public StormModels.Guard.State createRenderState() {
			return new StormModels.Guard.State();
		}

		@Override
		public void extractRenderState(TempleGuard e, StormModels.Guard.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.act = Math.min(1, (e.animTicks + partial) / 12.0F);
			s.strike = e.animStrike;
		}
	}

	private static class ResearcherRenderer extends Simple<StormResearcher, LivingEntityRenderState, StormModels.Researcher> {
		ResearcherRenderer(EntityRendererProvider.Context c) {
			super(c, new StormModels.Researcher(c.bakeLayer(RESEARCHER)), "storm_researcher", 0.5F);
		}

		@Override
		public LivingEntityRenderState createRenderState() {
			return new LivingEntityRenderState();
		}

		@Override
		protected void scale(LivingEntityRenderState s, PoseStack pose) {
			pose.scale(0.9375F, 0.9375F, 0.9375F);
		}
	}
}
