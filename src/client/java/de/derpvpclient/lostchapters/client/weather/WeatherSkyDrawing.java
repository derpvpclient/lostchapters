package de.derpvpclient.lostchapters.client.weather;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import de.derpvpclient.lostchapters.weather.Fronts;
import de.derpvpclient.lostchapters.weather.Sky;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Zeichnet, was weit weg am Himmel steht: den Regenbogen und die Sand- oder Schneewand, die einen Sturm ankündigt. */
final class WeatherSkyDrawing {
	private WeatherSkyDrawing() {}

	/** Sieben Streifen von außen nach innen. */
	private static final int[] BANDS = {0xE5484D, 0xF2913D, 0xF7D84A, 0x63C75A, 0x45A9E0, 0x4A63D6, 0x8E57C7};

	static void init() {
		LevelRenderEvents.COLLECT_SUBMITS.register(context -> {
			Minecraft mc = Minecraft.getInstance();
			ClientLevel level = mc.level;
			if (level == null) return;
			float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			float reach = Math.min(mc.options.getEffectiveRenderDistance() * 16 * 0.85F, 150);
			float bow = ClientWeather.RAINBOW.at(partial);
			PoseStack pose = context.poseStack();
			SubmitNodeCollector out = context.submitNodeCollector();
			if (bow > 0) rainbow(pose, out, level, reach, bow * ClientWeather.daylight(level));
			wall(pose, out, level, reach, partial);
		});
	}

	private static void rainbow(PoseStack stack, SubmitNodeCollector out, ClientLevel level, float reach, float strength) {
		double sun = Math.floorMod(level.getOverworldClockTime(), 24000L) / 24000.0 * Math.PI * 2;
		// Die Sonne geht im Osten auf, der Bogen steht immer gegenüber. Mittags sinkt er tiefer unter den Horizont.
		float side = Math.cos(sun) > 0 ? -1 : 1, down = 0.12F + 0.3F * (float) Math.max(0, Math.sin(sun));
		out.submitCustomGeometry(stack, RenderTypes.debugQuads(), (pose, buffer) -> {
			int steps = 40;
			float radius = reach * 0.78F, width = reach * 0.017F;
			for (int band = 0; band < BANDS.length; band++) {
				float r0 = radius - band * width, r1 = r0 - width;
				int color = BANDS[band];
				for (int i = 0; i < steps; i++) {
					float a0 = Mth.PI * i / steps, a1 = Mth.PI * (i + 1) / steps;
					// An den Füßen wird der Bogen durchsichtig.
					float f0 = strength * 0.34F * Math.clamp(Mth.sin(a0) * 2.2F - down, 0.0F, 1.0F), f1 = strength * 0.34F * Math.clamp(Mth.sin(a1) * 2.2F - down, 0.0F, 1.0F);
					point(pose, buffer, side * reach, r0, a0, down * reach * 0.6F, color, f0);
					point(pose, buffer, side * reach, r0, a1, down * reach * 0.6F, color, f1);
					point(pose, buffer, side * reach, r1, a1, down * reach * 0.6F, color, f1);
					point(pose, buffer, side * reach, r1, a0, down * reach * 0.6F, color, f0);
				}
			}
		});
	}

	private static void point(PoseStack.Pose pose, VertexConsumer buffer, float x, float radius, float angle, float down, int color, float alpha) {
		buffer.addVertex(pose, x, Mth.sin(angle) * radius - down, Mth.cos(angle) * radius).setColor((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, alpha);
	}

	/** Drei gestaffelte Wände mit ausgefranstem Rand rücken aus der Windrichtung heran, bis der Sturm da ist. */
	private static void wall(PoseStack stack, SubmitNodeCollector out, ClientLevel level, float reach, float partial) {
		float approach = Fronts.approach(level, partial);
		var camera = Minecraft.getInstance().getCameraEntity();
		if (approach <= 0 || approach >= 1 || camera == null) return;
		Sky storm = Fronts.stormAt(level, BlockPos.containing(camera.getEyePosition()));
		if (!storm.isGale()) return;
		boolean sand = storm == Sky.SANDSTORM;
		Vec3 wind = Fronts.wind(level);
		float day = ClientWeather.daylight(level), fade = Math.min(1, approach * 5) * Math.clamp((1 - approach) * 8, 0.0F, 1.0F);
		double middle = Math.atan2(-wind.z, -wind.x);
		float time = level.getGameTime() % 100000 + partial;
		out.submitCustomGeometry(stack, RenderTypes.debugQuads(), (pose, buffer) -> {
			for (int layer = 2; layer >= 0; layer--) {
				float distance = Mth.lerp(approach, reach, 26) + layer * 7, height = 16 + 26 * approach + layer * 7;
				float shade = (0.86F + layer * 0.07F) * day;
				float r = (sand ? 0.80F : 0.80F) * shade, g = (sand ? 0.61F : 0.84F) * shade, b = (sand ? 0.36F : 0.90F) * shade;
				int n = 64;
				double spread = 1.25;
				for (int i = 0; i < n; i++) {
					double a0 = middle - spread + 2 * spread * i / n, a1 = middle - spread + 2 * spread * (i + 1) / n;
					// Stufiger Rand aus Blöcken, der langsam quillt.
					float top = Math.round(height * (0.86F + 0.1F * Mth.sin(i * 0.33F + layer * 2 + time * 0.02F) + 0.05F * Mth.sin(i * 1.1F - time * 0.03F)) / 1.5F) * 1.5F;
					float edge0 = edge(i, n), edge1 = edge(i + 1, n);
					float x0 = (float) Math.cos(a0) * distance, z0 = (float) Math.sin(a0) * distance, x1 = (float) Math.cos(a1) * distance, z1 = (float) Math.sin(a1) * distance;
					quad(pose, buffer, x0, z0, x1, z1, -40, top - 3, r, g, b, 0.55F * fade * edge0, 0.55F * fade * edge1, 0.5F * fade * edge0, 0.5F * fade * edge1);
					quad(pose, buffer, x0, z0, x1, z1, top - 3, top, r * 1.08F, g * 1.08F, b * 1.08F, 0.5F * fade * edge0, 0.5F * fade * edge1, 0.3F * fade * edge0, 0.3F * fade * edge1);
				}
			}
		});
	}

	private static float edge(int i, int n) {
		return Math.clamp(Math.min(i, n - i) / 14F, 0.0F, 1.0F);
	}

	private static void quad(PoseStack.Pose pose, VertexConsumer buffer, float x0, float z0, float x1, float z1, float low, float high, float r, float g, float b, float a0, float a1, float t0, float t1) {
		buffer.addVertex(pose, x0, low, z0).setColor(r, g, b, a0);
		buffer.addVertex(pose, x1, low, z1).setColor(r, g, b, a1);
		buffer.addVertex(pose, x1, high, z1).setColor(r, g, b, t1);
		buffer.addVertex(pose, x0, high, z0).setColor(r, g, b, t0);
	}
}
