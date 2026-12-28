package de.derpvpclient.lostchapters.mixin;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.VanillaRegistryGuard;
import de.derpvpclient.lostchapters.fjord.world.FjordBiomes;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Schneidet den Fjord aus dem kalten Bergland, siehe FjordBiomes. Kommt vor allen anderen Gebieten, damit das Tal nirgends unterbrochen ist. */
@Mixin(value = OverworldBiomeBuilder.class, priority = 500)
abstract class FjordBiomeBuilderMixin {
	@Shadow
	private void addSurfaceBiome(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter temperature, Climate.Parameter humidity,
		Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset, ResourceKey<Biome> second) {}

	@Inject(method = "addSurfaceBiome", at = @At("HEAD"), cancellable = true)
	private void lostchapters$cutFjord(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter temperature,
		Climate.Parameter humidity, Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset,
		ResourceKey<Biome> second, CallbackInfo ci) {
		// Beim Erzeugen der Daten gibt es das Biom noch nicht.
		if (System.getProperty("fabric-api.datagen") != null || VanillaRegistryGuard.active()) return;
		List<FjordBiomes.Piece> pieces = FjordBiomes.split(temperature, continentalness, erosion, weirdness, second);
		if (pieces.isEmpty()) return;
		// Die Reste laufen noch einmal durch, damit auch die übrigen Gebiete sie aufteilen können.
		for (FjordBiomes.Piece p : pieces) this.addSurfaceBiome(biomes, p.temperature(), humidity, p.continentalness(), p.erosion(), p.weirdness(), offset, p.biome());
		ci.cancel();
	}
}
