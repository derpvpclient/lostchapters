package de.derpvpclient.lostchapters.client.deadsea;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.derpvpclient.lostchapters.client.monster.MonsterClient;
import de.derpvpclient.lostchapters.deadsea.DeadSeaEntities;
import de.derpvpclient.lostchapters.deadsea.DeadSeaItems;
import de.derpvpclient.lostchapters.deadsea.entity.Leviathan;
import de.derpvpclient.lostchapters.deadsea.entity.ThrownHarpoon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Renderer für den Leviathan und die geworfene Harpune mit ihrer Kette. */
final class LeviathanRenderers {
	private LeviathanRenderers() {}

	private static final ModelLayerLocation LEVIATHAN = DeadSeaRenderers.layer("leviathan", DeadSeaLayers::leviathan);

	static void init() {
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, DeadSeaEntities.LEVIATHAN, Boss::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, DeadSeaEntities.THROWN_HARPOON, Harpoon::new);
	}

	private static class Boss extends MobRenderer<Leviathan, LeviathanModel.State, LeviathanModel> {
		private static final Identifier TEXTURE = MonsterClient.tex("deadsea/leviathan");
		private static final RenderType GLOW = RenderTypes.eyes(MonsterClient.tex("deadsea/leviathan_glow"));

		Boss(EntityRendererProvider.Context c) {
			super(c, new LeviathanModel(c.bakeLayer(LEVIATHAN)), 0.0F);
			this.addLayer(new EyesLayer<>(this) {
				@Override
				public RenderType renderType() {
					return GLOW;
				}
			});
		}

		@Override
		public Identifier getTextureLocation(LeviathanModel.State state) {
			return TEXTURE;
		}

		@Override
		public LeviathanModel.State createRenderState() {
			return new LeviathanModel.State();
		}

		@Override
		public void extractRenderState(Leviathan e, LeviathanModel.State s, float partial) {
			super.extractRenderState(e, s, partial);
			s.action = e.state();
			s.time = e.clientTime + partial;
			s.crust = Mth.lerp(partial, e.oCrustAmount, e.crustAmount);
			for (int i = 0; i < 4; i++) {
				int back = i * 5;
				s.yaws[i] = Mth.rotLerp(partial, e.yaws[back + 1], e.yaws[back]);
				s.pitches[i] = Mth.lerp(partial, e.pitches[back + 1], e.pitches[back]);
			}
		}

		@Override
		protected void scale(LeviathanModel.State state, PoseStack pose) {
			pose.scale(0.8F, 0.8F, 0.8F);
		}

		@Override
		protected float getFlipDegrees() {
			return 0;
		}

		/** Vom Maul bis zur Schwanzspitze sind es über vierzehn Blöcke. */
		@Override
		protected AABB getBoundingBoxForCulling(Leviathan e, float partial) {
			return super.getBoundingBoxForCulling(e, partial).inflate(11, 4, 11);
		}
	}

	private static class HarpoonState extends ThrownItemRenderState {
		float yaw, pitch;
		Vec3 hand = Vec3.ZERO;
	}

	private static class Harpoon extends EntityRenderer<ThrownHarpoon, HarpoonState> {
		private static final RenderType CHAIN = RenderTypes.entityCutout(MonsterClient.tex("deadsea/harpoon_chain"));
		private final ItemModelResolver items;

		Harpoon(EntityRendererProvider.Context c) {
			super(c);
			this.items = c.getItemModelResolver();
		}

		@Override
		public HarpoonState createRenderState() {
			return new HarpoonState();
		}

		@Override
		protected boolean affectedByCulling(ThrownHarpoon e) {
			return false;
		}

		@Override
		public void extractRenderState(ThrownHarpoon e, HarpoonState s, float partial) {
			super.extractRenderState(e, s, partial);
			this.items.updateForNonLiving(s.item, new ItemStack(DeadSeaItems.BONE_HARPOON), ItemDisplayContext.NONE, e);
			Entity thrower = e.thrower();
			s.hand = thrower == null ? Vec3.ZERO : this.hand(thrower, partial).subtract(e.getPosition(partial));
			// Die Spitze zeigt immer von der Kette weg.
			if (s.hand.lengthSqr() > 0.3) {
				s.yaw = (float) Math.toDegrees(Math.atan2(s.hand.x, -s.hand.z));
				s.pitch = (float) Math.toDegrees(Math.atan2(s.hand.y, s.hand.horizontalDistance()));
			}
		}

		private Vec3 hand(Entity thrower, float partial) {
			int side = thrower instanceof Player p && p.getMainArm() == HumanoidArm.LEFT ? -1 : 1;
			if (thrower == Minecraft.getInstance().player && this.entityRenderDispatcher.options.getCameraType().isFirstPerson()) {
				float yaw = thrower.getViewYRot(partial), pitch = thrower.getViewXRot(partial);
				return thrower.getEyePosition(partial).add(Vec3.directionFromRotation(pitch, yaw).scale(0.6)).add(Vec3.directionFromRotation(0, yaw + 90).scale(0.42 * side)).add(0, -0.32, 0);
			}
			float body = thrower instanceof Player p ? Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot) : thrower.getYRot(partial);
			return thrower.getPosition(partial).add(Vec3.directionFromRotation(0, body + 90).scale(0.38 * side)).add(Vec3.directionFromRotation(0, body).scale(0.45)).add(0, 1.05, 0);
		}

		@Override
		public void submit(HarpoonState s, PoseStack stack, SubmitNodeCollector out, CameraRenderState camera) {
			stack.pushPose();
			stack.translate(0, 0.15F, 0);
			stack.rotateDegrees(Axis.YP, -s.yaw);
			stack.rotateDegrees(Axis.XP, 90.0F + s.pitch);
			stack.translate(0, -0.6F, 0);
			s.item.submit(stack, out, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
			stack.popPose();
			if (s.hand.lengthSqr() > 0.3) out.submitCustomGeometry(stack, CHAIN, (pose, buffer) -> chain(s, pose, buffer));
			super.submit(s, stack, out, camera);
		}

		/** Zwei gekreuzte Bänder mit Kettengliedern, in der Mitte hängt die Kette etwas durch. */
		private static void chain(HarpoonState s, PoseStack.Pose pose, VertexConsumer b) {
			Vec3 way = s.hand.subtract(0, 0.15, 0), dir = way.normalize();
			double length = way.length();
			Vec3 side = Math.abs(dir.y) > 0.95 ? new Vec3(1, 0, 0) : dir.cross(new Vec3(0, 1, 0)).normalize(), up = side.cross(dir).normalize();
			int n = Math.max(1, (int) Math.ceil(length));
			for (int i = 0; i < n; i++) {
				double f0 = (double) i / n, f1 = (double) (i + 1) / n, sag = Math.min(0.5, length * 0.03);
				Vec3 a = way.scale(f0).add(0, 0.15 - Math.sin(f0 * Math.PI) * sag, 0), c = way.scale(f1).add(0, 0.15 - Math.sin(f1 * Math.PI) * sag, 0);
				for (int k = 0; k < 2; k++) {
					Vec3 w = (k == 0 ? side.add(up) : side.subtract(up)).normalize().scale(0.1);
					float u0 = k * 0.5F, u1 = u0 + 0.5F;
					vertex(pose, b, a.subtract(w), u0, 0, s.lightCoords);
					vertex(pose, b, a.add(w), u1, 0, s.lightCoords);
					vertex(pose, b, c.add(w), u1, 1, s.lightCoords);
					vertex(pose, b, c.subtract(w), u0, 1, s.lightCoords);
				}
			}
		}

		private static void vertex(PoseStack.Pose pose, VertexConsumer b, Vec3 p, float u, float v, int light) {
			b.addVertex(pose, (float) p.x, (float) p.y, (float) p.z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 1, 0);
		}
	}
}
