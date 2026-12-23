package de.derpvpclient.lostchapters.client.shroom;

import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.shroom.ShroomMobs;
import de.derpvpclient.lostchapters.shroom.entity.Mushling;
import de.derpvpclient.lostchapters.shroom.entity.Phased;
import java.util.Arrays;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/** Darstellung der Pilzwesen. Ein Renderer für alle, die Modelle stehen in ShroomModels. */
public final class ShroomClient {
	private ShroomClient() {}

	public static void init() {
		register(ShroomMobs.MUSHLING, "mushling", 0.4F, ShroomModels.Mushling::createBodyLayer, ShroomModels.Mushling::new, 0,
			Arrays.stream(Mushling.JOBS).flatMap(job -> Arrays.stream(Mushling.LOOKS).map(l -> "mushling_" + job + "_" + l)).toArray(String[]::new));
		register(ShroomMobs.PUFFROLLER, "puffroller", 0.5F, ShroomModels.Puffroller::createBodyLayer, ShroomModels.Puffroller::new, 0, "puffroller");
		register(ShroomMobs.MOREL_LURKER, "morel_lurker", 0.4F, ShroomModels.MorelLurker::createBodyLayer, ShroomModels.MorelLurker::new, 0, "morel_lurker");
		register(ShroomMobs.VEILCAP, "veilcap", 0.3F, ShroomModels.Veilcap::createBodyLayer, ShroomModels.Veilcap::new, 11, "veilcap");
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ShroomMobs.SPORE_POUCH_PROJECTILE, ThrownItemRenderer::new);
	}

	private static <T extends Mob & Phased> void register(EntityType<T> type, String name, float shadow, Supplier<LayerDefinition> layer,
		Function<ModelPart, EntityModel<State>> model, int glow, String... textures) {
		ModelLayerLocation location = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(location, layer::get);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, c -> new Renderer<>(c, model.apply(c.bakeLayer(location)), shadow, glow, textures));
	}

	public static class State extends LivingEntityRenderState {
		public int phase;
		public int look;
		public float pose;
	}

	private static class Renderer<T extends Mob & Phased> extends MobRenderer<T, State, EntityModel<State>> {
		private final Identifier[] textures;
		private final int glow;

		Renderer(EntityRendererProvider.Context context, EntityModel<State> model, float shadow, int glow, String... textures) {
			super(context, model, shadow);
			this.glow = glow;
			this.textures = Arrays.stream(textures).map(t -> Ids.of("textures/entity/" + t + ".png")).toArray(Identifier[]::new);
		}

		@Override
		public Identifier getTextureLocation(State state) {
			return this.textures[state.look];
		}

		@Override
		public State createRenderState() {
			return new State();
		}

		@Override
		public void extractRenderState(T entity, State state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			state.phase = entity.phase();
			state.look = entity.look();
			state.pose = entity.pose(partialTicks);
		}

		@Override
		protected int getBlockLightLevel(T entity, BlockPos pos) {
			return Math.max(this.glow, super.getBlockLightLevel(entity, pos));
		}
	}
}
