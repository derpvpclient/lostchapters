package de.derpvpclient.lostchapters.client.deadsea;

import com.mojang.blaze3d.vertex.PoseStack;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.deadsea.DeadSeaEntities;
import de.derpvpclient.lostchapters.deadsea.entity.Ammonite;
import de.derpvpclient.lostchapters.deadsea.entity.PickledPiglin;
import de.derpvpclient.lostchapters.deadsea.entity.ReefMoray;
import de.derpvpclient.lostchapters.deadsea.entity.SaltRay;
import de.derpvpclient.lostchapters.deadsea.entity.Saltling;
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
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/** Renderer der Tiere und Gegner des Nether-Updates. */
final class DeadSeaRenderers {
	private DeadSeaRenderers() {}

	/** Liest aus dem Wesen, was das Modell braucht. */
	interface Reader<T> {
		void read(T entity, DeadSeaModels.State state, float partial);
	}

	static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	static void init() {
		register(DeadSeaEntities.SALT_RAY, "salt_ray", DeadSeaLayers::salt_ray, DeadSeaModels.Ray::new, 0.8F, false, (SaltRay e, DeadSeaModels.State s, float p) -> {});
		register(DeadSeaEntities.AMMONITE, "ammonite", DeadSeaLayers::ammonite, DeadSeaModels.AmmoniteModel::new, 0.5F, false,
			(Ammonite e, DeadSeaModels.State s, float p) -> s.main = Mth.lerp(p, e.oHide, e.hide));
		register(DeadSeaEntities.SALTLING, "saltling", DeadSeaLayers::saltling, DeadSeaModels.SaltlingModel::new, 0.45F, true, (Saltling e, DeadSeaModels.State s, float p) -> {
			s.main = Mth.lerp(p, e.oRise, e.rise);
			s.glow = s.main > 0.3F;
		});
		register(DeadSeaEntities.PICKLED_PIGLIN, "pickled_piglin", DeadSeaLayers::pickled_piglin, DeadSeaModels.PiglinModel::new, 0.5F, false,
			(PickledPiglin e, DeadSeaModels.State s, float p) -> s.main = Mth.lerp(p, e.oThaw, e.thaw));
		register(DeadSeaEntities.REEF_MORAY, "reef_moray", DeadSeaLayers::reef_moray, DeadSeaModels.MorayModel::new, 0.0F, true, (ReefMoray e, DeadSeaModels.State s, float p) -> {
			s.main = Mth.lerp(p, e.oOut, e.out);
			s.strike = Mth.lerp(p, e.oSnap, e.snap);
			s.glow = e.eyesGlow();
		});
		MonsterClient.skeleton(DeadSeaEntities.FISHBONE_SKELETON, "deadsea/fishbone_skeleton");
	}

	private static <T extends Mob> void register(EntityType<T> type, String name, Supplier<LayerDefinition> make, Function<ModelPart, EntityModel<DeadSeaModels.State>> model, float shadow,
		boolean glow, Reader<T> reader) {
		ModelLayerLocation layer = layer(name, make);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, type, c -> new Simple<>(c, model.apply(c.bakeLayer(layer)), name, shadow, glow, reader));
	}

	private static class Simple<T extends Mob> extends MobRenderer<T, DeadSeaModels.State, EntityModel<DeadSeaModels.State>> {
		private final Identifier texture;
		private final Reader<T> reader;

		Simple(EntityRendererProvider.Context c, EntityModel<DeadSeaModels.State> model, String name, float shadow, boolean glow, Reader<T> reader) {
			super(c, model, shadow);
			this.texture = MonsterClient.tex("deadsea/" + name);
			this.reader = reader;
			if (!glow) return;
			RenderType type = RenderTypes.eyes(MonsterClient.tex("deadsea/" + name + "_glow"));
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public void submit(PoseStack pose, SubmitNodeCollector out, int light, DeadSeaModels.State state, float yRot, float xRot) {
					if (state.glow) super.submit(pose, out, light, state, yRot, xRot);
				}

				@Override
				public RenderType renderType() {
					return type;
				}
			});
		}

		@Override
		public Identifier getTextureLocation(DeadSeaModels.State state) {
			return this.texture;
		}

		@Override
		public DeadSeaModels.State createRenderState() {
			return new DeadSeaModels.State();
		}

		@Override
		public void extractRenderState(T e, DeadSeaModels.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.strike = e.getSwingAnimation(partial);
			this.reader.read(e, s, partial);
		}

		@Override
		protected void scale(DeadSeaModels.State state, PoseStack pose) {
			if (state.isBaby) pose.scale(0.5F, 0.5F, 0.5F);
		}

		/** Flügel, Schwanz und Hals ragen über die Trefferbox hinaus. */
		@Override
		protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(T e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(2);
		}
	}
}
