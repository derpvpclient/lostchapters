package de.derpvpclient.lostchapters.client.prehistoric;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.prehistoric.PrehistoricModels.State;
import de.derpvpclient.lostchapters.entity.Dragonfly;
import de.derpvpclient.lostchapters.prehistoric.PrehistoricAnimal;
import de.derpvpclient.lostchapters.prehistoric.PrehistoricSetup;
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
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/** Darstellung der Urzeittiere. Ein neues Tier = eine Zeile hier, dazu Modell und Textur. */
public final class PrehistoricClient {
	private PrehistoricClient() {}

	public static void init() {
		animal(PrehistoricSetup.BRACHIOSAURUS, "brachiosaurus", PrehistoricModels.BrachiosaurusModel::createBodyLayer, PrehistoricModels.BrachiosaurusModel::new, 1.6F, 0.35F);
		animal(PrehistoricSetup.TRICERATOPS, "triceratops", PrehistoricModels.TriceratopsModel::createBodyLayer, PrehistoricModels.TriceratopsModel::new, 0.9F, 0.45F);
		animal(PrehistoricSetup.RAPTOR, "raptor", PrehistoricModels.RaptorModel::createBodyLayer, PrehistoricModels.RaptorModel::new, 0.45F, 0.5F);
		animal(PrehistoricSetup.GIANT_MILLIPEDE, "giant_millipede", PrehistoricModels.GiantMillipedeModel::createBodyLayer, PrehistoricModels.GiantMillipedeModel::new, 0.5F, 0.5F);
		animal(PrehistoricSetup.MEGANEURA, "meganeura", PrehistoricModels.MeganeuraModel::createBodyLayer, PrehistoricModels.MeganeuraModel::new, 0.3F, 1.0F);
	}

	private static <T extends Mob> void animal(EntityType<T> type, String name, Supplier<LayerDefinition> mesh, Function<ModelPart, EntityModel<State>> model, float shadow, float babyScale) {
		ModelLayerLocation layer = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(layer, mesh::get);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, c -> new Renderer<>(c, model.apply(c.bakeLayer(layer)), name, shadow, babyScale));
	}

	private static class Renderer<T extends Mob> extends MobRenderer<T, State, EntityModel<State>> {
		private final Identifier texture;
		private final float babyScale;

		Renderer(EntityRendererProvider.Context context, EntityModel<State> model, String name, float shadow, float babyScale) {
			super(context, model, shadow);
			this.texture = Ids.of("textures/entity/" + name + ".png");
			this.babyScale = babyScale;
		}

		@Override
		public Identifier getTextureLocation(State state) {
			return this.texture;
		}

		@Override
		public State createRenderState() {
			return new State();
		}

		@Override
		public void extractRenderState(T entity, State state, float partialTicks) {
			super.extractRenderState(entity, state, partialTicks);
			if (entity instanceof PrehistoricAnimal animal) {
				state.action = animal.action();
				state.actionTime = animal.tickCount - animal.actionStart + partialTicks;
			}
			if (entity instanceof Dragonfly dragonfly) state.perched = dragonfly.isPerched();
		}

		@Override
		protected void scale(State state, PoseStack poseStack) {
			if (state.isBaby) poseStack.scale(this.babyScale, this.babyScale, this.babyScale);
		}
	}
}
