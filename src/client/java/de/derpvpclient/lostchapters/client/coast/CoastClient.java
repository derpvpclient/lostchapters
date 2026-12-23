package de.derpvpclient.lostchapters.client.coast;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.coast.CoastEntities;
import de.derpvpclient.lostchapters.coast.entity.StormWarden;
import de.derpvpclient.lostchapters.coast.entity.BrentGoose;
import de.derpvpclient.lostchapters.coast.entity.CoastBird;
import de.derpvpclient.lostchapters.coast.entity.Gull;
import de.derpvpclient.lostchapters.coast.entity.HermitCrab;
import de.derpvpclient.lostchapters.coast.entity.LanternMan;
import de.derpvpclient.lostchapters.coast.entity.Oystercatcher;
import de.derpvpclient.lostchapters.coast.entity.Seal;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

/** Client-Teil von Kapitel 2: Modelle und Renderer der Küstentiere. Wird aus LostChaptersClient aufgerufen. */
public final class CoastClient {
	private CoastClient() {}

	public static final ModelLayerLocation SEAL = layer("seal");
	public static final ModelLayerLocation OYSTERCATCHER = layer("oystercatcher");
	public static final ModelLayerLocation BRENT_GOOSE = layer("brent_goose");
	public static final ModelLayerLocation GULL = layer("gull");
	public static final ModelLayerLocation STORM_WARDEN = layer("storm_warden");
	public static final ModelLayerLocation HERMIT_CRAB = layer("hermit_crab");
	public static final ModelLayerLocation LANTERN_MAN = layer("lantern_man");
	public static final ModelLayerLocation FIRE_JELLYFISH = layer("fire_jellyfish");
	public static final ModelLayerLocation TIDAL_EEL = layer("tidal_eel");
	public static final ModelLayerLocation SEAHORSE = layer("seahorse");
	public static final ModelLayerLocation PLAICE = layer("plaice");

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(Ids.of(name), "main");
	}

	public static void init() {
		// Bossleiste des Sturmwächters: eigenes Paket, das immer an ist und sich nicht abschalten lässt.
		net.fabricmc.fabric.api.resource.v1.ResourceLoader.registerBuiltinPack(Ids.of("storm_warden_bar"),
			net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer("lostchapters").orElseThrow(),
			net.minecraft.network.chat.Component.literal("Lost Chapters: Bossleiste"), net.fabricmc.fabric.api.resource.v1.pack.PackActivationType.ALWAYS_ENABLED);
		ModelLayerRegistry.registerModelLayer(SEAL, SealModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(OYSTERCATCHER, OystercatcherModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(BRENT_GOOSE, BrentGooseModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(GULL, GullModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(STORM_WARDEN, StormWardenModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.STORM_WARDEN, StormWardenRenderer::new);
		ModelLayerRegistry.registerModelLayer(HERMIT_CRAB, HermitCrabModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(LANTERN_MAN, LanternManModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(FIRE_JELLYFISH, TideMobModels.Jellyfish::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(TIDAL_EEL, TideMobModels.Eel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(SEAHORSE, TideMobModels.Seahorse::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(PLAICE, TideMobModels.Plaice::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.PLAICE,
			c -> new SimpleRenderer<>(c, new TideMobModels.Plaice(c.bakeLayer(PLAICE)), "plaice", 0.3F, -1));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.PIKE,
			c -> new SimpleRenderer<>(c, new net.minecraft.client.model.animal.fish.CodModel(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.COD)), "pike", 0.3F, -1));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.CARP,
			c -> new SimpleRenderer<>(c, new net.minecraft.client.model.animal.fish.CodModel(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.COD)), "carp", 0.3F, -1));
		// Hering: Körperbau wie der Vanilla-Kabeljau, nur schlanker gefärbt.
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.HERRING,
			c -> new SimpleRenderer<>(c, new net.minecraft.client.model.animal.fish.CodModel(c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.COD)), "herring", 0.25F, -1));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.FIRE_JELLYFISH,
			c -> new SimpleRenderer<>(c, new TideMobModels.Jellyfish(c.bakeLayer(FIRE_JELLYFISH)), "fire_jellyfish", 0.3F, 12));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.TIDAL_EEL,
			c -> new SimpleRenderer<>(c, new TideMobModels.Eel(c.bakeLayer(TIDAL_EEL)), "tidal_eel", 0.3F, -1));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.SEAHORSE,
			c -> new SimpleRenderer<>(c, new TideMobModels.Seahorse(c.bakeLayer(SEAHORSE)), "seahorse", 0.15F, -1));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.SEAL, SealRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.SEAT, net.minecraft.client.renderer.entity.NoopRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.GULL,
			c -> new BirdRenderer<Gull>(c, new GullModel(c.bakeLayer(GULL)), "gull", 0.25F));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.HERMIT_CRAB, HermitCrabRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.LANTERN_MAN, LanternManRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.OYSTERCATCHER,
			c -> new BirdRenderer<Oystercatcher>(c, new OystercatcherModel(c.bakeLayer(OYSTERCATCHER)), "oystercatcher", 0.25F));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.BRENT_GOOSE,
			c -> new BirdRenderer<BrentGoose>(c, new BrentGooseModel(c.bakeLayer(BRENT_GOOSE)), "brent_goose", 0.35F));
	}

	/** Renderer ohne eigenen Zustand. glow >= 0 lässt das Tier mit diesem Mindestlicht leuchten (Feuerqualle). */
	public static class SimpleRenderer<T extends net.minecraft.world.entity.Mob> extends MobRenderer<T, net.minecraft.client.renderer.entity.state.LivingEntityRenderState, EntityModel<net.minecraft.client.renderer.entity.state.LivingEntityRenderState>> {
		private final Identifier texture;
		private final int glow;

		public SimpleRenderer(EntityRendererProvider.Context context, EntityModel<net.minecraft.client.renderer.entity.state.LivingEntityRenderState> model, String name, float shadow, int glow) {
			super(context, model, shadow);
			this.texture = Ids.of("textures/entity/" + name + ".png");
			this.glow = glow;
		}

		@Override
		public Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.LivingEntityRenderState state) {
			return this.texture;
		}

		@Override
		public net.minecraft.client.renderer.entity.state.LivingEntityRenderState createRenderState() {
			return new net.minecraft.client.renderer.entity.state.LivingEntityRenderState();
		}

		@Override
		protected int getBlockLightLevel(T entity, net.minecraft.core.BlockPos pos) {
			return Math.max(this.glow, super.getBlockLightLevel(entity, pos));
		}
	}

	public static class BirdRenderer<T extends CoastBird> extends MobRenderer<T, CoastBirdState, EntityModel<CoastBirdState>> {
		private final Identifier texture;

		public BirdRenderer(EntityRendererProvider.Context context, EntityModel<CoastBirdState> model, String name, float shadow) {
			super(context, model, shadow);
			this.texture = Ids.of("textures/entity/" + name + ".png");
		}

		@Override
		public Identifier getTextureLocation(CoastBirdState state) {
			return this.texture;
		}

		@Override
		public CoastBirdState createRenderState() {
			return new CoastBirdState();
		}

		@Override
		public void extractRenderState(T entity, CoastBirdState state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.flap = Mth.lerp(partialTicks, entity.oFlap, entity.flap);
			state.flapSpeed = Mth.lerp(partialTicks, entity.oFlapSpeed, entity.flapSpeed);
			state.probing = entity instanceof Oystercatcher o && o.probeTicks > 0;
			state.inWater = entity.isInWater();
		}

		@Override
		protected void scale(CoastBirdState state, PoseStack poseStack) {
			if (state.isBaby) poseStack.scale(0.5F, 0.5F, 0.5F);
		}
	}

	static class SealRenderer extends MobRenderer<Seal, SealModel.State, SealModel> {
		private static final Identifier TEXTURE = Ids.of("textures/entity/seal.png");

		SealRenderer(EntityRendererProvider.Context context) {
			super(context, new SealModel(context.bakeLayer(SEAL)), 0.6F);
		}

		@Override
		public Identifier getTextureLocation(SealModel.State state) {
			return TEXTURE;
		}

		@Override
		public SealModel.State createRenderState() {
			return new SealModel.State();
		}

		@Override
		public void extractRenderState(Seal entity, SealModel.State state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.inWater = entity.isInWater();
		}

		@Override
		protected void scale(SealModel.State state, PoseStack poseStack) {
			if (state.isBaby) poseStack.scale(0.5F, 0.5F, 0.5F);
		}
	}

	public static class HermitCrabRenderer extends MobRenderer<HermitCrab, HermitCrabModel.State, HermitCrabModel> {
		private final Identifier texture;

		HermitCrabRenderer(EntityRendererProvider.Context context) {
			this(context, "hermit_crab");
		}

		public HermitCrabRenderer(EntityRendererProvider.Context context, String name) {
			super(context, new HermitCrabModel(context.bakeLayer(HERMIT_CRAB)), 0.3F);
			this.texture = Ids.of("textures/entity/" + name + ".png");
		}

		@Override
		public Identifier getTextureLocation(HermitCrabModel.State state) {
			return this.texture;
		}

		@Override
		public HermitCrabModel.State createRenderState() {
			return new HermitCrabModel.State();
		}

		@Override
		public void extractRenderState(HermitCrab entity, HermitCrabModel.State state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.hiding = entity.hideTicks > 0;
		}

		@Override
		protected void scale(HermitCrabModel.State state, PoseStack poseStack) {
			if (state.isBaby) poseStack.scale(0.5F, 0.5F, 0.5F);
		}
	}

	/** Laternenmann: Laterne leuchtet, solange sie brennt; ist sie aus, glühen nur noch seine Augen. */
	static class LanternManRenderer extends MobRenderer<LanternMan, LanternManModel.State, LanternManModel> {
		private static final Identifier TEXTURE = Ids.of("textures/entity/lantern_man.png");
		private static final net.minecraft.client.renderer.rendertype.RenderType LANTERN_GLOW =
			net.minecraft.client.renderer.rendertype.RenderTypes.eyes(Ids.of("textures/entity/lantern_man_lantern.png"));
		private static final net.minecraft.client.renderer.rendertype.RenderType EYES_GLOW =
			net.minecraft.client.renderer.rendertype.RenderTypes.eyes(Ids.of("textures/entity/lantern_man_eyes.png"));

		LanternManRenderer(EntityRendererProvider.Context context) {
			super(context, new LanternManModel(context.bakeLayer(LANTERN_MAN)), 0.5F);
			this.addLayer(new net.minecraft.client.renderer.entity.layers.RenderLayer<>(this) {
				@Override
				public void submit(PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector collector, int light, LanternManModel.State state,
					float yRot, float xRot) {
					collector.order(1).submitModel(this.getParentModel(), state, poseStack, state.lit ? LANTERN_GLOW : EYES_GLOW, light,
						net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, state.outlineColor);
				}
			});
		}

		@Override
		public Identifier getTextureLocation(LanternManModel.State state) {
			return TEXTURE;
		}

		@Override
		public LanternManModel.State createRenderState() {
			return new LanternManModel.State();
		}

		@Override
		public void extractRenderState(LanternMan entity, LanternManModel.State state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.lit = entity.isLit();
		}

		/** Größer als ein Spieler: über zwei Blöcke hoch. */
		@Override
		protected void scale(LanternManModel.State state, PoseStack poseStack) {
			poseStack.scale(1.25F, 1.25F, 1.25F);
		}

		@Override
		protected int getBlockLightLevel(LanternMan entity, net.minecraft.core.BlockPos pos) {
			return entity.isLit() ? 15 : super.getBlockLightLevel(entity, pos);
		}
	}
	/** Der Sturmwächter der Tiefe: doppelt so groß wie sein Modell, mit leuchtenden Gischt-Augen. */
	static class StormWardenRenderer extends MobRenderer<StormWarden, StormWardenModel.State, StormWardenModel> {
		private static final Identifier TEXTURE = Ids.of("textures/entity/storm_warden.png");
		private static final net.minecraft.client.renderer.rendertype.RenderType EYES =
			net.minecraft.client.renderer.rendertype.RenderTypes.eyes(Ids.of("textures/entity/storm_warden_eyes.png"));

		StormWardenRenderer(EntityRendererProvider.Context context) {
			super(context, new StormWardenModel(context.bakeLayer(STORM_WARDEN)), 1.4F);
			this.addLayer(new net.minecraft.client.renderer.entity.layers.EyesLayer<>(this) {
				@Override
				public net.minecraft.client.renderer.rendertype.RenderType renderType() {
					return EYES;
				}
			});
		}

		@Override
		public Identifier getTextureLocation(StormWardenModel.State state) {
			return TEXTURE;
		}

		@Override
		public StormWardenModel.State createRenderState() {
			return new StormWardenModel.State();
		}

		@Override
		public void extractRenderState(StormWarden entity, StormWardenModel.State state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.pose = entity.bossPose;
			state.poseTime = de.derpvpclient.lostchapters.client.render.BossPoses.time(entity, partialTicks);
			state.anchorOut = entity.anchorOut > 0;
		}

		@Override
		protected void scale(StormWardenModel.State state, PoseStack poseStack) {
			poseStack.scale(2.0F, 2.0F, 2.0F);
		}
	}
}
