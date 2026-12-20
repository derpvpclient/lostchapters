package de.derpvpclient.lostchapters.mixin;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.registries.VanillaRegistries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Andere Mods (z. B. Sound Physics) bauen die reinen Vanilla-Register nach. Darin fehlen die Moor-Biome,
 * also darf die Sumpf-Aufteilung dabei nicht greifen.
 */
@Mixin(VanillaRegistries.class)
abstract class VanillaRegistriesMixin {
	@Inject(method = {"createWorldLookup", "createReloadableLookup"}, at = @At("HEAD"))
	private static void lostchapters$enterVanilla(CallbackInfoReturnable<HolderLookup.Provider> cir) {
		de.derpvpclient.lostchapters.VanillaRegistryGuard.DEPTH.set(de.derpvpclient.lostchapters.VanillaRegistryGuard.DEPTH.get() + 1);
	}

	@Inject(method = {"createWorldLookup", "createReloadableLookup"}, at = @At("RETURN"))
	private static void lostchapters$leaveVanilla(CallbackInfoReturnable<HolderLookup.Provider> cir) {
		de.derpvpclient.lostchapters.VanillaRegistryGuard.DEPTH.set(de.derpvpclient.lostchapters.VanillaRegistryGuard.DEPTH.get() - 1);
	}
}
