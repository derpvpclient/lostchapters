package de.derpvpclient.lostchapters.mixin;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.VanillaRegistryGuard;
import de.derpvpclient.lostchapters.coast.CoastBiomes;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Teilt Strände und Steinküsten der Oberwelt mit den Küsten-Biomen, siehe CoastBiomes. */
@Mixin(OverworldBiomeBuilder.class)
abstract class CoastBiomeBuilderMixin {
	@Inject(method = "addSurfaceBiome", at = @At("HEAD"), cancellable = true)
	private void lostchapters$splitCoast(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter temperature,
		Climate.Parameter humidity, Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset,
		ResourceKey<Biome> second, CallbackInfo ci) {
		// Beim Erzeugen der Daten gibt es die Küsten-Biome noch nicht.
		if (System.getProperty("fabric-api.datagen") != null || VanillaRegistryGuard.active()) return;
		if (CoastBiomes.split(biomes, temperature, humidity, continentalness, erosion, weirdness, offset, second)) ci.cancel();
	}
}
