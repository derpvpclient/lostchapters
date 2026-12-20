package de.derpvpclient.lostchapters.mixin;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.ModBiomes;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Teilt die Sümpfe der Oberwelt mit den Moor-Biomen, siehe ModBiomes. */
@Mixin(OverworldBiomeBuilder.class)
abstract class OverworldBiomeBuilderMixin {
	@Inject(method = "addSurfaceBiome", at = @At("HEAD"), cancellable = true)
	private void lostchapters$splitSwamp(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter temperature,
		Climate.Parameter humidity, Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset,
		ResourceKey<Biome> second, CallbackInfo ci) {
		// Beim Erzeugen der Daten gibt es die Moor-Biome noch nicht.
		if (second == Biomes.SWAMP && System.getProperty("fabric-api.datagen") == null && !de.derpvpclient.lostchapters.VanillaRegistryGuard.active()) {
			ModBiomes.splitSwamp(biomes, continentalness, erosion, weirdness, offset, second);
			ci.cancel();
		}
	}
}
