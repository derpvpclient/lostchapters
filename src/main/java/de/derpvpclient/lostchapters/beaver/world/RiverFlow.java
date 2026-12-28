package de.derpvpclient.lostchapters.beaver.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.phys.Vec3;

/**
 * Fließrichtung der Flüsse. Minecraft kennt keine, aber jeder Fluss folgt der Linie, auf der die Verwitterung (weirdness) null ist.
 * Quer zu ihrem Gefälle geht es also den Fluss entlang, und zwar überall in dieselbe Richtung.
 */
public final class RiverFlow {
	private static final int STEP = 8;
	private final DensitySampler.Bound weirdness;

	public RiverFlow(RandomState random) {
		this.weirdness = random.createClimateSampler(SamplerContext.EMPTY_UNCACHED).weirdness();
	}

	public static Vec3 at(ServerLevel level, BlockPos pos) {
		return new RiverFlow(level.getChunkSource().randomState()).at(pos.getX(), pos.getZ());
	}

	/** Wie offCentre, aber mit Vorzeichen: auf dem einen Ufer positiv, auf dem anderen negativ. */
	public double across(int x, int z) {
		return this.weirdness.sampleValue(x, 64, z);
	}

	/** Abstand zur Flussmitte im Maß des Rauschens: 0 = Mitte, Ufer bei etwa 0,05. */
	public double offCentre(int x, int z) {
		return Math.abs(this.weirdness.sampleValue(x, 64, z));
	}

	/** Einheitsvektor flussabwärts. Ohne Rauschen (flache Welt) nach Süden. */
	public Vec3 at(int x, int z) {
		double gx = this.weirdness.sampleValue(x + STEP, 64, z) - this.weirdness.sampleValue(x - STEP, 64, z);
		double gz = this.weirdness.sampleValue(x, 64, z + STEP) - this.weirdness.sampleValue(x, 64, z - STEP);
		double length = Math.hypot(gx, gz);
		return length < 1.0e-5 ? new Vec3(0, 0, 1) : new Vec3(-gz / length, 0, gx / length);
	}
}
