package de.derpvpclient.lostchapters.mixin;

import com.mojang.datafixers.util.Pair;
import de.derpvpclient.lostchapters.VanillaRegistryGuard;
import de.derpvpclient.lostchapters.roots.world.RootBiomes;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fügt die Wurzelhöhlen zu den Höhlen-Biomen hinzu, siehe RootBiomes. */
@Mixin(OverworldBiomeBuilder.class)
abstract class RootCavesBiomeMixin {
	@Inject(method = "addUndergroundBiomes", at = @At("TAIL"))
	private void lostchapters$addRootCaves(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> biomes, CallbackInfo ci) {
		// Beim Erzeugen der Daten gibt es das Biom noch nicht.
		if (System.getProperty("fabric-api.datagen") != null || VanillaRegistryGuard.active()) return;
		RootBiomes.add(biomes);
	}
}
