package de.derpvpclient.lostchapters.client.storm;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.storm.StormEntities;
import de.derpvpclient.lostchapters.storm.StormItems;
import de.derpvpclient.lostchapters.storm.entity.StormEffect;
import de.derpvpclient.lostchapters.storm.entity.ThrownWedge;
import de.derpvpclient.lostchapters.storm.entity.ThunderGod;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Renderer für den Donnergott, seine Blitze und den geworfenen Donnerkeil. */
final class StormEffects {
	private StormEffects() {}

	private static final ModelLayerLocation GOD = StormRenderers.layer("thunder_god", ThunderGodModel::layer);

	static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, StormEntities.THUNDER_GOD, GodRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, StormEntities.EFFECT, EffectRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, StormEntities.THROWN_WEDGE, WedgeRenderer::new);
	}

	private static class GodRenderer extends MobRenderer<ThunderGod, ThunderGodModel.State, ThunderGodModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("thunder_god");
		private static final RenderType GLOW = RenderTypes.eyes(MonsterClient.tex("thunder_god_glow"));

		GodRenderer(EntityRendererProvider.Context c) {
			super(c, new ThunderGodModel(c.bakeLayer(GOD)), 1.6F);
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public RenderType renderType() {
					return GLOW;
				}
			});
		}

		@Override
		public Identifier getTextureLocation(ThunderGodModel.State state) {
			return TEXTURE;
		}

		@Override
		public ThunderGodModel.State createRenderState() {
			return new ThunderGodModel.State();
		}

		@Override
		public void extractRenderState(ThunderGod e, ThunderGodModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.phase = e.phase();
			s.attack = e.clientAttack;
			s.time = e.clientTime + partial;
			s.stun = Mth.lerp(partial, e.oStunAmount, e.stunAmount);
			for (int i = 0; i < 4; i++) s.broken[i] = e.isBroken(i);
		}

		@Override
		protected void scale(ThunderGodModel.State state, PoseStack pose) {
			pose.scale(2.0F, 2.0F, 2.0F);
		}

		/** Trommelbogen und Schlägel ragen weit über die Trefferbox hinaus. */
		@Override
		protected net.minecraft.world.phys.AABB getBoundingBoxForCulling(ThunderGod e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(3);
		}
	}

	private static class EffectState extends EntityRenderState {
		StormEffect.Kind kind = StormEffect.Kind.RING;
		Vec3 end = Vec3.ZERO;
		float size;
		int seed;
	}

	private static class EffectRenderer extends EntityRenderer<StormEffect, EffectState> {
		EffectRenderer(EntityRendererProvider.Context c) {
			super(c);
		}

		@Override
		public EffectState createRenderState() {
			return new EffectState();
		}

		@Override
		public void extractRenderState(StormEffect e, EffectState s, float partial) {
			super.extractRenderState(e, s, partial);
			s.kind = e.kind();
			s.end = e.end();
			s.size = e.size();
			s.seed = e.getId();
		}

		@Override
		protected boolean affectedByCulling(StormEffect e) {
			return false;
		}

		@Override
		public void submit(EffectState s, PoseStack stack, SubmitNodeCollector out, CameraRenderState camera) {
			out.submitCustomGeometry(stack, RenderTypes.lightning(), (pose, buffer) -> {
				if (s.kind == StormEffect.Kind.RING) ring(s, pose, buffer);
				else line(s, pose, buffer);
			});
			super.submit(s, stack, out, camera);
		}

		private static float noise(int a, int b) {
			int h = a * 374761393 + b * 668265263;
			h = (h ^ (h >>> 13)) * 1274126177;
			return ((h ^ (h >>> 16)) & 0xffff) / 65535.0F - 0.5F;
		}

		/** Gezackter Ring: eine niedrige Wand aus Licht, dazu ein heller Streifen am Boden. */
		private static void ring(EffectState s, PoseStack.Pose pose, VertexConsumer b) {
			float r = 1.0F + s.ageInTicks * StormEffect.RING_SPEED, fade = Math.clamp((s.size - r) / 2 + 0.35F, 0.0F, 1.0F);
			int n = 24 + (int) (r * 5), jump = (int) (s.ageInTicks / 2) * 31 + s.seed;
			for (int i = 0; i < n; i++) {
				float a0 = Mth.TWO_PI * i / n, a1 = Mth.TWO_PI * (i + 1) / n;
				float r0 = r + noise(i, jump) * 0.35F, r1 = r + noise((i + 1) % n, jump) * 0.35F;
				float h0 = 0.28F + noise(i, jump + 7) * 0.3F, h1 = 0.28F + noise((i + 1) % n, jump + 7) * 0.3F;
				float x0 = Mth.cos(a0), z0 = Mth.sin(a0), x1 = Mth.cos(a1), z1 = Mth.sin(a1);
				// Wand
				wall(pose, b, x0 * r0, z0 * r0, x1 * r1, z1 * r1, 0.02F, 0.02F, h0 + 0.35F, h1 + 0.35F, 0.25F, 0.62F, 1.0F, 0.35F * fade);
				wall(pose, b, x0 * r0, z0 * r0, x1 * r1, z1 * r1, h0 - 0.07F, h1 - 0.07F, h0 + 0.07F, h1 + 0.07F, 0.85F, 1.0F, 1.0F, 0.95F * fade);
				// Bodenstreifen
				float w = 0.16F;
				quad(pose, b, new float[] {x0 * (r0 - w), 0.05F, z0 * (r0 - w), x0 * (r0 + w), 0.05F, z0 * (r0 + w), x1 * (r1 + w), 0.05F, z1 * (r1 + w), x1 * (r1 - w), 0.05F, z1 * (r1 - w)}, 0.6F, 0.9F, 1.0F, 0.8F * fade);
			}
		}

		private static void wall(PoseStack.Pose pose, VertexConsumer b, float x0, float z0, float x1, float z1, float lo0, float lo1, float hi0, float hi1, float red, float green, float blue, float alpha) {
			quad(pose, b, new float[] {x0, lo0, z0, x1, lo1, z1, x1, hi1, z1, x0, hi0, z0}, red, green, blue, alpha);
		}

		/** Beide Seiten, damit man den Blitz von überall sieht. */
		private static void quad(PoseStack.Pose pose, VertexConsumer b, float[] v, float red, float green, float blue, float alpha) {
			for (int i = 0; i < 4; i++) b.addVertex(pose, v[i * 3], v[i * 3 + 1], v[i * 3 + 2]).setColor(red, green, blue, alpha);
			for (int i = 3; i >= 0; i--) b.addVertex(pose, v[i * 3], v[i * 3 + 1], v[i * 3 + 2]).setColor(red, green, blue, alpha);
		}

		/** Gezackte Linie aus zwei gekreuzten Bändern: weißer Kern, gelber Schein. */
		private static void line(EffectState s, PoseStack.Pose pose, VertexConsumer b) {
			Vec3 way = s.end;
			double length = way.length();
			if (length < 0.1) return;
			Vec3 dir = way.normalize(), side = Math.abs(dir.y) > 0.9 ? new Vec3(1, 0, 0) : dir.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(dir).normalize();
			int n = Math.max(3, (int) (length / 1.4)), jump = (int) (s.ageInTicks / 3) * 17 + s.seed;
			float fade = Math.clamp((13 - s.ageInTicks) / 7, 0.0F, 1.0F);
			Vec3 before = Vec3.ZERO;
			for (int i = 1; i <= n; i++) {
				Vec3 p = way.scale((double) i / n);
				if (i < n) p = p.add(side.scale(noise(i, jump) * 0.9)).add(up.scale(noise(i, jump + 5) * 0.6));
				for (Vec3 across : new Vec3[] {side, up}) {
					band(pose, b, before, p, across.scale(0.05 * s.size), 1.0F, 1.0F, 0.92F, fade);
					band(pose, b, before, p, across.scale(0.12 * s.size), 1.0F, 0.88F, 0.45F, 0.55F * fade);
					band(pose, b, before, p, across.scale(0.26 * s.size), 1.0F, 0.75F, 0.25F, 0.2F * fade);
				}
				before = p;
			}
		}

		private static void band(PoseStack.Pose pose, VertexConsumer b, Vec3 a, Vec3 c, Vec3 w, float red, float green, float blue, float alpha) {
			quad(pose, b, new float[] {(float) (a.x - w.x), (float) (a.y - w.y), (float) (a.z - w.z), (float) (a.x + w.x), (float) (a.y + w.y), (float) (a.z + w.z),
				(float) (c.x + w.x), (float) (c.y + w.y), (float) (c.z + w.z), (float) (c.x - w.x), (float) (c.y - w.y), (float) (c.z - w.z)}, red, green, blue, alpha);
		}
	}

	private static class WedgeState extends ThrownItemRenderState {
		float yaw, pitch;
	}

	/** Der Keil fliegt mit der Spitze voran, gezeichnet mit demselben Modell wie in der Hand. */
	private static class WedgeRenderer extends EntityRenderer<ThrownWedge, WedgeState> {
		private final ItemModelResolver items;

		WedgeRenderer(EntityRendererProvider.Context c) {
			super(c);
			this.items = c.getItemModelResolver();
		}

		@Override
		public WedgeState createRenderState() {
			return new WedgeState();
		}

		@Override
		public void extractRenderState(ThrownWedge e, WedgeState s, float partial) {
			super.extractRenderState(e, s, partial);
			s.yaw = e.getYRot();
			s.pitch = e.getXRot();
			this.items.updateForNonLiving(s.item, new ItemStack(StormItems.THUNDER_WEDGE), ItemDisplayContext.NONE, e);
		}

		@Override
		protected int getBlockLightLevel(ThrownWedge e, net.minecraft.core.BlockPos pos) {
			return 15;
		}

		@Override
		public void submit(WedgeState s, PoseStack stack, SubmitNodeCollector out, CameraRenderState camera) {
			stack.pushPose();
			stack.translate(0, 0.2F, 0);
			stack.rotateDegrees(Axis.YP, -s.yaw);
			stack.rotateDegrees(Axis.XP, 90.0F + s.pitch);
			stack.translate(0, -0.25F, 0);
			s.item.submit(stack, out, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
			stack.popPose();
			super.submit(s, stack, out, camera);
		}
	}
}
