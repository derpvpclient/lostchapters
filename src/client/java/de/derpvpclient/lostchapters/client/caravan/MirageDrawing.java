package de.derpvpclient.lostchapters.client.caravan;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.derpvpclient.lostchapters.Ids;
import de.derpvpclient.lostchapters.caravan.world.Mirages;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Zeichnet die Fata Morgana: ein flimmerndes Bild einer Oase, das über dem Boden schwebt und beim Näherkommen verblasst. */
final class MirageDrawing {
	private MirageDrawing() {}

	private static final RenderType LOOK = RenderTypes.entityTranslucent(Ids.of("textures/environment/mirage.png"));
	private static final float WIDTH = 34, HEIGHT = 17;
	private static final int ROWS = 32;
	private static @Nullable BlockPos at;
	private static long since, until;

	static void init() {
		ClientPlayNetworking.registerGlobalReceiver(Mirages.MiragePayload.TYPE, (payload, context) -> {
			var level = context.client().level;
			if (level == null) return;
			at = payload.pos();
			since = level.getGameTime();
			until = since + payload.ticks();
		});
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft mc = Minecraft.getInstance();
			if (at == null || mc.level == null) return;
			float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			float time = mc.level.getGameTime() - since + partial;
			Vec3 eye = mc.gameRenderer.mainCamera().position();
			double dx = at.getX() + 0.5 - eye.x, dz = at.getZ() + 0.5 - eye.z, d = Math.hypot(dx, dz);
			float fade = Math.min(1, time / 80) * Math.clamp((until - since - time) / 80, 0.0F, 1.0F) * (float) Math.clamp((d - Mirages.GONE) / 30, 0.0, 1.0);
			if (time < 0 || time > until - since || d < Mirages.GONE) {
				at = null;
				return;
			}
			if (fade < 0.02) return;
			// Weiter weg als die Sicht reicht wird es nur kleiner gezeichnet, nicht abgeschnitten.
			double reach = Math.min(d, mc.options.getEffectiveRenderDistance() * 16 * 0.8), shrink = reach / d;
			double base = (at.getY() + 0.5 - eye.y) * shrink;
			PoseStack stack = context.poseStack();
			context.submitNodeCollector().submitCustomGeometry(stack, LOOK, (pose, buffer) -> {
				Vec3 mid = new Vec3(dx / d * reach, base, dz / d * reach), side = new Vec3(-dz / d, 0, dx / d);
				for (int i = 0; i < ROWS; i++) {
					float v0 = (float) i / ROWS, v1 = (float) (i + 1) / ROWS;
					// Jede Zeile wandert ein wenig zur Seite, unten stärker: heiße Luft.
					float wave = Mth.sin(time * 0.11F + i * 0.9F) * (0.12F + 0.35F * v0) + Mth.sin(time * 0.27F + i * 2.3F) * 0.12F * v0;
					double y0 = (1 - v0) * HEIGHT * shrink, y1 = (1 - v1) * HEIGHT * shrink;
					float a = fade * 0.72F;
					double left = (-WIDTH / 2 + wave) * shrink, right = (WIDTH / 2 + wave) * shrink;
					point(pose, buffer, mid, side, left, y0, 0, v0, a);
					point(pose, buffer, mid, side, left, y1, 0, v1, a);
					point(pose, buffer, mid, side, right, y1, 1, v1, a);
					point(pose, buffer, mid, side, right, y0, 1, v0, a);
				}
			});
		});
	}

	private static void point(PoseStack.Pose pose, VertexConsumer b, Vec3 mid, Vec3 side, double x, double y, float u, float v, float alpha) {
		b.addVertex(pose, (float) (mid.x + side.x * x), (float) (mid.y + y), (float) (mid.z + side.z * x)).setColor(1, 1, 1, alpha).setUv(u, v)
			.setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, 0, 1, 0);
	}
}
