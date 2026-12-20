package de.derpvpclient.lostchapters.client.coast;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.coast.CoastEntities;
import de.derpvpclient.lostchapters.coast.entity.BrentGoose;
import de.derpvpclient.lostchapters.coast.entity.CoastBird;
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

	private static ModelLayerLocation layer(String name) {
		return new ModelLayerLocation(Ids.of(name), "main");
	}

	public static void init() {
		ModelLayerRegistry.registerModelLayer(SEAL, SealModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(OYSTERCATCHER, OystercatcherModel::createBodyLayer);
		ModelLayerRegistry.registerModelLayer(BRENT_GOOSE, BrentGooseModel::createBodyLayer);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.SEAL, SealRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.OYSTERCATCHER,
			c -> new BirdRenderer<Oystercatcher>(c, new OystercatcherModel(c.bakeLayer(OYSTERCATCHER)), "oystercatcher", 0.25F));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, CoastEntities.BRENT_GOOSE,
			c -> new BirdRenderer<BrentGoose>(c, new BrentGooseModel(c.bakeLayer(BRENT_GOOSE)), "brent_goose", 0.35F));
	}

	static class BirdRenderer<T extends CoastBird> extends MobRenderer<T, CoastBirdState, EntityModel<CoastBirdState>> {
		private final Identifier texture;

		BirdRenderer(EntityRendererProvider.Context context, EntityModel<CoastBirdState> model, String name, float shadow) {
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

}
