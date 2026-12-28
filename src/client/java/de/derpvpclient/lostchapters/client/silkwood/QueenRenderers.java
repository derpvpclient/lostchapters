package de.derpvpclient.lostchapters.client.silkwood;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.silkwood.queen.NightMoth;
import de.derpvpclient.lostchapters.silkwood.queen.NightQueen;
import de.derpvpclient.lostchapters.silkwood.queen.QueenEntities;
import de.derpvpclient.lostchapters.silkwood.queen.SilkThread;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Renderer für die Königin der Nacht, ihre Falter und ihre Fäden. */
final class QueenRenderers {
	private QueenRenderers() {}

	private static final ModelLayerLocation QUEEN = layer("night_queen", QueenLayers::night_queen), MOTH = layer("night_moth", QueenLayers::night_moth);

	private static ModelLayerLocation layer(String name, Supplier<LayerDefinition> make) {
		ModelLayerLocation at = new ModelLayerLocation(Ids.of(name), "main");
		ModelLayerRegistry.registerModelLayer(at, make::get);
		return at;
	}

	static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, QueenEntities.NIGHT_QUEEN, Queen::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, QueenEntities.NIGHT_MOTH, c -> new Glowing<NightMoth>(c, new QueenModels.Moth(c.bakeLayer(MOTH)), "night_moth", 0.25F));
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, QueenEntities.SILK_THREAD, Thread::new);
	}

	/** Mob mit zweiter, leuchtender Textur. */
	private static class Glowing<T extends Mob> extends MobRenderer<T, QueenModels.State, EntityModel<QueenModels.State>> {
		private final Identifier texture;

		Glowing(EntityRendererProvider.Context c, EntityModel<QueenModels.State> model, String name, float shadow) {
			super(c, model, shadow);
			this.texture = MonsterClient.tex("silkwood/" + name);
			RenderType glow = RenderTypes.eyes(MonsterClient.tex("silkwood/" + name + "_glow"));
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public RenderType renderType() {
					return glow;
				}
			});
		}

		@Override
		public Identifier getTextureLocation(QueenModels.State state) {
			return this.texture;
		}

		@Override
		public QueenModels.State createRenderState() {
			return new QueenModels.State();
		}
	}

	private static class Queen extends Glowing<NightQueen> {
		Queen(EntityRendererProvider.Context c) {
			super(c, new QueenModels.Queen(c.bakeLayer(QUEEN)), "night_queen", 1.6F);
		}

		@Override
		public void extractRenderState(NightQueen e, QueenModels.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.action = e.state();
			s.time = e.clientTime + partial;
			s.flat = Mth.lerp(partial, e.oFlat, e.flat);
			s.fold = Mth.lerp(partial, e.oFold, e.fold);
			s.gaze = Mth.lerp(partial, e.oGaze, e.gaze);
			s.dark = Mth.lerp(partial, e.oDark, e.dark);
			s.bank = Mth.lerp(partial, e.oBank, e.bank);
			s.beat = Mth.lerp(partial, e.oBeat, e.beat);
		}

		/** In der letzten Phase verschwindet sie fast in der Nacht, nur die Augen leuchten. */
		@Override
		protected int getModelTint(QueenModels.State s) {
			int k = (int) (255 * (1 - s.dark * 0.8F));
			return 0xFF000000 | k << 16 | k << 8 | Math.min(255, k + (int) (s.dark * 26));
		}

		/** Im Dämmerlicht des Ends sähe man sonst kaum die Farben der Flügel. */
		@Override
		protected int getBlockLightLevel(NightQueen e, BlockPos pos) {
			return Math.max(super.getBlockLightLevel(e, pos), e.phase() == 3 ? 4 : 11);
		}

		@Override
		protected float getFlipDegrees() {
			return 0;
		}

		/** Dreizehn Blöcke Spannweite. */
		@Override
		protected AABB getBoundingBoxForCulling(NightQueen e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(7, 4, 7);
		}
	}

	private static class ThreadState extends EntityRenderState {
		Vec3 span = Vec3.ZERO;
		float grown;
	}

	private static class Thread extends EntityRenderer<SilkThread, ThreadState> {
		private static final RenderType SILK = RenderTypes.entityCutout(MonsterClient.tex("silkwood/silk_thread"));

		Thread(EntityRendererProvider.Context c) {
			super(c);
		}

		@Override
		public ThreadState createRenderState() {
			return new ThreadState();
		}

		@Override
		protected boolean affectedByCulling(SilkThread e) {
			return false;
		}

		@Override
		public void extractRenderState(SilkThread e, ThreadState s, float partial) {
			super.extractRenderState(e, s, partial);
			s.span = e.span();
			s.grown = Math.clamp((e.tickCount + partial - SilkThread.GLINT) / 4, 0.0F, 1.0F);
		}

		@Override
		public void submit(ThreadState s, PoseStack stack, SubmitNodeCollector out, CameraRenderState camera) {
			// Von beiden Enden wächst der Faden zur Mitte.
			if (s.grown > 0) out.submitCustomGeometry(stack, SILK, (pose, buffer) -> {
				strand(s, pose, buffer, Vec3.ZERO, s.span.scale(s.grown * 0.5));
				strand(s, pose, buffer, s.span, s.span.scale(1 - s.grown * 0.5));
			});
			super.submit(s, stack, out, camera);
		}

		/** Zwei gekreuzte Bänder. */
		private static void strand(ThreadState s, PoseStack.Pose pose, VertexConsumer b, Vec3 a, Vec3 c) {
			Vec3 dir = c.subtract(a).normalize(), side = dir.cross(new Vec3(0, 1, 0)).normalize().scale(0.05), up = new Vec3(0, 0.05, 0);
			float length = (float) a.distanceTo(c);
			for (Vec3 w : new Vec3[] {side.add(up), side.subtract(up)}) {
				vertex(pose, b, a.subtract(w), 0, 0);
				vertex(pose, b, a.add(w), 1, 0);
				vertex(pose, b, c.add(w), 1, length);
				vertex(pose, b, c.subtract(w), 0, length);
			}
		}

		private static void vertex(PoseStack.Pose pose, VertexConsumer b, Vec3 p, float u, float v) {
			b.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, 0, 1, 0);
		}
	}
}
