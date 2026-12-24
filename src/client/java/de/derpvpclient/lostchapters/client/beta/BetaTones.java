package de.derpvpclient.lostchapters.client.beta;

import de.derpvpclient.lostchapters.LostChapters;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * Bilder, deren Form noch die der Beta ist, aber nicht die Farben: verblasste aus Programmer Art und die Wolle, die später neue Farben bekam.
 * Jeder Farbkanal wird aus der Helligkeit des Bildpunkts neu berechnet (Faktor und Zuschlag, an der Beta gemessen).
 */
final class BetaTones {
	private BetaTones() {}

	private interface Tone {
		float[] apply(float r, float g, float b);
	}

	private static Tone tone(double... t) {
		return (r, g, b) -> {
			double light = (r + g + b) / 3;
			return new float[] {(float) (light * t[0] + t[1]), (float) (light * t[2] + t[3]), (float) (light * t[4] + t[5])};
		};
	}

	/** Grüne Bildpunkte bekommen eine andere Farbe als die übrigen. */
	private static Tone split(Tone green, Tone other) {
		return (r, g, b) -> (g > r + 8 ? green : other).apply(r, g, b);
	}

	private static final Map<String, Tone> TONES = Map.ofEntries(
		Map.entry("mossy_cobblestone", split(tone(1.41, -70, 3.21, -159, 1.41, -70), tone(1.27, -41, 1.27, -41, 1.27, -41))),
		Map.entry("oak_sapling", split(tone(0.86, -38, 2.2, -28, 0.44, -19), tone(1.03, 53, 0.87, 20, 0.61, -17))),
		Map.entry("short_grass", tone(1.15, -40, 1.15, -40, 1.15, -40)),
		Map.entry("lapis_block", tone(0.05, 25, 1.1, -18, 1.3, 58)),
		Map.entry("spawner", tone(0.64, 4, 1.99, 3, 3.05, -3)),
		Map.entry("white_wool", tone(1.47, -125, 1.47, -125, 1.47, -125)),
		Map.entry("black_wool", tone(0.69, 11, 0.69, 8, 0.69, 8)),
		Map.entry("gray_wool", tone(0.94, 3, 0.94, 3, 0.94, 3)),
		Map.entry("red_wool", tone(2.1, -1, 0.59, -2, 0.52, 0)),
		Map.entry("pink_wool", tone(0.42, 140, 1.39, -123, 1.12, -52)),
		Map.entry("green_wool", tone(0.9, -11, 1.27, -17, 0.38, -4)),
		Map.entry("lime_wool", tone(0.88, -35, 1.72, 3, 0.78, -37)),
		Map.entry("brown_wool", tone(0.96, 13, 0.58, 8, 0.29, 6)),
		Map.entry("yellow_wool", tone(1.94, -120, 1.83, -116, 0.59, -68)),
		Map.entry("blue_wool", tone(0.43, 0, 0.58, -1, 1.74, -1)),
		Map.entry("light_blue_wool", tone(1.58, -134, 1.21, -43, 0.45, 144)),
		Map.entry("purple_wool", tone(0.88, 31, 0.84, -41, 0.92, 93)),
		Map.entry("magenta_wool", tone(0.6, 103, 1.25, -108, 0.55, 121)),
		Map.entry("cyan_wool", tone(0.6, -21, 1.77, -63, 2.26, -80)),
		Map.entry("orange_wool", tone(0.13, 218, 0.78, 29, 1.22, -100)),
		Map.entry("light_gray_wool", tone(1.44, -42, 1.33, -20, 1.33, -20)));

	/** Bilder, die nicht in Programmer Art liegen und darum aus Vanilla kommen. */
	static java.util.stream.Stream<String> files() {
		return TONES.keySet().stream().map(n -> "textures/block/" + n + ".png");
	}

	static void apply(Map<String, byte[]> files) {
		TONES.forEach((name, tone) -> files.computeIfPresent("textures/block/" + name + ".png", (file, png) -> {
			try {
				BufferedImage in = ImageIO.read(new ByteArrayInputStream(png));
				BufferedImage out = new BufferedImage(in.getWidth(), in.getHeight(), BufferedImage.TYPE_INT_ARGB);
				for (int x = 0; x < in.getWidth(); x++) for (int y = 0; y < in.getHeight(); y++) {
					int c = in.getRGB(x, y);
					float[] t = tone.apply(c >> 16 & 255, c >> 8 & 255, c & 255);
					out.setRGB(x, y, c & 0xFF000000 | channel(t[0]) << 16 | channel(t[1]) << 8 | channel(t[2]));
				}
				ByteArrayOutputStream bytes = new ByteArrayOutputStream();
				ImageIO.write(out, "png", bytes);
				return bytes.toByteArray();
			} catch (IOException e) {
				LostChapters.LOG.warn("Altes Bild nicht umgefärbt: {}", file, e);
				return png;
			}
		}));
	}

	private static int channel(float v) {
		return Math.clamp(Math.round(v), 0, 255);
	}
}
