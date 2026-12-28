package de.derpvpclient.lostchapters.mixin;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.VanillaRegistryGuard;
import de.derpvpclient.lostchapters.volcano.VolcanoBiomes;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Teilt die Pilzinseln mit den Vulkaninseln, siehe VolcanoBiomes. */
@Mixin(OverworldBiomeBuilder.class)
abstract class VolcanoBiomeBuilderMixin {
	@Inject(method = "addSurfaceBiome", at = @At("HEAD"), cancellable = true)
	private void lostchapters$splitIslands(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, Climate.Parameter temperature,
		Climate.Parameter humidity, Climate.Parameter continentalness, Climate.Parameter erosion, Climate.Parameter weirdness, float offset,
		ResourceKey<Biome> second, CallbackInfo ci) {
		// Beim Erzeugen der Daten gibt es die Vulkan-Biome noch nicht.
		if (System.getProperty("fabric-api.datagen") != null || VanillaRegistryGuard.active()) return;
		if (VolcanoBiomes.split(biomes, temperature, humidity, continentalness, erosion, weirdness, offset, second)
			|| de.derpvpclient.lostchapters.beta.BetaBiomes.split(biomes, temperature, humidity, continentalness, erosion, weirdness, offset, second)
			|| de.derpvpclient.lostchapters.shroom.ShroomBiomes.split(biomes, temperature, humidity, continentalness, erosion, weirdness, offset, second)
			|| de.derpvpclient.lostchapters.storm.StormBiomes.split(biomes, temperature, humidity, continentalness, erosion, weirdness, offset, second)
			|| de.derpvpclient.lostchapters.prehistoric.PrehistoricBiomes.split(biomes, temperature, humidity, continentalness, erosion, weirdness, offset, second)
			|| de.derpvpclient.lostchapters.caravan.world.CaravanBiomes.split(biomes, temperature, humidity, continentalness, erosion, weirdness, offset, second)
			|| de.derpvpclient.lostchapters.beaver.world.BeaverBiomes.split(biomes, temperature, humidity, continentalness, erosion, weirdness, offset, second)
			|| de.derpvpclient.lostchapters.crow.world.CrowBiomes.split(biomes, temperature, humidity, continentalness, erosion, weirdness, offset, second)
			|| de.derpvpclient.lostchapters.springs.world.SpringBiomes.split(biomes, temperature, humidity, continentalness, erosion, weirdness, offset, second)) ci.cancel();
	}
}
